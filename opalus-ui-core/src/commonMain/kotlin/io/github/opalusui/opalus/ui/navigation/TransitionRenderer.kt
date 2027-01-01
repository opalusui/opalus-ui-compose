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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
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

@Composable
private fun OpalusZoomCardLayout(
    cardRect: Rect,
    hostSize: Size,
    rotationRad: Float,
    cornerRadiusPx: Float,
    atRest: Boolean,
    pictureRectInCard: Rect?,
    showSolidArt: Boolean,
    sourceOpacity: Float,
    pageRect: Rect?,
    pageOpacity: Float,
    flightContent: (@Composable () -> Unit)?,
    sourceLayer: GraphicsLayer?,
    fallbackColor: Color,
    sourceSize: Size?,
    pageModifier: Modifier,
    pageContent: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val hostW = hostSize.width.roundToInt().coerceAtLeast(1)
    val hostH = hostSize.height.roundToInt().coerceAtLeast(1)
    val cardW = if (atRest) hostW else cardRect.width.roundToInt().coerceAtLeast(1)
    val cardH = if (atRest) hostH else cardRect.height.roundToInt().coerceAtLeast(1)
    val cardLeft = if (atRest) 0f else cardRect.left
    val cardTop = if (atRest) 0f else cardRect.top
    val cornerDp = with(density) { cornerRadiusPx.coerceAtLeast(0f).toDp() }
    val shape = RoundedCornerShape(cornerDp)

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

    val picRect = pictureRectInCard ?: Rect(0f, 0f, cardRect.width, cardRect.height)

    Layout(
        content = {
            // Child 0: Card container holding solidArtCopy, pageSlot, overlaySourceCopy
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        if (!atRest) {
                            translationX = cardLeft
                            translationY = cardTop
                            rotationZ = rotationRad * (180f / PI.toFloat())
                            clip = true
                            this.shape = shape
                        }
                    }
            ) {
                Layout(
                    content = {
                        // Slot 0: Solid art backing (under aligned fading page)
                        ZoomSourcePicture(
                            shown = showSolidArt,
                            opacity = 1f,
                            flightContent = flightContent,
                            sourceLayer = sourceLayer,
                            fallbackColor = fallbackColor,
                            sourceSize = sourceSize,
                            targetSize = picRect.size,
                        )
                        // Slot 1: Full-size page scaled smoothly without reflow
                        Box(
                            modifier = Modifier.graphicsLayer {
                                if (!atRest) {
                                    transformOrigin = TransformOrigin(0f, 0f)
                                    scaleX = pageScale
                                    scaleY = pageScale
                                    translationX = pageShiftX
                                    translationY = pageShiftY
                                    alpha = pageOpacity
                                }
                            }.then(pageModifier)
                        ) {
                            pageContent()
                        }
                        // Slot 2: Source picture overlay (cross-fades on push/pop/landing)
                        ZoomSourcePicture(
                            shown = sourceOpacity > 0.004f && !atRest,
                            opacity = sourceOpacity,
                            flightContent = flightContent,
                            sourceLayer = sourceLayer,
                            fallbackColor = fallbackColor,
                            sourceSize = sourceSize,
                            targetSize = picRect.size,
                        )
                    }
                ) { measurables, _ ->
                    val picW = picRect.width.roundToInt().coerceAtLeast(1)
                    val picH = picRect.height.roundToInt().coerceAtLeast(1)
                    val solidPlaceable = measurables[0].measure(Constraints.fixed(picW, picH))
                    val pagePlaceable = measurables[1].measure(Constraints.fixed(hostW, hostH))
                    val overPlaceable = measurables[2].measure(Constraints.fixed(picW, picH))
                    layout(cardW, cardH) {
                        val px = picRect.left.roundToInt()
                        val py = picRect.top.roundToInt()
                        solidPlaceable.place(px, py)
                        pagePlaceable.place(0, 0)
                        overPlaceable.place(px, py)
                    }
                }
            }
        }
    ) { measurables, _ ->
        val cardPlaceable = measurables[0].measure(Constraints.fixed(cardW, cardH))
        layout(hostW, hostH) {
            cardPlaceable.place(0, 0)
        }
    }
}

