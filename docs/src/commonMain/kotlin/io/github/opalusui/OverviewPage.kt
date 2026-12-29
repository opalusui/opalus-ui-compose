package io.github.opalusui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.i18n.l10n

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OverviewPage(
    onNavigateToLiquid: () -> Unit,
    onNavigateToMetaball: () -> Unit,
    onNavigateToDialogs: () -> Unit,
    onNavigateToControls: () -> Unit = {},
    onNavigateToHaptics: () -> Unit = {}
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isMobile = maxWidth < 768.dp
        val pagePadding = if (isMobile) 16.dp else 32.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(pagePadding),
            verticalArrangement = Arrangement.spacedBy(if (isMobile) 20.dp else 28.dp)
        ) {
            // Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(if (isMobile) 20.dp else 32.dp)) {
                    Text(
                        text = "Opalus UI",
                        style = if (isMobile) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = l10n(
                            en = "Material You Design System & iOS 27 Fluid Glass Multiplatform Toolkit",
                            zh = "Material You 设计系统 & iOS 27 流体玻璃跨平台组件库",
                            ja = "Material You デザインシステム & iOS 27 流体ガラス マルチプラットフォーム UI",
                            ko = "Material You 디자인 시스템 & iOS 27 리퀴드 글래스 멀티플랫폼 툴킷"
                        ),
                        style = if (isMobile) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = l10n(
                            en = "Opalus UI bridges the gap between Material Design 3 ergonomics and Apple Human Interface Guidelines fluid optics. Engineered for Compose Multiplatform with zero JNI overhead, pure Kotlin multiplatform compilation, and SkSL shader hardware acceleration.",
                            zh = "Opalus UI 融合了 Material Design 3 的人机交互规范与 Apple HIG 的流体玻璃光学美学。专为 Compose Multiplatform 打造，零 JNI 开销、纯 Kotlin 跨平台编译，并基于 SkSL 着色器提供硬件级光学折射与物理动效。",
                            ja = "Opalus UI は Material Design 3 の使いやすさと Apple HIG の流体ガラス光学美を融合します。Compose Multiplatform 向けに設計され、JNI オーバーヘッドゼロ、純粋な Kotlin マルチプラットフォーム、SkSL シェーダーによるハードウェア加速を実現します。",
                            ko = "Opalus UI는 Material Design 3의 사용성과 Apple HIG의 리퀴드 글래스 광학 미학을 결합합니다. Compose Multiplatform을 위해 JNI 오버헤드 없는 순수 Kotlin 멀티플랫폼 컴파일과 SkSL 셰이더 하드웨어 가속으로 구현되었습니다."
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    val btnControls = l10n("Explore Liquid Controls", "探索流体控件库", "リキッドコントロールを見る", "리퀴드 컨트롤 탐색")
                    val btnTabBar = l10n("Explore LiquidTabBar", "探索流体标签栏", "LiquidTabBar を見る", "LiquidTabBar 탐색")
                    val btnMetaball = l10n("Explore Liquid Metaball", "探索流体融球引擎", "Liquid Metaball を見る", "Liquid Metaball 탐색")
                    val btnHaptics = l10n("Native Haptics", "原生触觉马达", "ネイティブ触覚", "네이티브 햅틱")
                    val btnDialogs = l10n("Explore Dialogs System", "探索异步弹窗系统", "ダイアログシステムを見る", "다이얼로그 시스템 탐색")

                    if (isMobile) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onNavigateToControls,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text(btnControls)
                            }

                            Button(
                                onClick = onNavigateToLiquid,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Text(
                                    text = btnTabBar,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Button(
                                onClick = onNavigateToMetaball,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                            ) {
                                Text(
                                    text = btnMetaball,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }

                            Button(
                                onClick = onNavigateToHaptics,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Text(
                                    text = btnHaptics,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Button(
                                onClick = onNavigateToDialogs,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Text(
                                    text = btnDialogs,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onNavigateToControls,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text(btnControls)
                            }

                            Button(
                                onClick = onNavigateToLiquid,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Text(
                                    text = btnTabBar,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Button(
                                onClick = onNavigateToMetaball,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                            ) {
                                Text(
                                    text = btnMetaball,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }

                            Button(
                                onClick = onNavigateToHaptics,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Text(
                                    text = btnHaptics,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Button(
                                onClick = onNavigateToDialogs,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Text(
                                    text = btnDialogs,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Component Cards (Responsive: Column on mobile, Row on desktop)
            val liquidCardContent: @Composable () -> Unit = {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onNavigateToLiquid() },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "opalus-ui-liquid",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            M3Badge(text = "iOS 27 HIG", isPrimary = true)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = l10n(
                                en = "Suspended fluid glass tab bar featuring triple-backdrop physical sampling, 3D convex lens magnification, chromatic aberration dispersion, and ClipOp.Difference anti-ghosting cutout.",
                                zh = "悬浮式流体玻璃标签栏，具备三重背景物理采样、3D 凸透镜放大折射、色散光晕及 ClipOp.Difference 零重影裁切。",
                                ja = "トリプル背景サンプリング、3D 凸レンズ拡大、色収差分散、ClipOp.Difference ゴースト防止を備えた流体ガラスタブバー。",
                                ko = "트리플 백드롭 물리 샘플링, 3D 볼록 렌즈 확대, 색수차 분산, ClipOp.Difference 잔상 방지 컷아웃을 갖춘 리퀴드 글래스 탭 바."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = l10n("View details & playground →", "查看详情与演练场 →", "詳細とプレイグラウンド →", "상세 및 플레이그라운드 보기 →"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            val coreCardContent: @Composable () -> Unit = {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onNavigateToDialogs() },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "opalus-ui-core",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            M3Badge(text = "Async Surface")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = l10n(
                                en = "Coroutine-driven modal dialog architecture. Eliminates state lifting and remember { mutableStateOf } boilerplate. Invoke alerts, confirms, and custom slots directly from suspend functions.",
                                zh = "基于协程驱动的模态弹窗架构，彻底告别状态提升与 remember { mutableStateOf } 样板代码，直接在 suspend 函数中唤起警告框、确认框与自定义弹窗。",
                                ja = "コルーチン駆動のモーダルダイアログ基盤。状態リフトや remember { mutableStateOf } の冗長な記述をなくし、suspend 関数から直接ダイアログを呼び出せます。",
                                ko = "코루틴 기반 모달 다이얼로그 아키텍처. 상태 끌어올리기와 remember { mutableStateOf } 보일러플레이트를 없애고 suspend 함수에서 직접 다이얼로그를 호출합니다."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = l10n("View details & demos →", "查看详情与交互演示 →", "詳細とデモを見る →", "상세 및 데모 보기 →"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            val metaballCardContent: @Composable () -> Unit = {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onNavigateToMetaball() },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Liquid Metaball Group",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            M3Badge(text = "iOS 27", isPrimary = true)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = l10n(
                                en = "State & Modifier fluid droplet fusion aligned with SwiftUI GlassEffectContainer. Features order-independent SDF smooth-union, anti-bloat normal gating, and seamless LiquidTabBar merging.",
                                zh = "对齐 SwiftUI GlassEffectContainer 的状态与修饰符流体液滴融合系统，支持顺序无关 SDF 平滑并集、防膨胀法线门控与无缝液滴拉丝合并。",
                                ja = "SwiftUI GlassEffectContainer に準拠した状態＆Modifier による液滴融合システム。順序非依存 SDF スムーズ合成とシームレスな融合を実現。",
                                ko = "SwiftUI GlassEffectContainer에 맞춘 상태 및 Modifier 기반 액적 융합 시스템. 순서 독립적 SDF 스무스 유니온과 자연스러운 브릿지 병합을 제공합니다."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = l10n("View metaball demos →", "查看流体融球演示 →", "メタボールデモを見る →", "메타볼 데모 보기 →"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (isMobile) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    liquidCardContent()
                    metaballCardContent()
                    coreCardContent()
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) { liquidCardContent() }
                    Box(modifier = Modifier.weight(1f)) { metaballCardContent() }
                    Box(modifier = Modifier.weight(1f)) { coreCardContent() }
                }
            }

            // Architectural Pillars (Responsive: Column on mobile, Row on desktop)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(if (isMobile) 20.dp else 28.dp)) {
                    Text(
                        text = l10n("Core Architectural Pillars", "核心架构支柱", "コアアーキテクチャの柱", "핵심 아키텍처 기둥"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val p1Title = l10n("Zero Ghosting", "零重影裁切", "ゴーストゼロ", "제로 고스팅")
                    val p1Desc = l10n(
                        en = "Employs reverse geometric difference cutout to eliminate gray/colored label overlaps.",
                        zh = "采用反向几何差集裁切，彻底消除透明水滴经过文字时的灰边与重影。",
                        ja = "反転ジオメトリ差分カットアウトにより、テキスト重なりやゴーストを完全に排除。",
                        ko = "역방향 기하 차집합 컷아웃으로 텍스트 겹침과 잔상을 완벽히 제거합니다."
                    )
                    val p2Title = l10n("3D Optical Lens", "3D 光学透镜", "3D 光学レンズ", "3D 광학 렌즈")
                    val p2Desc = l10n(
                        en = "Real-time physical refraction and meniscus magnification over scrollable backgrounds.",
                        zh = "在动态滚动背景上实时进行物理折射、液面凸透镜放大与色散渲染。",
                        ja = "スクロール背景上でリアルタイムの物理屈折とメニスカス拡大を描画。",
                        ko = "스크롤 배경 위에서 실시간 물리 굴절과 메니스커스 확대를 렌더링합니다."
                    )
                    val p3Title = l10n("Damped Physics", "阻尼流体物理", "減衰物理モーション", "감쇠 물리 모션")
                    val p3Desc = l10n(
                        en = "Precision velocity tracking and damping animation with stretch & squash dynamics.",
                        zh = "精准速度追踪与临界阻尼弹簧动画，呈现自然拉伸、压缩与惯性回弹。",
                        ja = "高精度な速度トラッキングとバネ減衰により、自然な伸縮と慣性を表現。",
                        ko = "정밀 속도 추적과 감쇠 스프링 애니메이션으로 자연스러운 신축 및 관성을 구현합니다."
                    )
                    val p4Title = l10n("Native Haptics & Quality", "原生马达与三档画质", "ネイティブ触覚と画質", "네이티브 햅틱 및 화질")
                    val p4Desc = l10n(
                        en = "iOS UIKit Taptic Engine & zero-permission Android haptics (`AppleNative` default) plus 3-tier `Liquid` / `Frosted` / `Solid` rendering with automatic shader prewarming.",
                        zh = "内置 iOS UIKit Taptic Engine 与免权限 Android 触感（默认 `AppleNative`），支持 `Liquid` / `Frosted` / `Solid` 三档画质与自动着色器预热。",
                        ja = "iOS UIKit Taptic Engine と権限不要 Android 触覚（`AppleNative` 既定）に加え、`Liquid` / `Frosted` / `Solid` 3 段階画質と自動シェーダー事前準備を内蔵。",
                        ko = "iOS UIKit Taptic Engine 및 권한 불필요 Android 햅틱(`AppleNative` 기본)과 `Liquid` / `Frosted` / `Solid` 3단계 화질 및 자동 셰이더 예열을 지원합니다."
                    )

                    if (isMobile) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            PillarItem("01", p1Title, p1Desc, Modifier.fillMaxWidth())
                            PillarItem("02", p2Title, p2Desc, Modifier.fillMaxWidth())
                            PillarItem("03", p3Title, p3Desc, Modifier.fillMaxWidth())
                            PillarItem("04", p4Title, p4Desc, Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            PillarItem("01", p1Title, p1Desc, Modifier.weight(1f))
                            PillarItem("02", p2Title, p2Desc, Modifier.weight(1f))
                            PillarItem("03", p3Title, p3Desc, Modifier.weight(1f))
                            PillarItem("04", p4Title, p4Desc, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PillarItem(
    index: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(16.dp)
    ) {
        Text(
            text = index,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 16.sp
        )
    }
}
