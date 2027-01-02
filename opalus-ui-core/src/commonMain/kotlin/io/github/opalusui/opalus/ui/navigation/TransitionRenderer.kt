package io.github.opalusui.opalus.ui.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private class ZoomFrameBuf {
    var atRest: Boolean = true
    var cardRect: Rect = Rect.Zero
    var cornerRadiusPx: Float = 0f
    var rotationRad: Float = 0f
    var pageScale: Float = 1f
    var pageShiftX: Float = 0f
    var pageShiftY: Float = 0f
    var pageOpacity: Float = 1f
    var picRectInHost: Rect = Rect.Zero
    var hasSeparatePicClip: Boolean = false
    var showSolidArt: Boolean = false
    var sourceOpacity: Float = 0f
    var dimAlpha: Float = 0f
    var shadowFade: Float = 0f
    var outerAlpha: Float = 1f
    var viewportClip: Rect? = null
}

private fun <T : Any> computeZoomFrameBuf(
    layer: LayerRecord<T>,
    t: OpalusPageTransition,
    hostRect: Rect,
    screenCornerPx: Float,
    sourceAnchor: OpalusSourceAnchor?,
    fallbackRect: Rect,
    out: ZoomFrameBuf,
): ZoomFrameBuf {
    val held = layer.liveZoomFrame
    val departure = layer.zoomDeparture
    val grab = layer.zoomGrab
    val rawT = layer.zoomFlightValue
    val effectiveT = if (departure?.toSource == true) min(rawT, 1f) else rawT.coerceIn(0f, 1f)
    val atRest = held == null && !layer.isExiting && !layer.isLanding && departure == null && rawT >= 0.999f
    val carry = if (departure != null && !atRest) layer.zoomCarry else Offset.Zero

    val selfRecede = if (layer.coveredGestureHeld) {
        layer.heldCoveredRecede.coerceIn(0f, 1f)
    } else {
        layer.coveredRecede.value.coerceIn(0f, 1f)
    }
    val covScale = zoomCoveredPageScale(selfRecede, t.coveredScaleTarget)
    val rawSrcRect = sourceAnchor?.boundsInHost
    val srcRect = rawSrcRect?.scaleAround(hostRect.center, covScale)
    val srcCornerPx = sourceAnchor?.cornerRadiusPx?.times(covScale)
    var frame = when {
        held != null -> held
        grab != null -> grab.frameAt(effectiveT, srcRect ?: fallbackRect, srcCornerPx ?: screenCornerPx, hostRect, screenCornerPx)
        departure != null && !atRest -> {
            val onLine = zoomDepartureFrameAt(
                t = effectiveT,
                departure = departure,
                sourceRect = srcRect ?: fallbackRect,
                sourceCornerPx = srcCornerPx,
                screen = hostRect,
                screenCornerPx = screenCornerPx,
            )
            if (carry == Offset.Zero) onLine
            else onLine.copy(rect = onLine.rect.translate(carry))
        }
        else -> zoomFlightFrame(
            t = effectiveT.coerceIn(0f, 1f),
            source = srcRect ?: fallbackRect,
            screen = hostRect,
            sourceCornerPx = srcCornerPx ?: screenCornerPx,
            screenCornerPx = screenCornerPx,
            pushing = !layer.isExiting,
        )
    }

    val alignment = if (srcRect != null) {
        layer.zoomDestination.alignmentRectInPage?.takeIf { it.width > 1f && it.height > 1f }
    } else null
    var pageRect: Rect? = null
    var pictureRectInCard: Rect? = null
    val hasSourceVisual = sourceAnchor?.flightContent != null ||
        (sourceAnchor != null && sourceAnchor.containerColor != Color.Unspecified)
    var pageOpacity = if (!atRest && hasSourceVisual) (1f - frame.sourceOpacity).coerceIn(0f, 1f) else 1f
    val landing = departure != null && departure.toSource
    val alignedActive = srcRect != null && alignment != null && held == null && !atRest && (departure == null || landing)
    if (alignedActive) {
        val alignProgress = if (landing) {
            if (departure.progress <= 0f) 0f else min(1f, effectiveT / departure.progress)
        } else {
            effectiveT.coerceIn(0f, 1f)
        }
        val computedPage = if (grab?.alignedPage != null) {
            grab.pageAt(effectiveT, srcRect, alignment, hostRect)
        } else zoomAlignedPageRect(
            t = alignProgress,
            source = srcRect,
            alignment = alignment,
            pageSize = hostRect.size,
            from = if (landing) departure.frame.rect else null,
            pushing = !layer.isExiting,
        ).translate(carry)
        pageRect = computedPage
        val shown = alignProgress.coerceIn(0f, 1f)
        val artLanding = (landing || grab != null) && sourceAnchor.flightContent != null
        pageOpacity = if (artLanding) 1f - frame.sourceOpacity else shown
        val picture = zoomAlignedPictureRect(
            pageRect = computedPage,
            alignment = alignment,
            pageSize = hostRect.size,
            sourceSize = srcRect.size,
        )
        val expandedRect = frame.rect.expandToInclude(picture)
        pictureRectInCard = picture.translate(-expandedRect.left, -expandedRect.top)
        frame = frame.copy(
            rect = expandedRect,
            sourceOpacity = if (artLanding) frame.sourceOpacity else zoomAlignedPictureOpacity(shown),
        )
    }

    val cardRect = if (atRest) hostRect else frame.rect
    val hostSize = hostRect.size
    val pageScale = if (atRest) {
        1f
    } else if (pageRect != null && hostSize.width > 1f) {
        pageRect.width / hostSize.width
    } else {
        max(cardRect.width / hostSize.width.coerceAtLeast(1f), cardRect.height / hostSize.height.coerceAtLeast(1f))
    }
    val pageShiftX = if (atRest) {
        0f
    } else if (pageRect != null) {
        pageRect.left - cardRect.left
    } else {
        cardRect.width * 0.5f - hostSize.width * pageScale * 0.5f
    }
    val pageShiftY = if (atRest) {
        0f
    } else if (pageRect != null) {
        pageRect.top - cardRect.top
    } else {
        0f
    }

    out.atRest = atRest
    out.cardRect = cardRect
    out.cornerRadiusPx = if (atRest) 0f else frame.cornerRadiusPx
    out.rotationRad = if (atRest) 0f else frame.rotationRad
    out.pageScale = pageScale
    out.pageShiftX = pageShiftX
    out.pageShiftY = pageShiftY
    out.pageOpacity = pageOpacity
    if (pictureRectInCard != null) {
        out.picRectInHost = pictureRectInCard.translate(cardRect.left, cardRect.top)
        out.hasSeparatePicClip = true
    } else {
        out.picRectInHost = cardRect
        out.hasSeparatePicClip = false
    }
    out.showSolidArt = alignedActive || (!atRest && (landing || grab != null) && sourceAnchor?.flightContent != null)
    out.sourceOpacity = frame.sourceOpacity
    out.dimAlpha = t.zoomOptions.dimmingColor.alpha * effectiveT.coerceIn(0f, 1f)
    out.shadowFade = if (atRest || srcRect == null) 0f else {
        if (hostRect.width - srcRect.width <= 0f) {
            pageOpacity
        } else {
            ((cardRect.width - srcRect.width) / (hostRect.width - srcRect.width) / ZOOM_SHADOW_FADE_WINDOW)
                .coerceIn(0f, 1f) * pageOpacity
        }
    }
    out.outerAlpha = when {
        srcRect != null || held != null -> 1f
        layer.isExiting || grab != null -> layer.fallbackAlpha
        else -> effectiveT.coerceIn(0f, 1f)
    }
    out.viewportClip = if (srcRect != null && held == null &&
        !atRest && (departure == null || landing)
    ) {
        val progress = if (landing && departure.progress > 0f) effectiveT / departure.progress else effectiveT
        zoomViewportClip(srcRect, sourceAnchor.visibleBoundsInHost.scaleAround(hostRect.center, covScale), hostRect, progress)
    } else null
    return out
}

