---
title: 流体玻璃系统
description: 光学渲染管线、LiquidTheme、材质变体、三档渲染画质、Metaball 融球融合与自动着色器预热机制。
---

流体玻璃系统驱动 `opalus-ui-liquid` 中的全部光学表面、按钮、导航栏、弹出面板与水滴动画。它将实时背景采样、GPU SDF 折射、色散光晕、临界阻尼弹簧物理与零占位自动着色器预热整合为统一管线。

## 光学渲染管线

1. **实时背景捕获（`LiquidBackdropBox` / `Modifier.layerBackdrop`）**：将底层壁纸或可滚动内容录制到共享 `Backdrop` 图层，并通过 `LocalLiquidBackdrop`（或 `ProvideLiquidBackdrop`）隐式分发给子树。
2. **3D 凸透镜折射**：基于 `refractionHeight`、`refractionAmount` 与 `depthEffect` 执行 SDF 透镜折射，叠加色散光晕、45° 斜向镜面高光与顶部液面光泽。
3. **反向几何零重影裁切（`ClipOp.Difference`）**：在 [LiquidTabBar](../components/liquid-tab-bar/) 等组件中，未选中文字使用差集反向裁切，激活态水滴透镜放大离屏图层，彻底消除重叠灰边。
4. **Metaball 融球融合**：[LiquidMetaballContainer](../components/liquid-metaball-container/)、`Modifier.liquidMetaballHost` 与 `Modifier.liquidMetaball` 实现顺序无关 C∞ SDF 平滑并集、防膨胀法线门控与 Union-Find 空间聚类（`spacing`、`unionId`），并支持零重排 `offset` / `scale` / `alpha` 快照 lambda 以保持 120fps 拖拽。

<div class="compose-demo" style="height: 300px"><iframe src="../../../compose/index.html?id=LiquidBackdropBox&amp;lang=zh" title="LiquidBackdropBox" loading="lazy"></iframe></div>

## `LiquidTheme` 根环境

在应用根部包裹一次 `LiquidTheme`，即可向整棵组件树分发色彩令牌、无障碍标志、控件尺寸、字体、渲染画质、自动预热与原生马达策略。

参数 | 类型 | 默认值 | 说明
---|---|---|---
`isDark` | `Boolean` | `isSystemInDarkTheme()` | 切换浅色与深色 iOS 26/27 玻璃光学色板。
`colorScheme` | `LiquidColorScheme` | `light()` / `dark()` | 语义色彩令牌：`accent`、`destructive`、`success`、`glassSurface`、`glassClearSurface`、`glassProminentSurface`、`glassSolidFallback`、`glassBorder`、`glassHighlight`、`onGlass`、`controlTrack`、`controlThumb`。
`accessibility` | `LiquidAccessibility` | `LiquidAccessibility()` | 控制 `reduceTransparency`（切换为不透明 WCAG 回退）与 `increaseContrast`（增强边框）。
`controlSize` | `LiquidControlSize` | `Regular` | 对齐 SwiftUI `.controlSize(_:)`：`Mini`、`Small`、`Regular`、`Large`、`ExtraLarge`。
`fontFamily` | `FontFamily?` | `null` | 默认加载 `rememberLiquidAppleFontFamily()`，内置开源 **Inter v4.1**（SIL OFL 1.1，4 字重），比例贴近 SF Pro。
`glassOpticsOverride` | `LiquidGlassOptics?` | `null` | 可选全局光学参数覆写。
`onSensoryFeedback` | `(LiquidSensoryFeedback) -> Unit` | `{}` | 传统触觉回调钩子，与原生平台马达驱动并行触发。
`backdrop` | `Backdrop?` | `null` | 共享 `Backdrop`；通常由 `LiquidBackdropBox` 自动提供。
`renderQuality` | `LiquidRenderQuality` | 继承（`Liquid`） | 选择 `Liquid`、`Frosted` 或 `Solid` 画质档位。
`prewarmShaders` | `Boolean` | `true` | 单进程自动运行零占位 3 阶段 `LiquidGlassPrewarm`。
`hapticsPolicy` | `LiquidHapticsPolicy` | `AppleNative` | 原生 iOS Taptic Engine / Android View 马达策略，详见 [原生触觉马达系统](../haptics/)。

```kotlin
LiquidTheme(
    isDark = isSystemInDarkTheme(),
    colorScheme = LiquidColorSchemeDefaults.dark(accent = Color(0xFF0A84FF)),
    accessibility = LiquidAccessibility(reduceTransparency = false, increaseContrast = false),
    controlSize = LiquidControlSize.Regular,
    renderQuality = LiquidRenderQuality.Liquid,
    prewarmShaders = true,
    hapticsPolicy = LiquidHapticsPolicy.AppleNative
) {
    LiquidBackdropBox(
        modifier = Modifier.fillMaxSize(),
        background = { MyWallpaper() }
    ) {
        AppContent()
    }
}
```

