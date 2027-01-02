// Shared Kotlin parameter semantics. Use localized text where available.
const descriptions = {
  onPaste: 'Runs when the user activates Paste.',
  onIncrement: 'Runs when the user requests an increase.',
  onDecrement: 'Runs when the user requests a decrease.',
  smoothnessScale: 'Adjusts the smoothness of the bridge between shapes.',
  maxPullOffsetDp: 'Limits how far the button follows a drag, in dp.',
  maxStretchRatio: 'Caps deformation relative to the original size.',
  initialEvents: 'Event handlers registered when state is created.',
  refractionAmount: 'Controls how far the glass distorts the sampled background.',
  refractionHeight: 'Depth of the refracting edge of the glass.',
  blurRadius: 'Controls how strongly the background is blurred.',
  shadowOffsetY: 'Shifts the shadow vertically.',
  indicatorShadowOffsetY: 'Moves the indicator shadow vertically.',
  activeTrackScaleY: 'Scales the active track vertically.',
  platterActiveScaleX: 'Scales the active container horizontally.',
  platterActiveScaleY: 'Scales the active container vertically.',
  date: 'Currently selected calendar date.|当前选中的日期。|現在選択中の日付。|현재 선택한 날짜입니다.',
  onDateChange: 'Receives the new date when the user selects a day.|用户选择日期时回传新日期。|日付の選択時に新しい日付を受け取ります。|날짜를 선택하면 새 날짜를 받습니다.',
  time: 'Time shown when time selection is enabled.|启用时间选择时显示的时间。|時刻選択時に表示する時刻。|시간 선택 시 표시할 시간입니다.',
  onTimeChange: 'Receives hour or minute changes. Omit to skip notifications.|小时或分钟变化时回传新时间，省略则不通知。|時または分の変更時に新しい時刻を受け取ります。|시 또는 분 변경 시 새 시간을 받습니다.',
  modifier: 'Controls layout, appearance, and input handling.|设置布局、外观和输入行为。|レイアウト、外観、入力処理を指定します。|레이아웃, 모양 및 입력 처리를 설정합니다.',
  label: 'Label displayed alongside the control.|控件旁显示的标签。|コントロールに添えるラベル。|컨트롤 옆에 표시할 레이블입니다.',
  style: 'Selects how the control is presented.|选择控件的展示样式。|表示スタイルを選びます。|표시 스타일을 선택합니다.',
  components: 'Shows the date, hours and minutes, or both.|选择仅日期、仅时分或同时显示日期和时间。|日付、時分、または両方を表示します。|날짜, 시와 분 또는 둘 다 표시합니다.',
  popoverEdge: 'Preferred side of the trigger for the popover.|弹层优先显示在触发控件的哪一侧。|ポップオーバーを開く優先方向。|팝오버를 열 기본 방향입니다.',
  popoverOffset: 'Shifts the popover from its anchored position.|相对锚点调整弹层的水平和垂直位置。|基準位置からのポップオーバーの移動量。|기준점에서 팝오버의 위치를 조정합니다.',
  autoFlip: 'Allows the popup to switch sides when space is limited.|空间不足时允许弹层翻转到另一侧。|空きが足りない場合に反対側へ表示します。|공간이 부족하면 반대편에 표시합니다.',
  backdrop: 'Provides the background sampled for glass effects.|提供玻璃效果采样的背景。|ガラス効果で参照する背景。|유리 효과에 사용할 배경입니다.',
  surfaceStyle: 'Overrides the glass surface appearance.|覆盖玻璃表面的默认外观。|ガラス面の外観を上書きします。|유리 표면의 기본 모양을 재정의합니다.',
  year: 'Calendar year used for date calculations.',
  month: 'Month number, from 1 to 12.',
  day: 'Day of the month, starting at 1.',
  delta: 'Number of months to move forward or backward.',
  hour: 'Hour on a 24-hour clock.',
  minute: 'Minutes past the hour.',
  visible: 'Controls whether the view is shown.',
  onDismissRequest: 'Handles a request to close the view.',
  title: 'Main heading or item caption.',
  message: 'Message presented to the user.',
  icon: 'Icon displayed with the content.',
  actions: 'Actions available to the user.',
  tint: 'Accent color applied to the control.',
  role: 'Semantic role used to style the action.',
  prominent: 'Emphasizes the primary action.',
  onClick: 'Runs when the user activates the item.',
  isDark: 'Selects defaults for dark or light surfaces.',
  count: 'Number to display in the badge.',
  text: 'Text displayed by the component.',
  maxCount: 'Largest count shown before switching to an overflow label.',
  enabled: 'Allows user interaction when true.',
  size: 'Selects the size of the control.',
  borderShape: 'Determines the outline of the button.',
  repeatBehavior: 'Controls repeated activation while held.',
  shape: 'Defines the outline of the surface.',
  shapes: 'Defines the outlines of the container and indicator.',
  colors: 'Sets the palette for the different visual states.',
  dimensions: 'Sets sizes, spacing and padding.',
  optics: 'Configures glass rendering and lighting.',
  physics: 'Controls motion and spring behavior.',
  content: 'Composable content rendered inside the component.',
  cornerRadius: 'Controls how rounded the corners are.',
  glassSurface: 'Glass style for the standard button.',
  prominentSurface: 'Surface style for emphasized actions.',
  secondarySurface: 'Surface style for secondary actions.',
  clearSurface: 'Surface style for clear buttons.',
  tintedSurface: 'Surface style for tinted buttons.',
  contentPadding: 'Insets between the content and its container.',
  spacing: 'Gap between adjacent elements.',
  dragDeformationEnabled: 'Allows dragging to distort the shape.',
  deformationFactor: 'Controls how much the shape deforms during interaction.',
  glowFactor: 'Controls the intensity of the glow.',
  selected: 'Marks the item as selected.',
  leadingContent: 'Content before the main label.',
  trailingContent: 'Content after the main label.',
  selectedColor: 'Color currently shown as selected.',
  onColorChange: 'Receives the newly selected color.',
  supportsAlpha: 'Enables opacity adjustment.',
  presets: 'Colors offered for quick selection.',
  cancelTitle: 'Text of the cancel action.',
  description: 'Supporting explanation below the title.',
  actionTitle: 'Caption of the optional action.',
  onAction: 'Runs when the action is activated.',
  header: 'Content above the items.',
  footer: 'Content below the items.',
  popupOffset: 'Shifts the popup relative to its anchor.',
  subtitle: 'Secondary text beneath the title.',
  leadingIcon: 'Icon before the text.',
  trailingIcon: 'Icon after the text.',
  expanded: 'Controls whether the content is open.',
  onExpandedChange: 'Receives the requested open or closed state.',
  leading: 'Content at the start of the row.',
  trailing: 'Content at the end of the row.',
  isEditing: 'Indicates whether edit mode is active.',
  onToggle: 'Requests a switch between editing and viewing.',
  items: 'Entries displayed in order.',
  titleMode: 'Controls how the title is displayed.',
  id: 'Identifies the item across updates.',
  destructive: 'Marks an action that removes or discards data.',
  badgeCount: 'Number shown in the item badge.',
  value: 'Current value displayed by the control.',
  valueRange: 'Defines the lower and upper bounds of the value.',
  gradientColors: 'Ordered color stops for the gradient.',
  inGlassPlatter: 'Wraps the control in a glass container.',
  currentValueLabel: 'Displays the current reading.',
  minimumValueLabel: 'Labels the lower end of the scale.',
  maximumValueLabel: 'Labels the upper end of the scale.',
  accessibility: 'Accessibility settings used when rendering the surface.',
  contentAlignment: 'Positions content inside the container.',
  scaleObserver: 'Observes changes to the rendered scale.',
  overlayModifier: 'Applies layout or drawing changes to the overlay.',
  surfaceModifier: 'Applies modifiers to the surface layer.',
  isolateBackdrop: 'Separates background sampling from surrounding surfaces.',
  onMetaballManagedChanged: 'Reports changes in metaball management.',
  isMetaballManaged: 'Indicates whether the metaball container manages this surface.',
  drawShadow: 'Enables the outer shadow.',
  variant: 'Selects the glass rendering variant.',
  interactive: 'Enables visual responses to interaction.',
  dimmingScrim: 'Overlay that dims the background.',
  solidFallbackColor: 'Fill used when glass rendering is unavailable.',
  depthEffect: 'Controls the appearance of depth.',
  chromaticAberration: 'Controls color separation at refracted edges.',
  adaptiveLuminance: 'Adapts brightness to the sampled background.',
  onOpen: 'Handles opening the link.',
  rows: 'Data displayed as rows.',
  centerRows: 'Centers row content.',
  innerHeader: 'Header inside the list surface.',
  valueText: 'Secondary value shown beside the label.',
  showChevron: 'Shows a navigation arrow.',
  leadingActions: 'Actions revealed at the start of the row.',
  trailingActions: 'Actions revealed at the end of the row.',
  menuOrder: 'Determines the order of menu entries.',
  dismissBehavior: 'Controls when the menu closes.',
  primaryAction: 'Action for direct activation of the trigger.',
  triggerStyle: 'Appearance of the button that opens the menu.',
  triggerSize: 'Size of the menu button.',
  triggerRole: 'Semantic role of the menu button.',
  morphFromTrigger: 'Animates opening from the trigger shape.',
  anchor: 'Reference point for popup positioning.',
  trigger: 'Content that opens the popup.',
  flowProgress: 'Progress of the menu transition.',
  trailingLabel: 'Additional label at the end of an item.',
  sectionHeader: 'Heading for a group of items.',
  subItems: 'Entries in the nested menu.',
  dismissOnClick: 'Closes the menu after activation.',
  originX: 'Horizontal pivot for the transition.',
  originY: 'Vertical pivot for the transition.',
  state: 'Holds state across recompositions.',
  key: 'Stable identifier for a shape.',
  unionId: 'Groups shapes that can merge.',
  zIndex: 'Sets drawing order for overlapping shapes.',
  offset: 'Shifts the element from its layout position.',
  scale: 'Resizes the rendered shape.',
  alpha: 'Sets opacity from transparent to opaque.',
  animationScope: 'Coroutine scope for running animations.',
  keyA: 'Identifies the first shape in the pair.',
  keyB: 'Identifies the second shape in the pair.',
  events: 'Handlers for merge and separation events.',
  highlightAngleDegrees: 'Direction of the highlight in degrees.',
  highlightFalloff: 'Controls how quickly the highlight fades.',
  bridgeStrength: 'Controls the connection between nearby shapes.',
  overlapDamping: 'Reduces deformation as shapes overlap.',
  mergeEventThreshold: 'Threshold for reporting a merge.',
  velocityStretchFactor: 'Controls stretching in response to speed.',
  maxVelocityStretch: 'Caps stretching caused by motion.',
  onMerged: 'Reports when two shapes merge.',
  onSeparated: 'Reports when two shapes separate.',
  sidebarItems: 'Entries in the navigation sidebar.',
  selectedId: 'Identifies the current selection.',
  onSelect: 'Receives the chosen item identifier.',
  sidebarHeader: 'Content above the navigation entries.',
  sidebarFooter: 'Content below the navigation entries.',
  initialSidebarVisible: 'Sets sidebar visibility on first display.',
  detail: 'Content for the selected entry.',
  titleDisplayMode: 'Navigation bar title display mode (Inline or Large).|导航栏标题显示模式（Inline 内联或 Large 大标题）。|ナビゲーションバータイトルの表示モード（Inline または Large）。|내비게이션 바 제목 표시 모드(Inline 또는 Large).',
  selectedIndices: 'Set of currently selected row indices for multi-selection.|多选模式下当前选中的行索引集合。|複数選択時に現在選択されている行インデックスの集合。|다중 선택 시 현재 선택된 행 인덱스 집합.',
  onSelectedIndicesChange: 'Called when the set of selected row indices changes.|选中行索引集合发生变化时触发的回调。|選択中の行インデックス集合が変更されたときに呼ばれます。|선택된 행 인덱스 집합이 변경될 때 호출됩니다.',
  onSelectionChange: 'Called when the selection set changes.|选区集合变化时触发的回调。|選択セットが変更されたときに呼ばれます。|선택 집합이 변경될 때 호출됩니다.',
  total: 'Maximum total value for progress calculation (defaults to 1f).|用于计算进度的总目标值（默认 1f）。|進捗計算の最大合計値（既定値 1f）。|진행률 계산을 위한 전체 목표값(기본값 1f).',
  section: 'Groups entries under a heading.',
  badge: 'Supplementary marker beside the item.',
  pageCount: 'Total number of pages represented.',
  currentPage: 'Index of the currently visible page.',
  onPageSelected: 'Receives the requested page index.',
  selectedIndex: 'Index of the selected entry.',
  onSelectedIndexChange: 'Receives the newly chosen index.',
  itemLabel: 'Converts each entry to a display label.',
  wheelVisibleCount: 'Number of rows visible in the wheel.',
  solidSurface: 'Controls use of a solid container fill.',
  onSegmentCrossed: 'Reports when a drag crosses into another segment.',
  itemContent: 'Renders an individual item.',
  platterBlur: 'Controls blur behind the glass container.',
  containerShape: 'Outline of the outer container.',
  indicatorShape: 'Outline of the selection indicator.',
  edge: 'Preferred side for the popup.',
  horizontalAlignment: 'Positions the popup horizontally relative to the trigger.',
  alignment: 'Positions the popup relative to the anchor.',
  colorScheme: 'Palette used to resolve theme colors.',
  progress: 'Fraction of the task completed.',
  pullProgress: 'How far the user has pulled toward refresh.',
  isRefreshing: 'Shows the refresh animation while work is in progress.',
  query: 'Current search text.',
  onQueryChange: 'Receives edited search text.',
  placeholder: 'Hint displayed when the input is empty.',
  isPresented: 'Controls whether search is presented.',
  onPresentedChange: 'Receives the requested search presentation state.',
  showCancelButton: 'Displays a button to end search.',
  cancelText: 'Caption of the cancel button.',
  cancelPosition: 'Placement of the cancel button.',
  tokens: 'Search terms displayed as individual tokens.',
  onTokenRemove: 'Handles removal of a search token.',
  scopes: 'Available search categories.',
  selectedScopeIndex: 'Index of the current search category.',
  onScopeSelected: 'Receives the chosen search category.',
  scopeActivation: 'Controls when search categories appear.',
  suggestions: 'Completions offered for the query.',
  onSuggestionSelected: 'Handles selection of a search suggestion.',
  onVoiceClick: 'Starts the app’s voice input action.',
  onSubmit: 'Handles submission of the query.',
  onFocusChanged: 'Reports focus gain or loss.',
  onCancel: 'Handles cancellation of search.',
  completionText: 'Text used to complete the query.',
  token: 'Token associated with the search entry.',
  onValueChange: 'Receives the proposed new value.',
  errorText: 'Validation message shown with the input.',
  allowRevealToggle: 'Allows switching between masked and visible text.',
  revealToggle: 'Custom composable replacing the default Show/Hide reveal toggle button.',
  tabLabel: 'Custom composable for each color picker mode tab (Grid, Spectrum, Sliders).|自定义颜色选择器模式标签（网格/光谱/滑块）的 Composable 插槽。|カラーピッカーのモードタブ（Grid・Spectrum・Sliders）をカスタマイズする Composable。|색상 선택기 모드 탭(Grid, Spectrum, Sliders)을 커스터마이징하는 Composable 슬롯.',
  channelLabel: 'Custom composable for color channel slider labels (Brightness, R, G, B, A).|自定义颜色通道滑块标签（亮度、R、G、B、A）的 Composable 插槽。|カラーチャンネルスライダー（明度・R・G・B・A）のラベル用 Composable。|색상 채널 슬라이더(밝기, R, G, B, A) 라벨용 Composable 슬롯.',
  confirmContent: 'Custom composable replacing the default confirm button text.|自定义确认按钮内容的 Composable 插槽，覆盖默认确认文案。|デフォルトの確認ボタンテキストを置き換えるカスタム Composable。|기본 확인 버튼 텍스트를 대체하는 커스텀 Composable 슬롯.',
  monthYearHeader: 'Custom composable rendering the calendar month and year header.|自定义日历年月标题栏的 Composable 插槽。|カレンダーの年月ヘッダーを描画するカスタム Composable。|달력의 연/월 헤더를 렌더링하는 커스텀 Composable 슬롯.',
  weekdayHeader: 'Custom composable rendering each weekday column header (0 = Sunday .. 6 = Saturday).|自定义星期列标题（0 = 周日 .. 6 = 周六）的 Composable 插槽。|曜日ヘッダー（0 = 日曜 .. 6 = 土曜）を描画するカスタム Composable。|요일 헤더(0 = 일요일 .. 6 = 토요일)를 렌더링하는 커스텀 Composable 슬롯.',
  timeLabel: 'Custom composable replacing the default "Time" row label.|自定义时间行标题的 Composable 插槽，覆盖默认 "Time" 文案。|デフォルトの「Time」ラベルを置き換えるカスタム Composable。|기본 "Time" 라벨을 대체하는 커스텀 Composable 슬롯.',
  backButtonContent: 'Custom composable for the submenu back navigation row.|自定义子菜单返回导航按钮内容的 Composable 插槽。|サブメニューの戻る行をカスタマイズする Composable。|서브메뉴 뒤로가기 행을 커스터마이징하는 Composable 슬롯.',
  doneButtonContent: 'Custom composable replacing the default menu header "Done" dismiss control.|自定义菜单顶部关闭按钮（默认 "Done"）的 Composable 插槽。|メニューヘッダーの「Done」ボタンを置き換えるカスタム Composable。|메뉴 헤더의 기본 "Done" 닫기 버튼을 대체하는 커스텀 Composable 슬롯.',
  cancelContent: 'Custom composable replacing the default Cancel button text.|自定义取消按钮内容（支持文字或图标）的 Composable 插槽。|デフォルトのキャンセルボタンを置き換えるカスタム Composable。|기본 취소 버튼 콘텐츠를 대체하는 커스텀 Composable 슬롯.',
  suggestionTokenBadge: 'Custom composable replacing the default "+ Token" badge on token suggestions.|自定义搜索建议中令牌提示徽章（默认 "+ Token"）的 Composable 插槽。|検索候補の「+ Token」バッジを置き換えるカスタム Composable。|검색 제안의 기본 "+ Token" 배지를 대체하는 커스텀 Composable 슬롯.',
  titleContent: 'Custom composable replacing the default title text.|自定义标题内容的 Composable 插槽，覆盖默认标题文本。|デフォルトのタイトルテキストを置き換えるカスタム Composable。|기본 제목 텍스트를 대체하는 커스텀 Composable 슬롯.',
  descriptionContent: 'Custom composable replacing the default description text.|自定义描述内容的 Composable 插槽，覆盖默认描述文本。|デフォルトの説明テキストを置き換えるカスタム Composable。|기본 설명 텍스트를 대체하는 커스텀 Composable 슬롯.',
  actionContent: 'Custom composable replacing the default primary action button text.|自定义主操作按钮内容的 Composable 插槽。|プライマリアクションボタンの内容を置き換えるカスタム Composable。|기본 액션 버튼 콘텐츠를 대체하는 커스텀 Composable 슬롯.',
  closeButtonContent: 'Custom composable replacing the default close button icon.|自定义关闭按钮内容的 Composable 插槽。|閉じるボタンのアイコンを置き換えるカスタム Composable。|닫기 버튼 아이콘을 대체하는 커스텀 Composable 슬롯.',
  menuContent: 'Custom declarative menu content receiving a dismiss callback.|自定义声明式菜单内容插槽，接收用于关闭菜单的 dismiss 回调。|メニューを閉じる dismiss コールバックを受け取るカスタムメニューコンテンツ。|메뉴를 닫는 dismiss 콜백을 받는 커스텀 메뉴 콘텐츠 슬롯.',
  selectedItem: 'Currently selected item value.|当前选中的选项值。|現在選択されている項目値。|현재 선택된 항목 값.',
  onSelectedItemChange: 'Called when the user selects a new item value.|用户选择新选项值时触发的回调。|新しい項目値が選択されたときに呼ばれます。|사용자가 새 항목 값을 선택할 때 호출됩니다.',
  supportsOpacity: 'Enables opacity (alpha) adjustment.|是否启用不透明度（Alpha）调节。|不透明度（アルファ）調整を有効にします。|불투명도(알파) 조정을 활성화합니다.',
  borderShape: 'Button border geometry aligned with SwiftUI buttonBorderShape.|对齐 SwiftUI buttonBorderShape 的按钮边框几何形状。|SwiftUI の buttonBorderShape に準拠したボタン枠の形状。|SwiftUI buttonBorderShape에 맞춘 버튼 테두리 모양.',
  repeatBehavior: 'Enables press-and-hold auto-repeat behavior.|是否启用长按连续触发行为。|長押しによる自動リピート動作を有効にします。|길게 누르기 자동 반복 동작을 활성화합니다.',
  detents: 'Supported sheet height detents for drag-to-resize.|支持拖拽切换高度的面板停靠档位集合。|ドラッグで高さ切り替え可能なシートのデテント一覧。|드래그로 높이를 전환할 수 있는 시트 디텐트 목록.',
  onDetentChange: 'Called when the user drags the sheet to a new detent.|用户拖拽切换面板停靠档位时触发的回调。|シートのデテントが変更されたときに呼ばれます。|시트의 디텐트가 변경될 때 호출됩니다.',
  onItemSelected: 'Called when a sidebar item is selected.|选中侧边栏条目时触发的回调。|サイドバー項目が選択されたときに呼ばれます。|사이드바 항목이 선택될 때 호출됩니다.',
  sidebar: 'Sidebar column composable content.|侧边栏区域的可组合内容。|サイドバーカラムの Composable コンテンツ。|사이드바 열의 Composable 콘텐츠.',
  detail: 'Detail pane composable content.|详情面板区域的可组合内容。|詳細ペインの Composable コンテンツ。|세부 정보 창의 Composable 콘텐츠.',
  onShare: 'Handles the request to share content.',
  detent: 'Sets the resting height of the sheet.',
  showDragIndicator: 'Shows the sheet drag handle.',
  steps: 'Number of intermediate stops; zero allows continuous input.',
  onEditingChanged: 'Reports when editing begins or ends.',
  onValueChangeFinished: 'Runs after the user finishes changing the value.',
  onStepCrossed: 'Reports crossing a discrete step.',
  onBoundaryReached: 'Reports reaching a range limit.',
  tickTopGap: 'Space above the tick marks.',
  maxOverhang: 'Limits travel beyond the track ends.',
  velocityHorizontalFactor: 'Scales horizontal deformation with velocity.',
  velocityVerticalFactor: 'Scales vertical deformation with velocity.',
  step: 'Amount added or subtracted per action.',
  wraps: 'Cycles to the opposite limit at a boundary.',
  autoRepeat: 'Repeats the action while held.',
  initialRepeatDelayMs: 'Wait in milliseconds before repeating.',
  repeatIntervalMs: 'Milliseconds between repeated actions.',
  fastRepeatIntervalMs: 'Milliseconds between accelerated actions.',
  fastRepeatThreshold: 'Point at which repetition accelerates.',
  buttonPhysics: 'Motion settings for the stepper buttons.',
  selectedTabIndex: 'Index of the active tab.',
  onTabSelected: 'Receives the chosen tab index.',
  inactiveItem: 'Renders a tab in its resting state.',
  activeItem: 'Renders an active tab.',
  barShape: 'Outline of the tab bar.',
  inactiveIndicatorShape: 'Indicator outline at rest.',
  activeIndicatorShape: 'Indicator outline during interaction.',
  inactive: 'Content or appearance at rest.',
  active: 'Content or appearance during interaction.',
  initialIndex: 'Tab selected on initialization.',
  tabsCount: 'Number of tabs available.',
  newPhysics: 'Replaces the motion settings.',
  newEvents: 'Replaces the event handlers.',
  maxOverhangPx: 'Maximum travel past an edge in pixels.',
  overhangCushionPx: 'Edge cushioning distance in pixels.',
  x: 'Horizontal coordinate used for tab hit testing.',
  padHorizontalPx: 'Horizontal inset in pixels.',
  isLtr: 'Uses left-to-right tab order.',
  lastX: 'Previous horizontal pointer position.',
  index: 'Position of the target tab.',
  overhangResistance: 'Resistance to dragging beyond an edge.',
  overhangBounceAmplitude: 'Size of the rebound at an edge.',
  overhangCushion: 'Distance over which edge resistance applies.',
  maxVelocityCoerce: 'Caps velocity used by the animation.',
  dragVisibilityThreshold: 'Tolerance for ending drag animation.',
  dockingInertiaFactor: 'Controls how momentum affects settling.',
  dropletElasticity: 'Controls how readily the moving indicator stretches.',
  dockingShrinkThreshold: 'Point where the indicator starts shrinking as it settles.',
  platterActivationDurationMillis: 'Duration of container activation in milliseconds.',
  columns: 'Definitions for the table columns.',
  onRowClick: 'Handles activation of a row.',
  weight: 'Relative share of available column width.',
  sortKey: 'Extracts the value used to sort rows.',
  cell: 'Renders the column value for each row.',
  readOnly: 'Allows viewing without editing.',
  characterLimit: 'Maximum input length.',
  textStyle: 'Typography for the editable text.',
  singleLine: 'Restricts input to one line.',
  maxLines: 'Maximum number of visible lines.',
  showClearButton: 'Offers a shortcut to erase the input.',
  outputTransformation: 'Formats displayed text without altering the stored value.',
  keyboardOptions: 'Configures the keyboard and its action key.',
  onDismiss: 'Handles closing the tip.',
  tone: 'Selects the visual emphasis of the notification.',
  autoDismissMillis: 'Delay in milliseconds before automatic dismissal.',
  checked: 'Current on or off state.',
  onCheckedChange: 'Receives the requested toggle state.',
  onThresholdCrossed: 'Reports crossing the switching threshold.',
  dragThresholdPx: 'Drag distance in pixels required to trigger a change.',
  overhangLimit: 'Limits movement beyond the track.',
  animateCorners: 'Animates corner radius separately during morph transitions.',
  prewarmShaders: 'Automatically runs the zero-footprint 3-stage LiquidGlassPrewarm once per process.',
  hapticsPolicy: 'Configures native iOS UIKit Taptic Engine and Android View haptic mappings per component source.',
  controlSize: 'Default control size token applied to descendant components.',
  fontFamily: 'Default font family for descendant Liquid components.',
  glassOpticsOverride: 'Global override for glass refraction, blur, and rim optics.',
  onSensoryFeedback: 'Callback invoked when a component emits sensory feedback.',
  renderQuality: 'Rendering quality preset (Liquid, Frosted, or Solid).',
  initialValue: 'Initial drag animation value.',
  initialValueRange: 'Initial allowed range for the animated value.',
  visibilityThreshold: 'Minimum change threshold before settling completes.',
  initialScale: 'Resting scale applied to the animated indicator.',
  pressedScaleX: 'Horizontal scale applied while pressed.',
  pressedScaleY: 'Vertical scale applied while pressed.',
  onDragStarted: 'Callback invoked when a drag gesture starts.',
  onDragStopped: 'Callback invoked when a drag gesture ends.',
  onDrag: 'Callback invoked on each drag movement update.',
  onAnimationSettled: 'Callback invoked when the spring animation settles.',
  surface: 'Surface descriptor to present in the SurfaceHost overlay stack.',
  accent: 'Primary accent color for emphasized controls and indicators.',
  success: 'Semantic color used for positive or confirmation states.',
  glassClearSurface: 'Base fill color for clear-variant glass surfaces.',
  glassProminentSurface: 'Base fill color for prominent glass surfaces.',
  glassSolidFallback: 'Opaque fallback color used in Solid or reduced-transparency mode.',
  glassBorder: 'Hairline border color around glass surfaces.',
  glassHighlight: 'Specular rim highlight color on glass edges.',
  onGlass: 'Primary foreground content color on glass surfaces.',
  onGlassSecondary: 'Secondary foreground content color on glass surfaces.',
  onProminent: 'Foreground content color on prominent accent surfaces.',
  controlTrack: 'Background color for control tracks such as sliders and toggles.',
  controlTrackBorder: 'Border color around control tracks.',
  controlThumb: 'Fill color for draggable control thumbs.',
  reduceTransparency: 'Replaces translucent glass effects with solid accessible surfaces when true.',
  increaseContrast: 'Strengthens borders and foreground contrast when true.',
  initialColor: 'Initial color shown when the picker opens.',
  initialDate: 'Initial calendar date shown when the picker opens.',
  initialTime: 'Initial time shown when time selection is enabled.',
  confirmTitle: 'Label of the confirmation button that resolves the picker.',
  visibleCount: 'Number of visible rows in the wheel picker drum.',
  itemHeight: 'Height of each row in the wheel picker drum.',
};