@Composable
private fun ZoomSourceSlot(
    isSolidBacking: Boolean,
    frameProvider: () -> ZoomFrameBuf,
    flightContent: (@Composable () -> Unit)?,
    fallbackColor: Color,
    sourceSize: Size?,
) {
    if (flightContent != null && sourceSize != null && sourceSize.width > 1f && sourceSize.height > 1f) {
        val srcW = sourceSize.width.roundToInt().coerceAtLeast(1)
        val srcH = sourceSize.height.roundToInt().coerceAtLeast(1)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    val s = frameProvider()
                    val visible = if (isSolidBacking) {
                        s.showSolidArt && !s.atRest
                    } else {
                        !s.showSolidArt && !s.atRest && s.sourceOpacity > 0.004f
                    }
                    if (!visible) return@drawWithContent
                    if (s.hasSeparatePicClip) {
                        val pic = s.picRectInHost
                        clipRect(pic.left, pic.top, pic.right, pic.bottom) {
                            this@drawWithContent.drawContent()
                        }
                    } else {
                        drawContent()
                    }
                }
        ) {
            Layout(
                content = {
                    Box(
                        Modifier.graphicsLayer {
                            val s = frameProvider()
                            val a = if (isSolidBacking) {
                                if (s.showSolidArt && !s.atRest) 1f else 0f
                            } else {
                                if (!s.showSolidArt && !s.atRest && s.sourceOpacity > 0.004f) s.sourceOpacity else 0f
                            }
                            alpha = a
                            if (a > 0f) {
                                val pic = s.picRectInHost
                                val scale = max(pic.width / sourceSize.width, pic.height / sourceSize.height)
                                transformOrigin = TransformOrigin(0f, 0f)
                                scaleX = scale
                                scaleY = scale
                                translationX = pic.left + (pic.width - sourceSize.width * scale) * 0.5f
                                translationY = pic.top
                            }
                        }
                    ) {
                        flightContent()
                    }
                }
            ) { measurables, constraints ->
                val p = measurables[0].measure(Constraints.fixed(srcW, srcH))
                layout(constraints.maxWidth, constraints.maxHeight) {
                    p.place(0, 0)
                }
            }
        }
    } else if (fallbackColor != Color.Unspecified) {
        Spacer(
            Modifier.fillMaxSize().drawBehind {
                val s = frameProvider()
                val a = if (isSolidBacking) {
                    if (s.showSolidArt && !s.atRest) 1f else 0f
                } else {
                    if (!s.showSolidArt && !s.atRest && s.sourceOpacity > 0.004f) s.sourceOpacity else 0f
                }
                if (a > 0f) {
                    val pic = s.picRectInHost
                    drawRect(
                        color = fallbackColor.copy(alpha = fallbackColor.alpha * a),
                        topLeft = pic.topLeft,
                        size = pic.size,
                    )
                }
            }
        )
    }
}

