// Each entry names a SwiftUI counterpart, its Opalus implementation and the APIs owned by that page.
export const slug = name => name.replace(/([a-z0-9])([A-Z])/g, '$1-$2').toLowerCase();
const sectionSlugs = [
  'buttons-and-actions',
  'text-and-search',
  'selection-and-input',
  'navigation-and-toolbars',
  'lists-and-containers',
  'indicators',
  'presentations',
  'glass-effects',
];
export const sections = [
  ['Buttons and actions|按钮与操作|ボタンと操作|버튼 및 동작', [
    ['Button','Button','ButtonStyle ButtonRole ButtonSize ButtonRepeatBehavior ButtonBorderShape ButtonColors ButtonDimensions ButtonPhysics ButtonDefaults'],
    ['extension','IconButton'],
    ['EditButton','EditButton'], ['PasteButton','PasteButton'], ['Link','Link'], ['ShareLink','ShareLink'],
    ['ControlGroup','ControlGroup','ControlGroupScope ControlGroupDimensions ControlGroupDefaults'],
    ['Menu','Menu','MenuContent MenuItem MenuOrder MenuAnchor MenuActionDismissBehavior'],
    ['.contextMenu','ContextMenu','ContextMenuAction'],
  ]],
  ['Text and search|文本与搜索|テキストと検索|텍스트 및 검색', [
    ['TextField','TextField','TextFieldStyle'], ['SecureField','SecureField'], ['TextEditor','TextEditor'],
    ['.searchable','SearchBar','SearchToken SearchSuggestion SearchScopeActivation SearchCancelPosition'],
  ]],
  ['Selection and input|选择与输入|選択と入力|선택 및 입력', [
    ['Toggle','Toggle','ToggleColors ToggleDimensions ToggleOptics TogglePhysics ToggleDefaults'],
    ['Slider','Slider','SliderColors SliderDimensions SliderOptics SliderPhysics SliderDefaults'],
    ['Stepper','Stepper','StepperColors StepperDimensions StepperPhysics StepperDefaults'],
    ['Picker','Picker','PickerStyle WheelPickerContent SurfaceController.showLiquidPicker'],
    ['extension','SegmentedControl','SegmentedControlColors SegmentedControlDimensions SegmentedControlOptics SegmentedControlShapes SegmentedControlDefaults'],
    ['extension','Chip'],
    ['DatePicker','DatePicker','LocalDate LocalTime DatePickerStyle DatePickerComponents DatePickerContent SurfaceController.showLiquidDatePicker'],
    ['ColorPicker','ColorPicker','ColorPickerStyle ColorPickerContent ColorPresets SurfaceController.showLiquidColorPicker'],
  ]],
  ['Navigation and toolbars|导航与工具栏|ナビゲーションとツールバー|탐색 및 도구 막대', [
    ['TabView','TabBar','TabItem TabBarItem TabBarBottomAccessory TabBarState rememberLiquidTabBarState TabBarEvents BoundaryEdge TabBarShapes TabBarColors TabBarDimensions TabBarOptics TabBarPhysics TabBarDefaults LocalLiquidTabBarItemScale'],
    ['extension','TabSearchOrb'],
    ['NavigationSplitView','NavigationSplitView','Sidebar SidebarItem'],
    ['extension','NavigationBar','NavigationTitleMode'],
    ['.toolbar','FloatingToolbar','ToolbarItem'],
  ]],
  ['Lists and containers|列表与容器|リストとコンテナ|목록 및 컨테이너', [
    ['List','List','ListRow'],
    ['extension','SwipeActionsRow','SwipeAction'],
    ['Table','Table','TableColumn'],
    ['DisclosureGroup','DisclosureGroup'], ['GroupBox','GroupBox'], ['LabeledContent','LabeledContent'],
    ['ContentUnavailableView','ContentUnavailableView'],
  ]],
  ['Indicators|状态指示|インジケータ|상태 표시', [
    ['ProgressView','ProgressView','ProgressStyle ProgressColors ProgressDefaults'], ['Gauge','Gauge','GaugeStyle'],
    ['extension','Badge'],
    ['extension','PageControl'],
    ['extension','PullToRefreshIndicator'],
  ]],
  ['Presentations|弹窗与面板|プレゼンテーション|대화상자 및 패널', [
    ['.alert','Alert','AlertAction SurfaceController.showLiquidAlert'],
    ['.confirmationDialog','ConfirmationDialog','AlertAction SurfaceController.showLiquidConfirmationDialog'],
    ['.sheet','Sheet','SheetDetent SurfaceController.showLiquidSheet'],
    ['.popover','Popover','PopoverEdge PopoverAnchorState Modifier.liquidPopoverAnchor rememberLiquidPopoverAnchor SurfaceController.showLiquidPopover'],
    ['.inspector','Inspector'],
    ['extension','Toast','ToastTone'],
    ['extension','TipView'],
  ]],
  ['Glass effects|玻璃效果|ガラス効果|유리 효과', [
    ['.glassEffect','GlassSurface','Modifier.liquidGlass GlassStyle GlassVariant GlassOptics GlassDefaults'],
    ['GlassEffectContainer','MetaballContainer','Modifier.liquidMetaball Modifier.liquidMetaballHost MetaballGroupState rememberLiquidMetaballGroupState MetaballColors MetaballDefaultUnion MetaballDefaults MetaballEvents MetaballOptics MetaballPhysics'],
  ]],
];
export const catalog = sections.flatMap(([,entries]) => entries.map(([swift,name,parts]) => ({
  swift, extension: swift === 'extension', key: 'Liquid'+name, parts: parts?.split(' ').map(p=>/^(LocalLiquid|remember|Modifier\.|SurfaceController\.)/.test(p)?p:'Liquid'+p) ?? [],
})));
export const componentLabels = {
  LiquidButton: ['流体玻璃按钮', 'リキッドガラスボタン', '리퀴드 글래스 버튼'],
  LiquidEditButton: ['编辑按钮', '編集ボタン', '편집 버튼'],
  LiquidPasteButton: ['粘贴按钮', 'ペーストボタン', '붙여넣기 버튼'],
  LiquidLink: ['链接', 'リンク', '링크'],
  LiquidShareLink: ['分享链接', '共有リンク', '공유 링크'],
  LiquidControlGroup: ['控件组', 'コントロールグループ', '컨트롤 그룹'],
  LiquidMenu: ['菜单', 'メニュー', '메뉴'],
  LiquidContextMenu: ['上下文菜单', 'コンテキストメニュー', '컨텍스트 메뉴'],
  LiquidTextField: ['文本输入框', 'テキストフィールド', '텍스트 필드'],
  LiquidSecureField: ['安全输入框', 'セキュアフィールド', '보안 필드'],
  LiquidTextEditor: ['文本编辑器', 'テキストエディタ', '텍스트 편집기'],
  LiquidSearchBar: ['搜索栏', '検索バー', '검색 창'],
  LiquidToggle: ['开关', 'トグル', '토글'],
  LiquidSlider: ['滑块', 'スライダー', '슬라이더'],
  LiquidStepper: ['步进器', 'ステッパー', '스테퍼'],
  LiquidPicker: ['选择器', 'ピッカー', '피커'],
  LiquidDatePicker: ['日期选择器', '日付ピッカー', '날짜 선택기'],
  LiquidColorPicker: ['颜色选择器', 'カラーピッカー', '색상 선택기'],
  LiquidTabBar: ['标签栏', 'タブバー', '탭 바'],
  LiquidNavigationSplitView: ['分栏导航', '分割ナビゲーション', '분할 탐색'],
  LiquidFloatingToolbar: ['浮动工具栏', 'フローティングツールバー', '플로팅 도구 모음'],
  LiquidList: ['列表', 'リスト', '목록'],
  LiquidTable: ['表格', 'テーブル', '테이블'],
  LiquidDisclosureGroup: ['折叠组', '開閉グループ', '접기 그룹'],
  LiquidGroupBox: ['分组框', 'グループボックス', '그룹 상자'],
  LiquidLabeledContent: ['带标签内容', 'ラベル付きコンテンツ', '레이블 콘텐츠'],
  LiquidContentUnavailableView: ['内容不可用视图', 'コンテンツなしビュー', '콘텐츠 없음 보기'],
  LiquidProgressView: ['进度视图', '進捗ビュー', '진행률 보기'],
  LiquidGauge: ['仪表盘', 'ゲージ', '게이지'],
  LiquidAlert: ['警告框', 'アラート', '경고'],
  LiquidConfirmationDialog: ['确认对话框', '確認ダイアログ', '확인 대화상자'],
  LiquidSheet: ['底部面板', 'シート', '시트'],
  LiquidPopover: ['弹出面板', 'ポップオーバー', '팝오버'],
  LiquidInspector: ['检查器', 'インスペクタ', '인스펙터'],
  LiquidGlassSurface: ['流体玻璃表面', 'リキッドガラスサーフェス', '리퀴드 글래스 표면'],
  LiquidMetaballContainer: ['融球容器', 'メタボールコンテナ', '메타볼 컨테이너'],
  LiquidBadge: ['徽章', 'バッジ', '배지'],
  LiquidChip: ['标签胶囊', 'チップ', '칩'],
  LiquidIconButton: ['图标按钮', 'アイコンボタン', '아이콘 버튼'],
  LiquidNavigationBar: ['导航栏', 'ナビゲーションバー', '탐색 모음'],
  LiquidSegmentedControl: ['分段控件', 'セグメントコントロール', '세그먼트 컨트롤'],
  LiquidPageControl: ['分页指示器', 'ページコントロール', '페이지 컨트롤'],
  LiquidPullToRefreshIndicator: ['下拉刷新指示器', 'プル更新インジケータ', '당겨서 새로고침 표시기'],
  LiquidSwipeActionsRow: ['滑动操作行', 'スワイプアクション行', '스와이프 동작 행'],
  LiquidToast: ['浮动提示', 'トースト通知', '토스트 알림'],
  LiquidTipView: ['提示卡片', 'ヒントビュー', '팁 보기'],
  LiquidTabSearchOrb: ['标签搜索球', 'タブ検索オーブ', '탭 검색 오브'],
};
export const sectionMeta = sections.map(([labels, entries], index) => ({
  slug: sectionSlugs[index],
  labels: labels.split('|'),
  entries: entries.map(([swift, name]) => ({
    swift,
    extension: swift === 'extension',
    key: 'Liquid' + name,
    slug: slug('Liquid' + name),
  })),
}));
const extensionBadge = {
  text: { en: 'Ext', 'zh-CN': '扩展', ja: '拡張', ko: '확장' },
  variant: 'note',
  class: 'opalus-ext-badge',
};
export const sidebar = sectionMeta.map((section) => {
  const [label, zh, ja, ko] = section.labels;
  return {
    label,
    translations: { 'zh-CN': zh, ja, ko },
    items: [
      {
        label: 'Overview',
        translations: { 'zh-CN': '总览', ja: '概要', ko: '개요' },
        link: 'components/' + section.slug,
      },
      ...section.entries.map(({ key, extension }) => {
        const [cn, jp, kr] = componentLabels[key];
        if (!cn || !jp || !kr) throw Error(`Missing sidebar translation: ${key}`);
        return {
          label: key,
          translations: { 'zh-CN': `${key}（${cn}）`, ja: `${key}（${jp}）`, ko: `${key} (${kr})` },
          link: 'components/' + slug(key),
          ...(extension ? { badge: extensionBadge } : {}),
        };
      }),
    ],
  };
});
