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
  ['Buttons and actions|按钮与操作|ボタンと操作|버튼 및 동작|Boutons et actions|כפתורים ופעולות', [
    ['Button','Button','ButtonStyle ButtonRole ButtonSize ButtonRepeatBehavior ButtonBorderShape ButtonColors ButtonDimensions ButtonPhysics ButtonDefaults'],
    ['extension','IconButton'],
    ['EditButton','EditButton'], ['PasteButton','PasteButton'], ['Link','Link'], ['ShareLink','ShareLink'],
    ['ControlGroup','ControlGroup','ControlGroupScope ControlGroupDimensions ControlGroupDefaults'],
    ['Menu','Menu','MenuContent MenuItem MenuOrder MenuAnchor MenuActionDismissBehavior'],
    ['.contextMenu','ContextMenu','ContextMenuAction'],
  ]],
  ['Text and search|文本与搜索|テキストと検索|텍스트 및 검색|Texte et recherche|טקסט וחיפוש', [
    ['TextField','TextField','TextFieldStyle'], ['SecureField','SecureField'], ['TextEditor','TextEditor'],
    ['.searchable','SearchBar','SearchToken SearchSuggestion SearchScopeActivation SearchCancelPosition'],
  ]],
  ['Selection and input|选择与输入|選択と入力|선택 및 입력|Sélection et saisie|בחירה וקלט', [
    ['Toggle','Toggle','ToggleColors ToggleDimensions ToggleOptics TogglePhysics ToggleDefaults'],
    ['Slider','Slider','SliderColors SliderDimensions SliderOptics SliderPhysics SliderDefaults'],
    ['Stepper','Stepper','StepperColors StepperDimensions StepperPhysics StepperDefaults'],
    ['Picker','Picker','PickerStyle WheelPickerContent SurfaceController.showLiquidPicker'],
    ['extension','SegmentedControl','SegmentedControlColors SegmentedControlDimensions SegmentedControlOptics SegmentedControlShapes SegmentedControlDefaults'],
    ['extension','Chip'],
    ['DatePicker','DatePicker','LocalDate LocalTime DatePickerStyle DatePickerComponents DatePickerContent SurfaceController.showLiquidDatePicker'],
    ['ColorPicker','ColorPicker','ColorPickerStyle ColorPickerContent ColorPresets SurfaceController.showLiquidColorPicker'],
  ]],
  ['Navigation and toolbars|导航与工具栏|ナビゲーションとツールバー|탐색 및 도구 막대|Navigation et barres d’outils|ניווט וסרגלי כלים', [
    ['TabView','TabBar','TabItem TabBarItem TabBarBottomAccessory TabBarState rememberLiquidTabBarState TabBarEvents BoundaryEdge TabBarShapes TabBarColors TabBarDimensions TabBarOptics TabBarPhysics TabBarDefaults LocalLiquidTabBarItemScale'],
    ['extension','TabSearchOrb'],
    ['NavigationSplitView','NavigationSplitView','Sidebar SidebarItem'],
    ['extension','NavigationBar','NavigationTitleMode'],
    ['.toolbar','FloatingToolbar','ToolbarItem'],
  ]],
  ['Lists and containers|列表与容器|リストとコンテナ|목록 및 컨테이너|Listes et conteneurs|רשימות ומכלים', [
    ['List','List','ListRow'],
    ['extension','SwipeActionsRow','SwipeAction'],
    ['Table','Table','TableColumn'],
    ['DisclosureGroup','DisclosureGroup'], ['GroupBox','GroupBox'], ['LabeledContent','LabeledContent'],
    ['ContentUnavailableView','ContentUnavailableView'],
  ]],
  ['Indicators|状态指示|インジケータ|상태 표시|Indicateurs|מחוונים', [
    ['ProgressView','ProgressView','ProgressStyle ProgressColors ProgressDefaults'], ['Gauge','Gauge','GaugeStyle'],
    ['extension','Badge'],
    ['extension','PageControl'],
    ['extension','PullToRefreshIndicator'],
  ]],
  ['Presentations|弹窗与面板|プレゼンテーション|대화상자 및 패널|Présentations|חלוניות והצגות', [
    ['.alert','Alert','AlertAction SurfaceController.showLiquidAlert'],
    ['.confirmationDialog','ConfirmationDialog','AlertAction SurfaceController.showLiquidConfirmationDialog'],
    ['.sheet','Sheet','SheetDetent SurfaceController.showLiquidSheet'],
    ['.popover','Popover','PopoverEdge PopoverAnchorState Modifier.liquidPopoverAnchor rememberLiquidPopoverAnchor SurfaceController.showLiquidPopover'],
    ['.inspector','Inspector'],
    ['extension','Toast','ToastTone'],
    ['extension','TipView'],
  ]],
  ['Glass effects|玻璃效果|ガラス効果|유리 효과|Effets de verre|אפקטי זכוכית', [
    ['.glassEffect','GlassSurface','Modifier.liquidGlass GlassStyle GlassVariant GlassOptics GlassDefaults'],
    ['GlassEffectContainer','MetaballContainer','Modifier.liquidMetaball Modifier.liquidMetaballHost MetaballGroupState rememberLiquidMetaballGroupState MetaballColors MetaballDefaultUnion MetaballDefaults MetaballEvents MetaballOptics MetaballPhysics'],
  ]],
];
export const catalog = sections.flatMap(([,entries]) => entries.map(([swift,name,parts]) => ({
  swift, extension: swift === 'extension', key: 'Liquid'+name, parts: parts?.split(' ').map(p=>/^(LocalLiquid|remember|Modifier\.|SurfaceController\.)/.test(p)?p:'Liquid'+p) ?? [],
})));
export const componentLabels = {
  LiquidButton: ['流体玻璃按钮', 'リキッドガラスボタン', '리퀴드 글래스 버튼', 'Bouton verre liquide', 'כפתור זכוכית נוזלית'],
  LiquidEditButton: ['编辑按钮', '編集ボタン', '편집 버튼', 'Bouton d’édition', 'כפתור עריכה'],
  LiquidPasteButton: ['粘贴按钮', 'ペーストボタン', '붙여넣기 버튼', 'Bouton Coller', 'כפתור הדבקה'],
  LiquidLink: ['链接', 'リンク', '링크', 'Lien', 'קישור'],
  LiquidShareLink: ['分享链接', '共有リンク', '공유 링크', 'Lien de partage', 'קישור שיתוף'],
  LiquidControlGroup: ['控件组', 'コントロールグループ', '컨트롤 그룹', 'Groupe de contrôles', 'קבוצת פקדים'],
  LiquidMenu: ['菜单', 'メニュー', '메뉴', 'Menu', 'תפריט'],
  LiquidContextMenu: ['上下文菜单', 'コンテキストメニュー', '컨텍스트 메뉴', 'Menu contextuel', 'תפריט הקשר'],
  LiquidTextField: ['文本输入框', 'テキストフィールド', '텍스트 필드', 'Champ texte', 'שדה טקסט'],
  LiquidSecureField: ['安全输入框', 'セキュアフィールド', '보안 필드', 'Champ sécurisé', 'שדה מאובטח'],
  LiquidTextEditor: ['文本编辑器', 'テキストエディタ', '텍스트 편집기', 'Éditeur de texte', 'עורך טקסט'],
  LiquidSearchBar: ['搜索栏', '検索バー', '검색 창', 'Barre de recherche', 'שורת חיפוש'],
  LiquidToggle: ['开关', 'トグル', '토글', 'Interrupteur', 'מתג'],
  LiquidSlider: ['滑块', 'スライダー', '슬라이더', 'Curseur', 'מחוון'],
  LiquidStepper: ['步进器', 'ステッパー', '스테퍼', 'Sélecteur pas à pas', 'בורר צעדים'],
  LiquidPicker: ['选择器', 'ピッカー', '피커', 'Sélecteur', 'בורר'],
  LiquidDatePicker: ['日期选择器', '日付ピッカー', '날짜 선택기', 'Sélecteur de date', 'בורר תאריך'],
  LiquidColorPicker: ['颜色选择器', 'カラーピッカー', '색상 선택기', 'Sélecteur de couleur', 'בורר צבע'],
  LiquidTabBar: ['标签栏', 'タブバー', '탭 바', 'Barre d’onglets', 'סרגל לשוניות'],
  LiquidNavigationSplitView: ['分栏导航', '分割ナビゲーション', '분할 탐색', 'Vue scindée', 'תצוגת ניווט מפוצלת'],
  LiquidFloatingToolbar: ['浮动工具栏', 'フローティングツールバー', '플로팅 도구 모음', 'Barre d’outils flottante', 'סרגל כלים צף'],
  LiquidList: ['列表', 'リスト', '목록', 'Liste', 'רשימה'],
  LiquidTable: ['表格', 'テーブル', '테이블', 'Tableau', 'טבלה'],
  LiquidDisclosureGroup: ['折叠组', '開閉グループ', '접기 그룹', 'Groupe dépliable', 'קבוצה מתקפלת'],
  LiquidGroupBox: ['分组框', 'グループボックス', '그룹 상자', 'Boîte de groupe', 'תיבת קבוצה'],
  LiquidLabeledContent: ['带标签内容', 'ラベル付きコンテンツ', '레이블 콘텐츠', 'Contenu étiqueté', 'תוכן עם תווית'],
  LiquidContentUnavailableView: ['内容不可用视图', 'コンテンツなしビュー', '콘텐츠 없음 보기', 'Vue contenu indisponible', 'תצוגת תוכן לא זמין'],
  LiquidProgressView: ['进度视图', '進捗ビュー', '진행률 보기', 'Indicateur de progression', 'מחוון התקדמות'],
  LiquidGauge: ['仪表盘', 'ゲージ', '게이지', 'Jauge', 'מד'],
  LiquidAlert: ['警告框', 'アラート', '경고', 'Alerte', 'התראה'],
  LiquidConfirmationDialog: ['确认对话框', '確認ダイアログ', '확인 대화상자', 'Dialogue de confirmation', 'תיבת אישור'],
  LiquidSheet: ['底部面板', 'シート', '시트', 'Feuille', 'גיליון'],
  LiquidPopover: ['弹出面板', 'ポップオーバー', '팝오버', 'Fenêtre contextuelle', 'חלונית קופצת'],
  LiquidInspector: ['检查器', 'インスペクタ', '인스펙터', 'Inspecteur', 'חלונית פרטים'],
  LiquidGlassSurface: ['流体玻璃表面', 'リキッドガラスサーフェス', '리퀴드 글래스 표면', 'Surface verre liquide', 'משטח זכוכית נוזלית'],
  LiquidMetaballContainer: ['融球容器', 'メタボールコンテナ', '메타볼 컨테이너', 'Conteneur métaballe', 'מכל מטאבול'],
  LiquidBadge: ['徽章', 'バッジ', '배지', 'Badge', 'תג'],
  LiquidChip: ['标签胶囊', 'チップ', '칩', 'Puce', 'שבב'],
  LiquidIconButton: ['图标按钮', 'アイコンボタン', '아이콘 버튼', 'Bouton icône', 'כפתור סמל'],
  LiquidNavigationBar: ['导航栏', 'ナビゲーションバー', '탐색 모음', 'Barre de navigation', 'סרגל ניווט'],
  LiquidSegmentedControl: ['分段控件', 'セグメントコントロール', '세그먼트 컨트롤', 'Contrôle segmenté', 'בקר מקטעים'],
  LiquidPageControl: ['分页指示器', 'ページコントロール', '페이지 컨트롤', 'Indicateur de page', 'מחוון עמודים'],
  LiquidPullToRefreshIndicator: ['下拉刷新指示器', 'プル更新インジケータ', '당겨서 새로고침 표시기', 'Indicateur tirer pour actualiser', 'מחוון משיכה לרענון'],
  LiquidSwipeActionsRow: ['滑动操作行', 'スワイプアクション行', '스와이프 동작 행', 'Ligne d’actions par balayage', 'שורת פעולות החלקה'],
  LiquidToast: ['浮动提示', 'トースト通知', '토스트 알림', 'Notification toast', 'הודעת טוסט'],
  LiquidTipView: ['提示卡片', 'ヒントビュー', '팁 보기', 'Carte conseil', 'כרטיס טיפ'],
  LiquidTabSearchOrb: ['标签搜索球', 'タブ検索オーブ', '탭 검색 오브', 'Orbe de recherche d’onglets', 'כדור חיפוש בלשוניות'],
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
  text: { en: 'Ext', 'zh-CN': '扩展', ja: '拡張', ko: '확장', fr: 'Ext', he: 'הרחבה' },
  variant: 'note',
  class: 'opalus-ext-badge',
};
export const sidebar = sectionMeta.map((section) => {
  const [label, zh, ja, ko, fr, he] = section.labels;
  return {
    label,
    translations: { 'zh-CN': zh, ja, ko, fr, he },
    items: [
      {
        label: 'Overview',
        translations: { 'zh-CN': '总览', ja: '概要', ko: '개요', fr: 'Aperçu', he: 'סקירה כללית' },
        link: 'components/' + section.slug,
      },
      ...section.entries.map(({ key, extension }) => {
        const [cn, jp, kr, frLabel, heLabel] = componentLabels[key];
        if (!cn || !jp || !kr || !frLabel || !heLabel) throw Error(`Missing sidebar translation: ${key}`);
        return {
          label: key,
          translations: {
            'zh-CN': `${key}（${cn}）`,
            ja: `${key}（${jp}）`,
            ko: `${key} (${kr})`,
            fr: `${key} (${frLabel})`,
            he: `${key} (${heLabel})`,
          },
          link: 'components/' + slug(key),
          ...(extension ? { badge: extensionBadge } : {}),
        };
      }),
    ],
  };
});
