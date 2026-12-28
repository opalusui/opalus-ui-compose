package io.github.opalusui.playground

internal enum class Language(val label: String) {
    ZH("中文"), EN("English"), JA("日本語"), KO("한국어");
    operator fun invoke(zh: String, en: String, ja: String, ko: String) = when (this) {
        ZH -> zh
        EN -> en
        JA -> ja
        KO -> ko
    }
}

internal enum class Section(val title: Language.() -> String) {
    Navigation({ invoke("导航", "Navigation", "ナビゲーション", "탐색") }),
    Actions({ invoke("按钮与操作", "Actions", "アクション", "동작") }),
    Input({ invoke("输入与选择", "Inputs", "入力と選択", "입력 및 선택") }),
    Pickers({ invoke("选择器", "Pickers", "ピッカー", "선택기") }),
    Containers({ invoke("列表与布局", "Collections", "リストと配置", "목록 및 레이아웃") }),
    Feedback({ invoke("状态与反馈", "Feedback", "フィードバック", "피드백") }),
    Overlays({ invoke("菜单与浮层", "Overlays", "メニューと表示", "메뉴 및 오버레이") }),
    Glass({ invoke("材质与动效", "Materials", "素材と動き", "재질 및 효과") }),
    Core({ invoke("核心弹窗", "Core surfaces", "ダイアログ", "대화 상자") });

}

internal enum class Sample(val section: Section, val title: Language.() -> String) {
    TabBar(Section.Navigation, { invoke("标签栏", "Tab bar", "タブバー", "탭 바") }),
    NavigationBar(Section.Navigation, { invoke("导航栏", "Navigation bar", "ナビゲーションバー", "탐색 바") }),
    FloatingToolbar(Section.Navigation, { invoke("浮动工具栏", "Floating toolbar", "ツールバー", "도구 모음") }),
    Sidebar(Section.Navigation, { invoke("侧边栏", "Sidebar", "サイドバー", "사이드바") }),
    NavigationSplitView(Section.Navigation, { invoke("分栏视图", "Split view", "分割表示", "분할 보기") }),
    TabBarBottomAccessory(Section.Navigation, { invoke("底部附件", "Bottom accessory", "下部アクセサリ", "하단 액세서리") }),
    TabSearchOrb(Section.Navigation, { invoke("搜索球", "Search orb", "検索ボタン", "검색 버튼") }),
    PageControl(Section.Navigation, { invoke("分页", "Pagination", "ページ切替", "페이지 이동") }),
    Button(Section.Actions, { invoke("按钮", "Button", "ボタン", "버튼") }),
    IconButton(Section.Actions, { invoke("图标按钮", "Icon button", "アイコンボタン", "아이콘 버튼") }),
    ControlGroup(Section.Actions, { invoke("组合按钮", "Control group", "ボタングループ", "버튼 그룹") }),
    Link(Section.Actions, { invoke("链接", "Link", "リンク", "링크") }),
    ShareLink(Section.Actions, { invoke("分享", "Share link", "共有", "공유") }),
    EditButton(Section.Actions, { invoke("编辑", "Edit", "編集", "편집") }),
    PasteButton(Section.Actions, { invoke("粘贴", "Paste", "ペースト", "붙여넣기") }),
    Toggle(Section.Input, { invoke("开关", "Toggle", "スイッチ", "스위치") }),
    Slider(Section.Input, { invoke("滑块", "Slider", "スライダー", "슬라이더") }),
    Stepper(Section.Input, { invoke("步进器", "Stepper", "ステッパー", "스테퍼") }),
    SegmentedControl(Section.Input, { invoke("分段选择", "Segments", "セグメント", "세그먼트") }),
    TextField(Section.Input, { invoke("文本框", "Text field", "テキスト入力", "텍스트 입력") }),
    SecureField(Section.Input, { invoke("密码框", "Secure field", "パスワード", "비밀번호") }),
    TextEditor(Section.Input, { invoke("多行编辑", "Text editor", "エディタ", "편집기") }),
    SearchBar(Section.Input, { invoke("搜索栏", "Search bar", "検索バー", "검색창") }),
    Picker(Section.Pickers, { invoke("选项", "Picker", "選択", "선택") }),
    DatePicker(Section.Pickers, { invoke("日期与时间", "Date and time", "日時", "날짜 및 시간") }),
    ColorPicker(Section.Pickers, { invoke("颜色", "Color", "カラー", "색상") }),
    List(Section.Containers, { invoke("列表", "List", "リスト", "목록") }),
    DisclosureGroup(Section.Containers, { invoke("折叠组", "Disclosure", "折りたたみ", "접기") }),
    GroupBox(Section.Containers, { invoke("分组框", "Group box", "グループ", "그룹") }),
    LabeledContent(Section.Containers, { invoke("标签行", "Labeled content", "ラベル行", "라벨 행") }),
    SwipeActionsRow(Section.Containers, { invoke("滑动操作", "Swipe actions", "スワイプ", "스와이프") }),
    Table(Section.Containers, { invoke("表格", "Table", "テーブル", "표") }),
    ContentUnavailableView(Section.Containers, { invoke("空状态", "Empty state", "空の状態", "빈 상태") }),
    Gauge(Section.Feedback, { invoke("仪表盘", "Gauge", "ゲージ", "게이지") }),
    ProgressView(Section.Feedback, { invoke("进度条", "Progress", "進捗", "진행률") }),
    Badge(Section.Feedback, { invoke("徽标", "Badge", "バッジ", "배지") }),
    Chip(Section.Feedback, { invoke("标签", "Chip", "チップ", "칩") }),
    TipView(Section.Feedback, { invoke("提示卡", "Tip", "ヒント", "도움말") }),
    Toast(Section.Feedback, { invoke("轻提示", "Toast", "通知", "알림") }),
    PullToRefreshIndicator(Section.Feedback, { invoke("下拉刷新", "Pull to refresh", "引いて更新", "당겨서 새로고침") }),
    Menu(Section.Overlays, { invoke("菜单", "Menu", "メニュー", "메뉴") }),
    ContextMenu(Section.Overlays, { invoke("上下文菜单", "Context menu", "コンテキストメニュー", "컨텍스트 메뉴") }),
    Popover(Section.Overlays, { invoke("气泡弹层", "Popover", "ポップオーバー", "팝오버") }),
    Sheet(Section.Overlays, { invoke("底部面板", "Sheet", "シート", "시트") }),
    Alert(Section.Overlays, { invoke("提醒", "Alert", "アラート", "알림") }),
    ConfirmationDialog(Section.Overlays, { invoke("操作表", "Action Sheet", "アクションシート", "동작 시트") }),
    Inspector(Section.Overlays, { invoke("检查器", "Inspector", "インスペクタ", "속성") }),
    GlassSurface(Section.Glass, { invoke("玻璃表面", "Glass surface", "ガラス", "유리") }),
    MetaballContainer(Section.Glass, { invoke("流体融合", "Metaballs", "メタボール", "메타볼") }),
    ScrollEdgeEffect(Section.Glass, { invoke("滚动边缘", "Scroll edges", "スクロール端", "스크롤 경계") }),
    Dialogs(Section.Core, { invoke("提示与确认", "Dialogs", "ダイアログ", "대화 상자") }),
    Drawers(Section.Core, { invoke("抽屉", "Drawer", "ドロワー", "서랍") });

    val api get() = when (this) {
        Dialogs -> "SurfaceHost · Dialogs"
        Drawers -> "SurfaceHost · Drawers"
        ScrollEdgeEffect -> "liquidScrollEdgeEffect"
        else -> "Liquid$name"
    }
}
