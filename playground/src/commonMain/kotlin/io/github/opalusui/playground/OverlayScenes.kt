package io.github.opalusui.playground

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import io.github.opalusui.opalus.ui.liquid.*
import io.github.opalusui.opalus.ui.liquid.controls.*
import io.github.opalusui.opalus.ui.surface.useSurface
import kotlinx.coroutines.launch

@Composable
internal fun AlertExamples(l: Language) {
    val host = useSurface()
    val scope = rememberCoroutineScope()
    val low = l("电池电量低", "Low Battery", "バッテリー残量が少なくなっています", "배터리 부족")
    val photos = l("照片访问权限", "Photo Access", "写真へのアクセス", "사진 접근 권한")
    var selection by remember { mutableStateOf<String?>(null) }
    fun present(title: String, message: String, actions: List<LiquidAlertAction>) {
        scope.launch {
            val index = host.showLiquidAlert(title, message, actions = actions)
            selection = index?.let { actions[it].title }
        }
    }
    LiquidButton(onClick = {
        present(low, l("还剩 20% 的电量。", "20% battery remaining.", "バッテリー残量は20%です。", "배터리가 20% 남았습니다."), listOf(
            LiquidAlertAction(l("关闭", "Close", "閉じる", "닫기"), LiquidButtonRole.Cancel) {},
            LiquidAlertAction(l("低电量模式", "Low Power Mode", "低電力モード", "저전력 모드"), LiquidButtonRole.Confirm) {}
        ))
    }, modifier = Modifier.blockPredictiveBack(), style = LiquidButtonStyle.Plain) { Text(low) }
    LiquidButton(onClick = {
        present(l("允许“Opalus”访问你的照片吗？", "Allow “Opalus” to access your photos?", "“Opalus”に写真へのアクセスを許可しますか？", "‘Opalus’이(가) 사진에 접근하도록 허용하겠습니까?"),
            l("你可以选择照片用作个人头像。", "Choose a photo for your profile picture.", "プロフィール画像に使う写真を選択できます。", "프로필 사진을 선택할 수 있습니다."), listOf(
                LiquidAlertAction(l("限制访问…", "Limit Access…", "アクセスを制限…", "접근 제한…")) {},
                LiquidAlertAction(l("允许完全访问", "Allow Full Access", "フルアクセスを許可", "전체 접근 허용")) {},
                LiquidAlertAction(l("不允许", "Don’t Allow", "許可しない", "허용 안 함"), LiquidButtonRole.Cancel) {}
            ))
    }, modifier = Modifier.blockPredictiveBack(), style = LiquidButtonStyle.Plain) { Text(photos) }
    selection?.let { Text(l("已选择：$it", "Selected: $it", "選択：$it", "선택: $it"), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
}

@Composable
internal fun DraftConfirmation(l: Language) {
    val host = useSurface()
    val scope = rememberCoroutineScope()
    var selection by remember { mutableStateOf<String?>(null) }
    LiquidButton(onClick = {
        scope.launch {
            val actions = listOf(
                LiquidAlertAction(l("删除草稿", "Delete Draft", "下書きを削除", "임시 저장 삭제"), LiquidButtonRole.Destructive) {},
                LiquidAlertAction(l("保存草稿", "Save Draft", "下書きを保存", "임시 저장")) {}
            )
            val result = host.showLiquidConfirmationDialog(l("要保存这封邮件的草稿吗？", "Save this message as a draft?", "下書きとして保存しますか？", "이 메시지를 임시 저장하겠습니까?"),
                actions, cancelTitle = l("取消", "Cancel", "キャンセル", "취소"))
            selection = result?.let { actions[it].title }
        }
    }, modifier = Modifier.blockPredictiveBack(), style = LiquidButtonStyle.Plain) { Text(l("显示操作表", "Show Action Sheet", "アクションシートを表示", "동작 시트 보기")) }
    selection?.let { Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
}

@Composable
internal fun ReminderSheet(l: Language) {
    val host = useSurface()
    val scope = rememberCoroutineScope()
    val title = l("提醒", "Alert", "通知", "알림")
    val choices = listOf(l("无", "None", "なし", "없음"), l("日程开始时", "At time of event", "イベント開始時", "이벤트 시간")) +
        listOf(5, 10, 15, 30).map { l("${it}分钟前", "$it minutes before", "${it}分前", "${it}분 전") } +
        l("1小时前", "1 hour before", "1時間前", "1시간 전")
    var selected by remember { mutableIntStateOf(4) }
    LiquidButton(onClick = {
        scope.launch {
            host.showLiquidSheet(title = title) { dismiss ->
                LiquidList(rows = choices.mapIndexed { i, label ->
                    LiquidListRow(label, selected = i == selected,
                        onClick = { selected = i; dismiss() })
                }, modifier = Modifier.verticalScroll(rememberScrollState()))
            }
        }
    }, modifier = Modifier.blockPredictiveBack(), style = LiquidButtonStyle.Plain) { Text("$title · ${choices[selected]}") }
}