const localized = {
  accent: '主题主强调色|メインのアクセント色|기본 강조 색상',
  accentColor: '强调颜色|アクセント 色|강조 색상',
  accessibility: '辅助功能设置|アクセシビリティ設定|접근성 설정',
  actionTitle: '操作按钮文字|操作ボタンの文言|작업 버튼 문구',
  actionWidth: '操作按钮宽度|操作ボタン 幅|작업버튼 너비',
  actions: '可用操作|利用可能な操作|사용 가능한 작업',
  active: '激活时显示的内容|アクティブ時の表示内容|활성 상태의 콘텐츠',
  activeIndicatorShape: '激活时的指示器形状|操作時のインジケータ形状|활성 상태 표시기 모양',
  activeItem: '激活时显示的内容|アクティブ時の表示内容|활성 상태의 콘텐츠',
  activeItemColor: '激活时的条目颜色|操作中の 項目 色|활성 항목 색상',
  activeItemScale: '激活时的条目缩放比例|操作中の 項目 拡大率|활성 항목 배율',
  activeTrackColor: '激活时的轨道颜色|操作中の トラック 色|활성 트랙 색상',
  activeTrackScaleY: '激活时的轨道缩放比例纵向|操作中の トラック 拡大率 縦方向|활성 트랙 배율 세로',
  adaptiveLuminance: '根据背景调整亮度|背景に合わせて明るさを調整|배경에 맞춰 밝기 조절',
  alignment: '相对锚点的对齐方式|基準点に対する配置|기준점에 대한 정렬 방식',
  allowRevealToggle: '是否允许切换明文显示|文字の表示と非表示の切替を許可|입력 내용 표시 전환 허용 여부',
  revealToggle: '自定义明文切换按钮或图标（替换默认 Show/Hide）|デフォルトの Show/Hide を置き換えるカスタム表示切替アイコン・ボタン|기본 Show/Hide를 대체하는 커스텀 표시 전환 아이콘/버튼',
  alpha: '不透明度|不透明度|불투명도',
  animateCorners: '形变过程中是否独立过渡圆角|変形中に角丸を個別に補間するか|변형 중 모서리 반경을 개별 보간할지 여부',
  hapticsPolicy: '原生触觉马达策略配置|ネイティブ触覚ポリシー設定|네이티브 햅틱 정책 설정',
  prewarmShaders: '是否自动执行零占位着色器预热|ゼロ占用のシェーダー事前準備を自動実行するか|제로 점유 셰이더 예열 자동 실행 여부',
  anchor: '弹层定位锚点|表示位置の基準点|팝업 위치 기준점',
  animationScope: '运行动画的协程作用域|アニメーション用コルーチンスコープ|애니메이션 코루틴 범위',
  autoDismissMillis: '自动关闭前的等待时间（毫秒）|自動で閉じるまでの時間（ミリ秒）|자동 닫기 전 대기 시간(밀리초)',
  autoFlip: '自动|自動|자동',
  autoRepeat: '长按时自动重复|長押しで繰り返す|길게 누르면 자동 반복',
  backdrop: '背景|背景|배경',
  badge: '条目旁的徽章|項目横のバッジ|항목 옆 배지',
  badgeCount: '徽章上的数字|バッジの数値|배지 숫자',
  barShape: '标签栏轮廓|タブバーの輪郭|탭 바 윤곽',
  blurRadius: '模糊半径|ぼかし 半径|흐림 반경',
  borderColor: '边框颜色|枠線 色|테두리 색상',
  borderShape: '按钮轮廓|ボタンの輪郭|버튼 윤곽',
  borderWidth: '边框宽度|枠線 幅|테두리 너비',
  bridgeStrength: '融球连接强度|メタボールの結合強度|메타볼 연결 강도',
  buttonPhysics: '按钮动画参数|ボタンの動きの設定|버튼 애니메이션 설정',
  cancelPosition: '取消按钮位置|キャンセルボタンの位置|취소 버튼 위치',
  cancelText: '取消按钮文字|キャンセルボタンの文言|취소 버튼 문구',
  cancelTitle: '取消按钮文字|キャンセルボタンの文言|취소 버튼 문구',
  cell: '渲染每行的单元格|各行のセルを描画|각 행의 셀 표시',
  centerRows: '是否居中显示行内容|行の内容を中央揃え|행 내용 가운데 정렬 여부',
  characterLimit: '可输入的最大字符数|入力できる最大文字数|최대 입력 글자 수',
  checked: '当前开关状态|現在のスイッチ状態|현재 스위치 상태',
  checkedTrackColor: '开启时的轨道颜色|オン時の トラック 色|켜짐 트랙 색상',
  chromaticAberration: '边缘色散效果|輪郭の色収差|가장자리 색수차',
  chromaticAberrationAmount: '强度|強度|강도',
  circularSize: '圆环尺寸|リング サイズ|원형 크기',
  clearSurface: '高透明表面|透明 表面|투명 표면',
  colorScheme: '主题配色方案|テーマの配色|테마 색 구성',
  colors: '各状态的配色|状態別の配色|상태별 색상',
  columns: '表格列定义|表の列定義|표 열 정의',
  completionText: '搜索补全文本|検索の補完文字列|검색 자동 완성 텍스트',
  components: '参数设置|設定項目|설정 항목',
  confirmTitle: '确认按钮文字|確定ボタンの文言|확인 버튼 문구',
  containerBorderColor: '容器边框颜色|コンテナ 枠線 色|컨테이너 테두리 색상',
  containerColor: '容器颜色|コンテナ 色|컨테이너 색상',
  containerHeight: '容器高度|コンテナ 高さ|컨테이너 높이',
  containerShape: '容器轮廓|コンテナの輪郭|컨테이너 윤곽',
  content: '组件内部显示的内容|内部に表示する内容|내부에 표시할 콘텐츠',
  contentAlignment: '内容对齐方式|内容の配置|콘텐츠 정렬 방식',
  contentColor: '内容颜色|コンテンツ 色|콘텐츠 색상',
  contentPadding: '内容内边距|コンテンツ 内側の余白|콘텐츠 안쪽여백',
  cornerRadius: '圆角半径|角丸の半径|모서리 반경',
  count: '徽章显示的数量|バッジの件数|배지에 표시할 수',
  currentPage: '当前页索引|現在のページ番号|현재 페이지 인덱스',
  currentValueLabel: '当前值标签|現在値のラベル|현재 값 레이블',
  date: '日期|日付|날짜',
  day: '当月的第几天|月内の日付|해당 월의 일자',
  deformationFactor: '形变系数|変形 係数|변형 계수',
  delta: '前进或后退的月数|加減する月数|더하거나 뺄 개월 수',
  depthEffect: '玻璃的纵深效果|ガラスの奥行き効果|유리 깊이 효과',
  description: '标题下方的说明|タイトル下の説明|제목 아래 설명',
  destructive: '是否为破坏性操作|破壊的な操作かどうか|삭제 등 파괴적 동작 여부',
  detail: '选中项的详情内容|選択項目の詳細|선택 항목 상세 내용',
  detent: '面板停靠高度|シートの停止位置|시트 정지 높이',
  dimensions: '尺寸和间距配置|サイズと間隔の設定|크기 및 간격 설정',
  dimmingScrim: '压暗背景的遮罩|背景を暗くする幕|배경을 어둡게 하는 막',
  dismissBehavior: '关闭菜单的时机|メニューを閉じるタイミング|메뉴를 닫는 시점',
  dismissOnClick: '点击后是否关闭|押した後に閉じるか|클릭 후 닫기 여부',
  dividerColor: '分隔线颜色|区切り線 色|구분선 색상',
  dividerHeight: '分隔线高度|区切り線 高さ|구분선 높이',
  dividerHorizontalPadding: '分隔线水平内边距|区切り線 水平 内側の余白|구분선 가로 안쪽여백',
  dividerThickness: '分隔线粗细|区切り線 太さ|구분선 두께',
  dockingDampingRatio: '停靠|停止時の|정착',
  dockingInertiaFactor: '停靠惯性系数|停止時の慣性係数|정착 관성 계수',
  dockingShrinkThreshold: '停靠时开始收缩的阈值|停止時に縮み始めるしきい値|정착 시 수축 시작 임계값',
  dockingStiffness: '停靠弹簧刚度|停止時の ばね定数|정착 스프링강성',
  dragDampingRatio: '拖动|ドラッグ|드래그',
  dragDeformationEnabled: '是否允许拖动形变|ドラッグによる変形を許可|드래그 변형 허용 여부',
  dragStiffness: '拖动弹簧刚度|ドラッグ ばね定数|드래그 스프링강성',
  dragThresholdPx: '触发切换的拖动距离（像素）|切替に必要な距離（ピクセル）|전환에 필요한 거리(픽셀)',
  dragVisibilityThreshold: '拖动动画结束阈值|ドラッグ終了のしきい値|드래그 종료 임계값',
  drawShadow: '是否绘制外阴影|外側の影の描画|외부 그림자 표시 여부',
  dropletElasticity: '液滴弹性|しずくの弾性|물방울 탄성',
  edge: '弹层优先展开方向|優先する表示方向|팝업을 열 기본 방향',
  enabled: '是否允许交互|操作を許可するかどうか|사용자 조작 허용 여부',
  errorText: '输入错误提示|入力エラーの説明|입력 오류 메시지',
  events: '事件处理函数集合|イベント処理の一覧|이벤트 처리기 모음',
  expanded: '是否展开内容|展開状態|펼침 여부',
  expandedWidth: '展开后的宽度|展開時の 幅|확장시 너비',
  fastRepeatIntervalMs: '加速后的重复间隔（毫秒）|加速後の反復間隔（ミリ秒）|가속 후 반복 간격(밀리초)',
  fastRepeatThreshold: '开始加速重复的阈值|反復を加速するしきい値|반복 가속 임계값',
  flowProgress: '菜单过渡进度|メニューの遷移進捗|메뉴 전환 진행률',
  footer: '底部内容|フッターの内容|바닥글 내용',
  glassSurface: '玻璃表面|ガラス 表面|유리 표면',
  glowFactor: '发光系数|発光 係数|발광 계수',
  gradientColors: '按顺序排列的渐变色|順番に並べたグラデーション色|순서대로 적용할 그라데이션 색상',
  growDampingRatio: '放大|拡大時の|확대',
  growStiffness: '放大弹簧刚度|拡大時の ばね定数|확대 스프링강성',
  header: '顶部内容|ヘッダーの内容|머리글 내용',
  height: '高度|高さ|높이',
  highlightAlpha: '高光不透明度|ハイライト 不透明度|하이라이트 불투명도',
  highlightAngleDegrees: '高光角度（度）|ハイライトの角度（度）|하이라이트 각도(도)',
  highlightColor: '高光颜色|ハイライト 色|하이라이트 색상',
  highlightFalloff: '高光衰减速度|ハイライトの減衰率|하이라이트 감쇠율',
  highlightSheenAlpha: '高光光泽不透明度|ハイライト 光沢 不透明度|하이라이트 광택 불투명도',
  highlightWidth: '高光宽度|ハイライト 幅|하이라이트 너비',
  horizontalAlignment: '水平对齐方式|水平方向の配置|가로 정렬 방식',
  horizontalPadding: '水平内边距|水平 内側の余白|가로 안쪽여백',
  hour: '小时（24小时制）|時（24時間制）|시간(24시간제)',
  icon: '显示的图标|表示するアイコン|표시할 아이콘',
  iconSize: '图标尺寸|アイコン サイズ|아이콘 크기',
  iconStrokeWidth: '图标描边宽度|アイコン 線 幅|아이콘 선 너비',
  id: '唯一标识符|一意の識別子|고유 식별자',
  inGlassPlatter: '是否放在玻璃容器内|ガラス容器で囲むか|유리 컨테이너 사용 여부',
  inactive: '静止时显示的内容|静止時の表示内容|대기 상태의 콘텐츠',
  inactiveIndicatorShape: '静止时的指示器形状|静止時のインジケータ形状|대기 상태 표시기 모양',
  inactiveItem: '静止时显示的内容|静止時の表示内容|대기 상태의 콘텐츠',
  inactiveItemColor: '未激活时的条目颜色|非アクティブ時の 項目 色|비활성 항목 색상',
  inactiveTrackColor: '未激活时的轨道颜色|非アクティブ時の トラック 色|비활성 트랙 색상',
  index: '目标条目索引|対象項目のインデックス|대상 항목 인덱스',
  indicatorActiveHeightScale: '指示器激活时的高度缩放比例|インジケータ 操作中の 高さ 拡大率|표시기 활성 높이 배율',
  indicatorActiveScale: '指示器激活时的缩放比例|インジケータ 操作中の 拡大率|표시기 활성 배율',
  indicatorActiveTint: '指示器激活时的着色|インジケータ 操作中の 色合い|표시기 활성 색조',
  indicatorActiveWidthScale: '指示器激活时的宽度缩放比例|インジケータ 操作中の 幅 拡大率|표시기 활성 너비 배율',
  indicatorBorderColor: '指示器边框颜色|インジケータ 枠線 色|표시기 테두리 색상',
  indicatorBorderWidth: '指示器边框宽度|インジケータ 枠線 幅|표시기 테두리 너비',
  indicatorColor: '指示器颜色|インジケータ 色|표시기 색상',
  indicatorHighlightAlpha: '指示器高光不透明度|インジケータ ハイライト 不透明度|표시기 하이라이트 불투명도',
  indicatorIdleColor: '指示器静止时的颜色|インジケータ 静止時の 色|표시기 대기 색상',
  indicatorIdleHeight: '指示器静止时的高度|インジケータ 静止時の 高さ|표시기 대기 높이',
  indicatorInnerShadowAlpha: '指示器内部阴影不透明度|インジケータ 内側の 影 不透明度|표시기 내부 그림자 불투명도',
  indicatorInnerShadowRadius: '指示器内部阴影半径|インジケータ 内側の 影 半径|표시기 내부 그림자 반경',
  indicatorRefractionAmount: '指示器折射强度|インジケータ 屈折 強度|표시기 굴절 강도',
  indicatorRefractionHeightMax: '指示器折射高度最大|インジケータ 屈折 高さ 最大|표시기 굴절 높이 최대',
  indicatorRefractionHeightMin: '指示器折射高度最小|インジケータ 屈折 高さ 最小|표시기 굴절 높이 최소',
  indicatorShadowAlpha: '指示器阴影不透明度|インジケータ 影 不透明度|표시기 그림자 불투명도',
  indicatorShadowOffsetY: '指示器阴影纵向|インジケータ 影 縦方向|표시기 그림자 세로',
  indicatorShadowRadius: '指示器阴影半径|インジケータ 影 半径|표시기 그림자 반경',
  indicatorShape: '指示器形状|インジケータの形状|표시기 모양',
  initialColors: '初始配色|初期の 配色|초기 색상',
  initialEvents: '初始事件处理函数|初期の イベント処理|초기 이벤트처리기',
  initialIndex: '初始选中索引|初期選択位置|초기 선택 인덱스',
  initialOptics: '初始光学设置|初期の 光学設定|초기 광학설정',
  initialPhysics: '初始动画参数|初期の 動きの設定|초기 물리설정',
  initialRepeatDelayMs: '开始重复前的延迟（毫秒）|反復開始までの待ち時間（ミリ秒）|반복 시작 전 지연 시간(밀리초)',
  initialSidebarVisible: '初始是否显示侧栏|サイドバーの初期表示状態|사이드바 초기 표시 여부',
  initialSpacing: '初始间距|初期の 間隔|초기 간격',
  innerHeader: '列表内部标题|リスト内の見出し|목록 내부 제목',
  innerShadowAlpha: '内部阴影不透明度|内側の 影 不透明度|내부 그림자 불투명도',
  innerShadowColor: '内部阴影颜色|内側の 影 色|내부 그림자 색상',
  innerShadowRadius: '内部阴影半径|内側の 影 半径|내부 그림자 반경',
  interactive: '是否响应交互|操作への反応の有無|상호 작용 반응 여부',
  isDark: '是否使用深色主题|ダークテーマの使用|다크 테마 사용 여부',
  isEditing: '是否处于编辑模式|編集中かどうか|편집 모드 여부',
  isLtr: '标签是否从左到右排列|タブを左から右に並べるか|탭을 왼쪽부터 배치할지 여부',
  isMetaballManaged: '是否由融球容器管理|メタボール管理下かどうか|메타볼 관리 여부',
  isPresented: '搜索界面是否打开|検索画面の表示状態|검색 화면 표시 여부',
  isRefreshing: '是否正在刷新|更新中かどうか|새로고침 진행 여부',
  isolateBackdrop: '是否独立采样背景|背景を独立して取得するか|배경 별도 샘플링 여부',
  itemActiveScale: '条目激活时的缩放比例|項目 操作中の 拡大率|항목 활성 배율',
  itemContent: '单个条目的显示内容|各項目の表示内容|개별 항목 내용',
  itemHorizontalPadding: '条目水平内边距|項目 水平 内側の余白|항목 가로 안쪽여백',
  itemLabel: '将条目转换为显示标签|項目を表示ラベルに変換|항목을 표시 레이블로 변환',
  itemSpacing: '条目间距|項目 間隔|항목 간격',
  items: '按顺序显示的条目|表示順の項目一覧|표시 순서대로 정렬된 항목',
  key: '唯一标识符|一意の識別子|고유 식별자',
  keyA: '第一个形状的标识|最初の形状の識別子|첫 번째 도형 식별자',
  keyB: '第二个形状的标识|次の形状の識別子|두 번째 도형 식별자',
  keyboardOptions: '键盘类型和操作键设置|キーボードの種類と操作キー|키보드 종류 및 동작 키 설정',
  label: '标签|ラベル|레이블',
  lastX: '上一次指针横坐标|前回のポインターの横座標|이전 포인터 가로 좌표',
  leading: '起始侧内容|先頭のコンテンツ|시작 부분 콘텐츠',
  leadingActions: '行首滑动操作|行頭のスワイプ操作|행 시작 쪽 밀기 동작',
  leadingContent: '起始侧内容|先頭のコンテンツ|시작 부분 콘텐츠',
  leadingIcon: '文本前的图标|文字の前のアイコン|텍스트 앞 아이콘',
  maxCount: '徽章显示数字的上限|バッジの表示上限|배지 표시 상한',
  maxHeight: '最大高度|最大 高さ|최대 높이',
  maxLines: '最多显示行数|最大表示行数|최대 표시 줄 수',
  maxOverhang: '超出轨道的最大距离|トラック端からの最大超過距離|트랙 끝을 넘는 최대 거리',
  maxOverhangPx: '最大越界距离（像素）|最大超過距離（ピクセル）|최대 초과 거리(픽셀)',
  maxPullOffsetDp: '最大拖动偏移量（dp）|最大ドラッグ距離（dp）|최대 드래그 거리(dp)',
  maxStretchRatio: '最大拉伸比例|最大伸長率|최대 늘림 비율',
  maxVelocityCoerce: '动画速度上限|アニメーション速度の上限|애니메이션 최대 속도',
  maxVelocityStretch: '运动拉伸上限|移動時の伸びの上限|이동 중 늘어남 상한',
  maxWidth: '最大宽度|最大 幅|최대 너비',
  maximumValueLabel: '最大值标签|最大値のラベル|최댓값 레이블',
  menuOrder: '菜单项顺序|メニュー項目の順序|메뉴 항목 순서',
  menuWidth: '菜单宽度|メニュー 幅|메뉴 너비',
  mergeEventThreshold: '触发融合事件的阈值|結合通知のしきい値|병합 이벤트 임계값',
  message: '提示消息|メッセージ|안내 메시지',
  minHeight: '最小高度|最小 高さ|최소 높이',
  minWidth: '最小宽度|最小 幅|최소 너비',
  minimumValueLabel: '最小值标签|最小値のラベル|최솟값 레이블',
  minute: '分钟|分|분',
  modifier: '修饰符|修飾子|수정자',
  month: '月份（1–12）|月（1–12）|월(1–12)',
  morphFromTrigger: '从触发控件变形展开|起動元から変形して開く|실행 요소에서 변형되며 열기',
  newEvents: '替换原有事件处理函数|新しいイベント処理|새 이벤트 처리기',
  newPhysics: '替换原有动画参数|新しい動きの設定|새 애니메이션 설정',
  offset: '相对布局位置的偏移|配置位置からのずれ|배치 위치 기준 오프셋',
  onAction: '操作触发|操作実行|작업 실행',
  onBoundaryPull: '拉动边界|端の引っ張り|경계 당김',
  onBoundaryReached: '到达边界|端への到達|경계 도달',
  onCancel: '取消搜索|検索キャンセル|검색 취소',
  onCheckedChange: '开关状态变化|スイッチ変更|스위치 변경',
  onClick: '点击|クリック|클릭',
  onColorChange: '颜色变化|色の変更|색상 변경',
  onDateChange: '回调日期|コールバック 日付|콜백 날짜',
  onDecrement: '减少数值|減算|감소',
  onDismiss: '关闭|終了|닫기',
  onDismissRequest: '请求关闭|終了要求|닫기 요청',
  onDockingSettled: '停靠完成|停止完了|정착 완료',
  onDockingStarted: '开始停靠|停止開始|정착 시작',
  onDropletActivated: '液滴激活|しずくの有効化|물방울 활성화',
  onDropletDeactivated: '液滴停用|しずくの無効化|물방울 비활성화',
  onEditingChanged: '编辑状态变化|編集状態の変更|편집 상태 변경',
  onExpandedChange: '展开状态变化|展開状態の変更|펼침 상태 변경',
  onFocusChanged: '焦点变化|フォーカス変更|포커스 변경',
  onIncrement: '增加数值|加算|증가',
  onMaxOverhangReached: '达到越界上限|超過上限への到達|초과 한도 도달',
  onMerged: '融合|結合|병합',
  onMetaballManagedChanged: '融球管理状态变化|メタボール管理状態の変更|메타볼 관리 상태 변경',
  onOpen: '打开链接|リンクを開く操作|링크 열기',
  onPageSelected: '选择页面|ページ選択|페이지 선택',
  onPaste: '点击粘贴|ペースト操作|붙여넣기',
  onPresentedChange: '显示状态变化|表示状態の変更|표시 상태 변경',
  onQueryChange: '搜索词变化|検索語の変更|검색어 변경',
  onRowClick: '点击行|行のクリック|행 클릭',
  onScopeSelected: '选择搜索范围|検索範囲の選択|검색 범위 선택',
  onSegmentCrossed: '跨过分段|区切りの通過|구간 통과',
  onSelect: '选择条目|項目選択|항목 선택',
  onSelectedIndexChange: '选中索引变化|選択位置の変更|선택 인덱스 변경',
  onSeparated: '分离|分離|분리',
  onShare: '分享|共有|공유',
  onSlotHovered: '悬停在槽位|スロット上のホバー|슬롯 위로 이동',
  onStepCrossed: '跨过刻度|目盛りの通過|눈금 통과',
  onSubmit: '提交搜索|検索送信|검색 제출',
  onSuggestionSelected: '选择搜索建议|検索候補の選択|검색 추천 선택',
  onTabCrossed: '跨过标签页|タブの通過|탭 통과',
  onTabSelected: '选择标签页|タブ選択|탭 선택',
  onThresholdCrossed: '跨过切换阈值|切替しきい値の通過|전환 임계값 통과',
  onTimeChange: '回调时间|コールバック 時刻|콜백 시간',
  onToggle: '切换编辑模式|編集モード切替|편집 모드 전환',
  onTokenRemove: '移除令牌|トークン削除|토큰 삭제',
  onValueChange: '接收修改后的值|変更後の値を受け取ります|변경된 값을 받습니다',
  onValueChangeFinished: '完成数值调整|値の調整完了|값 조절 완료',
  onVoiceClick: '点击语音按钮|音声ボタンの押下|음성 버튼 클릭',
  optics: '玻璃光学效果|ガラスの光学効果|유리 광학 효과',
  originX: '动画原点横坐标|アニメーション原点の横座標|애니메이션 원점의 가로 좌표',
  originY: '动画原点纵坐标|アニメーション原点の縦座標|애니메이션 원점의 세로 좌표',
  outputTransformation: '仅格式化显示文本，不改原值|元の値を変えず表示だけ整形|원래 값은 유지하고 표시만 변환',
  overhangBounceAmplitude: '越界回弹幅度|端での跳ね返り幅|경계 반동 크기',
  overhangCushion: '越界缓冲距离|端の緩衝距離|경계 완충 거리',
  overhangCushionPx: '边界缓冲距离（像素）|端の緩衝距離（ピクセル）|경계 완충 거리(픽셀)',
  overhangLimit: '超出轨道的最大距离|トラック端からの最大超過距離|트랙 끝을 넘는 최대 거리',
  overhangResistance: '越界拖动阻力|端を越える際の抵抗|경계를 넘을 때 저항',
  overhangReturnDampingRatio: '越界回弹|超過時の 復帰|초과 복귀',
  overhangReturnStiffness: '越界回弹弹簧刚度|超過時の 復帰 ばね定数|초과 복귀 스프링강성',
  overhangSettlingDampingRatio: '越界复位|超過時の 静止|초과 정착',
  overhangSettlingStiffness: '越界复位弹簧刚度|超過時の 静止 ばね定数|초과 정착 스프링강성',
  overlapDamping: '重叠时的形变阻尼|重なり時の変形減衰|겹칠 때 변형 감쇠',
  overlayModifier: '叠加层修饰符|オーバーレイの修飾子|오버레이 수정자',
  padHorizontalPx: '水平内边距（像素）|左右の余白（ピクセル）|가로 안쪽 여백(픽셀)',
  pageCount: '总页数|総ページ数|전체 페이지 수',
  physics: '动画和弹簧参数|動きとばねの設定|움직임과 스프링 설정',
  placeholder: '输入为空时显示的提示|空欄時のヒント|입력값이 없을 때 표시할 힌트',
  platterActivationDurationMillis: '容器激活动画时长（毫秒）|容器の起動時間（ミリ秒）|컨테이너 활성화 시간(밀리초)',
  platterActiveScaleX: '玻璃底板激活时的缩放比例横向|ガラスプレート 操作中の 拡大率 横方向|유리판 활성 배율 가로',
  platterActiveScaleY: '玻璃底板激活时的缩放比例纵向|ガラスプレート 操作中の 拡大率 縦方向|유리판 활성 배율 세로',
  platterBlur: '玻璃容器背景模糊程度|ガラス容器の背景ぼかし|유리 컨테이너 배경 흐림',
  platterBorderColor: '玻璃底板边框颜色|ガラスプレート 枠線 色|유리판 테두리 색상',
  platterColor: '玻璃底板颜色|ガラスプレート 色|유리판 색상',
  platterHeight: '玻璃底板高度|ガラスプレート 高さ|유리판 높이',
  platterHighlightAlpha: '玻璃底板高光不透明度|ガラスプレート ハイライト 不透明度|유리판 하이라이트 불투명도',
  platterRefractionAmount: '玻璃底板折射强度|ガラスプレート 屈折 強度|유리판 굴절 강도',
  platterRefractionHeight: '玻璃底板折射高度|ガラスプレート 屈折 高さ|유리판 굴절 높이',
  popoverEdge: '弹层|ポップオーバー|팝오버',
  popoverOffset: '弹层|ポップオーバー|팝오버',
  popupOffset: '弹窗相对锚点的偏移|基準点からのポップアップのずれ|기준점에서 팝업까지의 오프셋',
  presets: '可快速选择的预设色|選択可能なプリセット色|빠르게 선택할 기본 색상',
  pressDampingRatio: '按下|按下時の|누름',
  pressStiffness: '按下弹簧刚度|按下時の ばね定数|누름 스프링강성',
  pressedScale: '按下时的缩放比例|押した時の 拡大率|누름 배율',
  primaryAction: '直接点击时执行的操作|直接押した際の動作|직접 누를 때 실행할 동작',
  progress: '已完成的比例|完了した割合|완료 비율',
  prominent: '是否突出主要操作|主な操作を強調するか|기본 동작 강조 여부',
  prominentBorderColor: '强调按钮边框颜色|強調ボタン 枠線 色|강조버튼 테두리 색상',
  prominentContentColor: '强调按钮内容颜色|強調ボタン コンテンツ 色|강조버튼 콘텐츠 색상',
  prominentSurface: '强调按钮表面|強調ボタン 表面|강조버튼 표면',
  pullProgress: '下拉刷新进度|引き下げの進捗|당겨서 새로고침 진행률',
  query: '当前搜索词|現在の検索語|현재 검색어',
  readOnly: '只允许查看，禁止编辑|編集を禁止して表示のみ許可|편집 없이 읽기만 허용',
  refractionAmount: '折射强度|屈折 強度|굴절 강도',
  refractionHeight: '折射高度|屈折 高さ|굴절 높이',
  refractionHeightMax: '折射高度最大|屈折 高さ 最大|굴절 높이 최대',
  refractionHeightMin: '折射高度最小|屈折 高さ 最小|굴절 높이 최소',
  releaseDampingRatio: '松开|解放時の|해제',
  releaseStiffness: '松开弹簧刚度|解放時の ばね定数|해제 스프링강성',
  repeatBehavior: '长按时的重复行为|長押し時の繰り返し動作|길게 누를 때 반복 동작',
  repeatIntervalMs: '重复间隔（毫秒）|反復間隔（ミリ秒）|반복 간격(밀리초)',
  role: '操作的语义角色|操作の役割|동작의 역할',
  rows: '各行数据|行データ|행 데이터',
  scale: '形状缩放比例|形状の拡大率|도형 배율',
  scaleObserver: '监听缩放比例变化|拡大率の変化を監視|배율 변경 감지',
  scopeActivation: '显示搜索范围的时机|検索範囲を表示する条件|검색 범위 표시 조건',
  scopes: '可选搜索范围|検索範囲の候補|선택 가능한 검색 범위',
  secondarySurface: '次要按钮表面|補助ボタン 表面|보조버튼 표면',
  section: '条目所属分区|項目の所属セクション|항목이 속한 구역',
  sectionHeader: '分组标题|グループの見出し|그룹 제목',
  selected: '是否选中此项|選択状態|선택 여부',
  selectedActiveTint: '选中项激活时的着色|選択項目 操作中の 色合い|선택항목 활성 색조',
  selectedBorderColor: '选中项边框颜色|選択項目 枠線 色|선택항목 테두리 색상',
  selectedColor: '当前选中的颜色|選択中の色|현재 선택한 색상',
  selectedContentColor: '选中项内容颜色|選択項目 コンテンツ 色|선택항목 콘텐츠 색상',
  selectedId: '当前选中项标识|選択項目の識別子|선택 항목 식별자',
  selectedIndex: '选中项索引|選択中の項目のインデックス|선택 항목 인덱스',
  selectedPillColor: '选中项胶囊颜色|選択項目 カプセル 色|선택항목 캡슐 색상',
  selectedScopeIndex: '当前搜索范围索引|選択した検索範囲のインデックス|선택한 검색 범위 인덱스',
  selectedTabIndex: '当前标签页索引|選択中のタブのインデックス|선택한 탭 인덱스',
  shadowAlpha: '阴影不透明度|影 不透明度|그림자 불투명도',
  shadowColor: '阴影颜色|影 色|그림자 색상',
  shadowOffsetY: '阴影纵向|影 縦方向|그림자 세로',
  shadowRadius: '阴影半径|影 半径|그림자 반경',
  shape: '表面形状|表面の形状|표면 모양',
  shapes: '容器和指示器的形状|コンテナとインジケータの形状|컨테이너와 표시기 모양',
  showCancelButton: '是否显示取消按钮|キャンセルボタンの表示|취소 버튼 표시 여부',
  showChevron: '是否显示导航箭头|移動用の矢印を表示|탐색 화살표 표시 여부',
  showClearButton: '是否显示清空按钮|クリアボタンの表示|지우기 버튼 표시 여부',
  showDragIndicator: '是否显示拖动手柄|ドラッグハンドルの表示|드래그 핸들 표시 여부',
  shrinkDampingRatio: '收缩|縮小時の|축소',
  shrinkStiffness: '收缩弹簧刚度|縮小時の ばね定数|축소 스프링강성',
  sidebarFooter: '侧栏底部内容|サイドバー下部の内容|사이드바 하단 내용',
  sidebarHeader: '侧栏顶部内容|サイドバー上部の内容|사이드바 상단 내용',
  sidebarItems: '侧栏导航项|サイドバーの項目|사이드바 항목',
  sidebarWidth: '侧栏宽度|サイドバー 幅|사이드바 너비',
  singleLine: '限制为单行输入|一行のみ入力可能|한 줄 입력만 허용',
  size: '控件尺寸|コントロールのサイズ|컨트롤 크기',
  slideDampingRatio: '滑动|スライド|슬라이드',
  slideStiffness: '滑动弹簧刚度|スライド ばね定数|슬라이드 스프링강성',
  smoothnessScale: '平滑度缩放比例|滑らかさの 拡大率|부드러움 배율',
  solidFallbackColor: '玻璃效果不可用时的填充色|ガラス効果の代替色|유리 효과 대신 사용할 색상',
  solidSurface: '是否使用纯色背景|単色背景を使うか|단색 배경 사용 여부',
  sortKey: '提取用于排序的值|並べ替え用の値を取得|정렬할 값 추출',
  spacing: '间距|間隔|간격',
  state: '重组时保留的状态|再コンポーズ時に保持する状態|재구성 시 유지할 상태',
  step: '每次增减的数值|一回の増減量|한 번에 증감할 값',
  steps: '中间停靠点数，零表示连续调节|中間の段階数。ゼロで連続調整|중간 단계 수로 0이면 연속 조절',
  strokeWidth: '描边宽度|線 幅|선 너비',
  style: '样式|スタイル|스타일',
  subItems: '子菜单项|サブメニュー項目|하위 메뉴 항목',
  subtitle: '副标题|サブタイトル|부제목',
  suggestions: '搜索建议列表|検索候補の一覧|검색 추천 목록',
  supportsAlpha: '是否允许调整透明度|透明度の調整を許可|투명도 조절 허용 여부',
  surfaceAlpha: '表面不透明度|表面 不透明度|표면 불투명도',
  surfaceColor: '表面颜色|表面 色|표면 색상',
  surfaceModifier: '表面层修饰符|表面の修飾子|표면 수정자',
  surfaceStyle: '表面样式|表面 スタイル|표면 스타일',
  tabWidth: '标签页宽度|タブ 幅|탭 너비',
  tabsCount: '标签页数量|タブ数|탭 수',
  text: '显示的文字|表示テキスト|표시할 텍스트',
  textStyle: '编辑区的文字样式|入力文字のスタイル|입력 텍스트 스타일',
  thumbActiveHeightScale: '滑块激活时的高度缩放比例|つまみ 操作中の 高さ 拡大率|손잡이 활성 높이 배율',
  thumbActiveTint: '滑块激活时的着色|つまみ 操作中の 色合い|손잡이 활성 색조',
  thumbActiveWidthScale: '滑块激活时的宽度缩放比例|つまみ 操作中の 幅 拡大率|손잡이 활성 너비 배율',
  thumbBorderColor: '滑块边框颜色|つまみ 枠線 色|손잡이 테두리 색상',
  thumbColor: '滑块颜色|つまみ 色|손잡이 색상',
  thumbIdleHeight: '滑块静止时的高度|つまみ 静止時の 高さ|손잡이 대기 높이',
  thumbIdleWidth: '滑块静止时的宽度|つまみ 静止時の 幅|손잡이 대기 너비',
  thumbPadding: '滑块内边距|つまみ 内側の余白|손잡이 안쪽여백',
  tickColor: '刻度颜色|目盛り 色|눈금 색상',
  tickTopGap: '刻度上方间距|目盛り上の余白|눈금 위 여백',
  time: '时间|時刻|시간',
  tint: '组件强调色|アクセント色|강조 색상',
  tintedContentColor: '着色按钮内容颜色|着色ボタン コンテンツ 色|색상버튼 콘텐츠 색상',
  tintedSurface: '着色按钮表面|着色ボタン 表面|색상버튼 표면',
  title: '主标题|タイトル|제목',
  titleMode: '标题显示方式|タイトルの表示方法|제목 표시 방식',
  token: '关联的搜索令牌|関連する検索トークン|관련 검색 토큰',
  tokens: '已添加的搜索令牌|追加済みの検索トークン|추가한 검색 토큰',
  tone: '提示消息的视觉风格|通知の表示スタイル|알림 표시 스타일',
  totalWidth: '总宽度|全 幅|전체 너비',
  trackBorderColor: '轨道边框颜色|トラック 枠線 色|트랙 테두리 색상',
  trackColor: '轨道颜色|トラック 色|트랙 색상',
  trackHeight: '轨道高度|トラック 高さ|트랙 높이',
  trailing: '末尾内容|末尾のコンテンツ|끝부분 콘텐츠',
  trailingActions: '行尾滑动操作|行末のスワイプ操作|행 끝 쪽 밀기 동작',
  trailingContent: '末尾内容|末尾のコンテンツ|끝부분 콘텐츠',
  trailingIcon: '文本后的图标|文字の後のアイコン|텍스트 뒤 아이콘',
  trailingLabel: '末尾附加标签|末尾の補足ラベル|끝부분 보조 레이블',
  trigger: '打开弹层的控件|ポップアップを開く要素|팝업을 여는 요소',
  triggerRole: '触发按钮角色|起動ボタンの役割|실행 버튼 역할',
  triggerSize: '触发按钮尺寸|起動ボタンのサイズ|실행 버튼 크기',
  triggerStyle: '触发按钮样式|起動ボタンのスタイル|실행 버튼 스타일',
  triggerSurfaceColor: '触发按钮表面颜色|起動ボタン 表面 色|실행버튼 표면 색상',
  uncheckedTrackColor: '关闭时的轨道颜色|オフ時の トラック 色|꺼짐 트랙 색상',
  unionId: '允许融合的分组标识|結合するグループの識別子|병합 그룹 식별자',
  unselectedContentColor: '未选中项内容颜色|非選択項目 コンテンツ 色|미선택항목 콘텐츠 색상',
  value: '当前显示的值|現在の表示値|현재 표시 값',
  valueRange: '允许的取值范围|値の許容範囲|허용 값 범위',
  valueText: '标签旁的值文本|ラベル横の値|레이블 옆 값 텍스트',
  variant: '玻璃渲染模式|ガラスの描画方式|유리 렌더링 방식',
  velocityHorizontalFactor: '速度对水平形变的影响|速度による横変形の係数|속도에 따른 가로 변형 계수',
  velocityStretchFactor: '速度对拉伸的影响|速度による伸びの係数|속도에 따른 늘어남 계수',
  velocityVerticalFactor: '速度对垂直形变的影响|速度による縦変形の係数|속도에 따른 세로 변형 계수',
  visible: '是否显示组件|表示の有無|표시 여부',
  weight: '列宽分配权重|列幅の配分比率|열 너비 배분 비율',
  wheelItemHeight: '滚轮条目高度|ホイール 項目 高さ|휠 항목 높이',
  wheelVisibleCount: '滚轮可见行数|ホイールの表示行数|휠에 표시할 행 수',
  width: '宽度|幅|너비',
  wraps: '到达边界时是否循环|端で反対側に戻るか|경계에서 순환 여부',
  x: '指针横坐标|ポインターの横座標|포인터 가로 좌표',
  year: '年份|年|연도',
  controlSize: '默认控件尺寸|既定のコントロールサイズ|기본 컨트롤 크기',
  controlThumb: '控件滑块填充色|コントロールつまみ色|컨트롤 손잡이 색상',
  controlTrack: '控件轨道背景色|コントロールトラック色|컨트롤 트랙 색상',
  controlTrackBorder: '控件轨道边框色|コントロールトラック枠線色|컨트롤 트랙 테두리 색상',
  fontFamily: '默认字体族|既定のフォントファミリー|기본 글꼴 패밀리',
  glassBorder: '玻璃表面描边颜色|ガラス枠線色|유리 테두리 색상',
  glassClearSurface: '高透明玻璃表面颜色|クリアガラス表面色|클리어 유리 표면 색상',
  glassHighlight: '玻璃边缘高光颜色|ガラスハイライト色|유리 하이라이트 색상',
  glassOpticsOverride: '全局玻璃光学参数覆盖|ガラス光学パラメータ上書き|전역 유리 광학 설정 재정의',
  glassProminentSurface: '强调玻璃表面颜色|強調ガラス表面色|강조 유리 표면 색상',
  glassSolidFallback: '纯色模式或减弱透明度时的兜底色|単色・透明度低減時の代替色|단색·투명도 축소 시 대체 색상',
  increaseContrast: '是否增强对比度|コントラストを高めるか|대비를 높일지 여부',
  initialScale: '静止初始缩放比例|静止時の初期倍率|대기 시 초기 배율',
  initialColor: '打开时默认选中的颜色|表示時の初期色|열릴 때 기본 선택 색상',
  initialDate: '打开时默认选中的日期|表示時の初期日付|열릴 때 기본 선택 날짜',
  initialTime: '打开时默认选中的时间|表示時の初期時刻|열릴 때 기본 선택 시간',
  itemHeight: '滚轮单个条目的高度|ホイール各項目の高さ|휠 각 항목의 높이',
  initialValue: '动画初始值|アニメーション初期値|애니메이션 초기 값',
  initialValueRange: '初始允许取值范围|初期許容範囲|초기 허용 값 범위',
  onAnimationSettled: '弹簧动画稳定后的回调|スプリング終了時のコールバック|스프링 애니메이션 종료 콜백',
  onDrag: '拖动更新回调|ドラッグ更新コールバック|드래그 업데이트 콜백',
  onDragStarted: '拖动开始回调|ドラッグ開始コールバック|드래그 시작 콜백',
  onDragStopped: '拖动结束回调|ドラッグ終了コールバック|드래그 종료 콜백',
  onGlass: '玻璃表面上的主内容颜色|ガラス上の主コンテンツ色|유리 표면 위 기본 콘텐츠 색상',
  onGlassSecondary: '玻璃表面上的次要内容颜色|ガラス上の副コンテンツ色|유리 표면 위 보조 콘텐츠 색상',
  onProminent: '强调表面上的内容颜色|強調表面上のコンテンツ色|강조 표면 위 콘텐츠 색상',
  onSensoryFeedback: '触感反馈回调|触覚フィードバックコールバック|촉각 피드백 콜백',
  pressedScaleX: '按下时的水平缩放比例|押下時の横倍率|누름 시 가로 배율',
  pressedScaleY: '按下时的垂直缩放比例|押下時の縦倍率|누름 시 세로 배율',
  reduceTransparency: '是否降低透明度并使用实色表面|透明度を下げて不透明表示にするか|투명도를 줄이고 불투명하게 표시할지 여부',
  renderQuality: '渲染质量预设（流体/磨砂/纯色）|描画品質プリセット（リキッド/すりガラス/単色）|렌더링 품질 프리셋(리퀴드/반투명/단색)',
  success: '成功状态语义色|成功状態のセマンティック色|성공 상태 시맨틱 색상',
  surface: '要显示的浮层描述符|表示するサーフェス定義|표시할 서피스 정의',
  visibilityThreshold: '判定动画收敛的最小阈值|収束判定の最小しきい値|수렴 판정 최소 임계값',
  visibleCount: '滚轮可见行数|ホイールの表示行数|휠에 표시할 행 수',
  zIndex: '图层绘制顺序|重なり順|그리기 순서',
};