@Composable
internal fun <T : Any> OpalusRenderedLayer(
    layer: LayerRecord<T>,
    layerAbove: LayerRecord<T>?,
    hostRect: Rect,
    isDark: Boolean,
    rtlSign: Float,
) {
    val density = LocalDensity.current
    val t = layer.transition
    val aboveT = layerAbove?.transition
    val widthPx = hostRect.width
    val heightPx = hostRect.height
    val isRtl = rtlSign < 0f
    val destBg = MaterialTheme.colorScheme.background
    val sourceRegistry = LocalOpalusSourceRegistry.current
    val sourceId = layer.activeSourceId()
    val isMorphingActive by remember(layer) {
        derivedStateOf {
            layer.isExiting ||
                layer.isDragging ||
                layer.isGestureSettling ||
                layer.progress.value < 0.999f ||
                layer.liveZoomFrame != null ||
                layer.zoomDeparture != null
        }
    }
    val sourceAnchor = if (sourceRegistry != null && sourceId != null && t.supportsSourceMorph && isMorphingActive) {
        sourceRegistry.positionVersion(sourceId)
        sourceRegistry.resolveVisibleAnchor(sourceId)
    } else layer.capturedAnchor
    val hostInput = LocalInput.current
    val hostBackGesture = LocalOpalusBackGesture.current
    val layerBackGesture = remember(hostInput, layer, hostBackGesture) {
        if (hostInput != null) LayerScopedBackGesture(hostInput, layer) else hostBackGesture
    }
    if (t.supportsSourceMorph && sourceRegistry != null) {
        val dynamicSrcId = layer.activeSourceId()
        val shouldHide = t.shouldHideSource && !layer.zoomCardLanded
        LaunchedEffect(dynamicSrcId, shouldHide, sourceAnchor != null) {
            layer.capturedAnchor = sourceAnchor
            syncLayerHiddenSource(layer, sourceRegistry)
        }
    }

    // ── Dedicated 1:1 iOS 18+ Zoom Transition Path ───────────────────────────
    if (t.effect == OpalusPageTransition.Effect.IosZoom) {
        if (layer.zoomCardLanded) return

        val screenCornerPx = with(density) { t.zoomOptions.displayCornerRadius.toPx() }
        val fallbackRect = layer.fallbackRect(hostRect)
        val rawSrcRect = sourceAnchor?.boundsInHost
        val hasSourceVisual = sourceAnchor?.flightContent != null ||
            (sourceAnchor != null && sourceAnchor.containerColor != Color.Unspecified)
        val zoomBuf = remember { ZoomFrameBuf() }
        val clipPath = remember { Path() }
        val zoomUnderBuf = remember { OpalusSlideTransformBuf() }
        val computeFrame: () -> ZoomFrameBuf = {
            computeZoomFrameBuf(
                layer = layer,
                t = t,
                hostRect = hostRect,
                screenCornerPx = screenCornerPx,
                sourceAnchor = sourceAnchor,
                fallbackRect = fallbackRect,
                out = zoomBuf,
            )
        }
        val isZoomAnimating by remember(layer) {
            derivedStateOf {
                layer.liveZoomFrame != null ||
                    layer.isExiting ||
                    layer.isLanding ||
                    layer.zoomDeparture != null ||
                    layer.zoomFlightValue < 0.999f
            }
        }
        val showSolidArtSlot by remember(layer, sourceAnchor) {
            derivedStateOf {
                val held = layer.liveZoomFrame
                val dep = layer.zoomDeparture
                val landing = dep != null && dep.toSource
                val align = if (sourceAnchor?.boundsInHost != null) {
                    layer.zoomDestination.alignmentRectInPage?.takeIf { it.width > 1f && it.height > 1f }
                } else null
                val alignedActive = align != null && held == null && (dep == null || landing)
                alignedActive || ((landing || layer.zoomGrab != null) && sourceAnchor?.flightContent != null)
            }
        }

        // Covered dimming overlay (tracks drag & flight 1:1 in draw phase, zero recomposition)
        Spacer(
            Modifier.fillMaxSize().drawBehind {
                val s = computeFrame()
                if (s.dimAlpha > 0.001f && !s.atRest) {
                    drawRect(t.zoomOptions.dimmingColor.copy(alpha = s.dimAlpha))
                }
            }
        )

        // Card drop shadow fading out cleanly over the last 10% of width (draw phase, zero recomposition).
        // Uses 14 quadratically spaced feather rings with Gaussian-like falloff so there is no visible
        // stair-step banding on light surfaces and zero full-screen offscreen blur overhead.
        Spacer(
            Modifier.fillMaxSize().drawBehind {
                val s = computeFrame()
                if (s.shadowFade <= 0.005f) return@drawBehind
                val shadowRect = s.cardRect
                val shadowCorner = s.cornerRadiusPx
                val shadowRotDeg = s.rotationRad * (180f / PI.toFloat())
                val targetAlpha = (if (isDark) ZOOM_SHADOW_ALPHA else ZOOM_SHADOW_ALPHA * 0.50f) * s.shadowFade
                val offsetY = 6.dp.toPx()
                val layers = 14
                val maxPad = 20.dp.toPx()
                // Precomputed sum of ((1 - k / 14)^2 + 0.04) for k = 1..14
                val weightSum = 4.419643f
                val drawShadows: () -> Unit = {
                    for (k in layers downTo 1) {
                        val frac = k / layers.toFloat()
                        val pad = maxPad * frac * frac
                        val dy = offsetY * frac
                        val inv = 1f - frac
                        val weight = inv * inv + 0.04f
                        val layerAlpha = (targetAlpha * (weight / weightSum)).coerceIn(0f, 1f)
                        if (layerAlpha > 0.0005f) {
                            drawRoundRect(
                                color = Color.Black.copy(alpha = layerAlpha),
                                topLeft = Offset(shadowRect.left - pad, shadowRect.top + dy - pad * 0.65f),
                                size = Size(shadowRect.width + pad * 2f, shadowRect.height + pad * 1.65f),
                                cornerRadius = CornerRadius(shadowCorner + pad * 0.6f),
                            )
                        }
                    }
                }
                if (abs(shadowRotDeg) > 0.01f) {
                    withTransform({ rotate(shadowRotDeg, pivot = shadowRect.center) }) {
                        drawShadows()
                    }
                } else {
                    drawShadows()
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = computeFrame()
                    if (s.atRest && layerAbove != null && aboveT != null) {
                        val aboveCover = layerAbove.progress.value.coerceIn(0f, 1f)
                        val aboveRecede = if (aboveT.effect == OpalusPageTransition.Effect.IosZoom) {
                            if (layerAbove.coveredGestureHeld) layerAbove.heldCoveredRecede.coerceIn(0f, 1f)
                            else layerAbove.coveredRecede.value.coerceIn(0f, 1f)
                        } else aboveCover
                        val aboveOpaqueRest = !layerAbove.zoomCardLanded &&
                            aboveCover >= 0.999f &&
                            !layerAbove.isDragging &&
                            !layerAbove.isExiting &&
                            !layerAbove.isGestureSettling &&
                            layerAbove.zoomDeparture == null &&
                            aboveT.customMotion?.opaque != false && aboveT.effect != OpalusPageTransition.Effect.None
                        if (aboveOpaqueRest) {
                            alpha = 0f
                            translationX = 0f
                            translationY = 0f
                            scaleX = 1f
                            scaleY = 1f
                            return@graphicsLayer
                        }
                        if (aboveT.effect == OpalusPageTransition.Effect.IosZoom) {
                            val sc = zoomCoveredPageScale(aboveRecede, aboveT.coveredScaleTarget)
                            scaleX = sc
                            scaleY = sc
                            translationX = 0f
                            translationY = 0f
                            alpha = 1f
                        } else if (aboveCover > 0.001f && aboveT.customMotion == null) {
                            computeUnderSlideTransform(
                                aboveTr = aboveT,
                                rawCover = aboveCover,
                                aboveReverse = layerAbove.isReversing,
                                size = hostRect.size,
                                isRtl = isRtl,
                                density = density,
                                out = zoomUnderBuf,
                            )
                            translationX = zoomUnderBuf.tx
                            translationY = zoomUnderBuf.ty
                            scaleX = if (aboveT.scaleCoveredPage) zoomUnderBuf.scale else 1f
                            scaleY = scaleX
                            alpha = zoomUnderBuf.alpha
                        } else {
                            alpha = s.outerAlpha
                        }
                    } else {
                        alpha = s.outerAlpha
                    }
                }
                .drawWithContent {
                    val s = computeFrame()
                    val clip = s.viewportClip
                    if (clip == null) drawContent()
                    else clipRect(clip.left, clip.top, clip.right, clip.bottom) {
                        this@drawWithContent.drawContent()
                    }
                }
        ) {
            // Card clip & rotation container (pure draw-phase clipping, zero per-frame layout passes)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val s = computeFrame()
                        if (s.atRest) {
                            drawContent()
                        } else {
                            val r = s.cardRect
                            val deg = s.rotationRad * (180f / PI.toFloat())
                            val cr = s.cornerRadiusPx.coerceAtLeast(0f)
                            clipPath.rewind()
                            clipPath.addRoundRect(RoundRect(r, CornerRadius(cr, cr)))
                            if (abs(deg) > 0.01f) {
                                withTransform({
                                    rotate(deg, pivot = r.center)
                                    clipPath(clipPath)
                                }) {
                                    this@drawWithContent.drawContent()
                                }
                            } else {
                                clipPath(clipPath) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                        }
                    }
            ) {
                // Slot 0: Solid art backing (under aligned/landing fading page)
                if (isZoomAnimating && hasSourceVisual && showSolidArtSlot) {
                    ZoomSourceSlot(
                        isSolidBacking = true,
                        frameProvider = computeFrame,
                        flightContent = sourceAnchor.flightContent,
                        fallbackColor = sourceAnchor.containerColor,
                        sourceSize = rawSrcRect?.size,
                    )
                }
                // Slot 1: Full-size page scaled smoothly in graphicsLayer with zero reflow/re-measure
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = computeFrame()
                            if (s.atRest) {
                                scaleX = 1f
                                scaleY = 1f
                                translationX = 0f
                                translationY = 0f
                                alpha = 1f
                            } else {
                                transformOrigin = TransformOrigin(0f, 0f)
                                scaleX = s.pageScale
                                scaleY = s.pageScale
                                translationX = s.cardRect.left + s.pageShiftX
                                translationY = s.cardRect.top + s.pageShiftY
                                alpha = s.pageOpacity
                            }
                        }
                        .onGloballyPositioned { layer.zoomDestination.pageCoordinates = it }
                ) {
                    CompositionLocalProvider(
                        LocalOpalusZoomDestination provides layer.zoomDestination,
                        LocalOpalusBackGesture provides layerBackGesture,
                    ) {
                        layer.entry.content()
                    }
                }
                // Slot 2: Source picture overlay (only when solid backing is not active)
                if (isZoomAnimating && hasSourceVisual && !showSolidArtSlot) {
                    ZoomSourceSlot(
                        isSolidBacking = false,
                        frameProvider = computeFrame,
                        flightContent = sourceAnchor.flightContent,
                        fallbackColor = sourceAnchor.containerColor,
                        sourceSize = rawSrcRect?.size,
                    )
                }
            }
        }
        return
    }

    // ── 3-Track Source-Card Morph Path (`CardLift` / `ContainerTransform`) ───
    val hasCardMorphSource = (t.effect == OpalusPageTransition.Effect.CardLift ||
        t.effect == OpalusPageTransition.Effect.ContainerTransform) &&
        sourceAnchor != null
    val isCardMorphing = hasCardMorphSource &&
        (layer.progress.value.coerceIn(0f, 1f) < 0.999f ||
            layer.morphMove.value < 0.999f ||
            layer.morphClip.value < 0.999f ||
            layer.morphBack.value > 0.001f)
    if (isCardMorphing) {
        val frame = computeCardMorphFrame(
            sourceRect = sourceAnchor.boundsInHost,
            sourceCornerPx = sourceAnchor.cornerRadiusPx,
            hostSize = hostRect.size,
            moveP = layer.morphMove.value,
            scaleP = layer.progress.value,
            clipP = layer.morphClip.value,
            backP = layer.morphBack.value,
            backDy = layer.morphBackDy,
            isRtl = isRtl,
        )
        val scrimScale = if (t.effect == OpalusPageTransition.Effect.ContainerTransform) 0.35f else 0.38f
        val baseScrimAlpha = if (isDark) 0.60f else 0.36f
        val scrimAlpha = baseScrimAlpha * scrimScale * frame.scrimDim
        if (scrimAlpha > 0.001f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = scrimAlpha)))
        }
        val cornerDp = with(density) { frame.cornerRadiusPx.coerceAtLeast(0f).toDp() }
        val shape = RoundedCornerShape(cornerDp)
        val hostW = hostRect.width.roundToInt().coerceAtLeast(1)
        val hostH = hostRect.height.roundToInt().coerceAtLeast(1)
        val cardW = frame.rect.width.roundToInt().coerceAtLeast(1)
        val cardH = frame.rect.height.roundToInt().coerceAtLeast(1)
        val cardLeft = frame.rect.left.roundToInt()
        val cardTop = frame.rect.top.roundToInt()
        val pageScale = (frame.rect.width / hostRect.width.coerceAtLeast(1f)).coerceAtLeast(1e-3f)
        val srcW = sourceAnchor.boundsInHost.width.roundToInt().coerceAtLeast(1)
        val srcH = sourceAnchor.boundsInHost.height.roundToInt().coerceAtLeast(1)
        val cardScale = (frame.rect.width / sourceAnchor.boundsInHost.width.coerceAtLeast(1f)).coerceAtLeast(1e-3f)
        val srcSolid = if (sourceAnchor.containerColor != Color.Unspecified && sourceAnchor.containerColor.alpha > 0f) {
            sourceAnchor.containerColor
        } else {
            destBg
        }

        Layout(
            content = {
                Box(
                    Modifier
                        .graphicsLayer {
                            compositingStrategy = CompositingStrategy.Offscreen
                            clip = true
                            this.shape = shape
                        }
                        .background(destBg)
                ) {
                    Layout(
                        content = {
                            // Slot 0: Destination page scaled uniformly from top-left (zero reflow)
                            Box(
                                Modifier.graphicsLayer {
                                    transformOrigin = TransformOrigin(0f, 0f)
                                    scaleX = pageScale
                                    scaleY = pageScale
                                    alpha = if (frame.pageAlpha > 0.001f) 1f else 0f
                                }
                            ) {
                                CompositionLocalProvider(LocalOpalusBackGesture provides layerBackGesture) {
                                    layer.entry.content()
                                }
                            }
                            // Slot 1: Opaque cover veil preventing double-transparency
                            val coverAlpha = (1f - frame.pageAlpha).coerceIn(0f, 1f)
                            Box(
                                Modifier.fillMaxSize().graphicsLayer {
                                    alpha = coverAlpha
                                }.background(srcSolid)
                            )
                            // Slot 2: Source card snapshot scaled uniformly from top-left
                            if (sourceAnchor.flightContent != null && frame.sourceAlpha > 0.004f) {
                                Box(
                                    Modifier.graphicsLayer {
                                        transformOrigin = TransformOrigin(0f, 0f)
                                        scaleX = cardScale
                                        scaleY = cardScale
                                        alpha = frame.sourceAlpha
                                    }
                                ) {
                                    sourceAnchor.flightContent.invoke()
                                }
                            } else {
                                Box(Modifier)
                            }
                        }
                    ) { measurables, _ ->
                        val pageP = measurables[0].measure(Constraints.fixed(hostW, hostH))
                        val veilP = measurables[1].measure(Constraints.fixed(cardW, cardH))
                        val srcP = measurables[2].measure(Constraints.fixed(srcW, srcH))
                        layout(cardW, cardH) {
                            pageP.place(0, 0)
                            veilP.place(0, 0)
                            srcP.place(0, 0)
                        }
                    }
                }
            }
        ) { measurables, _ ->
            val cardP = measurables[0].measure(Constraints.fixed(cardW, cardH))
            layout(hostW, hostH) {
                cardP.place(cardLeft, cardTop)
            }
        }
        return
    }

    // ── Standard full-screen layer rendering (zero per-frame recomposition) ──
    val underBuf = remember { OpalusSlideTransformBuf() }
    val overBuf = remember { OpalusSlideTransformBuf() }
    val pushShadowWidthPx = with(density) { 18.dp.toPx() }
    val pushShadowOffsetPx = with(density) { 6.dp.toPx() }
    val pushShadowTotalPx = pushShadowWidthPx + pushShadowOffsetPx * 0.2f

    // Explicit [0f..pushShadowTotalPx] gradient bounds so translating the draw origin produces a
    // true soft edge fade instead of sampling a flat slice of a canvas-wide gradient.
    val pushShadowBrushLtr = remember(pushShadowTotalPx) {
        Brush.horizontalGradient(
            0f to Color.Transparent,
            0.35f to Color.Black.copy(alpha = 0.006f),
            0.70f to Color.Black.copy(alpha = 0.017f),
            1f to Color.Black.copy(alpha = 0.030f),
            startX = 0f,
            endX = pushShadowTotalPx,
        )
    }
    val pushShadowBrushRtl = remember(pushShadowTotalPx) {
        Brush.horizontalGradient(
            0f to Color.Black.copy(alpha = 0.030f),
            0.30f to Color.Black.copy(alpha = 0.017f),
            0.65f to Color.Black.copy(alpha = 0.006f),
            1f to Color.Transparent,
            startX = 0f,
            endX = pushShadowTotalPx,
        )
    }

    // Sibling iOS Push leading-edge shadow (zero children -> never invalidates page draw cache).
    if (t.effect == OpalusPageTransition.Effect.IosPush) {
        Spacer(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val curP = layer.progress.value.coerceIn(0f, 1f)
                    if (curP < 0.999f) {
                        val pushTx = pushOffset(widthPx, curP, rtlSign)
                        if (rtlSign > 0f) {
                            translate(left = pushTx - pushShadowTotalPx) {
                                drawRect(
                                    brush = pushShadowBrushLtr,
                                    topLeft = Offset.Zero,
                                    size = Size(pushShadowTotalPx, size.height),
                                )
                            }
                        } else {
                            val leftEdge = size.width + pushTx
                            translate(left = leftEdge) {
                                drawRect(
                                    brush = pushShadowBrushRtl,
                                    topLeft = Offset.Zero,
                                    size = Size(pushShadowTotalPx, size.height),
                                )
                            }
                        }
                    }
                }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val curP = layer.progress.value.coerceIn(0f, 1f)
                val cover = layerAbove?.progress?.value?.coerceIn(0f, 1f) ?: 0f
                val aboveOpaqueRest = layerAbove != null &&
                    !layerAbove.zoomCardLanded &&
                    cover >= 0.999f &&
                    !layerAbove.isDragging &&
                    !layerAbove.isExiting &&
                    !layerAbove.isGestureSettling &&
                    layerAbove.zoomDeparture == null &&
                    aboveT?.customMotion?.opaque != false && aboveT?.effect != OpalusPageTransition.Effect.None
                if (aboveOpaqueRest) {
                    alpha = 0f
                    translationX = 0f
                    translationY = 0f
                    scaleX = 1f
                    scaleY = 1f
                    clip = false
                    shape = RectangleShape
                    renderEffect = null
                    compositingStrategy = CompositingStrategy.Auto
                    return@graphicsLayer
                }

                val coverRecede = if (aboveT?.effect == OpalusPageTransition.Effect.IosZoom) {
                    if (layerAbove.coveredGestureHeld) layerAbove.heldCoveredRecede.coerceIn(0f, 1f)
                    else layerAbove.coveredRecede.value.coerceIn(0f, 1f)
                } else {
                    cover
                }

                if (layerAbove != null && (cover > 0.001f || coverRecede > 0.001f) && aboveT != null && aboveT.customMotion == null) {
                    if (aboveT.effect == OpalusPageTransition.Effect.IosZoom) {
                        underBuf.reset()
                        underBuf.scale = zoomCoveredPageScale(coverRecede, aboveT.coveredScaleTarget)
                        underBuf.blurPx = if (aboveT.zoomOptions.dimmingBlurRadius > 0.dp) {
                            with(density) { (aboveT.zoomOptions.dimmingBlurRadius * coverRecede).toPx() }
                        } else 0f
                    } else {
                        computeUnderSlideTransform(
                            aboveTr = aboveT,
                            rawCover = cover,
                            aboveReverse = layerAbove.isReversing,
                            size = hostRect.size,
                            isRtl = isRtl,
                            density = density,
                            out = underBuf,
                        )
                    }
                } else {
                    underBuf.reset()
                }

                if (curP < 0.999f && t.customMotion == null) {
                    computeOverSlideTransform(
                        selfTr = t,
                        rawProgress = curP,
                        selfReverse = layer.isReversing,
                        size = hostRect.size,
                        isRtl = isRtl,
                        density = density,
                        out = overBuf,
                    )
                } else {
                    overBuf.reset()
                }

                val activeBlurEffect = opalusPageClampBlur(max(underBuf.blurPx, overBuf.blurPx))
                val cornerShape = when {
                    overBuf.hasRoundedCorners -> RoundedCornerShape(
                        topStart = overBuf.tl,
                        topEnd = overBuf.tr,
                        bottomEnd = overBuf.br,
                        bottomStart = overBuf.bl,
                    )
                    underBuf.hasRoundedCorners -> RoundedCornerShape(
                        topStart = underBuf.tl,
                        topEnd = underBuf.tr,
                        bottomEnd = underBuf.br,
                        bottomStart = underBuf.bl,
                    )
                    else -> null
                }

                val finalAlpha = (underBuf.alpha * overBuf.alpha).coerceIn(0f, 1f)
                val finalOrigin = when {
                    curP < 0.999f && overBuf.origin != TransformOrigin.Center -> overBuf.origin
                    layerAbove != null && underBuf.origin != TransformOrigin.Center -> underBuf.origin
                    else -> TransformOrigin.Center
                }
                val needOffscreen = (finalAlpha > 0.001f && finalAlpha < 0.999f) || activeBlurEffect != null

                // Keep at least 1px of a freshly-entering full-screen layer inside the viewport on
                // frame 0 so Skia/Metal/HWUI do not offscreen-cull it before its first visible frame.
                var tx = underBuf.tx + overBuf.tx
                var ty = underBuf.ty + overBuf.ty
                if (curP <= 0.001f && !layer.isExiting) {
                    if (widthPx > 1f && abs(tx) >= widthPx) {
                        tx = if (tx > 0f) widthPx - 1f else -(widthPx - 1f)
                    }
                    if (heightPx > 1f && abs(ty) >= heightPx) {
                        ty = if (ty > 0f) heightPx - 1f else -(heightPx - 1f)
                    }
                }
                translationX = tx
                translationY = ty
                val s = (if (aboveT?.scaleCoveredPage == false) 1f else underBuf.scale) * overBuf.scale
                scaleX = s
                scaleY = s
                transformOrigin = finalOrigin
                alpha = finalAlpha
                compositingStrategy = if (needOffscreen) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                if (cornerShape != null) {
                    clip = true
                    shape = cornerShape
                } else {
                    clip = false
                    shape = RectangleShape
                }
                renderEffect = activeBlurEffect
            }
            .onGloballyPositioned { layer.zoomDestination.pageCoordinates = it }
    ) {
        CompositionLocalProvider(
            LocalOpalusZoomDestination provides layer.zoomDestination,
            LocalOpalusBackGesture provides layerBackGesture,
        ) {
            if (t.effect == OpalusPageTransition.Effect.MaterialFade) {
                Box(Modifier.fillMaxSize().background(destBg)) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val curP = layer.progress.value.coerceIn(0f, 1f)
                                if (curP < 0.999f) {
                                    val cAlpha = ((curP - 0.32f) / 0.43f).coerceIn(0f, 1f)
                                    val scalePhase = ((curP - 0.24f) / 0.76f).coerceIn(0f, 1f)
                                    val easedScale = 1f - (1f - scalePhase) * (1f - scalePhase)
                                    val cScale = lerp(0.80f, 1f, easedScale)
                                    compositingStrategy = if (cAlpha in 0.001f..0.999f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                                    alpha = cAlpha
                                    scaleX = cScale
                                    scaleY = cScale
                                } else {
                                    compositingStrategy = CompositingStrategy.Auto
                                    alpha = 1f
                                    scaleX = 1f
                                    scaleY = 1f
                                }
                            }
                    ) {
                        layer.entry.content()
                    }
                }
            } else {
                layer.entry.content()
            }
        }
        // Sibling covered-page scrim overlay (zero children -> never invalidates page content draw cache).
        if (layerAbove != null) {
            Spacer(
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val cover = layerAbove.progress.value.coerceIn(0f, 1f)
                        val bgScrimAlpha = when {
                            cover <= 0.001f -> 0f
                            aboveT?.effect == OpalusPageTransition.Effect.IosPush -> ZOOM_PUSH_COVERED_DIM * cover
                            aboveT?.effect == OpalusPageTransition.Effect.DepthPush ||
                            aboveT?.effect == OpalusPageTransition.Effect.BottomPush ->
                                (if (isDark) aboveT.scrimAlphaDark else aboveT.scrimAlphaLight) * cover
                            aboveT?.effect == OpalusPageTransition.Effect.CardLift && layerAbove.capturedAnchor == null ->
                                (if (isDark) 0.40f else 0.18f) * cover
                            else -> 0f
                        }
                        if (bgScrimAlpha > 0.001f) {
                            drawRect(Color.Black.copy(alpha = bgScrimAlpha))
                        }
                    }
            )
        }
    }
}
