package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme

/**
 * Floating capsule accessory bar aligned with SwiftUI iOS 26 `.tabViewBottomAccessory`
 * (e.g. Apple Music mini-player floating directly above [io.github.opalusui.opalus.ui.liquid.LiquidTabBar]).
 * Reuses [LiquidGlassSurface].
 */
@Composable
fun LiquidTabBarBottomAccessory(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val resolvedStyle = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark, interactive = onClick != null)

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        backdrop = backdrop,
        shape = Capsule(),
        style = resolvedStyle,
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        isolateBackdrop = true
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leading != null) leading()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onGlass,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = scheme.onGlassSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    content = trailing
                )
            }
        }
    }
}

/**
 * Detached circular iOS 26 search orb aligned with SwiftUI `Tab(role: .search)`.
 * Reuses [LiquidIconButton] (collapsed) and [LiquidSearchBar] (expanded) with smooth morphing.
 */
@Composable
fun LiquidTabSearchOrb(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    AnimatedContent(
        targetState = expanded,
        transitionSpec = {
            (fadeIn() + scaleIn(spring(dampingRatio = 0.78f, stiffness = 420f), initialScale = 0.85f)) togetherWith
                (fadeOut() + scaleOut(spring(dampingRatio = 0.90f, stiffness = 500f), targetScale = 0.85f))
        },
        modifier = modifier,
        label = "LiquidTabSearchOrbTransition"
    ) { isExpanded ->
        if (isExpanded) {
            LiquidSearchBar(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = placeholder,
                isPresented = true,
                onCancel = {
                    onQueryChange("")
                    onExpandedChange(false)
                },
                surfaceStyle = surfaceStyle,
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            LiquidIconButton(
                onClick = { onExpandedChange(true) },
                style = LiquidButtonStyle.Glass,
                size = 54.dp,
                backdrop = backdrop
            ) {
                LiquidGlyphSearch(size = 20.dp)
            }
        }
    }
}