@Composable
private fun ZoomSourcePicture(
    shown: Boolean,
    opacity: Float,
    flightContent: (@Composable () -> Unit)?,
    sourceLayer: GraphicsLayer?,
    fallbackColor: Color,
    sourceSize: Size?,
    targetSize: Size,
) {
    if (!shown) {
        Box(Modifier)
        return
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = opacity
                clip = true
            }
    ) {
        if (flightContent != null && sourceSize != null && sourceSize.width > 1f && sourceSize.height > 1f) {
            val scale = max(targetSize.width / sourceSize.width, targetSize.height / sourceSize.height)
            val srcW = sourceSize.width.roundToInt().coerceAtLeast(1)
            val srcH = sourceSize.height.roundToInt().coerceAtLeast(1)
            val shiftX = (targetSize.width - sourceSize.width * scale) * 0.5f
            Layout(
                content = {
                    Box(
                        Modifier.graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0f)
                            scaleX = scale
                            scaleY = scale
                            translationX = shiftX
                        }
                    ) {
                        flightContent()
                    }
                }
            ) { measurables, _ ->
                val p = measurables[0].measure(Constraints.fixed(srcW, srcH))
                layout(targetSize.width.roundToInt().coerceAtLeast(1), targetSize.height.roundToInt().coerceAtLeast(1)) {
                    p.place(0, 0)
                }
            }
        } else if (sourceLayer != null && !sourceLayer.isReleased && sourceLayer.size.width > 0 && sourceLayer.size.height > 0) {
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        if (!sourceLayer.isReleased && sourceLayer.size.width > 0 && sourceLayer.size.height > 0) {
                            val lw = sourceLayer.size.width.toFloat()
                            val lh = sourceLayer.size.height.toFloat()
                            val scale = max(size.width / lw, size.height / lh)
                            val shiftX = (size.width - lw * scale) * 0.5f
                            withTransform({
                                translate(left = shiftX, top = 0f)
                                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
                            }) {
                                drawLayer(sourceLayer)
                            }
                        }
                    }
            )
        } else if (fallbackColor != Color.Unspecified) {
            Box(Modifier.fillMaxSize().background(fallbackColor))
        }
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
    val sourceAnchor = if (sourceRegistry != null && sourceId != null && t.supportsSourceMorph &&
        (layer.isExiting || layer.isDragging || layer.isGestureSettling || layer.progress.value < 1f)
    ) {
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
        val held = layer.liveZoomFrame
        val departure = layer.zoomDeparture
        val grab = layer.zoomGrab
        val rawT = layer.zoomFlightValue
        val effectiveT = if (departure?.toSource == true) min(rawT, 1f) else rawT.coerceIn(0f, 1f)
        val atRest = held == null && !layer.isExiting && !layer.isLanding && departure == null && rawT >= 0.999f
        val carry = if (departure != null && !atRest) layer.zoomCarry else Offset.Zero

        // Project the resting source rect through the covered page's live scale so the landing
        // card is 100% pixel-coincident with the real source item when the source unhides.
        val selfRecede = if (layer.coveredGestureHeld) {
            layer.heldCoveredRecede.coerceIn(0f, 1f)
        } else {
            layer.coveredRecede.value.coerceIn(0f, 1f)
        }
        val covScale = zoomCoveredPageScale(selfRecede, t.coveredScaleTarget)
        val rawSrcRect = sourceAnchor?.boundsInHost
        val srcRect = rawSrcRect?.scaleAround(hostRect.center, covScale)
        val srcCornerPx = sourceAnchor?.cornerRadiusPx?.times(covScale)
        val fallbackRect = layer.fallbackRect(hostRect)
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
        val validSourceLayer = sourceAnchor?.sourceLayer?.takeIf {
            !it.isReleased && it.size.width > 0 && it.size.height > 0
        }
        val hasSourceReplica = sourceAnchor?.flightContent != null || validSourceLayer != null
        val hasSourceVisual = hasSourceReplica ||
            (sourceAnchor != null && sourceAnchor.containerColor != Color.Unspecified)
        var pageOpacity = if (!atRest && hasSourceVisual) (1f - frame.sourceOpacity).coerceIn(0f, 1f) else 1f
        val landing = departure != null && departure.toSource
        val alignedActive = srcRect != null && alignment != null && held == null && !atRest && (departure == null || landing)
        if (alignedActive && srcRect != null && alignment != null) {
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
            // The aligned artwork has a solid backing. Fade the surrounding page early
            // during landing, without losing the only image if no replica exists.
            val artLanding = (landing || grab != null) && hasSourceReplica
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

        // Covered dimming overlay (tracks drag 1:1)
        val dimAlpha = t.zoomOptions.dimmingColor.alpha * effectiveT.coerceIn(0f, 1f)
        if (dimAlpha > 0.001f && !atRest) {
            Box(Modifier.fillMaxSize().background(t.zoomOptions.dimmingColor.copy(alpha = dimAlpha)))
        }

        // Card shadow fading out cleanly over the last 10% of width
        val shadowFade = if (atRest || srcRect == null) 0f else {
            if (hostRect.width - srcRect.width <= 0f) {
                pageOpacity
            } else {
                ((frame.rect.width - srcRect.width) / (hostRect.width - srcRect.width) / ZOOM_SHADOW_FADE_WINDOW)
                    .coerceIn(0f, 1f) * pageOpacity
            }
        }
        if (shadowFade > 0.005f) {
            val shadowRect = frame.rect
            val shadowCorner = frame.cornerRadiusPx
            val shadowRotDeg = frame.rotationRad * (180f / PI.toFloat())
            val alpha = ZOOM_SHADOW_ALPHA * shadowFade
            Canvas(Modifier.fillMaxSize().graphicsLayer {
                if (abs(shadowRotDeg) > 0.01f) {
                    transformOrigin = TransformOrigin(
                        pivotFractionX = shadowRect.center.x / widthPx.coerceAtLeast(1f),
                        pivotFractionY = shadowRect.center.y / heightPx.coerceAtLeast(1f),
                    )
                    rotationZ = shadowRotDeg
                }
            }) {
                val offsetY = 4.dp.toPx()
                val layers = 4
                val maxPad = 24.dp.toPx()
                for (k in layers downTo 1) {
                    val frac = k / layers.toFloat()
                    val pad = maxPad * frac
                    val layerAlpha = alpha * (1f - frac * 0.65f) / layers * 1.4f
                    drawRoundRect(
                        color = Color.Black.copy(alpha = layerAlpha),
                        topLeft = Offset(shadowRect.left - pad, shadowRect.top + offsetY - pad * 0.7f),
                        size = Size(shadowRect.width + pad * 2f, shadowRect.height + pad * 1.7f),
                        cornerRadius = CornerRadius(shadowCorner + pad * 0.6f),
                    )
                }
            }
        }

        val outerAlpha = when {
            srcRect != null || held != null -> 1f
            layer.isExiting || grab != null -> layer.fallbackAlpha
            else -> effectiveT.coerceIn(0f, 1f)
        }
        val viewportClip = if (srcRect != null && sourceAnchor != null && held == null &&
            !atRest && (departure == null || landing)
        ) {
            val progress = if (landing && departure.progress > 0f) effectiveT / departure.progress else effectiveT
            zoomViewportClip(srcRect, sourceAnchor.visibleBoundsInHost.scaleAround(hostRect.center, covScale), hostRect, progress)
        } else null
        val zoomUnderBuf = remember { OpalusSlideTransformBuf() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (atRest && layerAbove != null && aboveT != null) {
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
                            val s = zoomCoveredPageScale(aboveRecede, aboveT.coveredScaleTarget)
                            scaleX = s
                            scaleY = s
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
                            alpha = outerAlpha
                        }
                    } else {
                        alpha = outerAlpha
                    }
                }
                .drawWithContent {
                    val clip = viewportClip
                    if (clip == null) drawContent()
                    else clipRect(clip.left, clip.top, clip.right, clip.bottom) {
                        this@drawWithContent.drawContent()
                    }
                }
        ) {
            OpalusZoomCardLayout(
                // Measure artwork in full-size page coordinates, inside the animated card and page transforms.
                pageModifier = Modifier.onGloballyPositioned { layer.zoomDestination.pageCoordinates = it },
                cardRect = frame.rect,
                hostSize = hostRect.size,
                rotationRad = frame.rotationRad,
                cornerRadiusPx = frame.cornerRadiusPx,
                atRest = atRest,
                pictureRectInCard = pictureRectInCard,
                showSolidArt = alignedActive || (!atRest && (landing || grab != null) && hasSourceReplica),
                sourceOpacity = frame.sourceOpacity,
                pageRect = pageRect,
                pageOpacity = pageOpacity,
                flightContent = sourceAnchor?.flightContent,
                sourceLayer = validSourceLayer,
                fallbackColor = sourceAnchor?.containerColor ?: Color.Unspecified,
                sourceSize = rawSrcRect?.size,
                pageContent = {
                    CompositionLocalProvider(
                        LocalOpalusZoomDestination provides layer.zoomDestination,
                        LocalOpalusBackGesture provides layerBackGesture,
                    ) {
                        layer.entry.content()
                    }
                },
            )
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
    if (isCardMorphing && sourceAnchor != null) {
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
                            val morphSourceLayer = sourceAnchor.sourceLayer?.takeIf {
                                !it.isReleased && it.size.width > 0 && it.size.height > 0
                            }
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
                            } else if (morphSourceLayer != null && frame.sourceAlpha > 0.004f) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { alpha = frame.sourceAlpha }
                                        .drawBehind {
                                            if (!morphSourceLayer.isReleased &&
                                                morphSourceLayer.size.width > 0 &&
                                                morphSourceLayer.size.height > 0
                                            ) {
                                                withTransform({
                                                    scale(scaleX = cardScale, scaleY = cardScale, pivot = Offset.Zero)
                                                }) {
                                                    drawLayer(morphSourceLayer)
                                                }
                                            }
                                        }
                                )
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

                val coverRecede = if (aboveT?.effect == OpalusPageTransition.Effect.IosZoom && layerAbove != null) {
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
