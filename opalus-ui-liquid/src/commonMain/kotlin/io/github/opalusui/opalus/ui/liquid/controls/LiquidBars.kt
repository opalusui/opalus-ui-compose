package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme

/**
 * Display mode aligned with SwiftUI `NavigationBarItem.TitleDisplayMode`.
 */
enum class LiquidNavigationTitleMode {
    /** Compact centered inline title inside the floating glass bar. */
    Inline,

    /** Large bold iOS header beneath the top action row. */
    Large
}

/**
 * Floating iOS 26/27 Liquid Glass navigation bar aligned with SwiftUI `NavigationStack` + `.toolbar`.
 * Features leading navigation action (e.g. Back orb), inline or large title + optional subtitle,
 * and trailing Liquid Glass action cluster.
 */
@Composable
fun LiquidNavigationBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleDisplayMode: LiquidNavigationTitleMode = LiquidNavigationTitleMode.Inline,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            backdrop = backdrop,
            shape = RoundedRectangle(26.dp),
            style = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark, interactive = false),
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            isolateBackdrop = true
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                if (leading != null) {
                    Box(modifier = Modifier.align(Alignment.CenterStart)) {
                        leading()
                    }
                }

                if (titleDisplayMode == LiquidNavigationTitleMode.Inline) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onGlass,
                            maxLines = 1
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                fontSize = 11.sp,
                                color = scheme.onGlassSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (trailing != null) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = trailing
                    )
                }
            }
        }

        if (titleDisplayMode == LiquidNavigationTitleMode.Large) {
            Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                Text(
                    text = title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onGlass
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = scheme.onGlassSecondary
                    )
                }
            }
        }
    }
}

/**
 * Action descriptor for [LiquidFloatingToolbar], aligned with SwiftUI `ToolbarItem`.
 */
@Immutable
data class LiquidToolbarItem(
    val id: String,
    val label: String,
    val prominent: Boolean = false,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val badgeCount: Int = 0,
    val onClick: () -> Unit
)

/**
 * Floating iOS 26/27 bottom Liquid Glass toolbar pill aligned with SwiftUI `.toolbar` (`bottomBar`).
 * Renders grouped toolbar actions inside a shared concentric Liquid Glass capsule, with optional
 * prominent primary CTA and badge counters.
 */
@Composable
fun LiquidFloatingToolbar(
    items: List<LiquidToolbarItem>,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current

    LiquidGlassSurface(
        modifier = modifier,
        backdrop = backdrop,
        shape = Capsule(),
        style = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark, interactive = true),
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        isolateBackdrop = true
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val style = when {
                    item.prominent -> LiquidButtonStyle.GlassProminent
                    else -> LiquidButtonStyle.Plain
                }
                val role = if (item.destructive) LiquidButtonRole.Destructive else LiquidButtonRole.Default
                Box(contentAlignment = Alignment.TopEnd) {
                    LiquidButton(
                        onClick = item.onClick,
                        enabled = item.enabled,
                        style = style,
                        size = LiquidButtonSize.Small,
                        role = role,
                        tint = if (item.prominent) tint else Color.Unspecified
                    ) {
                        Text(
                            text = item.label,
                            fontSize = 13.sp,
                            fontWeight = if (item.prominent) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                    if (item.badgeCount > 0) {
                        LiquidBadge(count = item.badgeCount)
                    }
                }
            }
        }
    }
}