const localizedFrHe = {
  "onPaste": [
    "Exécuté lorsque l’utilisateur active Coller.",
    "מופעל כאשר המשתמש מבצע הדבקה."
  ],
  "onIncrement": [
    "Exécuté lorsque l’utilisateur augmente la valeur.",
    "מופעל כאשר המשתמש מגדיל את הערך."
  ],
  "onDecrement": [
    "Exécuté lorsque l’utilisateur diminue la valeur.",
    "מופעל כאשר המשתמש מקטין את הערך."
  ],
  "smoothnessScale": [
    "Ajuste la douceur du pont entre les formes.",
    "קובע את חלקות הגשר בין הצורות."
  ],
  "maxPullOffsetDp": [
    "Limite la distance de suivi au glisser (en dp).",
    "מגביל את מרחק המשיכה בגרירה (ב-dp)."
  ],
  "maxStretchRatio": [
    "Plafonne la déformation par rapport à la taille initiale.",
    "מגביל את המתיחה ביחס לגודל המקורי."
  ],
  "initialEvents": [
    "Gestionnaires d’événements enregistrés à la création de l’état.",
    "מטפלי אירועים הנרשמים בעת יצירת המצב."
  ],
  "refractionAmount": [
    "Intensité de distorsion de l’arrière-plan par le verre.",
    "עוצמת עיוות הרקע דרך הזכוכית."
  ],
  "refractionHeight": [
    "Profondeur du bord réfractif du verre.",
    "עומק שפת השבירה של הזכוכית."
  ],
  "blurRadius": [
    "Rayon de flou appliqué à l’arrière-plan.",
    "רדיוס הטשטוש של הרקע."
  ],
  "shadowOffsetY": [
    "Décalage vertical de l’ombre.",
    "היסט אנכי של הצל."
  ],
  "indicatorShadowOffsetY": [
    "Décalage vertical de l’ombre de l’indicateur.",
    "היסט אנכי של צל המחוון."
  ],
  "activeTrackScaleY": [
    "Échelle verticale de la piste active.",
    "קנה מידה אנכי של המסילה הפעילה."
  ],
  "platterActiveScaleX": [
    "Échelle horizontale du plateau actif.",
    "קנה מידה אופקי של המשטח הפעיל."
  ],
  "platterActiveScaleY": [
    "Échelle verticale du plateau actif.",
    "קנה מידה אנכי של המשטח הפעיל."
  ],
  "date": [
    "Date actuellement sélectionnée.",
    "התאריך שנבחר כעת."
  ],
  "onDateChange": [
    "Reçoit la nouvelle date sélectionnée.",
    "מקבל את התאריך החדש בעת בחירה."
  ],
  "time": [
    "Heure affichée lorsque la sélection d’heure est activée.",
    "השעה המוצגת כאשר בחירת שעה פעילה."
  ],
  "onTimeChange": [
    "Reçoit les changements d’heure ou de minute.",
    "מקבל שינויים בשעה או בדקות."
  ],
  "modifier": [
    "Contrôle la mise en page, l’apparence et les interactions.",
    "שולט בפריסה, במראה ובקלט."
  ],
  "label": [
    "Libellé affiché avec le contrôle.",
    "תווית המוצגת לצד הפקד."
  ],
  "style": [
    "Sélectionne le style d’affichage du contrôle.",
    "בוחר את סגנון התצוגה של הפקד."
  ],
  "components": [
    "Affiche la date, l’heure ou les deux.",
    "מציג תאריך, שעה או את שניהם."
  ],
  "popoverEdge": [
    "Côté préféré du déclencheur pour la fenêtre contextuelle.",
    "הצד המועדף לפתיחת החלונית הקופצת."
  ],
  "popoverOffset": [
    "Décalage de la fenêtre contextuelle par rapport à son ancre.",
    "היסט החלונית הקופצת ביחס לעוגן."
  ],
  "autoFlip": [
    "Autorise le retournement si l’espace est insuffisant.",
    "מאפשר היפוך לצד הנגדי כשאין מספיק מקום."
  ],
  "backdrop": [
    "Arrière-plan échantillonné pour les effets de verre.",
    "הרקע שנדגם עבור אפקטי הזכוכית."
  ],
  "surfaceStyle": [
    "Remplace l’apparence par défaut de la surface en verre.",
    "עוקף את מראה משטח הזכוכית כברירת מחדל."
  ],
  "year": [
    "Année calendaire.",
    "שנה קלנדרית."
  ],
  "month": [
    "Numéro du mois (1 à 12).",
    "מספר החודש (1 עד 12)."
  ],
  "day": [
    "Jour du mois (à partir de 1).",
    "יום בחודש (החל מ-1)."
  ],
  "delta": [
    "Nombre de mois à avancer ou reculer.",
    "מספר חודשים להתקדמות או חזרה."
  ],
  "hour": [
    "Heure au format 24 heures.",
    "שעה בפורמט 24 שעות."
  ],
  "minute": [
    "Minutes de l’heure.",
    "דקות בשעה."
  ],
  "visible": [
    "Contrôle l’affichage du composant.",
    "שולט בהצגת הרכיב."
  ],
  "onDismissRequest": [
    "Gère la demande de fermeture.",
    "מטפל בבקשה לסגירת הרכיב."
  ],
  "title": [
    "Titre principal ou libellé de l’élément.",
    "כותרת ראשית או תווית הפריט."
  ],
  "message": [
    "Message présenté à l’utilisateur.",
    "הודעה המוצגת למשתמש."
  ],
  "icon": [
    "Icône affichée avec le contenu.",
    "סמל המוצג לצד התוכן."
  ],
  "actions": [
    "Actions disponibles pour l’utilisateur.",
    "פעולות הזמינות למשתמש."
  ],
  "tint": [
    "Couleur d’accentuation appliquée au contrôle.",
    "צבע הדגשה המוחל על הפקד."
  ],
  "role": [
    "Rôle sémantique utilisé pour styliser l’action.",
    "תפקיד סמנטי לעיצוב הפעולה."
  ],
  "prominent": [
    "Met en avant l’action principale.",
    "מדגיש את הפעולה הראשית."
  ],
  "onClick": [
    "Exécuté lors du clic sur l’élément.",
    "מופעל בעת לחיצה על הפריט."
  ],
  "isDark": [
    "Sélectionne les valeurs par défaut du thème sombre ou clair.",
    "בוחר ברירות מחדל למצב כהה או בהיר."
  ],
  "count": [
    "Nombre affiché dans le badge.",
    "המספר המוצג בתג."
  ],
  "text": [
    "Texte affiché par le composant.",
    "הטקסט המוצג ברכיב."
  ],
  "maxCount": [
    "Nombre maximal affiché avant le suffixe de dépassement.",
    "המספר המרבי המוצג לפני סימון גלישה."
  ],
  "enabled": [
    "Autorise l’interaction utilisateur lorsqu’il vaut true.",
    "מאפשר אינטראקציה כאשר הערך הוא true."
  ],
  "size": [
    "Sélectionne la taille du contrôle.",
    "בוחר את גודל הפקד."
  ],
  "borderShape": [
    "Forme géométrique de la bordure du bouton.",
    "צורת המסגרת של הכפתור."
  ],
  "repeatBehavior": [
    "Active la répétition automatique lors d’un appui maintenu.",
    "מפעיל חזרה אוטומטית בלחיצה ממושכת."
  ],
  "shape": [
    "Définit le contour de la surface.",
    "מגדיר את קו המתאר של המשטח."
  ],
  "shapes": [
    "Définit les contours du conteneur et de l’indicateur.",
    "מגדיר את צורות המכל והמחוון."
  ],
  "colors": [
    "Palette de couleurs des différents états visuels.",
    "ערכת הצבעים למצבים החזותיים השונים."
  ],
  "dimensions": [
    "Tailles, espacements et marges internes.",
    "מידות, ריווחים ושוליים פנימיים."
  ],
  "optics": [
    "Paramètres optiques et d’éclairage du verre.",
    "הגדרות אופטיקה ותאורה של הזכוכית."
  ],
  "physics": [
    "Paramètres de mouvement et de ressort.",
    "הגדרות תנועה וקפיץ."
  ],
  "content": [
    "Contenu composable affiché dans le composant.",
    "תוכן Composable המוצג בתוך הרכיב."
  ],
  "cornerRadius": [
    "Rayon d’arrondi des coins.",
    "רדיוס עיגול הפינות."
  ],
  "glassSurface": [
    "Style de verre pour le bouton standard.",
    "סגנון זכוכית לכפתור רגיל."
  ],
  "prominentSurface": [
    "Style de surface pour les actions mises en avant.",
    "סגנון משטח לפעולות מודגשות."
  ],
  "secondarySurface": [
    "Style de surface pour les actions secondaires.",
    "סגנון משטח לפעולות משניות."
  ],
  "clearSurface": [
    "Style de surface pour les boutons transparents.",
    "סגנון משטח לכפתורים שקופים."
  ],
  "tintedSurface": [
    "Style de surface pour les boutons teintés.",
    "סגנון משטח לכפתורים צבועים."
  ],
  "contentPadding": [
    "Marge interne autour du contenu.",
    "ריפוד פנימי סביב התוכן."
  ],
  "spacing": [
    "Espacement entre éléments adjacents.",
    "מרווח בין רכיבים סמוכים."
  ],
  "dragDeformationEnabled": [
    "Autorise la déformation de la forme au glisser.",
    "מאפשר עיוות צורה בעת גרירה."
  ],
  "deformationFactor": [
    "Intensité de déformation lors de l’interaction.",
    "מקדם העיוות בזמן אינטראקציה."
  ],
  "glowFactor": [
    "Intensité de la lueur.",
    "עוצמת הזוהר."
  ],
  "selected": [
    "Indique si l’élément est sélectionné.",
    "מסמן אם הפריט נבחר."
  ],
  "leadingContent": [
    "Contenu placé au début.",
    "תוכן בתחילת השורה."
  ],
  "trailingContent": [
    "Contenu placé à la fin.",
    "תוכן בסוף השורה."
  ],
  "selectedColor": [
    "Couleur actuellement sélectionnée.",
    "הצבע הנבחר כעת."
  ],
  "onColorChange": [
    "Reçoit la nouvelle couleur sélectionnée.",
    "מקבל את הצבע החדש שנבחר."
  ],
  "supportsAlpha": [
    "Active le réglage de l’opacité.",
    "מאפשר התאמת שקיפות."
  ],
  "presets": [
    "Couleurs prédéfinies pour sélection rapide.",
    "צבעים מוגדרים מראש לבחירה מהירה."
  ],
  "cancelTitle": [
    "Texte du bouton d’annulation.",
    "טקסט כפתור הביטול."
  ],
  "description": [
    "Texte explicatif sous le titre.",
    "תיאור משני מתחת לכותרת."
  ],
  "actionTitle": [
    "Libellé de l’action optionnelle.",
    "תווית כפתור הפעולה האופציונלי."
  ],
  "onAction": [
    "Exécuté lors de l’activation de l’action.",
    "מופעל בעת הפעלת הפעולה."
  ],
  "header": [
    "Contenu affiché au-dessus des éléments.",
    "תוכן עליון מעל הפריטים."
  ],
  "footer": [
    "Contenu affiché sous les éléments.",
    "תוכן תחתון מתחת לפריטים."
  ],
  "popupOffset": [
    "Décalage du menu par rapport à son ancre.",
    "היסט החלונית ביחס לעוגן."
  ],
  "subtitle": [
    "Texte secondaire sous le titre.",
    "כותרת משנה מתחת לכותרת."
  ],
  "leadingIcon": [
    "Icône avant le texte.",
    "סמל לפני הטקסט."
  ],
  "trailingIcon": [
    "Icône après le texte.",
    "סמל אחרי הטקסט."
  ],
  "expanded": [
    "Indique si le contenu est déplié.",
    "קובע אם התוכן פתוח."
  ],
  "onExpandedChange": [
    "Reçoit l’état déplié ou replié demandé.",
    "מקבל את מצב הפתיחה או הסגירה המבוקש."
  ],
  "leading": [
    "Contenu au début de la ligne.",
    "תוכן בתחילת השורה."
  ],
  "trailing": [
    "Contenu à la fin de la ligne.",
    "תוכן בסוף השורה."
  ],
  "isEditing": [
    "Indique si le mode édition est actif.",
    "מציין אם מצב העריכה פעיל."
  ],
  "onToggle": [
    "Demande le basculement entre édition et lecture.",
    "מבקש מעבר בין עריכה לתצוגה."
  ],
  "items": [
    "Entrées affichées dans l’ordre.",
    "רשימת הפריטים המוצגים לפי סדר."
  ],
  "titleMode": [
    "Contrôle le mode d’affichage du titre.",
    "קובע את אופן הצגת הכותרת."
  ],
  "id": [
    "Identifiant unique de l’élément.",
    "מזהה ייחודי של הפריט."
  ],
  "destructive": [
    "Marque une action destructive.",
    "מסמן פעולה הרסנית."
  ],
  "badgeCount": [
    "Nombre affiché dans le badge de l’élément.",
    "מספר המוצג בתג הפריט."
  ],
  "value": [
    "Valeur actuelle affichée par le contrôle.",
    "הערך הנוכחי המוצג בפקד."
  ],
  "valueRange": [
    "Bornes minimale et maximale autorisées.",
    "טווח הערכים המותר."
  ],
  "gradientColors": [
    "Couleurs ordonnées du dégradé.",
    "צבעי מעבר הצבע לפי סדר."
  ],
  "inGlassPlatter": [
    "Enveloppe le contrôle dans un plateau de verre.",
    "עוטף את הפקד בתוך משטח זכוכית."
  ],
  "currentValueLabel": [
    "Affiche la valeur courante.",
    "מציג את תווית הערך הנוכחי."
  ],
  "minimumValueLabel": [
    "Libellé de la borne minimale.",
    "תווית הערך המינימלי."
  ],
  "maximumValueLabel": [
    "Libellé de la borne maximale.",
    "תווית הערך המקסימלי."
  ],
  "accessibility": [
    "Paramètres d’accessibilité de la surface.",
    "הגדרות נגישות למשטח."
  ],
  "contentAlignment": [
    "Alignement du contenu dans le conteneur.",
    "יישור התוכן בתוך המכל."
  ],
  "scaleObserver": [
    "Observe les variations d’échelle rendue.",
    "מאזין לשינויים בקנה המידה."
  ],
  "overlayModifier": [
    "Modificateur appliqué à la couche de superposition.",
    "Modifier המוחל על שכבת העל."
  ],
  "surfaceModifier": [
    "Modificateur appliqué à la couche de surface.",
    "Modifier המוחל על שכבת המשטח."
  ],
  "isolateBackdrop": [
    "Isole l’échantillonnage d’arrière-plan des surfaces voisines.",
    "מפריד את דגימת הרקע ממשטחים סמוכים."
  ],
  "onMetaballManagedChanged": [
    "Signale un changement de gestion métaballe.",
    "מדווח על שינוי בניהול המטאבול."
  ],
  "isMetaballManaged": [
    "Indique si le conteneur métaballe gère cette surface.",
    "מציין אם מכל המטאבול מנהל משטח זה."
  ],
  "drawShadow": [
    "Active le dessin de l’ombre portée.",
    "מפעיל ציור צל חיצוני."
  ],
  "variant": [
    "Variante de rendu du verre.",
    "גרסת עיבוד הזכוכית."
  ],
  "interactive": [
    "Active les réponses visuelles à l’interaction.",
    "מפעיל תגובות חזותיות לאינטראקציה."
  ],
  "dimmingScrim": [
    "Voile d’assombrissement de l’arrière-plan.",
    "שכבת הצללה להכהיית הרקע."
  ],
  "solidFallbackColor": [
    "Couleur opaque de repli si le verre est indisponible.",
    "צבע מילוי אטום כאשר זכוכית אינה זמינה."
  ],
  "depthEffect": [
    "Intensité de l’effet de profondeur du verre.",
    "שולט בעומק האופטי של הזכוכית."
  ],
  "chromaticAberration": [
    "Séparation chromatique sur les bords réfractés.",
    "סטייה כרומטית בשולי השבירה."
  ],
  "adaptiveLuminance": [
    "Adapte la luminosité à l’arrière-plan échantillonné.",
    "מתאים בהירות לפי הרקע שנדגם."
  ],
  "onOpen": [
    "Gère l’ouverture du lien.",
    "מטפל בפתיחת הקישור."
  ],
  "rows": [
    "Données affichées sous forme de lignes.",
    "נתוני השורות המוצגות."
  ],
  "centerRows": [
    "Centre le contenu des lignes.",
    "ממרכז את תוכן השורות."
  ],
  "innerHeader": [
    "En-tête interne de la liste.",
    "כותרת פנימית בתוך הרשימה."
  ],
  "valueText": [
    "Valeur secondaire affichée à côté du libellé.",
    "טקסט ערך משני לצד התווית."
  ],
  "showChevron": [
    "Affiche un chevron de navigation.",
    "מציג חץ ניווט."
  ],
  "leadingActions": [
    "Actions révélées par balayage au début de la ligne.",
    "פעולות החלקה בתחילת השורה."
  ],
  "trailingActions": [
    "Actions révélées par balayage à la fin de la ligne.",
    "פעולות החלקה בסוף השורה."
  ],
  "menuOrder": [
    "Ordre d’affichage des entrées du menu.",
    "סדר הפריטים בתפריט."
  ],
  "dismissBehavior": [
    "Contrôle quand le menu se ferme.",
    "קובע מתי התפריט נסגר."
  ],
  "primaryAction": [
    "Action déclenchée par un clic direct.",
    "פעולה המופעלת בלחיצה ישירה."
  ],
  "triggerStyle": [
    "Style du bouton déclencheur.",
    "סגנון כפתור הטריגר."
  ],
  "triggerSize": [
    "Taille du bouton déclencheur.",
    "גודל כפתור הטריגר."
  ],
  "triggerRole": [
    "Rôle sémantique du bouton déclencheur.",
    "תפקיד סמנטי של כפתור הטריגר."
  ],
  "morphFromTrigger": [
    "Anime l’ouverture par morphing depuis le déclencheur.",
    "מנפיש פתיחה במורפינג מכפתור הטריגר."
  ],
  "anchor": [
    "Point d’ancrage de la fenêtre contextuelle.",
    "נקודת העיגון למיקום החלונית."
  ],
  "trigger": [
    "Contenu qui ouvre la fenêtre contextuelle.",
    "התוכן הפותח את החלונית."
  ],
  "flowProgress": [
    "Progression de la transition du menu.",
    "התקדמות מעבר התפריט."
  ],
  "trailingLabel": [
    "Libellé complémentaire en fin d’élément.",
    "תווית נוספת בסוף הפריט."
  ],
  "sectionHeader": [
    "Titre d’un groupe d’éléments.",
    "כותרת לקבוצת פריטים."
  ],
  "subItems": [
    "Entrées du sous-menu imbriqué.",
    "פריטי תת-התפריט."
  ],
  "dismissOnClick": [
    "Ferme le menu après activation.",
    "סוגר את התפריט לאחר לחיצה."
  ],
  "originX": [
    "Pivot horizontal de la transition.",
    "ציר אופקי לנקודת ההנפשה."
  ],
  "originY": [
    "Pivot vertical de la transition.",
    "ציר אנכי לנקודת ההנפשה."
  ],
  "state": [
    "État conservé entre les recompositions.",
    "מצב הנשמר בין הרכבות מחדש."
  ],
  "key": [
    "Identifiant stable de la forme.",
    "מזהה יציב לצורה."
  ],
  "unionId": [
    "Regroupe les formes pouvant fusionner.",
    "מזהה קבוצה לצורות שיכולות להתמזג."
  ],
  "zIndex": [
    "Ordre d’empilement du dessin.",
    "סדר ציור השכבות."
  ],
  "offset": [
    "Décalage par rapport à la position de mise en page.",
    "היסט ביחס למיקום הפריסה."
  ],
  "scale": [
    "Facteur d’échelle de la forme.",
    "קנה מידה של הצורה."
  ],
  "alpha": [
    "Opacité de transparent à opaque.",
    "שקיפות מ-0 עד 1."
  ],
  "animationScope": [
    "Portée de coroutine pour les animations.",
    "CoroutineScope להרצת אנימציות."
  ],
  "keyA": [
    "Identifiant de la première forme de la paire.",
    "מזהה הצורה הראשונה בזוג."
  ],
  "keyB": [
    "Identifiant de la seconde forme de la paire.",
    "מזהה הצורה השנייה בזוג."
  ],
  "events": [
    "Gestionnaires des événements de fusion et séparation.",
    "מטפלי אירועי מיזוג והפרדה."
  ],
  "highlightAngleDegrees": [
    "Direction du reflet spéculaire en degrés.",
    "זווית ההברקה במעלות."
  ],
  "highlightFalloff": [
    "Rapidité d’atténuation du reflet.",
    "קצב דעיכת ההברקה."
  ],
  "bridgeStrength": [
    "Force du pont de fusion entre formes proches.",
    "עוצמת הגשר בין צורות סמוכות."
  ],
  "overlapDamping": [
    "Amortit la déformation lors du chevauchement.",
    "מרסן עיוות בזמן חפיפה."
  ],
  "mergeEventThreshold": [
    "Seuil déclenchant l’événement de fusion.",
    "סף לדיווח על אירוע מיזוג."
  ],
  "velocityStretchFactor": [
    "Étirement proportionnel à la vitesse.",
    "מקדם מתיחה לפי מהירות."
  ],
  "maxVelocityStretch": [
    "Plafonne l’étirement dû au mouvement.",
    "מגביל את המתיחה המרבית בתנועה."
  ],
  "onMerged": [
    "Appelé lorsque deux formes fusionnent.",
    "מדווח כאשר שתי צורות מתמזגות."
  ],
  "onSeparated": [
    "Appelé lorsque deux formes se séparent.",
    "מדווח כאשר שתי צורות נפרדות."
  ],
  "sidebarItems": [
    "Entrées de la barre latérale de navigation.",
    "פריטי סרגל הצד."
  ],
  "selectedId": [
    "Identifiant de l’élément sélectionné.",
    "מזהה הפריט הנבחר כעת."
  ],
  "onSelect": [
    "Reçoit l’identifiant de l’élément choisi.",
    "מקבל את מזהה הפריט שנבחר."
  ],
  "sidebarHeader": [
    "Contenu en haut de la barre latérale.",
    "תוכן עליון בסרגל הצד."
  ],
  "sidebarFooter": [
    "Contenu en bas de la barre latérale.",
    "תוכן תחתון בסרגל הצד."
  ],
  "initialSidebarVisible": [
    "Visibilité initiale de la barre latérale.",
    "האם להציג את סרגל הצד בפתיחה."
  ],
  "detail": [
    "Contenu composable du volet de détail.",
    "תוכן Composable של חלונית הפרטים."
  ],
  "titleDisplayMode": [
    "Mode d’affichage du titre (Inline ou Large).",
    "מצב תצוגת הכותרת (Inline או Large)."
  ],
  "selectedIndices": [
    "Ensemble des indices de lignes sélectionnées.",
    "קבוצת האינדקסים של השורות הנבחרות."
  ],
  "onSelectedIndicesChange": [
    "Appelé lorsque la sélection de lignes change.",
    "מופעל בעת שינוי קבוצת השורות הנבחרות."
  ],
  "onSelectionChange": [
    "Appelé lorsque la sélection change.",
    "מופעל בעת שינוי הבחירה."
  ],
  "total": [
    "Valeur totale cible pour calculer la progression (1f par défaut).",
    "ערך יעד כולל לחישוב ההתקדמות (ברירת מחדל 1f)."
  ],
  "section": [
    "Regroupe les entrées sous un titre de section.",
    "מקבץ פריטים תחת כותרת מקטע."
  ],
  "badge": [
    "Badge complémentaire affiché à côté de l’élément.",
    "תג משלים לצד הפריט."
  ],
  "pageCount": [
    "Nombre total de pages.",
    "מספר העמודים הכולל."
  ],
  "currentPage": [
    "Indice de la page actuellement visible.",
    "אינדקס העמוד המוצג כעת."
  ],
  "onPageSelected": [
    "Reçoit l’indice de page demandé.",
    "מקבל את אינדקס העמוד המבוקש."
  ],
  "selectedIndex": [
    "Indice de l’élément sélectionné.",
    "אינדקס הפריט הנבחר."
  ],
  "onSelectedIndexChange": [
    "Reçoit le nouvel indice sélectionné.",
    "מקבל את האינדקס החדש שנבחר."
  ],
  "itemLabel": [
    "Convertit chaque entrée en libellé affiché.",
    "ממיר כל פריט לתווית תצוגה."
  ],
  "wheelVisibleCount": [
    "Nombre de lignes visibles dans la roue.",
    "מספר השורות הגלויות בגלגל."
  ],
  "solidSurface": [
    "Utilise un remplissage de conteneur opaque.",
    "משתמש ברקע אטום למכל."
  ],
  "onSegmentCrossed": [
    "Appelé lors du passage sur un autre segment.",
    "מדווח על מעבר למקטע אחר בגרירה."
  ],
  "itemContent": [
    "Affiche le contenu d’un élément individuel.",
    "מציג את התוכן של פריט בודד."
  ],
  "platterBlur": [
    "Flou d’arrière-plan du conteneur de verre.",
    "עוצמת טשטוש הרקע של משטח הזכוכית."
  ],
  "containerShape": [
    "Contour du conteneur externe.",
    "צורת קו המתאר של המכל החיצוני."
  ],
  "indicatorShape": [
    "Contour de l’indicateur de sélection.",
    "צורת מחוון הבחירה."
  ],
  "edge": [
    "Côté préféré pour la fenêtre contextuelle.",
    "הצד המועדף לפתיחת החלונית."
  ],
  "horizontalAlignment": [
    "Alignement horizontal par rapport au déclencheur.",
    "יישור אופקי ביחס לטריגר."
  ],
  "alignment": [
    "Alignement par rapport à l’ancre.",
    "יישור ביחס לעוגן."
  ],
  "colorScheme": [
    "Palette de couleurs du thème.",
    "ערכת צבעי התמה."
  ],
  "progress": [
    "Fraction d’avancement (0f..1f ou null).",
    "חלק ההתקדמות שהושלם (0f..1f או null)."
  ],
  "pullProgress": [
    "Progression du geste tirer-pour-actualiser.",
    "התקדמות המשיכה לרענון."
  ],
  "isRefreshing": [
    "Affiche l’animation d’actualisation en cours.",
    "מציג את אנימציית הרענון הפעילה."
  ],
  "query": [
    "Texte de recherche actuel.",
    "טקסט החיפוש הנוכחי."
  ],
  "onQueryChange": [
    "Reçoit le texte de recherche modifié.",
    "מקבל את טקסט החיפוש המעודכן."
  ],
  "placeholder": [
    "Texte indicatif lorsque le champ est vide.",
    "טקסט מציין מקום כשהשדה ריק."
  ],
  "isPresented": [
    "Contrôle si la vue est présentée.",
    "שולט בהצגת הרכיב."
  ],
  "onPresentedChange": [
    "Reçoit le nouvel état de présentation demandé.",
    "מקבל את מצב התצוגה המבוקש."
  ],
  "showCancelButton": [
    "Affiche le bouton d’annulation.",
    "מציג כפתור ביטול."
  ],
  "cancelText": [
    "Libellé du bouton d’annulation.",
    "טקסט כפתור הביטול."
  ],
  "cancelPosition": [
    "Position du bouton d’annulation (End ou Start).",
    "מיקום כפתור הביטול (End או Start)."
  ],
  "tokens": [
    "Termes de recherche affichés en jetons.",
    "אסימוני חיפוש פעילים."
  ],
  "onTokenRemove": [
    "Gère la suppression d’un jeton de recherche.",
    "מטפל בהסרת אסימון חיפוש."
  ],
  "scopes": [
    "Catégories de recherche disponibles.",
    "תחומי החיפוש הזמינים."
  ],
  "selectedScopeIndex": [
    "Indice de la catégorie de recherche active.",
    "אינדקס תחום החיפוש הנבחר."
  ],
  "onScopeSelected": [
    "Reçoit la catégorie de recherche choisie.",
    "מקבל את תחום החיפוש שנבחר."
  ],
  "scopeActivation": [
    "Détermine quand la barre de portées apparaît.",
    "קובע מתי מוצג סרגל התחומים."
  ],
  "suggestions": [
    "Suggestions d’autocomplétion proposées.",
    "רשימת הצעות ההשלמה."
  ],
  "onSuggestionSelected": [
    "Gère la sélection d’une suggestion.",
    "מטפל בבחירת הצעת חיפוש."
  ],
  "onVoiceClick": [
    "Démarre la saisie vocale.",
    "מפעיל את פעולת הקלט הקולי."
  ],
  "onSubmit": [
    "Gère la validation de la recherche.",
    "מטפל בשליחת החיפוש."
  ],
  "onFocusChanged": [
    "Signale le gain ou la perte de focus.",
    "מדווח על קבלת או איבוד מיקוד."
  ],
  "onCancel": [
    "Gère l’annulation de la recherche.",
    "מטפל בביטול החיפוש."
  ],
  "completionText": [
    "Texte utilisé pour compléter la requête.",
    "טקסט להשלמת שאילתת החיפוש."
  ],
  "token": [
    "Jeton associé à la suggestion.",
    "אסימון המשויך להצעה."
  ],
  "onValueChange": [
    "Reçoit la nouvelle valeur proposée.",
    "מקבל את הערך החדש המוצע."
  ],
  "errorText": [
    "Message d’erreur de validation affiché sous le champ.",
    "הודעת שגיאת אימות המוצגת לצד השדה."
  ],
  "allowRevealToggle": [
    "Autorise l’affichage temporaire du mot de passe.",
    "מאפשר הצגה זמנית של הסיסמה."
  ],
  "revealToggle": [
    "Slot composable personnalisé remplaçant le bouton Afficher/Masquer.",
    "חריץ Composable מותאם המחליף את כפתור ההצגה/הסתרה."
  ],
  "tabLabel": [
    "Slot composable pour chaque onglet du sélecteur de couleur (Grille, Spectre, Curseurs).",
    "חריץ Composable לתווית כל לשונית בבורר הצבעים (רשת, ספקטרום, מחוונים)."
  ],
  "channelLabel": [
    "Slot composable pour les libellés des canaux couleur (Luminosité, R, G, B, A).",
    "חריץ Composable לתוויות ערוצי הצבע (בהירות, R, G, B, A)."
  ],
  "confirmContent": [
    "Slot composable remplaçant le texte du bouton de confirmation.",
    "חריץ Composable המחליף את תוכן כפתור האישור."
  ],
  "monthYearHeader": [
    "Slot composable affichant l’en-tête mois et année du calendrier.",
    "חריץ Composable לכותרת החודש והשנה בלוח השנה."
  ],
  "weekdayHeader": [
    "Slot composable pour chaque en-tête de jour de la semaine (0 = dimanche .. 6 = samedi).",
    "חריץ Composable לכותרת כל יום בשבוע (0 = ראשון .. 6 = שבת)."
  ],
  "timeLabel": [
    "Slot composable remplaçant le libellé par défaut « Time ».",
    "חריץ Composable המחליף את התווית ברירת המחדל \"Time\"."
  ],
  "backButtonContent": [
    "Slot composable pour le bouton de retour des sous-menus.",
    "חריץ Composable לכפתור החזרה מתת-תפריט."
  ],
  "doneButtonContent": [
    "Slot composable remplaçant le bouton « Done » de l’en-tête du menu.",
    "חריץ Composable המחליף את כפתור הסגירה \"Done\" בראש התפריט."
  ],
  "cancelContent": [
    "Slot composable personnalisant le contenu du bouton Annuler (texte ou icône).",
    "חריץ Composable להתאמת תוכן כפתור הביטול (טקסט או סמל)."
  ],
  "suggestionTokenBadge": [
    "Slot composable remplaçant le badge « + Token » des suggestions.",
    "חריץ Composable המחליף את תג \"+ Token\" בהצעות החיפוש."
  ],
  "titleContent": [
    "Slot composable remplaçant le texte du titre par défaut.",
    "חריץ Composable המחליף את טקסט הכותרת כברירת מחדל."
  ],
  "descriptionContent": [
    "Slot composable remplaçant le texte de description par défaut.",
    "חריץ Composable המחליף את טקסט התיאור כברירת מחדל."
  ],
  "actionContent": [
    "Slot composable remplaçant le contenu du bouton d’action principal.",
    "חריץ Composable המחליף את תוכן כפתור הפעולה הראשי."
  ],
  "closeButtonContent": [
    "Slot composable remplaçant l’icône du bouton de fermeture.",
    "חריץ Composable המחליף את סמל כפתור הסגירה."
  ],
  "menuContent": [
    "Contenu déclaratif personnalisé du menu recevant le rappel dismiss.",
    "תוכן תפריט דקלרטיבי מותאם המקבל פונקציית dismiss לסגירה."
  ],
  "selectedItem": [
    "Valeur de l’élément actuellement sélectionné.",
    "ערך הפריט הנבחר כעת."
  ],
  "onSelectedItemChange": [
    "Appelé lorsqu’une nouvelle valeur est sélectionnée.",
    "מופעל כאשר נבחר ערך חדש."
  ],
  "supportsOpacity": [
    "Active le réglage de l’opacité (alpha).",
    "מאפשר כוונון אטימות (Alpha)."
  ],
  "detents": [
    "Ensemble des hauteurs d’accroche prises en charge au glisser.",
    "קבוצת נקודות הגובה הנתמכות בגרירת הגיליון."
  ],
  "onDetentChange": [
    "Appelé lorsque l’utilisateur glisse la feuille vers un autre cran.",
    "מופעל בעת גרירת הגיליון לנקודת גובה חדשה."
  ],
  "onItemSelected": [
    "Appelé lorsqu’un élément de la barre latérale est sélectionné.",
    "מופעל בעת בחירת פריט בסרגל הצד."
  ],
  "sidebar": [
    "Contenu composable de la colonne latérale.",
    "תוכן Composable של עמודת סרגל הצד."
  ],
  "onShare": [
    "Gère la demande de partage.",
    "מטפל בבקשת השיתוף."
  ],
  "detent": [
    "Hauteur de repos de la feuille.",
    "גובה המנוחה של הגיליון."
  ],
  "showDragIndicator": [
    "Affiche la poignée de glissement supérieure.",
    "מציג את ידית הגרירה העליונה."
  ],
  "steps": [
    "Nombre de crans intermédiaires (0 pour un curseur continu).",
    "מספר שנתות ביניים (0 לקלט רציף)."
  ],
  "onEditingChanged": [
    "Signale le début ou la fin de l’édition.",
    "מדווח על תחילת או סיום העריכה."
  ],
  "onValueChangeFinished": [
    "Exécuté une fois l’ajustement de la valeur terminé.",
    "מופעל לאחר סיום שינוי הערך."
  ],
  "onStepCrossed": [
    "Signale le franchissement d’un cran discret.",
    "מדווח על חציית שנתה בדידה."
  ],
  "onBoundaryReached": [
    "Signale l’atteinte d’une borne de plage.",
    "מדווח על הגעה לקצה הטווח."
  ],
  "tickTopGap": [
    "Espace au-dessus des graduations.",
    "מרווח מעל השנתות."
  ],
  "maxOverhang": [
    "Distance maximale de dépassement hors de la piste.",
    "מרחק גלישה מרבי מעבר לקצות המסילה."
  ],
  "velocityHorizontalFactor": [
    "Facteur de déformation horizontale lié à la vitesse.",
    "מקדם עיוות אופקי לפי מהירות."
  ],
  "velocityVerticalFactor": [
    "Facteur de déformation verticale lié à la vitesse.",
    "מקדם עיוות אנכי לפי מהירות."
  ],
  "step": [
    "Incrément ajouté ou soustrait à chaque action.",
    "הערך המתווסף או מופחת בכל צעד."
  ],
  "wraps": [
    "Revient à la borne opposée en fin de plage.",
    "חוזר לקצה הנגדי בהגעה לגבול."
  ],
  "autoRepeat": [
    "Répète l’action tant que le bouton reste maintenu.",
    "חוזר על הפעולה בלחיצה ממושכת."
  ],
  "initialRepeatDelayMs": [
    "Délai initial avant répétition (en ms).",
    "השהיה ראשונית לפני חזרה (במילישניות)."
  ],
  "repeatIntervalMs": [
    "Intervalle entre répétitions (en ms).",
    "מרווח בין חזרות (במילישניות)."
  ],
  "fastRepeatIntervalMs": [
    "Intervalle accéléré entre répétitions (en ms).",
    "מרווח מואץ בין חזרות (במילישניות)."
  ],
  "fastRepeatThreshold": [
    "Seuil d’accélération de la répétition.",
    "סף המעבר לחזרה מואצת."
  ],
  "buttonPhysics": [
    "Paramètres de mouvement des boutons du sélecteur pas à pas.",
    "הגדרות תנועה לכפתורי בורר הצעדים."
  ],
  "selectedTabIndex": [
    "Indice de l’onglet actif.",
    "אינדקס הלשונית הפעילה."
  ],
  "onTabSelected": [
    "Reçoit l’indice de l’onglet choisi.",
    "מקבל את אינדקס הלשונית שנבחרה."
  ],
  "inactiveItem": [
    "Contenu d’un onglet au repos.",
    "תצוגת לשונית במצב מנוחה."
  ],
  "activeItem": [
    "Contenu d’un onglet actif.",
    "תצוגת לשונית במצב פעיל."
  ],
  "barShape": [
    "Contour de la barre d’onglets.",
    "צורת קו המתאר של סרגל הלשוניות."
  ],
  "inactiveIndicatorShape": [
    "Contour de l’indicateur au repos.",
    "צורת המחוון במצב מנוחה."
  ],
  "activeIndicatorShape": [
    "Contour de l’indicateur pendant l’interaction.",
    "צורת המחוון בזמן אינטראקציה."
  ],
  "inactive": [
    "Contenu ou apparence au repos.",
    "תוכן או מראה במצב מנוחה."
  ],
  "active": [
    "Contenu ou apparence pendant l’interaction.",
    "תוכן או מראה במצב פעיל."
  ],
  "initialIndex": [
    "Onglet sélectionné à l’initialisation.",
    "אינדקס הלשונית הנבחרת באתחול."
  ],
  "tabsCount": [
    "Nombre total d’onglets.",
    "מספר הלשוניות הכולל."
  ],
  "newPhysics": [
    "Remplace les paramètres de mouvement.",
    "מחליף את הגדרות התנועה."
  ],
  "newEvents": [
    "Remplace les gestionnaires d’événements.",
    "מחליף את מטפלי האירועים."
  ],
  "maxOverhangPx": [
    "Dépassement maximal au-delà du bord (en pixels).",
    "מרחק גלישה מרבי מעבר לקצה (בפיקסלים)."
  ],
  "overhangCushionPx": [
    "Distance d’amortissement de bord (en pixels).",
    "מרחק ריפוד בקצה (בפיקסלים)."
  ],
  "x": [
    "Coordonnée horizontale utilisée pour le test de contact.",
    "קואורדינטת X לבדיקת פגיעה בלשונית."
  ],
  "padHorizontalPx": [
    "Marge interne horizontale (en pixels).",
    "ריפוד אופקי פנימי (בפיקסלים)."
  ],
  "isLtr": [
    "Indique un ordre des onglets de gauche à droite.",
    "קובע אם סדר הלשוניות הוא משמאל לימין."
  ],
  "lastX": [
    "Position horizontale précédente du pointeur.",
    "מיקום ה-X הקודם של המצביע."
  ],
  "index": [
    "Indice de l’onglet cible.",
    "אינדקס הפריט המבוקש."
  ],
  "overhangResistance": [
    "Résistance au glisser au-delà d’un bord.",
    "התנגדות לגרירה מעבר לקצה."
  ],
  "overhangBounceAmplitude": [
    "Amplitude du rebond au bord.",
    "עוצמת הקפיצה חזרה מהקצה."
  ],
  "overhangCushion": [
    "Distance sur laquelle s’applique la résistance de bord.",
    "טווח החלת ההתנגדות בקצה."
  ],
  "maxVelocityCoerce": [
    "Vitesse maximale prise en compte par l’animation.",
    "מהירות מרבית המותרת באנימציה."
  ],
  "dragVisibilityThreshold": [
    "Seuil de convergence de l’animation de glisser.",
    "סף סיום לאנימציית הגרירה."
  ],
  "dockingInertiaFactor": [
    "Influence de l’inertie lors de l’accostage.",
    "מקדם אינרציה בעת העגינה."
  ],
  "dropletElasticity": [
    "Souplesse d’étirement de la gouttelette mobile.",
    "גמישות המתיחה של הטיפה הנעה."
  ],
  "dockingShrinkThreshold": [
    "Seuil de rétraction de l’indicateur à l’arrêt.",
    "סף התכווצות המחוון בעת ההתייצבות."
  ],
  "platterActivationDurationMillis": [
    "Durée d’activation du plateau (en ms).",
    "משך אנימציית הפעלת המשטח (במילישניות)."
  ],
  "columns": [
    "Définitions des colonnes du tableau.",
    "הגדרות העמודות של הטבלה."
  ],
  "onRowClick": [
    "Gère le clic sur une ligne.",
    "מטפל בלחיצה על שורה."
  ],
  "weight": [
    "Poids relatif de largeur de colonne.",
    "משקל רוחב יחסי של העמודה."
  ],
  "sortKey": [
    "Extrait la valeur utilisée pour le tri.",
    "מחלץ את הערך המשמש למיון."
  ],
  "cell": [
    "Affiche la cellule de la colonne pour chaque ligne.",
    "מציג את תא העמודה לכל שורה."
  ],
  "readOnly": [
    "Autorise la lecture sans modification.",
    "קריאה בלבד ללא עריכה."
  ],
  "characterLimit": [
    "Nombre maximal de caractères autorisés.",
    "מגבלת התווים המרבית."
  ],
  "textStyle": [
    "Style typographique du texte éditable.",
    "סגנון הטיפוגרפיה של הטקסט."
  ],
  "singleLine": [
    "Limite la saisie à une seule ligne.",
    "מגביל את הקלט לשורה אחת."
  ],
  "maxLines": [
    "Nombre maximal de lignes visibles.",
    "מספר השורות הגלויות המרבי."
  ],
  "showClearButton": [
    "Affiche un bouton pour effacer le champ.",
    "מציג כפתור לניקוי השדה."
  ],
  "outputTransformation": [
    "Formate le texte affiché sans modifier la valeur stockée.",
    "מעצב את הטקסט המוצג בלי לשנות את הערך השמור."
  ],
  "keyboardOptions": [
    "Configure le clavier et sa touche d’action.",
    "מגדיר את סוג המקלדת ומקש הפעולה."
  ],
  "onDismiss": [
    "Gère la fermeture de la carte conseil.",
    "מטפל בסגירת כרטיס הטיפ."
  ],
  "tone": [
    "Style visuel sémantique de la notification.",
    "סגנון סמנטי של ההודעה."
  ],
  "autoDismissMillis": [
    "Délai avant fermeture automatique (en ms).",
    "זמן המתנה לפני סגירה אוטומטית (במילישניות)."
  ],
  "checked": [
    "État activé ou désactivé actuel.",
    "מצב המתג הנוכחי (מופעל/כבוי)."
  ],
  "onCheckedChange": [
    "Reçoit le nouvel état demandé de l’interrupteur.",
    "מקבל את מצב המתג המבוקש."
  ],
  "onThresholdCrossed": [
    "Signale le franchissement du seuil de bascule.",
    "מדווח על חציית סף ההחלפה."
  ],
  "dragThresholdPx": [
    "Distance de glisser (en px) pour déclencher la bascule.",
    "מרחק גרירה (בפיקסלים) להפעלת ההחלפה."
  ],
  "overhangLimit": [
    "Limite de déplacement au-delà de la piste.",
    "מגבלת תנועה מעבר למסילה."
  ],
  "animateCorners": [
    "Anime séparément le rayon des coins pendant le morphing.",
    "מנפיש בנפרד את רדיוס הפינות במהלך המורפינג."
  ],
  "prewarmShaders": [
    "Exécute automatiquement le préchauffage en 3 étapes LiquidGlassPrewarm.",
    "מריץ אוטומטית את החימום המוקדם LiquidGlassPrewarm פעם אחת לתהליך."
  ],
  "hapticsPolicy": [
    "Configure le routage haptique natif iOS Taptic Engine et Android.",
    "מגדיר את מדיניות ההפטיקה הטבעית ב-iOS ובאנדרואיד."
  ],
  "controlSize": [
    "Taille par défaut appliquée aux composants enfants.",
    "גודל הפקד כברירת מחדל לרכיבי בן."
  ],
  "fontFamily": [
    "Famille de police par défaut des composants Liquid.",
    "משפחת הגופנים כברירת מחדל לרכיבי Liquid."
  ],
  "glassOpticsOverride": [
    "Surcharge globale de réfraction, flou et reflets.",
    "עקיפה גלובלית של פרמטרי האופטיקה של הזכוכית."
  ],
  "onSensoryFeedback": [
    "Rappel invoqué lorsqu’un composant émet un retour sensoriel.",
    "פונקציית קריאה חוזרת בעת הפעלת משוב חושי."
  ],
  "renderQuality": [
    "Préréglage de qualité de rendu (Liquid, Frosted ou Solid).",
    "רמת איכות העיבוד (Liquid, Frosted או Solid)."
  ],
  "initialValue": [
    "Valeur initiale de l’animation.",
    "ערך התחלתי של האנימציה."
  ],
  "initialValueRange": [
    "Plage initiale autorisée pour la valeur animée.",
    "טווח הערכים ההתחלתי המותר לאנימציה."
  ],
  "visibilityThreshold": [
    "Seuil minimal de convergence de l’animation.",
    "סף מינימלי להתכנסות האנימציה."
  ],
  "initialScale": [
    "Échelle initiale au repos.",
    "קנה מידה התחלתי במנוחה."
  ],
  "pressedScaleX": [
    "Échelle horizontale pendant l’appui.",
    "קנה מידה אופקי בעת לחיצה."
  ],
  "pressedScaleY": [
    "Échelle verticale pendant l’appui.",
    "קנה מידה אנכי בעת לחיצה."
  ],
  "onDragStarted": [
    "Appelé au début d’un geste de glisser.",
    "מופעל בתחילת מחוות גרירה."
  ],
  "onDragStopped": [
    "Appelé à la fin d’un geste de glisser.",
    "מופעל בסיום מחוות גרירה."
  ],
  "onDrag": [
    "Appelé à chaque mise à jour du glisser.",
    "מופעל בכל עדכון של תנועת הגרירה."
  ],
  "onAnimationSettled": [
    "Appelé une fois l’animation à ressort stabilisée.",
    "מופעל לאחר התייצבות אנימציית הקפיץ."
  ],
  "surface": [
    "Descripteur de surface à présenter dans SurfaceHost.",
    "מתאר המשטח להצגה במחסנית SurfaceHost."
  ],
  "accent": [
    "Couleur d’accentuation principale du thème.",
    "צבע ההדגשה הראשי של ערכת הנושא."
  ],
  "success": [
    "Couleur sémantique pour les états de succès.",
    "צבע סמנטי למצבי הצלחה."
  ],
  "glassClearSurface": [
    "Couleur de fond des surfaces de verre clair.",
    "צבע מילוי למשטחי זכוכית שקופה."
  ],
  "glassProminentSurface": [
    "Couleur de surface pour le verre mis en avant.",
    "צבע משטח לזכוכית מודגשת."
  ],
  "glassSolidFallback": [
    "Couleur opaque de repli en mode Solid ou transparence réduite.",
    "צבע אטום חלופי במצב Solid או שקיפות מופחתת."
  ],
  "glassBorder": [
    "Couleur de bordure fine des surfaces en verre.",
    "צבע המסגרת הדקה של משטחי הזכוכית."
  ],
  "glassHighlight": [
    "Couleur du reflet spéculaire sur les bords.",
    "צבע ההברקה בשולי הזכוכית."
  ],
  "onGlass": [
    "Couleur principale du contenu sur surface de verre.",
    "צבע תוכן ראשי על גבי משטח זכוכית."
  ],
  "onGlassSecondary": [
    "Couleur secondaire du contenu sur surface de verre.",
    "צבע תוכן משני על גבי משטח זכוכית."
  ],
  "onProminent": [
    "Couleur du contenu sur surface accentuée.",
    "צבע התוכן על גבי משטח מודגש."
  ],
  "controlTrack": [
    "Couleur de fond des pistes de contrôles.",
    "צבע רקע למסילות פקדים."
  ],
  "controlTrackBorder": [
    "Couleur de bordure des pistes de contrôles.",
    "צבע מסגרת למסילות פקדים."
  ],
  "controlThumb": [
    "Couleur de remplissage des curseurs mobiles.",
    "צבע מילוי לידיות פקדים נגררות."
  ],
  "reduceTransparency": [
    "Remplace la translucidité par des surfaces opaques accessibles.",
    "מחליף שקיפות במשטחים אטומים לנגישות."
  ],
  "increaseContrast": [
    "Renforce le contraste des bordures et du contenu.",
    "מגביר את ניגודיות המסגרות והטקסט."
  ],
  "initialColor": [
    "Couleur initiale à l’ouverture du sélecteur.",
    "צבע התחלתי בעת פתיחת הבורר."
  ],
  "initialDate": [
    "Date initiale à l’ouverture du sélecteur.",
    "תאריך התחלתי בעת פתיחת הבורר."
  ],
  "initialTime": [
    "Heure initiale lorsque la sélection d’heure est activée.",
    "שעה התחלתית כאשר בחירת שעה פעילה."
  ],
  "confirmTitle": [
    "Libellé du bouton de confirmation.",
    "תווית כפתור האישור."
  ],
  "visibleCount": [
    "Nombre de lignes visibles dans la roue.",
    "מספר השורות הגלויות בגלגל."
  ],
  "itemHeight": [
    "Hauteur de chaque ligne dans la roue.",
    "גובה כל שורה בגלגל."
  ],
  "accentColor": [
    "Couleur d’accentuation.",
    "צבע הדגשה."
  ],
  "actionWidth": [
    "Largeur du bouton d’action.",
    "רוחב כפתור הפעולה."
  ],
  "activeItemColor": [
    "Couleur de l’élément actif.",
    "צבע הפריט הפעיל."
  ],
  "activeItemScale": [
    "Échelle de l’élément actif.",
    "קנה מידה של הפריט הפעיל."
  ],
  "activeTrackColor": [
    "Couleur de la piste active.",
    "צבע המסילה הפעילה."
  ],
  "borderColor": [
    "Couleur de la bordure.",
    "צבע המסגרת."
  ],
  "borderWidth": [
    "Épaisseur de la bordure.",
    "עובי המסגרת."
  ],
  "checkedTrackColor": [
    "Couleur de la piste en état activé.",
    "צבע המסילה במצב מופעל."
  ],
  "chromaticAberrationAmount": [
    "Intensité de l’aberration chromatique.",
    "עוצמת הסטייה הכרומטית."
  ],
  "circularSize": [
    "Diamètre de l’indicateur circulaire.",
    "גודל המחוון העגול."
  ],
  "containerBorderColor": [
    "Couleur de bordure du conteneur.",
    "צבע מסגרת המכל."
  ],
  "containerColor": [
    "Couleur de fond du conteneur.",
    "צבע רקע המכל."
  ],
  "containerHeight": [
    "Hauteur du conteneur.",
    "גובה המכל."
  ],
  "contentColor": [
    "Couleur du contenu.",
    "צבע התוכן."
  ],
  "dividerColor": [
    "Couleur du séparateur.",
    "צבע קו ההפרדה."
  ],
  "dividerHeight": [
    "Hauteur du séparateur.",
    "גובה קו ההפרדה."
  ],
  "dividerHorizontalPadding": [
    "Marge horizontale du séparateur.",
    "ריפוד אופקי של קו ההפרדה."
  ],
  "dividerThickness": [
    "Épaisseur du séparateur.",
    "עובי קו ההפרדה."
  ],
  "dockingDampingRatio": [
    "Amortissement du ressort d’accostage.",
    "מקדם ריסון קפיץ העגינה."
  ],
  "dockingStiffness": [
    "Raideur du ressort d’accostage.",
    "קשיחות קפיץ העגינה."
  ],
  "dragDampingRatio": [
    "Amortissement du ressort de glisser.",
    "מקדם ריסון קפיץ הגרירה."
  ],
  "dragStiffness": [
    "Raideur du ressort de glisser.",
    "קשיחות קפיץ הגרירה."
  ],
  "expandedWidth": [
    "Largeur à l’état déployé.",
    "רוחב במצב מורחב."
  ],
  "growDampingRatio": [
    "Amortissement du ressort d’agrandissement.",
    "מקדם ריסון קפיץ ההגדלה."
  ],
  "growStiffness": [
    "Raideur du ressort d’agrandissement.",
    "קשיחות קפיץ ההגדלה."
  ],
  "height": [
    "Hauteur.",
    "גובה."
  ],
  "highlightAlpha": [
    "Opacité du reflet spéculaire.",
    "שקיפות ההברקה."
  ],
  "highlightColor": [
    "Couleur du reflet spéculaire.",
    "צבע ההברקה."
  ],
  "highlightSheenAlpha": [
    "Opacité de l’éclat spéculaire.",
    "שקיפות הברק המשני."
  ],
  "highlightWidth": [
    "Largeur du reflet de bord.",
    "רוחב ההברקה."
  ],
  "horizontalPadding": [
    "Marge interne horizontale.",
    "ריפוד אופקי."
  ],
  "iconSize": [
    "Taille de l’icône.",
    "גודל הסמל."
  ],
  "iconStrokeWidth": [
    "Épaisseur de trait de l’icône.",
    "עובי קו הסמל."
  ],
  "inactiveItemColor": [
    "Couleur de l’élément inactif.",
    "צבע הפריט הלא פעיל."
  ],
  "inactiveTrackColor": [
    "Couleur de la piste inactive.",
    "צבע המסילה הלא פעילה."
  ],
  "indicatorActiveHeightScale": [
    "Échelle de hauteur de l’indicateur actif.",
    "קנה מידה לגובה המחוון הפעיל."
  ],
  "indicatorActiveScale": [
    "Échelle globale de l’indicateur actif.",
    "קנה מידה של המחוון הפעיל."
  ],
  "indicatorActiveTint": [
    "Teinte de l’indicateur actif.",
    "גוון המחוון הפעיל."
  ],
  "indicatorActiveWidthScale": [
    "Échelle de largeur de l’indicateur actif.",
    "קנה מידה לרוחב המחוון הפעיל."
  ],
  "indicatorBorderColor": [
    "Couleur de bordure de l’indicateur.",
    "צבע מסגרת המחוון."
  ],
  "indicatorBorderWidth": [
    "Épaisseur de bordure de l’indicateur.",
    "עובי מסגרת המחוון."
  ],
  "indicatorColor": [
    "Couleur de l’indicateur.",
    "צבע המחוון."
  ],
  "indicatorHighlightAlpha": [
    "Opacité du reflet de l’indicateur.",
    "שקיפות הברקת המחוון."
  ],
  "indicatorIdleColor": [
    "Couleur de l’indicateur au repos.",
    "צבע המחוון במנוחה."
  ],
  "indicatorIdleHeight": [
    "Hauteur de l’indicateur au repos.",
    "גובה המחוון במנוחה."
  ],
  "indicatorInnerShadowAlpha": [
    "Opacité de l’ombre interne de l’indicateur.",
    "שקיפות הצל הפנימי של המחוון."
  ],
  "indicatorInnerShadowRadius": [
    "Rayon de l’ombre interne de l’indicateur.",
    "רדיוס הצל הפנימי של המחוון."
  ],
  "indicatorRefractionAmount": [
    "Intensité de réfraction de l’indicateur.",
    "עוצמת השבירה של המחוון."
  ],
  "indicatorRefractionHeightMax": [
    "Hauteur de réfraction maximale de l’indicateur.",
    "גובה שבירה מרבי של המחוון."
  ],
  "indicatorRefractionHeightMin": [
    "Hauteur de réfraction minimale de l’indicateur.",
    "גובה שבירה מזערי של המחוון."
  ],
  "indicatorShadowAlpha": [
    "Opacité de l’ombre de l’indicateur.",
    "שקיפות צל המחוון."
  ],
  "indicatorShadowRadius": [
    "Rayon de l’ombre de l’indicateur.",
    "רדיוס צל המחוון."
  ],
  "initialColors": [
    "Palette de couleurs initiale.",
    "ערכת צבעים התחלתית."
  ],
  "initialOptics": [
    "Paramètres optiques initiaux.",
    "הגדרות אופטיקה התחלתיות."
  ],
  "initialPhysics": [
    "Paramètres physiques initiaux.",
    "הגדרות פיזיקה התחלתיות."
  ],
  "initialSpacing": [
    "Espacement initial.",
    "ריווח התחלתי."
  ],
  "innerShadowAlpha": [
    "Opacité de l’ombre interne.",
    "שקיפות הצל הפנימי."
  ],
  "innerShadowColor": [
    "Couleur de l’ombre interne.",
    "צבע הצל הפנימי."
  ],
  "innerShadowRadius": [
    "Rayon de l’ombre interne.",
    "רדיוס הצל הפנימי."
  ],
  "itemActiveScale": [
    "Échelle de l’élément pendant l’appui.",
    "קנה מידה של הפריט במצב פעיל."
  ],
  "itemHorizontalPadding": [
    "Marge interne horizontale de l’élément.",
    "ריפוד אופקי של הפריט."
  ],
  "itemSpacing": [
    "Espacement entre éléments.",
    "מרווח בין פריטים."
  ],
  "maxHeight": [
    "Hauteur maximale.",
    "גובה מרבי."
  ],
  "maxWidth": [
    "Largeur maximale.",
    "רוחב מרבי."
  ],
  "menuWidth": [
    "Largeur du menu.",
    "רוחב התפריט."
  ],
  "minHeight": [
    "Hauteur minimale.",
    "גובה מזערי."
  ],
  "minWidth": [
    "Largeur minimale.",
    "רוחב מזערי."
  ],
  "onBoundaryPull": [
    "Appelé lors d’une traction au-delà de la borne.",
    "מופעל בעת משיכה מעבר לגבול."
  ],
  "onDockingSettled": [
    "Appelé une fois l’accostage terminé.",
    "מופעל לאחר השלמת העגינה."
  ],
  "onDockingStarted": [
    "Appelé au début de l’accostage.",
    "מופעל בתחילת העגינה."
  ],
  "onDropletActivated": [
    "Appelé à l’activation de la gouttelette.",
    "מופעל בעת הפעלת הטיפה."
  ],
  "onDropletDeactivated": [
    "Appelé à la désactivation de la gouttelette.",
    "מופעל בעת כיבוי הטיפה."
  ],
  "onMaxOverhangReached": [
    "Appelé lorsque le dépassement maximal est atteint.",
    "מופעל בהגעה לגלישה המרבית."
  ],
  "onSlotHovered": [
    "Appelé lors du survol d’un emplacement.",
    "מופעל בעת ריחוף מעל מיקום."
  ],
  "onTabCrossed": [
    "Appelé lors du franchissement d’un onglet.",
    "מופעל בעת חציית לשונית."
  ],
  "overhangReturnDampingRatio": [
    "Amortissement du retour après dépassement.",
    "מקדם ריסון חזרה מגלישה."
  ],
  "overhangReturnStiffness": [
    "Raideur du ressort de retour après dépassement.",
    "קשיחות קפיץ החזרה מגלישה."
  ],
  "overhangSettlingDampingRatio": [
    "Amortissement de stabilisation après dépassement.",
    "מקדם ריסון התייצבות מגלישה."
  ],
  "overhangSettlingStiffness": [
    "Raideur de stabilisation après dépassement.",
    "קשיחות קפיץ ההתייצבות מגלישה."
  ],
  "platterBorderColor": [
    "Couleur de bordure du plateau de verre.",
    "צבע מסגרת משטח הזכוכית."
  ],
  "platterColor": [
    "Couleur du plateau de verre.",
    "צבע משטח הזכוכית."
  ],
  "platterHeight": [
    "Hauteur du plateau de verre.",
    "גובה משטח הזכוכית."
  ],
  "platterHighlightAlpha": [
    "Opacité du reflet du plateau de verre.",
    "שקיפות ההברקה של משטח הזכוכית."
  ],
  "platterRefractionAmount": [
    "Intensité de réfraction du plateau de verre.",
    "עוצמת השבירה של משטח הזכוכית."
  ],
  "platterRefractionHeight": [
    "Hauteur de réfraction du plateau de verre.",
    "גובה השבירה של משטח הזכוכית."
  ],
  "pressDampingRatio": [
    "Amortissement du ressort d’appui.",
    "מקדם ריסון קפיץ הלחיצה."
  ],
  "pressStiffness": [
    "Raideur du ressort d’appui.",
    "קשיחות קפיץ הלחיצה."
  ],
  "pressedScale": [
    "Échelle appliquée lors de l’appui.",
    "קנה מידה בזמן לחיצה."
  ],
  "prominentBorderColor": [
    "Couleur de bordure du bouton mis en avant.",
    "צבע מסגרת כפתור מודגש."
  ],
  "prominentContentColor": [
    "Couleur de contenu du bouton mis en avant.",
    "צבע תוכן כפתור מודגש."
  ],
  "refractionHeightMax": [
    "Hauteur de réfraction maximale.",
    "גובה שבירה מרבי."
  ],
  "refractionHeightMin": [
    "Hauteur de réfraction minimale.",
    "גובה שבירה מזערי."
  ],
  "releaseDampingRatio": [
    "Amortissement du ressort de relâchement.",
    "מקדם ריסון קפיץ השחרור."
  ],
  "releaseStiffness": [
    "Raideur du ressort de relâchement.",
    "קשיחות קפיץ השחרור."
  ],
  "selectedActiveTint": [
    "Teinte active de l’élément sélectionné.",
    "גוון פעיל של הפריט הנבחר."
  ],
  "selectedBorderColor": [
    "Couleur de bordure de l’élément sélectionné.",
    "צבע מסגרת הפריט הנבחר."
  ],
  "selectedContentColor": [
    "Couleur de contenu de l’élément sélectionné.",
    "צבע תוכן הפריט הנבחר."
  ],
  "selectedPillColor": [
    "Couleur de la capsule sélectionnée.",
    "צבע הגלולה הנבחרת."
  ],
  "shadowAlpha": [
    "Opacité de l’ombre.",
    "שקיפות הצל."
  ],
  "shadowColor": [
    "Couleur de l’ombre.",
    "צבע הצל."
  ],
  "shadowRadius": [
    "Rayon de flou de l’ombre.",
    "רדיוס הצל."
  ],
  "shrinkDampingRatio": [
    "Amortissement du ressort de rétraction.",
    "מקדם ריסון קפיץ ההתכווצות."
  ],
  "shrinkStiffness": [
    "Raideur du ressort de rétraction.",
    "קשיחות קפיץ ההתכווצות."
  ],
  "sidebarWidth": [
    "Largeur de la barre latérale.",
    "רוחב סרגל הצד."
  ],
  "slideDampingRatio": [
    "Amortissement du ressort de glissement.",
    "מקדם ריסון קפיץ ההחלקה."
  ],
  "slideStiffness": [
    "Raideur du ressort de glissement.",
    "קשיחות קפיץ ההחלקה."
  ],
  "strokeWidth": [
    "Épaisseur du trait.",
    "עובי הקו."
  ],
  "surfaceAlpha": [
    "Opacité de la surface.",
    "שקיפות המשטח."
  ],
  "surfaceColor": [
    "Couleur de la surface.",
    "צבע המשטח."
  ],
  "tabWidth": [
    "Largeur d’un onglet.",
    "רוחב הלשונית."
  ],
  "thumbActiveHeightScale": [
    "Échelle de hauteur du curseur actif.",
    "קנה מידה לגובה הידית הפעילה."
  ],
  "thumbActiveTint": [
    "Teinte du curseur actif.",
    "גוון הידית הפעילה."
  ],
  "thumbActiveWidthScale": [
    "Échelle de largeur du curseur actif.",
    "קנה מידה לרוחב הידית הפעילה."
  ],
  "thumbBorderColor": [
    "Couleur de bordure du curseur.",
    "צבע מסגרת הידית."
  ],
  "thumbColor": [
    "Couleur du curseur.",
    "צבע הידית."
  ],
  "thumbIdleHeight": [
    "Hauteur du curseur au repos.",
    "גובה הידית במנוחה."
  ],
  "thumbIdleWidth": [
    "Largeur du curseur au repos.",
    "רוחב הידית במנוחה."
  ],
  "thumbPadding": [
    "Marge interne du curseur.",
    "ריפוד הידית."
  ],
  "tickColor": [
    "Couleur des graduations.",
    "צבע השנתות."
  ],
  "tintedContentColor": [
    "Couleur de contenu du bouton teinté.",
    "צבע תוכן של כפתור צבוע."
  ],
  "totalWidth": [
    "Largeur totale.",
    "רוחב כולל."
  ],
  "trackBorderColor": [
    "Couleur de bordure de la piste.",
    "צבע מסגרת המסילה."
  ],
  "trackColor": [
    "Couleur de la piste.",
    "צבע המסילה."
  ],
  "trackHeight": [
    "Hauteur de la piste.",
    "גובה המסילה."
  ],
  "triggerSurfaceColor": [
    "Couleur de surface du bouton déclencheur.",
    "צבע משטח כפתור הטריגר."
  ],
  "uncheckedTrackColor": [
    "Couleur de la piste en état désactivé.",
    "צבע המסילה במצב כבוי."
  ],
  "unselectedContentColor": [
    "Couleur de contenu des éléments non sélectionnés.",
    "צבע תוכן לפריטים לא נבחרים."
  ],
  "wheelItemHeight": [
    "Hauteur d’un élément dans la roue.",
    "גובה פריט בגלגל."
  ],
  "width": [
    "Largeur.",
    "רוחב."
  ]
};

export function parameterDescription(name, language, detail) {
  if (language === 4 || language === 5) {
    const text = localizedFrHe[name]?.[language - 4];
    if (!text) throw Error(`Missing parameter translation: ${name} (${language})`);
    return text;
  }
  const entry = descriptions[name]?.split('|');
  if (language) {
    const text = entry?.[language] || localized[name]?.split('|')[language - 1];
    if (!text) throw Error(`Missing parameter translation: ${name} (${language})`);
    return text;
  }
  if (detail) return detail;
  if (entry) return entry[0];
  return `Sets ${name}.`;
}