## 材质变体与光学参数

所有 [LiquidGlassSurface](../components/liquid-glass-surface/) 均由 `LiquidGlassStyle` 驱动，组合 `LiquidGlassVariant` 与 `LiquidGlassOptics`（`blurRadius`、`refractionHeight`、`refractionAmount`、`depthEffect`、`chromaticAberration`、`adaptiveLuminance`、`highlightAlpha`、`shadowRadius`、`shadowAlpha`、`innerShadowRadius`、`borderWidth`）。

变体 | 工厂预设 | 适用场景
---|---|---
`Regular` | `LiquidGlassDefaults.regular()` | 控件、悬浮栏、菜单与弹出面板的自适应半透明材质。
`Clear` | `LiquidGlassDefaults.clear(dimmingScrim)` | 富媒体图片/视频上方的高透玻璃；可选 `dimmingScrim` 提升文字可读性。
`Solid` | `LiquidGlassDefaults.solid()` | 100% 不透明原生 iOS 内容层表面，遵循 iOS 26 HIG 作为 `LiquidList`、表单与卡片默认材质。
`Identity` | `LiquidGlassDefaults.identity()` | 条件禁用时的透明直通变体。

另提供 `LiquidGlassDefaults.prominent(accentColor)`（主操作强调色）与 `LiquidGlassDefaults.frosted()`（柔雾磨砂）。当 `accessibility.reduceTransparency = true` 时，表面自动回退为 `solidFallbackColor`（或 `colorScheme.glassSolidFallback`）。

## 三档渲染画质（`LiquidRenderQuality`）

`LiquidRenderQuality` 仅调节**光学开销**，所有档位均完整保留手势交互、弹簧物理与布局行为。

档位 | `usesBackdrop` | 光学行为
---|---|---
`Liquid` *（原 `Ultra`）* | `true` | 完整背景折射、色散光晕、内阴影、高光斜边与 Metaball 融球融合。
`Frosted` | `true` | 半分辨率模糊（`8.dp..12.dp`），关闭折射、色散、自适应亮度与融球融合；采用更柔和的珍珠/石墨磨砂膜。
`Solid` | `false` | 100% 不透明填充，零背景采样、零玻璃阴影开销。

可通过 `ProvideLiquidRenderQuality` 对任意子树局部切换画质：

```kotlin
ProvideLiquidRenderQuality(LiquidRenderQuality.Frosted) {
    SettingsCard()
}
```

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=ProvideLiquidRenderQuality&amp;lang=zh" title="ProvideLiquidRenderQuality" loading="lazy"></iframe></div>

## 自动着色器预热（`LiquidGlassPrewarm`）

`LiquidTheme(prewarmShaders = true)` 默认在每个进程生命周期内自动执行一次 `LiquidGlassPrewarm`：

- **完全不可见的真实 `alpha = 1f` 预热**：以完整 `alpha = 1f` 定位在 `(-width + 1, -height + 1)`（仅 1×1px 边角交汇视口），既防止 Skia 跳过 `alpha == 0` 的着色器编译，又保证对用户画面 100% 不可见。
- **4 管线错帧预热**：覆盖（1）色散折射 `Liquid` 着色器、（2）非色散折射透镜着色器、（3）`LiquidGlassVariant.Frosted` 磨砂模糊管线，以及（4）Canvas 径向渐变（`Brush.radialGradient`）与 `Solid` / `CurvedCapsule` / `LiquidMetaballShader`。
- **自动卸载**：全部阶段完成后自动从组合树中卸载，无常驻开销。

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=LiquidGlassPrewarm&amp;lang=zh" title="LiquidGlassPrewarm" loading="lazy"></iframe></div>

### 最佳实践与避坑

- **禁止递归采样**：切勿将玻璃表面本身置于其采样的 `Modifier.layerBackdrop(backdrop)` 子树内部。
- **内容层优先使用 `Solid`**：遵循 iOS 26 HIG，长滚动列表与密集信息卡片保持不透明 `Solid`，将 `Regular` / `Clear` 留给导航与悬浮控件。
- **弹层阴影连续性**：`LiquidPopover` 与 `LiquidMenu` 使用 `CompositingStrategy.ModulateAlpha` 与连续 `shadowElevation` 渐变，避免动画过程中触发器与卡片出现方形阴影裁切。
