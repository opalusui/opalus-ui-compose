package io.github.opalusui.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.liquid.controls.*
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
        var direct by remember { mutableStateOf<OverlayKind?>(null) }
        var presenting by remember { mutableStateOf(false) }
        var result by remember { mutableStateOf("") }
        val local = l("普通组件", "Inline", "直接表示", "일반 구성 요소")
        val done = l("完成", "Done", "完了", "완료")
        val cancel = l("取消", "Cancel", "キャンセル", "취소")
        val message = l("确认后记录本次选择。", "Confirm to record this choice.", "確認して選択を記録します。", "확인하면 선택이 기록됩니다.")
        fun finish(api: Boolean, kind: OverlayKind, accepted: Boolean) {
            result = "${if (api) "Surface API" else local} · $kind · ${if (accepted) done else cancel}"
            direct = null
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
                            Text("Surface API · Popover")
                            TextButton({ dismiss(true) }) { Text(done) }
                        } == true
                        OverlayKind.Sheet -> {
                            var confirmed = false
                            host.showLiquidSheet(title = "Surface API · Sheet") { dismiss ->
                                TextButton({ confirmed = true; dismiss() }) { Text(done) }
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
                for (api in listOf(true, false)) {
                    Text(if (api) "Surface API" else local, style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (kind in OverlayKind.entries) {
                            val trigger: @Composable () -> Unit = {
                                FilledTonalButton(
                                    onClick = { if (api) present(kind) else direct = kind },
                                    modifier = Modifier.fillMaxWidth().excludeSwipeBack().then(
                                        if (api && kind == OverlayKind.Popover) Modifier.liquidPopoverAnchor(anchor) else Modifier),
                                    contentPadding = PaddingValues(horizontal = 2.dp), enabled = !presenting,
                                ) { Text(kind.name) }
                            }
                            Box(Modifier.weight(1f)) {
                                if (!api && kind == OverlayKind.Popover) {
                                    LiquidPopover(direct == kind, { finish(false, kind, false) }, trigger = trigger) {
                                        Text("$local · Popover")
                                        TextButton({ finish(false, kind, true) }) { Text(done) }
                                    }
                                } else trigger()
                            }
                        }
                    }
                }
                if (result.isNotEmpty()) Text(result, style = MaterialTheme.typography.bodySmall)
            }
        }
        val modal = direct
        if (modal == OverlayKind.Alert || modal == OverlayKind.Sheet) {
            Box(Modifier.fillMaxSize().excludeSwipeBack().background(Color.Black.copy(alpha = .28f))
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
                TextButton({ finish(false, OverlayKind.Sheet, true) }) { Text(done) }
            }
        }
    }
}
