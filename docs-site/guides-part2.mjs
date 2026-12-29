// Detailed component guides (Part 2: Navigation & toolbars, Lists & containers, Indicators, Presentations).
export const guidesPart2 = {
  LiquidTabBar: {
    shortDesc: [
      'Suspended iOS 26/27 droplet tab bar with triple-backdrop lens.',
      '三重背景透镜放大的悬浮流体玻璃标签栏。',
      '三重背景レンズ拡大を備えた流体ガラスタブバー。',
      '삼중 백드롭 렌즈 확대가 적용된 플로팅 탭 바.',
    ],
    useCase: ['Top-level app navigation', '应用一级底栏导航', 'アプリ主要タブ切り替え', '앱 최상위 탭 탐색'],
    summary: [
      '`LiquidTabBar` mirrors SwiftUI `TabView` with a suspended glass platter and a moving 3D convex droplet lens. It uses triple-backdrop optical sampling and `ClipOp.Difference` cutout to eliminate label ghosting across all three quality tiers (`Liquid`, `Frosted`, `Solid`).',
      '`LiquidTabBar` 还原 iOS 26/27 悬浮流体玻璃标签栏，结合三重背景采样、3D 凸透镜文字放大折射与反向几何裁切零重影技术。拖动跨槽触发 `Selection` 触感，松手落位触发 `Light` 轻震，支持三档画质无缝切换。',
      '`LiquidTabBar` は SwiftUI `TabView` に準拠し、三重背景サンプリングと `ClipOp.Difference` カットアウトで残像ゼロの流体タブを実現します。タブ横断で `Selection`、確定時に `Light` 触覚を自動発火します。',
      '`LiquidTabBar`는 SwiftUI `TabView`에 대응하며 삼중 백드롭 샘플링과 `ClipOp.Difference` 컷아웃으로 잔상 없는 플로팅 탭을 제공합니다. 탭 이동 시 `Selection`, 확정 시 `Light` 햅틱이 자동 실행됩니다.',
    ],
    highlights: [
      ['Chromatic aberration, meniscus magnification, and anti-ghosting geometric cutout.', 'Supports `LiquidTabBarState` lifecycle hooks (`onDropletActivated`, `onTabCrossed`, `onDropletDeactivated`).', 'Built-in `TabBarCross` (`Selection`) and `TabBarCommit` (`Light`, `0.60f`) haptics.'],
      ['支持色散光晕、凸透镜放大与零重影双层裁切。', '提供完整的 `LiquidTabBarState` 物理事件回调（按下、跨槽、抬手、越界）。', '内置 `TabBarCross`（`Selection`）与 `TabBarCommit`（`Light`, `0.60f`）原版触感。'],
      ['色収差・メニスカス拡大・残像ゼロカットアウト。', '`LiquidTabBarState` の全物理イベントコールバックに対応。', '`TabBarCross`（`Selection`）と `TabBarCommit`（`Light`, `0.60f`）触覚を内蔵。'],
      ['색수차, 메니스커스 확대 및 잔상 방지 컷아웃.', '`LiquidTabBarState` 물리 이벤트 콜백 전체 지원.', '`TabBarCross`(`Selection`) 및 `TabBarCommit`(`Light`, `0.60f`) 햅틱 내장.'],
    ],
    usage: `var selected by remember { mutableIntStateOf(0) }
val tabs = listOf("Home", "Explore", "Saved")
LiquidTabBar(
    items = tabs,
    selectedTabIndex = { selected },
    onTabSelected = { index, _ -> selected = index },
    inactiveItem = { _, label -> LiquidTabItem(label = { Text(label) }) }
)`,
  },
  LiquidNavigationSplitView: {
    shortDesc: [
      'Two-column sidebar + detail container for tablet and desktop.',
      '面向平板与桌面的侧边栏 + 详情双栏导航容器。',
      'タブレット・デスクトップ向け 2 カラム分割ビュー。',
      '태블릿/데스크톱용 사이드바 + 상세 분할 보기.',
    ],
    useCase: ['Master-detail app shells', '主从双栏信息架构', 'マスター・ディテール画面', '마스터-디테일 화면 구조'],
    summary: [
      '`LiquidNavigationSplitView` mirrors SwiftUI `NavigationSplitView`, pairing a grouped `LiquidSidebar` rail with a detail content pane separated by crisp glass spacing. Ideal for adaptive catalogs, mail clients, and settings dashboards.',
      '`LiquidNavigationSplitView` 对齐 SwiftUI `NavigationSplitView`，组合 `LiquidSidebar` 分组侧边栏与详情内容区，适合构建自适应组件目录、邮件客户端或桌面设置中心。',
      '`LiquidNavigationSplitView` は SwiftUI `NavigationSplitView` 準拠で、`LiquidSidebar` と詳細ペインを美しく組み合わせます。',
      '`LiquidNavigationSplitView`는 SwiftUI `NavigationSplitView`에 대응하며 `LiquidSidebar`와 상세 패널을 결합한 2단 구조를 제공합니다.',
    ],
    highlights: [
      ['Reuses `LiquidSidebarItem` sections, icons, and badges directly.', 'Clean adaptive proportions across tablet, desktop, and web viewports.', 'Automatically inherits `LiquidTheme` colors and `AppleNative` haptics.'],
      ['直接复用 `LiquidSidebarItem` 分组、图标与徽章模型。', '适配平板、桌面与 Web 宽屏布局比例。', '自动继承 `LiquidTheme` 配色与触觉策略。'],
      ['`LiquidSidebarItem` のセクション・アイコン・バッジを再利用。', 'タブレット・デスクトップ・Web のワイド画面に最適化。', '`LiquidTheme` と触覚ポリシーを自動継承。'],
      ['`LiquidSidebarItem` 섹션, 아이콘, 배지 모델 재사용.', '태블릿, 데스크톱, 웹 와이드 화면에 최적화.', '`LiquidTheme` 및 햅틱 정책 자동 상속.'],
    ],
    usage: `var selectedId by remember { mutableStateOf("inbox") }
LiquidNavigationSplitView(
    items = sidebarItems,
    selectedId = selectedId,
    onSelect = { selectedId = it.id }
) { _, _ ->
    Text("Detail for $selectedId")
}`,
  },
  LiquidFloatingToolbar: {
    shortDesc: [
      'Bottom floating capsule action bar with badges and prominent CTAs.',
      '带徽章与主操作高亮的底部悬浮玻璃工具栏。',
      'バッジ・強調アクション付き下部フローティングツールバー。',
      '배지와 강조 버튼을 포함한 하단 플로팅 도구 모음.',
    ],
    useCase: ['Bottom contextual action bars', '底部快捷操作栏', 'ボトム操作バー', '하단 빠른 작업 막대'],
    summary: [
      '`LiquidFloatingToolbar` mirrors SwiftUI `.toolbar` bottom action capsules. It cleanly transitions item emphasis between `Plain` and `GlassProminent` with automatic press-state reset so unselected labels never remain tinted or faded.',
      '`LiquidFloatingToolbar` 对齐 SwiftUI `.toolbar` 底部工具栏胶囊，在 `Plain` 与 `GlassProminent` 状态切换时自动重置按压态，彻底修复未选中文字残留淡蓝色的问题，并支持角标计数。',
      '`LiquidFloatingToolbar` は SwiftUI `.toolbar` 準拠の下部アクションバーで、選択切り替え時に押下状態を滑らかにリセットし、未選択ラベルの色残りを防止します。',
      '`LiquidFloatingToolbar`는 SwiftUI `.toolbar`에 대응하며 선택 전환 시 누름 상태를 자동 초기화해 미선택 텍스트 색상 잔류를 방지합니다.',
    ],
    highlights: [
      ['Supports `prominent`, `destructive`, `enabled`, and `badgeCount` per item.', 'Automatic `pressState` release on style swap eliminates stuck blue alpha.', 'Built on a concentric `LiquidGlassSurface` capsule.'],
      ['每个动作项支持 `prominent`、`destructive`、`enabled` 与 `badgeCount`。', '样式切换时自动重置 `pressState`，杜绝未选中文字卡在半透明蓝色。', '基于同心圆角 `LiquidGlassSurface` 打造连续光学边框。'],
      ['項目ごとに `prominent`・`destructive`・`enabled`・`badgeCount` を指定可能。', 'スタイル切替時に `pressState` を自動リセットし色残りを解消。', '同心角丸の `LiquidGlassSurface` カプセルを採用。'],
      ['항목별 `prominent`, `destructive`, `enabled`, `badgeCount` 지원.', '스타일 변경 시 `pressState` 자동 초기화로 색상 잔류 해결.', '동심 모서리 `LiquidGlassSurface` 캡슐 기반.'],
    ],
    usage: `var active by remember { mutableIntStateOf(0) }
LiquidFloatingToolbar(
    items = listOf(
        LiquidToolbarItem("0", "Home", prominent = active == 0) { active = 0 },
        LiquidToolbarItem("1", "Inbox", prominent = active == 1, badgeCount = 3) { active = 1 }
    )
)`,
  },
  LiquidList: {
    shortDesc: [
      'iOS 26 inset-grouped list defaulting to crisp `Solid` surfaces.',
      '遵循 iOS 26 内容层规范、默认不透明 `Solid` 的分组列表。',
      'iOS 26 準拠のインセットグループリスト（既定 `Solid` 面）。',
      'iOS 26 콘텐츠 계층 규격의 기본 `Solid` 인셋 그룹 목록.',
    ],
    useCase: ['Settings, forms, and menus', '设置页、表单与选项列表', '設定画面・フォーム・一覧', '설정, 폼 및 옵션 목록'],
    summary: [
      '`LiquidList` mirrors SwiftUI inset-grouped `List { Section(...) }`. It defaults to opaque `LiquidGlassDefaults.solid()` for sharp typography (pass `regular()` for glass), supports custom leading/trailing slots, and prevents child drags (such as `LiquidToggle`) from triggering parent row highlights.',
      '`LiquidList` 对齐 SwiftUI 内嵌分组列表，遵循 iOS 26 内容层 HIG 默认采用高对比 `Solid` 表面（也可传入 `regular()` 开启玻璃）。内部子控件拖拽（如 `LiquidToggle`）不会误触发整行点击反馈。',
      '`LiquidList` は SwiftUI のインセットリスト準拠です。視認性のため既定で `Solid` 面を採用し、行内トグル操作が親行のハイライトを誤発火させない手势処理を備えます。',
      '`LiquidList`는 SwiftUI 인셋 그룹 목록에 대응합니다. 선명한 가독성을 위해 기본 `Solid` 표면을 사용하며 행 내부 토글 드래그가 부모 행 하이라이트를 유발하지 않습니다.',
    ],
    highlights: [
      ['Configurable `header`, `footer`, `dividerHorizontalPadding`, and `surfaceStyle`.', 'Gesture pass isolation prevents `LiquidToggle` drags from pressing the parent row.', 'Under `AppleNative`, only `destructive` rows emit `Warning` haptics.'],
      ['支持 `header`、`footer`、分割线内边距与自定义 `surfaceStyle`。', '手势隔离设计，拖动行内 `LiquidToggle` 不触发父行点击效果。', '`AppleNative` 下仅危险行触发 `Warning` 触感，普通行保持克制静默。'],
      ['`header`・`footer`・区切り線余白・`surfaceStyle` を柔軟に設定可能。', 'ジェスチャー分離により `LiquidToggle` 操作時の誤ハイライトを防止。', '`AppleNative` では破壊的行のみ `Warning` 触覚を発火。'],
      ['`header`, `footer`, 구분선 여백, `surfaceStyle` 지원.', '제스처 분리로 `LiquidToggle` 드래그 시 부모 행 오작동 방지.', '`AppleNative`에서는 위험 행만 `Warning` 햅틱 실행.'],
    ],
    usage: `LiquidList(
    header = "Preferences",
    rows = listOf(
        LiquidListRow("Dark Mode", trailing = { LiquidToggle(dark, { dark = it }) }),
        LiquidListRow("About", showChevron = true, onClick = { })
    )
)`,
  },
  LiquidTable: {
    shortDesc: [
      'Sortable multi-column data table with row selection.',
      '支持列排序与行选中的多列流体数据表格。',
      'ソートと行選択を備えた複数列データテーブル。',
      '정렬과 행 선택을 지원하는 다중 열 데이터 테이블.',
    ],
    useCase: ['Structured records & comparisons', '结构化数据展示与对比', '一覧データ・比較表', '구조화된 데이터 및 비교표'],
    summary: [
      '`LiquidTable` mirrors SwiftUI `Table`, supporting typed column definitions, ascending/descending sorting via `sortKey`, animated sort direction arrows, and selectable full-bleed rows.',
      '`LiquidTable` 对齐 SwiftUI `Table`，支持强类型列定义、基于 `sortKey` 的升降序排序、方向指示箭头与全宽选中高亮行，默认使用清晰易读的 `Solid` 内容层表面。',
      '`LiquidTable` は SwiftUI `Table` 準拠で、型付き列・`sortKey` 昇降順ソート・ソート矢印・選択行ハイライトを備えます。',
      '`LiquidTable`은 SwiftUI `Table`에 대응하며 타입 지정 열, `sortKey` 오름/내림차순 정렬, 정렬 화살표 및 선택 행 하이라이트를 지원합니다.',
    ],
    highlights: [
      ['Click any column header with a `sortKey` to toggle ascending/descending order.', 'Full-bleed row selection highlight without horizontal gaps.', 'Defaults to `Solid` surface for dense numeric/text legibility.'],
      ['点击配置了 `sortKey` 的表头即可切换升降序排序。', '选中高亮铺满整行，无左右留白断层。', '默认 `Solid` 表面保障密集文字与数字的高可读性。'],
      ['`sortKey` を持つ列ヘッダーをクリックして昇順/降順を切替。', '選択ハイライトが行全体に隙間なく描画されます。', '高密度データ向けに既定で `Solid` 面を使用。'],
      ['`sortKey`가 있는 열 헤더를 눌러 오름/내림차순 전환.', '선택 하이라이트가 행 전체에 빈틈없이 표시됩니다.', '고밀도 데이터 가독성을 위해 기본 `Solid` 표면 사용.'],
    ],
    usage: `LiquidTable(
    rows = items,
    columns = listOf(
        LiquidTableColumn("Name", sortKey = { it }) { Text(it) },
        LiquidTableColumn("ID") { Text("#\${items.indexOf(it) + 1}") }
    ),
    selectedIndex = selected,
    onRowClick = { i, _ -> selected = i }
)`,
  },
  LiquidDisclosureGroup: {
    shortDesc: [
      'Expandable accordion container with rotating chevron.',
      '带旋转箭头与展开动画的可折叠容器面板。',
      '回転シェブロン付きの開閉アコーディオン。',
      '회전 화살표와 펼침 애니메이션을 갖춘 접기 패널.',
    ],
    useCase: ['Collapsible FAQ & advanced options', '折叠详情与高级设置', '折りたたみ詳細・詳細設定', '접이식 FAQ 및 고급 설정'],
    summary: [
      '`LiquidDisclosureGroup` mirrors SwiftUI `DisclosureGroup`, animating its rotating disclosure chevron and body visibility smoothly while dispatching `DisclosureGroup` `Selection` haptics on toggle.',
      '`LiquidDisclosureGroup` 对齐 SwiftUI `DisclosureGroup`，点击标题栏平滑展开/折叠内容并旋转箭头，同时自动触发 `DisclosureGroup` `Selection` 原生触感反馈。',
      '`LiquidDisclosureGroup` は SwiftUI `DisclosureGroup` 準拠で、シェブロン回転とコンテンツ開閉を滑らかにアニメートし `Selection` 触覚を発火します。',
      '`LiquidDisclosureGroup`은 SwiftUI `DisclosureGroup`에 대응하며 화살표 회전과 콘텐츠 펼침/접기를 부드럽게 전환하고 `Selection` 햅틱을 발생시킵니다.',
    ],
    highlights: [
      ['Controlled `expanded` / `onExpandedChange` state API.', 'Built-in `Selection` haptic on expand/collapse under `AppleNative`.', 'Optional `subtitle` and `leading` icon slots.'],
      ['受控 `expanded` / `onExpandedChange` 状态管理。', '`AppleNative` 下展开与折叠自动触发 `Selection` 触感。', '支持可选的 `subtitle` 与前置图标 `leading` 插槽。'],
      ['制御付き `expanded` / `onExpandedChange` API。', '`AppleNative` で開閉時に `Selection` 触覚が自動発火。', '任意の `subtitle` と `leading` アイコンに対応。'],
      ['제어형 `expanded` / `onExpandedChange` API.', '`AppleNative`에서 펼침/접기 시 `Selection` 햅틱 자동 실행.', '선택적 `subtitle` 및 `leading` 아이콘 지원.'],
    ],
    usage: `var expanded by remember { mutableStateOf(false) }
LiquidDisclosureGroup(
    title = "Advanced Optics",
    expanded = expanded,
    onExpandedChange = { expanded = it }
) {
    Text("Refraction and dispersion settings")
}`,
  },
  LiquidGroupBox: {
    shortDesc: [
      'Rounded content card with optional titled header.',
      '带可选标题栏的圆角内容分组卡片。',
      '任意タイトル付きの角丸グループカード。',
      '선택적 제목이 있는 둥근 그룹 카드.',
    ],
    useCase: ['Group related stats or fields', '组织相关字段与统计信息', '関連項目や統計のグルーピング', '관련 필드 및 통계 묶음'],
    summary: [
      '`LiquidGroupBox` mirrors SwiftUI `GroupBox`, framing related controls or text inside a cohesive rounded card with an optional title header and generous vertical rhythm.',
      '`LiquidGroupBox` 对齐 SwiftUI `GroupBox`，用统一的圆角卡片与可选标题栏包裹关联控件或信息块，适合搭建表单区块与概览面板。',
      '`LiquidGroupBox` は SwiftUI `GroupBox` 準拠で、関連する情報やコントロールを統一された角丸カード内に整理します。',
      '`LiquidGroupBox`는 SwiftUI `GroupBox`에 대응하며 연관된 정보와 컨트롤을 깔끔한 둥근 카드 안에 묶어줍니다.',
    ],
    highlights: [
      ['Minimal boilerplate for grouped content sections.', 'Supports custom `surfaceStyle` (`solid`, `regular`, `frosted`).', 'Adapts padding and foreground colors to dark/light themes.'],
      ['低样板代码快速创建分组卡片。', '支持传入自定义 `surfaceStyle`（`solid` / `regular` / `frosted`）。', '自动适配深浅色模式前景色与边框。'],
      ['少ない記述で整ったグループカードを作成可能。', '`surfaceStyle`（`solid` / `regular` / `frosted`）を自在に切替。', 'ダーク・ライト両テーマに自動適応。'],
      ['간결한 코드로 그룹 카드 구성.', '`surfaceStyle`(`solid`, `regular`, `frosted`) 전환 지원.', '다크/라이트 테마 자동 적응.'],
    ],
    usage: `LiquidGroupBox(title = "Summary") {
    Text("12 components updated")
    Text("All tests passing")
}`,
  },
  LiquidLabeledContent: {
    shortDesc: [
      'Key-value row with aligned label, subtitle, and value.',
      '左右对齐的键值展示行组件。',
      'ラベルと値を整列させるキー・バリュー行。',
      '레이블과 값을 정렬해 보여주는 키-값 행.',
    ],
    useCase: ['Inspector properties & details', '检查器属性与详情元数据', 'インスペクタ属性・詳細情報', '인스펙터 속성 및 상세 정보'],
    summary: [
      '`LiquidLabeledContent` mirrors SwiftUI `LabeledContent`, laying out a leading label (plus optional subtitle) against a trailing read-only value or custom trailing content slot.',
      '`LiquidLabeledContent` 对齐 SwiftUI `LabeledContent`，用于展示清晰的左侧标签与右侧值/自定义控件，适合属性检查器与订单/设备详情页。',
      '`LiquidLabeledContent` は SwiftUI `LabeledContent` 準拠で、左側のラベルと右側の値または任意スロットを整列表示します。',
      '`LiquidLabeledContent`는 SwiftUI `LabeledContent`에 대응하며 왼쪽 레이블과 오른쪽 값 또는 커스텀 슬롯을 깔끔하게 정렬합니다.',
    ],
    highlights: [
      ['Clean key-value typography matching iOS settings & inspectors.', 'Accepts plain `value: String` or custom composable content.', 'Pairs naturally inside `LiquidGroupBox` and `LiquidInspector`.'],
      ['对齐 iOS 设置页与检查器的键值排版规范。', '支持简洁字符串 `value` 或自定义 Composable 内容。', '与 `LiquidGroupBox`、`LiquidInspector` 搭配尤为自然。'],
      ['iOS 設定・インスペクタに馴染む整列タイポグラフィ。', '文字列 `value` とカスタムスロットの両対応。', '`LiquidGroupBox` や `LiquidInspector` と相性抜群。'],
      ['iOS 설정 및 인스펙터 규격의 정렬 타이포그래피.', '문자열 `value` 및 커스텀 슬롯 모두 지원.', '`LiquidGroupBox` 및 `LiquidInspector`와 자연스럽게 결합.'],
    ],
    usage: `LiquidLabeledContent(
    label = "Version",
    subtitle = "Compose Multiplatform",
    value = "1.13.0"
)`,
  },
  LiquidContentUnavailableView: {
    shortDesc: [
      'Structured empty, error, or no-results placeholder view.',
      '结构化的空状态、无搜索结果与错误占位视图。',
      '空状態・検索結果なし・エラー表示用プレースホルダー。',
      '빈 상태, 검색 결과 없음 및 오류 플레이스홀더 뷰.',
    ],
    useCase: ['Empty states & offline screens', '空列表、无结果与离线页', '空状態・オフライン画面', '빈 목록 및 오프라인 화면'],
    summary: [
      '`LiquidContentUnavailableView` mirrors SwiftUI `ContentUnavailableView` (iOS 17+), presenting a centered icon, bold headline, descriptive message, and optional action button inside a calm glass or transparent layout.',
      '`LiquidContentUnavailableView` 对齐 SwiftUI `ContentUnavailableView`，居中呈现图标、标题、说明文案与可选操作按钮，用于空列表、无匹配搜索结果或网络异常提示。',
      '`LiquidContentUnavailableView` は SwiftUI `ContentUnavailableView` 準拠で、アイコン・見出し・説明文・任意アクションをバランス良く中央配置します。',
      '`LiquidContentUnavailableView`는 SwiftUI `ContentUnavailableView`에 대응하며 아이콘, 제목, 설명, 선택적 동작 버튼을 균형 있게 중앙 배치합니다.',
    ],
    highlights: [
      ['Consistent iOS-style hierarchy for empty and retry states.', 'Optional action slot powered by `LiquidButton`.', 'Supports custom icons or built-in minimalist glyphs.'],
      ['统一 iOS 风格的空状态与重试引导层级。', '支持通过可选按钮触发刷新或重置筛选。', '支持传入自定义图标或使用内置简约矢量图形。'],
      ['iOS らしい空状態・リトライ導線。', '任意のアクションボタンを配置可能。', 'カスタムアイコンや内蔵グリフに対応。'],
      ['iOS 스타일의 빈 상태 및 재시도 안내 계층.', '선택적 동작 버튼 연결 가능.', '커스텀 아이콘 및 기본 글리프 지원.'],
    ],
    usage: `LiquidContentUnavailableView(
    title = "No Results",
    description = "Try a different search keyword."
)`,
  },
  LiquidProgressView: {
    shortDesc: [
      'Linear and Circular progress bar with determinate & spinner modes.',
      '支持确定态与不定态循环的线性/环形流体进度条。',
      '確定・不確定モード対応のリニア・サーキュラー進捗。',
      '확정/무한 루프 모드를 지원하는 선형/원형 진행률 표시기.',
    ],
    useCase: ['Downloads, uploads, loading', '下载进度与加载状态', 'ダウンロード・読み込み表示', '다운로드 및 로딩 상태'],
    summary: [
      '`LiquidProgressView` mirrors SwiftUI `ProgressView` across `Linear` and `Circular` styles. Pass `0f..1f` for spring-smoothed progress or `null` for an indeterminate loop, optionally floated inside a refractive glass platter (`inGlassPlatter = true`).',
      '`LiquidProgressView` 对齐 SwiftUI `ProgressView`，支持线性与环形两种样式：传入 `0f..1f` 显示弹簧过渡进度，传入 `null` 切换为不定态加载动画，并支持 `inGlassPlatter = true` 包裹玻璃底座。',
      '`LiquidProgressView` はリニア・サーキュラーの 2 形式を備え、`0f..1f` で確定進捗、`null` で不確定ループを描画します。`inGlassPlatter = true` でガラス台座にも対応。',
      '`LiquidProgressView`는 선형과 원형 스타일을 지원하며 `0f..1f`로 확정 진행률, `null`로 무한 로딩을 표시합니다. `inGlassPlatter = true`로 유리 받침을 추가할 수 있습니다.',
    ],
    highlights: [
      ['Smooth spring interpolation for determinate progress updates.', 'Supports arbitrary RGB `tint` and custom `colors`.', 'Optional `inGlassPlatter` keeps spinners legible over busy media.'],
      ['确定态进度变化采用平滑弹簧插值。', '支持任意 RGB `tint` 与自定义轨道配色。', '可选 `inGlassPlatter` 保障复杂背景上的清晰度。'],
      ['確定進捗はばねアニメーションで滑らかに補間。', '任意の RGB `tint` とカスタム配色に対応。', '`inGlassPlatter` で複雑な背景上でも視認性を確保。'],
      ['확정 진행률은 스프링 애니메이션으로 부드럽게 보간.', '임의 RGB `tint` 및 커스텀 색상 지원.', '`inGlassPlatter`로 복잡한 배경 위에서도 선명하게 표시.'],
    ],
    usage: `LiquidProgressView(
    progress = 0.65f,
    style = LiquidProgressStyle.Circular,
    inGlassPlatter = true
)`,
  },
  LiquidGauge: {
    shortDesc: [
      'Linear, 270° dial, and 360° ring gauge with gradients.',
      '支持线性、270° 仪表盘与 360° 容量环的多段渐变仪表盘。',
      'リニア・270°・360° グラデーション対応ゲージ。',
      '선형, 270° 다이얼, 360° 링 그라데이션 게이지.',
    ],
    useCase: ['CPU, battery, health metrics', 'CPU、电量与指标监控', 'CPU・バッテリー・指標表示', 'CPU, 배터리 및 지표 표시'],
    summary: [
      '`LiquidGauge` mirrors SwiftUI `Gauge` with `LinearCapacity`, `AccessoryCircular`, and `AccessoryCircularCapacity` styles. Spring overshoot is strictly clamped inside `0%..100%` so arcs never spill past their visual track bounds.',
      '`LiquidGauge` 对齐 SwiftUI `Gauge`，提供线性容量条、270° 圆形仪表盘与 360° 容量环三种样式，支持多段渐变色并钳制弹簧过冲，保证视觉始终严格收敛在 `0%..100%`。',
      '`LiquidGauge` は SwiftUI `Gauge` 準拠で 3 スタイルとマルチストップグラデーションに対応。スプリングのオーバーシュートは `0%..100%` 内に厳密クランプされます。',
      '`LiquidGauge`는 SwiftUI `Gauge`에 대응하며 3가지 스타일과 다중 그라데이션을 지원합니다. 스프링 오버슈트는 `0%..100%` 범위로 엄격히 제한됩니다.',
    ],
    highlights: [
      ['3 SwiftUI-aligned styles with `gradientColors` multi-stop sweeps.', 'Optional `label`, `currentValueLabel`, and min/max slots.', 'Clamped spring rendering prevents arcs from exceeding endpoints.'],
      ['完整支持 3 种 SwiftUI 仪表样式与多段 `gradientColors` 渐变。', '提供 `label`、`currentValueLabel` 与首尾极值插槽。', '精确钳制弹簧过冲，杜绝圆弧越界绘制。'],
      ['3 種のスタイルと多段 `gradientColors` グラデーション対応。', '`label`・`currentValueLabel`・最小/最大スロットに対応。', 'ばねオーバーシュートをクランプして端のはみ出しを防止。'],
      ['3가지 스타일 및 다중 `gradientColors` 그라데이션 지원.', '`label`, `currentValueLabel`, 최소/최대 슬롯 제공.', '스프링 오버슈트 클램프로 호 범위 이탈 방지.'],
    ],
    usage: `LiquidGauge(
    value = 0.72f,
    style = LiquidGaugeStyle.AccessoryCircular,
    gradientColors = listOf(Color(0xFF34C759), Color(0xFFFFCC00), Color(0xFFFF3B30)),
    label = { Text("CPU", fontSize = 10.sp) }
)`,
  },
  LiquidAlert: {
    shortDesc: [
      'iOS 26 glass alert dialog (declarative & coroutine Surface API).',
      '支持声明式与协程 Surface API 的 iOS 26 流体警告弹窗。',
      '宣言的・コルーチン Surface API 両対応のアラート。',
      '선언형 및 코루틴 Surface API 지원 경고 대화상자.',
    ],
    useCase: ['Confirmations & critical warnings', '二次确认与重要警告提示', '確認・重要な警告', '확인 및 중요 경고'],
    summary: [
      '`LiquidAlert` mirrors SwiftUI `.alert` with adaptive horizontal/vertical button layout (2 actions sit side-by-side; 3+ stack vertically), role-based styling (`Confirm`, `Cancel`, `Destructive`), and zero double-haptic triggers. Invoke it declaratively or imperatively via `SurfaceController.showLiquidAlert`.',
      '`LiquidAlert` 对齐 SwiftUI `.alert`，2 个按钮自动横向排列、3 个及以上自动纵向堆叠，按角色区分强调与危险样式，并已修复按钮马达双震 bug。支持声明式组件与 `SurfaceController.showLiquidAlert` 协程挂起调用。',
      '`LiquidAlert` は SwiftUI `.alert` 準拠で、2 ボタンは横並び・3 つ以上は縦並びに自動配置されます。ボタンの二重触覚を修正済みで、宣言的 API と `showLiquidAlert` の両方に対応します。',
      '`LiquidAlert`는 SwiftUI `.alert`에 대응하며 버튼 2개는 가로, 3개 이상은 세로로 자동 배치됩니다. 이중 햅틱 버그가 수정되었으며 선언형 및 `showLiquidAlert`를 모두 지원합니다.',
    ],
    highlights: [
      ['Adaptive 2-column or stacked action layout matching iOS 26 HIG.', 'Fixed redundant haptic firing inside alert `LiquidButton` wrappers.', 'Coroutine `SurfaceController.showLiquidAlert` returns the clicked action index.'],
      ['对齐 iOS 26 HIG 的自适应横排/竖排按钮布局。', '已修复内外部叠加导致的马达双震问题。', '协程 `showLiquidAlert` 直接挂起并返回点击按钮索引。'],
      ['iOS 26 HIG 準拠の自動横並び/縦並びレイアウト。', 'アラートボタンの二重触覚発火を修正済み。', '`showLiquidAlert` がタップされたボタンのインデックスを返却。'],
      ['iOS 26 HIG 준수 자동 가로/세로 버튼 배치.', '경고 버튼의 이중 햅틱 문제 수정 완료.', '`showLiquidAlert`가 클릭된 버튼 인덱스를 반환.'],
    ],
    usage: `val surface = useSurface()
scope.launch {
    val index = surface.showLiquidAlert(
        title = "Delete Item?",
        message = "This action cannot be undone.",
        actions = listOf(
            LiquidAlertAction("Cancel", role = LiquidButtonRole.Cancel) {},
            LiquidAlertAction("Delete", role = LiquidButtonRole.Destructive) {}
        )
    )
}`,
  },
  LiquidConfirmationDialog: {
    shortDesc: [
      'Bottom action sheet with separated Cancel capsule.',
      '底部操作表弹窗，带独立分离的取消胶囊。',
      '分離されたキャンセルカプセル付きアクションシート。',
      '분리된 취소 캡슐이 있는 하단 확인 대화상자.',
    ],
    useCase: ['Destructive choices & option sheets', '危险操作确认与选项清单', '破壊的操作の確認・選択肢', '위험 작업 확인 및 옵션 시트'],
    summary: [
      '`LiquidConfirmationDialog` mirrors SwiftUI `.confirmationDialog` with a grouped frosted action card and a detached bottom `Cancel` capsule. Use declaratively or via `SurfaceController.showLiquidConfirmationDialog` for clean suspend workflows.',
      '`LiquidConfirmationDialog` 对齐 SwiftUI `.confirmationDialog`，由分组玻璃操作卡与底部独立 `Cancel` 胶囊组成，支持声明式与 `SurfaceController.showLiquidConfirmationDialog` 挂起调用。',
      '`LiquidConfirmationDialog` は SwiftUI `.confirmationDialog` 準拠で、アクショングループと分離されたキャンセルカプセルを備えます。`showLiquidConfirmationDialog` にも対応。',
      '`LiquidConfirmationDialog`는 SwiftUI `.confirmationDialog`에 대응하며 그룹화된 동작 카드와 분리된 취소 캡슐을 제공합니다. `showLiquidConfirmationDialog`를 지원합니다.',
    ],
    highlights: [
      ['Detached bottom Cancel capsule matches iOS action-sheet ergonomics.', 'Highlights destructive choices in system red with `Warning` haptics.', 'Supports both inline rendering and `SurfaceHost` overlay stack.'],
      ['底部独立取消胶囊符合 iOS 原生单手操作习惯。', '危险选项自动标红并触发 `Warning` 触感反馈。', '同时支持内嵌声明式与 `SurfaceHost` 栈式唤起。'],
      ['分離キャンセルカプセルで片手操作しやすい設計。', '破壊的項目は赤表示＋`Warning` 触覚。', '宣言的配置と `SurfaceHost` の両方に対応。'],
      ['분리된 취소 캡슐로 한 손 조작에 최적화.', '위험 옵션은 빨간색 표시 및 `Warning` 햅틱.', '선언형 및 `SurfaceHost` 스택 호출 모두 지원.'],
    ],
    usage: `val surface = useSurface()
scope.launch {
    surface.showLiquidConfirmationDialog(
        title = "Clear Cache",
        actions = listOf(
            LiquidAlertAction("Clear All", role = LiquidButtonRole.Destructive) {}
        ),
        cancelTitle = "Cancel"
    )
}`,
  },
  LiquidSheet: {
    shortDesc: [
      'Draggable modal sheet with Compact / Medium / Large detents.',
      '支持 Compact / Medium / Large 三档高度与下拉关闭的模态面板。',
      '3 段階デテント・スワイプ閉じ対応のモーダルシート。',
      '3단계 높이 및 아래로 끌어 닫기 지원 모달 시트.',
    ],
    useCase: ['Compose editors, filters, details', '编辑面板、筛选器与详情抽屉', '編集シート・フィルター・詳細', '편집 패널, 필터 및 상세 시트'],
    summary: [
      '`LiquidSheet` mirrors SwiftUI `.sheet` + `.presentationDetents` with drag-down rubber-band resistance, a top grabber handle, and an optional header with a trailing `Done` button. Dismissing past the drag threshold triggers `SheetDismiss` native feedback.',
      '`LiquidSheet` 对齐 SwiftUI `.sheet` 与 `.presentationDetents`，支持下拉阻尼关闭、顶部抓取条与带 `Done` 按钮的可选标题栏；下拉越过关闭阈值时自动触发 `SheetDismiss` 原生触感。',
      '`LiquidSheet` は SwiftUI `.sheet` 準拠で、3 段階デテントと下スワイプ抵抗を備えます。しきい値を超えて閉じると `SheetDismiss` 触覚が発火します。',
      '`LiquidSheet`는 SwiftUI `.sheet`에 대응하며 3단계 높이와 아래로 당기기 저항을 제공합니다. 임계값을 넘어 닫으면 `SheetDismiss` 햅틱이 발생합니다.',
    ],
    highlights: [
      ['3 `LiquidSheetDetent` tiers: `Compact (180.dp)`, `Medium (260.dp)`, `Large (380.dp)`.', 'Built-in rubber-band drag dismiss with `SheetDismiss` (`Light`, `0.60f`) haptic.', 'Available declaratively and via `SurfaceController.showLiquidSheet`.'],
      ['内置 `Compact`、`Medium`、`Large` 三档最小高度。', '下拉阻尼关闭并触发 `SheetDismiss`（`Light`, `0.60f`）触感。', '同时支持声明式与 `SurfaceController.showLiquidSheet`。'],
      ['`Compact` / `Medium` / `Large` の 3 デテントに対応。', '下スワイプ閉じで `SheetDismiss`（`Light`, `0.60f`）触覚を発火。', '宣言的 API と `showLiquidSheet` の両対応。'],
      ['`Compact`, `Medium`, `Large` 3단계 높이 지원.', '아래로 끌어 닫을 때 `SheetDismiss`(`Light`, `0.60f`) 햅틱 실행.', '선언형 및 `showLiquidSheet` 동시 지원.'],
    ],
    usage: `var showSheet by remember { mutableStateOf(false) }
LiquidSheet(
    visible = showSheet,
    onDismissRequest = { showSheet = false },
    title = "Display Settings",
    detent = LiquidSheetDetent.Medium
) {
    Text("Sheet content")
}`,
  },
  LiquidPopover: {
    shortDesc: [
      'Morphing glass popover with symmetric shadows & Surface API.',
      '阴影平滑渐变、无方形裁切且支持 Surface API 的液态气泡弹窗。',
      '滑らかな影遷移と Surface API を備えた流体ポップオーバー。',
      '부드러운 그림자 전환과 Surface API를 갖춘 팝오버.',
    ],
    useCase: ['Anchored tools & nested menus', '锚定工具卡片与多级菜单', 'アンカー付き詳細・入れ子メニュー', '앵커 도구 카드 및 중첩 메뉴'],
    summary: [
      '`LiquidPopover` mirrors SwiftUI `.popover`, morphing smoothly out of any trigger with 8-direction anchoring and viewport auto-flip. Draw-phase `LiquidSurfaceMorph`, continuous `shadowElevation` ramping, and `CompositingStrategy.ModulateAlpha` ensure symmetric shadow fades with zero square clipping on both triggers and cards.',
      '`LiquidPopover` 对齐 SwiftUI `.popover`，支持 8 方向锚定、视口自动翻转与从触发器熔化展开。采用绘制阶段 `LiquidSurfaceMorph`、连续 `shadowElevation` 渐变与 `CompositingStrategy.ModulateAlpha`，彻底消除弹出/收回时的阴影突变与触发器方形阴影；同时支持声明式与 `SurfaceController.showLiquidPopover`。',
      '`LiquidPopover` は SwiftUI `.popover` 準拠で、8 方向アンカーと自動反転に対応。`LiquidSurfaceMorph`・連続 `shadowElevation`・`ModulateAlpha` により角のある影切れなく開閉し、宣言的 API と `showLiquidPopover` の両方で利用できます。',
      '`LiquidPopover`는 SwiftUI `.popover`에 대응하며 8방향 앵커와 자동 반전을 지원합니다. `LiquidSurfaceMorph`, 연속 `shadowElevation`, `ModulateAlpha`로 사각형 그림자 잘림 없이 부드럽게 열리고 닫히며 `showLiquidPopover`를 지원합니다.',
    ],
    highlights: [
      ['Symmetric shadow fade with zero square clipping on trigger handoff.', 'Imperative `SurfaceController.showLiquidPopover` supports nested secondary popovers.', 'First-frame aligned spring start prevents opening jump glitches.'],
      ['触发器交接与卡片阴影完全对称渐变，彻底消除方形阴影。', '命令式 `showLiquidPopover` 支持弹窗内嵌套二级气泡/菜单。', '首帧 `withFrameNanos` 对齐起跑，消除首次弹出跳帧。'],
      ['トリガーとカードの影が対称にフェードし、矩形の影切れを解消。', '命令型 `showLiquidPopover` で入れ子メニューも簡単に構築可能。', '初フレーム同期により開き始めのジャンプを防止。'],
      ['트리거와 카드 그림자가 대칭으로 전환되어 사각 잘림 없음.', '명령형 `showLiquidPopover`로 중첩 팝오버/메뉴 구현 가능.', '첫 프레임 동기화로 열림 시작 점프 방지.'],
    ],
    usage: `val surface = useSurface()
val scope = rememberCoroutineScope()
val anchor = rememberLiquidPopoverAnchor()
val morphAnchor = rememberLiquidPopoverAnchor()
val accent = LocalLiquidColorScheme.current.accent

// Anchored below the trigger without covering it
LiquidButton(
    modifier = Modifier.liquidPopoverAnchor(anchor),
    onClick = {
        scope.launch {
            surface.showLiquidPopover<Unit>(
                anchor = anchor,
                morphFromTrigger = false
            ) { dismiss ->
                Text("Popover content")
                LiquidButton(onClick = { dismiss(Unit) }) { Text("Close") }
            }
        }
    }
) { Text("Open Popover") }

// Primary-colored text trigger morphing into the popover
LiquidButton(
    modifier = Modifier.liquidPopoverAnchor(morphAnchor),
    style = LiquidButtonStyle.Plain,
    tint = accent,
    onClick = {
        scope.launch {
            surface.showLiquidPopover<Unit>(
                anchor = morphAnchor,
                morphFromTrigger = true,
                popupOffset = DpOffset(0.dp, 52.dp),
                triggerSurfaceColor = Color.Transparent
            ) { dismiss ->
                Text("Morphed content")
                LiquidButton(onClick = { dismiss(Unit) }) { Text("Close") }
            }
        }
    }
) { Text("Open Morph ▾") }`,
  },
  LiquidInspector: {
    shortDesc: [
      'Right-side property inspector panel for desktop and tablet.',
      '面向桌面与平板的右侧属性检查器面板。',
      'デスクトップ・タブレット向け右側インスペクタパネル。',
      '데스크톱/태블릿용 오른쪽 속성 인스펙터 패널.',
    ],
    useCase: ['Document properties & editors', '文档属性与参数检视面板', 'プロパティ編集・設定サイドパネル', '문서 속성 및 편집 사이드 패널'],
    summary: [
      '`LiquidInspector` mirrors SwiftUI `.inspector(isPresented:)`, animating a sleek collapsible trailing panel alongside primary content for editing selection attributes and metadata.',
      '`LiquidInspector` 对齐 SwiftUI `.inspector(isPresented:)`，在主内容区右侧平滑展开/收起属性面板，适合编辑器、设计工具与详情检视界面。',
      '`LiquidInspector` は SwiftUI `.inspector(isPresented:)` 準拠で、メイン画面の右側にプロパティパネルを滑らかに開閉表示します。',
      '`LiquidInspector`는 SwiftUI `.inspector(isPresented:)`에 대응하며 주 콘텐츠 오른쪽에 속성 패널을 부드럽게 표시/숨김합니다.',
    ],
    highlights: [
      ['Smooth horizontal slide & width animation controlled by `presented`.', 'Header title bar includes built-in close button support.', 'Pairs cleanly with `LiquidLabeledContent`, `LiquidToggle`, and `LiquidSlider`.'],
      ['由 `presented` 控制平滑水平展开与收起动画。', '内置标题栏与关闭按钮支持。', '适合内部组合 `LiquidLabeledContent`、`LiquidToggle` 与 `LiquidSlider`。'],
      ['`presented` で滑らかな開閉アニメーションを制御。', 'タイトルヘッダーと閉じるボタンを内蔵。', '`LiquidLabeledContent` 等との組み合わせに最適。'],
      ['`presented`로 부드러운 열기/닫기 애니메이션 제어.', '제목 헤더 및 닫기 버튼 내장.', '`LiquidLabeledContent`, `LiquidToggle` 등과 조화롭게 구성.'],
    ],
    usage: `var presented by remember { mutableStateOf(true) }
LiquidInspector(
    presented = presented,
    onDismissRequest = { presented = false },
    title = "Inspector"
) {
    LiquidLabeledContent("Format", value = "PNG")
}`,
  },
};
