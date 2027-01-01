package io.github.opalusui.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.opalus.ui.liquid.controls.*
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.navigation.excludeSwipeBack
import io.github.opalusui.opalus.ui.surface.SurfaceHost
import io.github.opalusui.opalus.ui.surface.useSurface
import kotlinx.coroutines.launch

private enum class OverlayKind { Popover, Alert, Sheet }

/** Own overlays at the route boundary, outside the scroll and inside the page transform. */
@Composable
internal fun TransitionSurfaces(l: Language, content: @Composable (@Composable () -> Unit) -> Unit) {
    SurfaceHost {
        val host = useSurface()
        val scope = rememberCoroutineScope()
        val anchor = rememberLiquidPopoverAnchor()
        val scheme = LiquidTheme.colorScheme
        val fontFamily = LiquidTheme.fontFamily
        val isDark = LiquidTheme.isDark
        var direct by remember { mutableStateOf<OverlayKind?>(null) }
        var presenting by remember { mutableStateOf(false) }
        var result by remember { mutableStateOf("") }
        val local = l("普通组件", "Inline", "直接表示", "일반 구성 요소")
        val done = l("完成", "Done", "完了", "완료")
        val cancel = l("取消", "Cancel", "キャンセル", "취소")
        val message = l("确认后记录本次选择。", "Confirm to record this choice.", "確認して選択を記録します。", "확인하면 선택이 기록됩니다.")
        val scopeLabel = l("作用域", "Scope", "スコープ", "범위")
        val routeScoped = l("当前页面层", "Current Route", "現在のルート", "현재 라우트")
        val triggerDims = remember {
            LiquidButtonDefaults.dimensions(LiquidButtonSize.Medium).copy(
                minHeight = 40.dp,
                minWidth = 0.dp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            )
        }
        val popoverActionDims = remember {
            LiquidButtonDefaults.dimensions(LiquidButtonSize.Small).copy(
                minHeight = 34.dp,
                minWidth = 0.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        val sheetActionDims = remember {
            LiquidButtonDefaults.dimensions(LiquidButtonSize.Medium).copy(
                minHeight = 42.dp,
                minWidth = 0.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            )
        }

        fun finish(api: Boolean, kind: OverlayKind, accepted: Boolean) {
            result = "${if (api) "Surface API" else local} · $kind · ${if (accepted) done else cancel}"
            direct = null
        }

        @Composable
        fun IosPopoverBody(title: String, onCancel: () -> Unit, onConfirm: () -> Unit) {
            val s = LiquidTheme.colorScheme
            val ff = LiquidTheme.fontFamily
            Column(
                modifier = Modifier.widthIn(min = 216.dp, max = 252.dp).padding(2.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = ff,
                        color = s.onGlass,
                    )
                    Text(
                        text = message,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontFamily = ff,
                        color = s.onGlassSecondary,
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(s.onGlass.copy(alpha = 0.12f))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LiquidButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                        style = LiquidButtonStyle.Secondary,
                        size = LiquidButtonSize.Small,
                        role = LiquidButtonRole.Cancel,
                        dimensions = popoverActionDims,
                    ) {
                        Text(cancel, fontSize = 14.sp, fontWeight = FontWeight.Medium, fontFamily = ff)
                    }
                    LiquidButton(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        style = LiquidButtonStyle.GlassProminent,
                        size = LiquidButtonSize.Small,
                        role = LiquidButtonRole.Confirm,
                        dimensions = popoverActionDims,
                    ) {
                        Text(done, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = ff)
                    }
                }
            }
        }

        @Composable
        fun IosSheetBody(modeLabel: String, onCancel: () -> Unit, onConfirm: () -> Unit) {
            val s = LiquidTheme.colorScheme
            val ff = LiquidTheme.fontFamily
            val dark = LiquidTheme.isDark
            val cardBg = if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.045f)
            val divider = s.onGlass.copy(alpha = 0.10f)
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = message,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = ff,
                        color = s.onGlass,
                    )
                    Box(Modifier.fillMaxWidth().height(0.5.dp).background(divider))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(scopeLabel, fontSize = 13.sp, fontFamily = ff, color = s.onGlassSecondary)
                        Text(
                            "$modeLabel · $routeScoped",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = ff,
                            color = s.onGlass,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LiquidButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                        style = LiquidButtonStyle.Secondary,
                        size = LiquidButtonSize.Medium,
                        role = LiquidButtonRole.Cancel,
                        dimensions = sheetActionDims,
                    ) {
                        Text(cancel, fontSize = 15.sp, fontWeight = FontWeight.Medium, fontFamily = ff)
                    }
                    LiquidButton(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        style = LiquidButtonStyle.GlassProminent,
                        size = LiquidButtonSize.Medium,
                        role = LiquidButtonRole.Confirm,
                        dimensions = sheetActionDims,
                    ) {
                        Text(done, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFamily = ff)
                    }
                }
            }
        }

        fun present(kind: OverlayKind) {
            if (presenting || direct != null) return
            presenting = true
            scope.launch {
                try {
                    val accepted = when (kind) {
                        OverlayKind.Alert -> host.showLiquidAlert("Surface API · Alert", message, actions = listOf(
                            LiquidAlertAction(cancel, LiquidButtonRole.Cancel) {},
                            LiquidAlertAction(done, LiquidButtonRole.Confirm) {}
                        )) == 1
                        OverlayKind.Popover -> host.showLiquidPopover<Boolean>(anchor = anchor) { dismiss ->
                            IosPopoverBody(
                                title = "Surface API · Popover",
                                onCancel = { dismiss(false) },
                                onConfirm = { dismiss(true) },
                            )
                        } == true
                        OverlayKind.Sheet -> {
                            var confirmed = false
                            host.showLiquidSheet(title = "Surface API · Sheet") { dismiss ->
                                IosSheetBody(
                                    modeLabel = "Surface API",
                                    onCancel = { dismiss() },
                                    onConfirm = { confirmed = true; dismiss() },
                                )
                            }
                            confirmed
                        }
                    }
                    finish(true, kind, accepted)
                } finally { presenting = false }
            }
        }

        content {
            Column(Modifier.fillMaxWidth()) {
                for ((idx, api) in listOf(true, false).withIndex()) {
                    if (idx > 0) Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (api) "Surface API" else local,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = fontFamily,
                        color = scheme.onGlassSecondary,
                        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (kind in OverlayKind.entries) {
                            val trigger: @Composable () -> Unit = {
                                LiquidButton(
                                    onClick = { if (api) present(kind) else direct = kind },
                                    modifier = Modifier.fillMaxWidth().excludeSwipeBack().then(
                                        if (api && kind == OverlayKind.Popover) Modifier.liquidPopoverAnchor(anchor) else Modifier
                                    ),
                                    style = LiquidButtonStyle.Tinted,
                                    size = LiquidButtonSize.Medium,
                                    dimensions = triggerDims,
                                ) {
                                    Text(
                                        text = kind.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = fontFamily,
                                    )
                                }
                            }
                            Box(Modifier.weight(1f)) {
                                if (!api && kind == OverlayKind.Popover) {
                                    LiquidPopover(direct == kind, { finish(false, kind, false) }, trigger = trigger) {
                                        IosPopoverBody(
                                            title = "$local · Popover",
                                            onCancel = { finish(false, kind, false) },
                                            onConfirm = { finish(false, kind, true) },
                                        )
                                    }
                                } else trigger()
                            }
                        }
                    }
                }
                if (result.isNotEmpty()) {
                    Text(
                        text = result,
                        fontSize = 12.sp,
                        fontFamily = fontFamily,
                        color = scheme.onGlassSecondary,
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                    )
                }
            }
        }
        val modal = direct
        if (modal == OverlayKind.Alert || modal == OverlayKind.Sheet) {
            val scrimAlpha = if (isDark) 0.42f else 0.28f
            Box(Modifier.fillMaxSize().excludeSwipeBack().background(Color.Black.copy(alpha = scrimAlpha))
                .clickable(remember { MutableInteractionSource() }, indication = null) { finish(false, modal, false) })
        }
        Box(Modifier.fillMaxSize()) {
            LiquidAlert(direct == OverlayKind.Alert, { if (direct == OverlayKind.Alert) finish(false, OverlayKind.Alert, false) }, "$local · Alert",
                modifier = Modifier.align(Alignment.Center).excludeSwipeBack(), message = message, actions = listOf(
                    LiquidAlertAction(cancel, LiquidButtonRole.Cancel) { finish(false, OverlayKind.Alert, false) },
                    LiquidAlertAction(done, LiquidButtonRole.Confirm) { finish(false, OverlayKind.Alert, true) }
                ))
            LiquidSheet(direct == OverlayKind.Sheet, { finish(false, OverlayKind.Sheet, false) },
                modifier = Modifier.align(Alignment.BottomCenter).excludeSwipeBack(), title = "$local · Sheet") {
                IosSheetBody(
                    modeLabel = local,
                    onCancel = { finish(false, OverlayKind.Sheet, false) },
                    onConfirm = { finish(false, OverlayKind.Sheet, true) },
                )
            }
        }
    }
}
