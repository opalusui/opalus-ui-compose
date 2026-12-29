package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.M3ClassDocCard
import io.github.opalusui.M3SectionHeader
import io.github.opalusui.ParamItem
import io.github.opalusui.i18n.l10n
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonRole
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidStepper
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToggle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticEffect
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticsPolicy
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticsPreset
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidImpactWeight
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.ProvideLiquidHaptics
import io.github.opalusui.opalus.ui.liquid.foundation.liquidSensoryFeedback

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidHapticsStoryPage(isDarkTheme: Boolean) {
    var presetIndex by remember { mutableIntStateOf(0) }
    val presets = LiquidHapticsPreset.entries
    val activePreset = presets[presetIndex]

    val initialStatus = l10n(
        en = "Interact with controls below to inspect resolved haptic effects",
        zh = "交互下方组件以查看实时解析的马达波形与来源",
        ja = "下のコントロールを操作して触覚波形を確認してください",
        ko = "아래 컨트롤을 조작해 햅틱 파형을 확인하세요"
    )
    val disabledStatus = l10n(
        en = "Disabled (All Silent)",
        zh = "已关闭（全部静默）",
        ja = "無効（すべて無音）",
        ko = "비활성화(모두 무음)"
    )
    var lastEvent by remember(initialStatus) { mutableStateOf(initialStatus) }
    var toggleOn by remember { mutableStateOf(true) }
    var sliderValue by remember { mutableFloatStateOf(0.5f) }
    var stepperValue by remember { mutableIntStateOf(3) }
    var counter by remember { mutableIntStateOf(0) }

    val basePolicy = remember(activePreset) {
        LiquidHapticsPolicy(
            enabled = activePreset != LiquidHapticsPreset.Disabled,
            preset = activePreset
        )
    }
    val observingPolicy = remember(basePolicy) {
        basePolicy.copy(
            resolver = { event ->
                val resolved = basePolicy.resolve(event)
                lastEvent = "${event.source.name} -> ${resolved ?: "Silent"}"
                resolved
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = l10n(
                en = "Native Haptics System",
                zh = "原生触觉马达系统",
                ja = "ネイティブ触覚システム",
                ko = "네이티브 햅틱 시스템"
            ),
            subtitle = l10n(
                en = "Native iOS UIKit Taptic Engine & zero-permission Android View haptics with SwiftUI 17+ Weight / Flexibility / intensity granularity and `AppleNative` defaults.",
                zh = "内置 iOS 原生 UIKit Taptic Engine 与免权限 Android View 触感反馈，完整对齐 SwiftUI 17+ 重量/弹性/力度粒度，默认启用 `AppleNative` 预设。",
                ja = "iOS UIKit Taptic Engine と権限不要の Android View 触覚を内蔵。SwiftUI 17+ の Weight / Flexibility / intensity に対応し、`AppleNative` をデフォルト適用。",
                ko = "iOS UIKit Taptic Engine 및 권한 불필요 Android View 햅틱 내장. SwiftUI 17+ Weight / Flexibility / intensity 세밀도와 `AppleNative` 기본값을 제공합니다."
            ),
            badge = l10n("Taptic", "马达", "触覚", "햅틱")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = lastEvent) { env ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = l10n("Preset:", "预设:", "プリセット:", "프리셋:"),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (env.isDark) Color.White else Color(0xFF111827)
                )
                LiquidSegmentedControl(
                    items = presets.map { it.name },
                    selectedIndex = presetIndex,
                    onSelectedIndexChange = {
                        presetIndex = it
                        val next = presets[it]
                        lastEvent = if (next == LiquidHapticsPreset.Disabled) {
                            disabledStatus
                        } else {
                            "Preset -> ${next.name}"
                        }
                    },
                    modifier = Modifier.width(340.dp)
                )
            }

            ProvideLiquidHaptics(policy = observingPolicy) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidToggle(checked = toggleOn, onCheckedChange = { toggleOn = it })
                    LiquidStepper(value = stepperValue, onValueChange = { stepperValue = it }, valueRange = 0..6)
                    LiquidSlider(
                        value = sliderValue,
                        onValueChange = { sliderValue = it },
                        steps = 4,
                        modifier = Modifier.width(200.dp)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidButton(
                        onClick = {
                            if (activePreset == LiquidHapticsPreset.Disabled) {
                                lastEvent = "Button -> Silent (Disabled)"
                            }
                        },
                        style = LiquidButtonStyle.Glass
                    ) { Text(l10n("Standard Button", "普通按钮", "標準ボタン", "기본 버튼")) }

                    LiquidButton(
                        onClick = {
                            if (activePreset == LiquidHapticsPreset.Disabled) {
                                lastEvent = "DestructiveButton -> Silent (Disabled)"
                            }
                        },
                        style = LiquidButtonStyle.GlassProminent,
                        role = LiquidButtonRole.Destructive
                    ) { Text(l10n("Destructive", "危险操作", "破壊的操作", "위험 작업")) }

                    LiquidButton(
                        onClick = { counter++ },
                        style = LiquidButtonStyle.Tinted,
                        modifier = Modifier.liquidSensoryFeedback(trigger = counter) { old, new ->
                            val effect = if (new > old) {
                                LiquidHapticEffect.impact(LiquidImpactWeight.Heavy, 0.85f)
                            } else {
                                LiquidHapticEffect.Decrease
                            }
                            lastEvent = "Modifier.liquidSensoryFeedback -> $effect"
                            effect
                        }
                    ) { Text(l10n("Custom Trigger ($counter)", "自定义触发 ($counter)", "カスタム発動 ($counter)", "커스텀 트리거 ($counter)")) }
                }
            }
        }

        M3ClassDocCard(
            className = "LiquidHapticsPolicy & LiquidHapticsPreset",
            kind = "Data Class / Enum",
            signature = "data class LiquidHapticsPolicy(enabled = true, preset = AppleNative, overrides = emptyMap(), resolver = null)",
            description = "Global or subtree policy controlling how `LiquidHapticSource` events resolve to `LiquidHapticEffect?`. Resolution precedence: `resolver` -> `overrides` -> `preset` defaults. `LiquidTheme` defaults to `LiquidHapticsPolicy.AppleNative`.",
            parameters = listOf(
                ParamItem("enabled", "Boolean", "true", "Master switch for platform haptic output."),
                ParamItem("preset", "LiquidHapticsPreset", "AppleNative", "`AppleNative` (matches iOS HIG: Toggle/Slider/Stepper/Picker/Menu/ContextMenu/Toast/PullToRefresh/SwipeAction vibrate; standard Button/ListRow stay silent), `Expressive` (adds soft/selection feedback to buttons, rows, popovers, search bars), `Disabled`."),
                ParamItem("overrides", "Map<LiquidHapticSource, LiquidHapticEffect>", "emptyMap()", "Per-source replacement map; use `withOverrides(...)` or `disable(...)` helpers."),
                ParamItem("resolver", "((LiquidHapticEvent) -> LiquidHapticEffect?)?", "null", "Highest-precedence dynamic resolver receiving `(source, feedback, toggleState)`. Return `LiquidHapticEffect.None` to force silence or `null` to fall back.")
            ),
            codeExample = """
val customPolicy = LiquidHapticsPolicy.AppleNative
    .withOverrides(
        LiquidHapticSource.Button to LiquidHapticEffect.impact(LiquidImpactFlexibility.Soft, 0.55f)
    )
    .disable(LiquidHapticSource.Toast)

LiquidTheme(hapticsPolicy = customPolicy) {
    // All descendant Liquid controls automatically adopt customPolicy
}
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidHapticEffect, LiquidImpactWeight & LiquidImpactFlexibility",
            kind = "Sealed Interface / Enums",
            signature = "sealed interface LiquidHapticEffect · enum class LiquidImpactWeight { Light, Medium, Heavy } · enum class LiquidImpactFlexibility { Soft, Solid, Rigid }",
            description = "1:1 aligned with SwiftUI 17+ `SensoryFeedback`, supporting semantic notification waveforms and physically parameterized collision impacts with continuous `intensity: 0f..1f`.",
            parameters = listOf(
                ParamItem("Semantic effects", "Data Objects", "—", "`None`, `Selection`, `Success`, `Warning`, `Error`, `Increase`, `Decrease`, `Start`, `Stop`, `Alignment`, `LevelChange`, `PathComplete`."),
                ParamItem("LiquidHapticEffect.impact(weight, intensity)", "Factory", "Medium, 1f", "Weight-based collision (`Light`, `Medium`, `Heavy`) scaled by `intensity.coerceIn(0f, 1f)`."),
                ParamItem("LiquidHapticEffect.impact(flexibility, intensity)", "Factory", "Solid, 1f", "Elasticity-based collision (`Soft`, `Solid`, `Rigid`) scaled by `intensity.coerceIn(0f, 1f)`.")
            )
        )

        M3ClassDocCard(
            className = "Modifier.liquidSensoryFeedback & ProvideLiquidHaptics",
            kind = "Modifiers / Composable",
            signature = "Modifier.liquidSensoryFeedback(effect, trigger) · (effect, trigger, condition) · (trigger) { old, new -> effect? }",
            description = "Mirrors SwiftUI's 3 `.sensoryFeedback` view modifier overloads without changing any control constructor signature. Does not fire on initial composition. Use `ProvideLiquidHaptics(policy)` or `LiquidHapticsDisabled` for subtree overrides.",
            parameters = listOf(
                ParamItem("(effect, trigger)", "Overload 1", "—", "Plays a fixed `LiquidHapticEffect` whenever `trigger` changes."),
                ParamItem("(effect, trigger, condition)", "Overload 2", "—", "Plays `effect` only when `condition(oldValue, newValue)` returns `true`."),
                ParamItem("(trigger) { old, new -> effect? }", "Overload 3", "—", "Dynamically computes a `LiquidHapticEffect?` from state transition (`null` or `None` stays silent)."),
                ParamItem("ProvideLiquidHaptics / LiquidHapticsDisabled", "Composables", "—", "Overrides `LiquidHapticsPolicy` for a subtree while preserving `onSensoryFeedback`.")
            ),
            codeExample = """
LiquidButton(onClick = { count++ }) { Text("Count: ${'$'}count") }
    .liquidSensoryFeedback(trigger = count) { old, new ->
        when {
            new > old -> LiquidHapticEffect.impact(LiquidImpactWeight.Light, 0.8f)
            new < old -> LiquidHapticEffect.Decrease
            else -> null
        }
    }
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidHapticSource & Platform Drivers",
            kind = "Enum / KMP expect-actual",
            signature = "enum class LiquidHapticSource (30 entries) · interface LiquidPlatformHapticsEngine",
            description = "Fine-grained component sources routed to native platform drivers with automatic gesture `prepare()` warm-up and zero extra permissions.",
            parameters = listOf(
                ParamItem("iOS (`iosMain`)", "UIKit Taptic Engine", "iOS 15+", "Caches `UISelectionFeedbackGenerator`, 5 `UIImpactFeedbackGenerator` styles (`Light`/`Medium`/`Heavy`/`Rigid`/`Soft`), and `UINotificationFeedbackGenerator`; supports `impactOccurredWithIntensity(0..1)` and `prepare()`."),
                ParamItem("Android (`androidMain`)", "View.performHapticFeedback", "API 24–34+", "No `VIBRATE` permission required. Maps to `TOGGLE_ON/OFF`, `SEGMENT_TICK`, `SEGMENT_FREQUENT_TICK` (API 34+), `CONFIRM`/`REJECT`/`GESTURE_START`/`GESTURE_END` (API 30+), with `CLOCK_TICK`/`CONTEXT_CLICK`/`LONG_PRESS` fallbacks."),
                ParamItem("Desktop / Web (`nonMobileMain`)", "No-op Engine", "JVM / JS / Wasm", "Zero-overhead safe no-op implementation.")
            )
        )
    }
}
