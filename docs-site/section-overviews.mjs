// 8 category overview definitions in [en, zh, ja, ko, fr, he] order.
export const sectionOverviews = {
  'buttons-and-actions': {
    intro: [
      'Action components mirror SwiftUI buttons, menus, and context menus — plus the `LiquidIconButton` circular glass orb extension — with iOS 26/27 Liquid Glass surfaces, elastic press deformation, and native `AppleNative` haptic routing.',
      '操作类组件对齐 SwiftUI 的按钮、菜单与上下文菜单规范，并包含 `LiquidIconButton` 圆形玻璃图标球扩展，提供 iOS 26/27 流体玻璃材质、弹性按压形变与原版 `AppleNative` 触觉马达分级路由。',
      'アクションコンポーネントは SwiftUI のボタン・メニュー・コンテキストメニューに加え、`LiquidIconButton` 拡張を備え、iOS 26/27 の流体ガラス質感・弾性変形・ネイティブ `AppleNative` 触覚ルーティングを提供します。',
      '동작 컴포넌트는 SwiftUI의 버튼, 메뉴, 컨텍스트 메뉴와 `LiquidIconButton` 원형 유리 오브 확장을 제공하며 iOS 26/27 리퀴드 글래스 질감, 탄성 누름 변형 및 네이티브 `AppleNative` 햅틱 라우팅을 지원합니다.',
      'Les composants d’action reproduisent les boutons, menus et menus contextuels de SwiftUI — ainsi que l’extension d’orbe en verre circulaire `LiquidIconButton` — avec les surfaces Liquid Glass iOS 26/27, la déformation élastique à la pression et le routage haptique natif `AppleNative`.',
      'רכיבי הפעולה תואמים לכפתורים, לתפריטים ולתפריטי ההקשר של SwiftUI — בנוסף להרחבת כפתור הסמל העגול `LiquidIconButton` — עם משטחי Liquid Glass של iOS 26/27, עיוות אלסטי בלחיצה וניתוב הפטי טבעי מסוג `AppleNative`.',
    ],
    setup: [
      'Add `opalus-ui-liquid` and wrap your screen with `LiquidTheme` and `LiquidBackdropBox` so buttons and menus sample the live background. See [LiquidGlassSurface](../liquid-glass-surface/) for material presets (`regular`, `prominent`, `clear`, `solid`).',
      '引入 `opalus-ui-liquid`，并在页面外层使用 `LiquidTheme` 与 `LiquidBackdropBox` 提供实时背景采样。材质预设（`regular`、`prominent`、`clear`、`solid`）详见 [LiquidGlassSurface](../liquid-glass-surface/)。',
      '`opalus-ui-liquid` を追加し、`LiquidTheme` と `LiquidBackdropBox` で画面をラップしてライブ背景をサンプリングします。マテリアル定義は [LiquidGlassSurface](../liquid-glass-surface/) を参照してください。',
      '`opalus-ui-liquid`을 추가하고 `LiquidTheme` 및 `LiquidBackdropBox`로 화면을 감싸 실시간 배경을 샘플링합니다. 재질 프리셋은 [LiquidGlassSurface](../liquid-glass-surface/)를 참고하세요.',
      'Ajoutez `opalus-ui-liquid` et enveloppez votre écran avec `LiquidTheme` et `LiquidBackdropBox` afin que les boutons et menus échantillonnent l’arrière-plan en temps réel. Consultez [LiquidGlassSurface](../liquid-glass-surface/) pour les préréglages de matériau (`regular`, `prominent`, `clear`, `solid`).',
      'הוסף את `opalus-ui-liquid` ועטוף את המסך ב-`LiquidTheme` וב-`LiquidBackdropBox` כדי שהכפתורים והתפריטים ידגמו את הרקע בזמן אמת. ראה [LiquidGlassSurface](../liquid-glass-surface/) לערכות החומר (`regular`, `prominent`, `clear`, `solid`).',
    ],
    requirements: [
      [
        'Buttons and control groups can be placed directly in any standard `Row`, `Column`, or `Box`.',
        'Under `LiquidHapticsPolicy.AppleNative`, standard buttons stay silent while `Destructive` role, `LiquidMenu` trigger, and `LiquidContextMenu` long-press fire native Taptic feedback.',
        'Imperative `SurfaceController.showLiquidMenu` / `showLiquidPopover` calls require a root `SurfaceHost`.',
      ],
      [
        '按钮与控件组可直接置于任意 `Row`、`Column` 或 `Box` 布局中。',
        '默认 `AppleNative` 马达策略下普通按钮保持静默；`Destructive` 危险按钮、`LiquidMenu` 主触发与 `LiquidContextMenu` 长按会触发原生 Taptic 震动。',
        '命令式 `SurfaceController.showLiquidPopover` / 菜单弹层需要在根部包裹 `SurfaceHost`。',
      ],
      [
        'ボタンとコントロールグループは標準の `Row`・`Column`・`Box` に直接配置できます。',
        '既定の `AppleNative` 触覚では通常ボタンは無音、`Destructive`・`LiquidMenu` トリガー・`LiquidContextMenu` 長押しでネイティブ触覚が発動します。',
        '命令型 `SurfaceController.showLiquidPopover` を使う場合はルートに `SurfaceHost` が必要です。',
      ],
      [
        '버튼과 컨트롤 그룹은 일반 `Row`, `Column`, `Box`에 바로 배치할 수 있습니다.',
        '기본 `AppleNative` 햅틱에서는 일반 버튼이 무음이며 `Destructive`, `LiquidMenu` 트리거, `LiquidContextMenu` 길게 누르기 시 네이티브 햅틱이 발생합니다.',
        '명령형 `SurfaceController.showLiquidPopover` 호출에는 루트 `SurfaceHost`가 필요합니다.',
      ],
      [
        'Les boutons et groupes de contrôles peuvent être placés directement dans n’importe quel `Row`, `Column` ou `Box` standard.',
        'Sous `LiquidHapticsPolicy.AppleNative`, les boutons standard restent silencieux tandis que le rôle `Destructive`, le déclencheur `LiquidMenu` et l’appui long de `LiquidContextMenu` déclenchent le retour Taptic natif.',
        'Les appels impératifs `SurfaceController.showLiquidMenu` / `showLiquidPopover` nécessitent un `SurfaceHost` à la racine.',
      ],
      [
        'ניתן למקם כפתורים וקבוצות פקדים ישירות בתוך כל `Row`, `Column` או `Box` רגיל.',
        'תחת `LiquidHapticsPolicy.AppleNative`, כפתורים רגילים נשארים שקטים, בעוד שתפקיד `Destructive`, הטריגר של `LiquidMenu` ולחיצה ארוכה ב-`LiquidContextMenu` מפעילים משוב Taptic טבעי.',
        'קריאות אימפרטיביות ל-`SurfaceController.showLiquidMenu` / `showLiquidPopover` דורשות `SurfaceHost` בשורש.',
      ],
    ],
  },
  'text-and-search': {
    intro: [
      'Text entry and search controls mirror SwiftUI `TextField`, `SecureField`, `TextEditor`, and `.searchable` with Compose 1.13 state-based text inputs and two-way metaball search animations.',
      '文本输入与搜索组件对齐 SwiftUI 的 `TextField`、`SecureField`、`TextEditor` 与 `.searchable`，全面迁移至 Compose 1.13 状态驱动文本 API，并支持双向融球拉丝搜索动画。',
      'テキスト入力・検索コンポーネントは SwiftUI の `TextField`・`SecureField`・`TextEditor`・`.searchable` に準拠し、Compose 1.13 の状態ベース入力と双方向メタボール検索アニメーションを備えます。',
      '텍스트 입력 및 검색 컴포넌트는 SwiftUI의 `TextField`, `SecureField`, `TextEditor`, `.searchable`에 대응하며 Compose 1.13 상태 기반 입력과 양방향 메타볼 검색 애니메이션을 지원합니다.',
      'Les contrôles de saisie de texte et de recherche reproduisent `TextField`, `SecureField`, `TextEditor` et `.searchable` de SwiftUI avec les champs pilotés par état de Compose 1.13 et des animations de recherche métaballe bidirectionnelles.',
      'פקדי הזנת הטקסט והחיפוש תואמים ל-`TextField`, `SecureField`, `TextEditor` ו-`.searchable` של SwiftUI, עם שדות מבוססי מצב של Compose 1.13 ואנימציות חיפוש מטאבול דו-כיווניות.',
    ],
    setup: [
      'Provide a live `Backdrop` via `LiquidBackdropBox` so floating pills and suggestion popovers render crisp refraction. Use `LiquidTheme(renderQuality = ...)` to switch between `Liquid`, `Frosted`, and `Solid`.',
      '通过 `LiquidBackdropBox` 提供共享背景，确保悬浮胶囊与搜索建议弹层具备清晰折射；可通过 `LiquidTheme(renderQuality = ...)` 在 `Liquid`、`Frosted` 与 `Solid` 间切换。',
      '`LiquidBackdropBox` で共有背景を提供すると、フローティング入力欄や検索候補の屈折が有効になります。`LiquidTheme(renderQuality = ...)` で `Liquid` / `Frosted` / `Solid` を切り替え可能です。',
      '`LiquidBackdropBox`로 공유 배경을 제공하면 플로팅 입력창과 추천 검색어 팝오버에 굴절이 적용됩니다. `LiquidTheme(renderQuality = ...)`로 `Liquid` / `Frosted` / `Solid`를 전환할 수 있습니다.',
      'Fournissez un `Backdrop` actif via `LiquidBackdropBox` afin que les capsules flottantes et les fenêtres de suggestions affichent une réfraction nette. Utilisez `LiquidTheme(renderQuality = ...)` pour basculer entre `Liquid`, `Frosted` et `Solid`.',
      'ספק `Backdrop` חי באמצעות `LiquidBackdropBox` כדי שגלולות צפות וחלוניות הצעות יציגו שבירה חדה. השתמש ב-`LiquidTheme(renderQuality = ...)` למעבר בין `Liquid`, `Frosted` ו-`Solid`.',
    ],
    requirements: [
      [
        '`LiquidTextField` uses `OutputTransformation?` (replacing deprecated `VisualTransformation`).',
        '`LiquidSecureField` is built on `BasicSecureTextField` with an optional `Show / Hide` reveal toggle.',
        'For `LiquidSearchBar` suggestions and scope bars, leave vertical space beneath the search pill.',
      ],
      [
        '`LiquidTextField` 使用 `OutputTransformation?`（已替代废弃的 `VisualTransformation`）。',
        '`LiquidSecureField` 基于 `BasicSecureTextField` 构建，内置可选的 `Show / Hide` 密文切换。',
        '启用 `LiquidSearchBar` 的搜索范围栏或补全建议时，请在搜索胶囊下方预留垂直空间。',
      ],
      [
        '`LiquidTextField` は非推奨の `VisualTransformation` に代わり `OutputTransformation?` を使用します。',
        '`LiquidSecureField` は `BasicSecureTextField` ベースで、表示/非表示の切り替えを内蔵します。',
        '`LiquidSearchBar` でスコープバーや候補を使う場合は下部に余白を確保してください。',
      ],
      [
        '`LiquidTextField`는 deprecated된 `VisualTransformation` 대신 `OutputTransformation?`을 사용합니다.',
        '`LiquidSecureField`는 `BasicSecureTextField` 기반으로 표시/숨기기 토글을 내장합니다.',
        '`LiquidSearchBar`에서 범위 막대나 추천 검색어를 사용할 경우 하단에 세로 공간을 확보하세요.',
      ],
      [
        '`LiquidTextField` utilise `OutputTransformation?` (remplaçant `VisualTransformation` obsolète).',
        '`LiquidSecureField` repose sur `BasicSecureTextField` avec un bouton optionnel personnalisable d’affichage/masquage.',
        'Pour les suggestions et barres de portée de `LiquidSearchBar`, laissez un espace vertical sous la barre de recherche.',
      ],
      [
        '`LiquidTextField` משתמש ב-`OutputTransformation?` (במקום `VisualTransformation` המיושן).',
        '`LiquidSecureField` מבוסס על `BasicSecureTextField` וכולל מתג הצגה/הסתרה אופציונלי הניתן להתאמה אישית.',
        'עבור הצעות וסרגלי תחום ב-`LiquidSearchBar`, השאר מרווח אנכי מתחת לשורת החיפוש.',
      ],
    ],
  },
  'selection-and-input': {
    intro: [
      'Selection and continuous-input controls — including the `LiquidSegmentedControl` sliding glass thumb and `LiquidChip` selectable filter pill extensions — deliver 4-substep spring droplet physics, optical lens thumbs, and native `AppleNative` Taptic Engine feedback.',
      '选择与连续输入组件（含 `LiquidSegmentedControl` 滑动玻璃分段控件与 `LiquidChip` 可选筛选标签胶囊扩展）提供 4 子步弹簧水滴物理、光学折射透镜滑块，并在状态切换、刻度步进与撞边瞬间自动触发原版 `AppleNative` Taptic Engine 触感。',
      '選択・連続入力コンポーネント（`LiquidSegmentedControl`・`LiquidChip` 拡張を含む）は 4 サブステップばね慣性と光学レンズつまみを備え、状態切り替え・目盛り・端衝突で `AppleNative` の Taptic 触覚を自動発動します。',
      '선택 및 연속 입력 컴포넌트(`LiquidSegmentedControl`, `LiquidChip` 확장 포함)는 4서브스텝 스프링 관성과 광학 렌즈 썸을 제공하며 상태 전환, 눈금 이동, 끝점 충돌 시 `AppleNative` Taptic 햅틱을 자동 실행합니다.',
      'Les contrôles de sélection et d’entrée continue — dont le curseur en verre coulissant `LiquidSegmentedControl` et les puces filtrables `LiquidChip` — offrent une physique de gouttelette à ressort en 4 sous-étapes, des curseurs optiques et le retour natif Taptic Engine `AppleNative`.',
      'פקדי בחירה וקלט רציף — כולל ההרחבות `LiquidSegmentedControl` עם ידית זכוכית מחליקה ו-`LiquidChip` לשבבי סינון — מספקים פיזיקת טיפות קפיצית ב-4 תת-צעדים, ידיות עדשה אופטית ומשוב Taptic Engine טבעי מסוג `AppleNative`.',
    ],
    setup: [
      'Wrap with `LiquidTheme` (default `hapticsPolicy = LiquidHapticsPolicy.AppleNative`) and `LiquidBackdropBox`. Customize per-control haptics using `LiquidHapticsPolicy.withOverrides(...)` or `Modifier.liquidSensoryFeedback(...)`.',
      '使用 `LiquidTheme`（默认 `hapticsPolicy = LiquidHapticsPolicy.AppleNative`）与 `LiquidBackdropBox` 包裹页面；如需按组件定制触感，可使用 `LiquidHapticsPolicy.withOverrides(...)` 或 `Modifier.liquidSensoryFeedback(...)`。',
      '`LiquidTheme`（既定 `hapticsPolicy = LiquidHapticsPolicy.AppleNative`）と `LiquidBackdropBox` で囲んでください。個別調整は `withOverrides(...)` や `Modifier.liquidSensoryFeedback(...)` で行えます。',
      '`LiquidTheme`(기본 `hapticsPolicy = LiquidHapticsPolicy.AppleNative`)과 `LiquidBackdropBox`로 감싸세요. 개별 햅틱 조정은 `withOverrides(...)` 또는 `Modifier.liquidSensoryFeedback(...)`를 사용합니다.',
      'Enveloppez avec `LiquidTheme` (par défaut `hapticsPolicy = LiquidHapticsPolicy.AppleNative`) et `LiquidBackdropBox`. Personnalisez le retour haptique par contrôle avec `LiquidHapticsPolicy.withOverrides(...)` ou `Modifier.liquidSensoryFeedback(...)`.',
      'עטוף ב-`LiquidTheme` (ברירת המחדל `hapticsPolicy = LiquidHapticsPolicy.AppleNative`) וב-`LiquidBackdropBox`. התאם משוב הפטי לכל פקד באמצעות `LiquidHapticsPolicy.withOverrides(...)` או `Modifier.liquidSensoryFeedback(...)`.',
    ],
    requirements: [
      [
        '`LiquidToggle` and `LiquidSlider` call `prepare()` on pointer down for low-latency iOS Taptic response.',
        '`LiquidDatePicker` (`Graphical`) caps width at `340.dp` with a fixed 6-week grid to prevent height jumps across months.',
        '`LiquidColorPicker` popover mode supports both declarative anchoring and `SurfaceController.showLiquidPopover`.',
      ],
      [
        '`LiquidToggle` 与 `LiquidSlider` 在按下瞬间自动调用 `prepare()`，消除 iOS Taptic Engine 唤醒延迟。',
        '`LiquidDatePicker`（`Graphical` 样式）最大宽度限制为 `340.dp` 并固定 6 周网格，切月不会出现高度突变。',
        '`LiquidColorPicker` 支持声明式气泡与命令式 `SurfaceController.showLiquidPopover`。',
      ],
      [
        '`LiquidToggle` と `LiquidSlider` は押下時に `prepare()` を呼び出し、iOS Taptic 遅延を抑えます。',
        '`LiquidDatePicker`（`Graphical`）は最大幅 `340.dp`・固定 6 週グリッドで月切り替え時の高さ変化を防ぎます。',
        '`LiquidColorPicker` は宣言的ポップオーバーと `SurfaceController.showLiquidPopover` の両方に対応します。',
      ],
      [
        '`LiquidToggle`과 `LiquidSlider`는 누름 시 `prepare()`를 호출해 iOS Taptic 지연을 최소화합니다.',
        '`LiquidDatePicker`(`Graphical`)는 최대 너비 `340.dp`와 고정 6주 격자로 월 변경 시 높이 점프를 방지합니다.',
        '`LiquidColorPicker`는 선언형 팝오버와 `SurfaceController.showLiquidPopover`를 모두 지원합니다.',
      ],
      [
        '`LiquidToggle` et `LiquidSlider` appellent `prepare()` dès le contact tactile pour minimiser la latence Taptic sur iOS.',
        '`LiquidDatePicker` (`Graphical`) limite la largeur à `340.dp` avec une grille fixe de 6 semaines afin d’éviter les sauts de hauteur d’un mois à l’autre.',
        'Le mode fenêtre contextuelle de `LiquidColorPicker` prend en charge l’ancrage déclaratif ainsi que `SurfaceController.showLiquidPopover`.',
      ],
      [
        '`LiquidToggle` ו-`LiquidSlider` קוראים ל-`prepare()` ברגע הנגיעה להקטנת השהיית ה-Taptic ב-iOS.',
        '`LiquidDatePicker` (`Graphical`) מגביל את הרוחב ל-`340.dp` עם רשת קבועה של 6 שבועות למניעת קפיצות גובה במעבר בין חודשים.',
        'מצב החלונית הקופצת של `LiquidColorPicker` תומך הן בעיגון דקלרטיבי והן ב-`SurfaceController.showLiquidPopover`.',
      ],
    ],
  },
  'navigation-and-toolbars': {
    intro: [
      'Navigation components — including `LiquidNavigationBar` large/inline collapsing titles and the `LiquidTabSearchOrb` detached search orb extension — replicate iOS 26/27 suspended glass tab bars, split views, sidebars, and floating bottom toolbars with triple-backdrop lens magnification and anti-ghosting geometric cutout.',
      '导航与工具栏组件（含 `LiquidNavigationBar` 大标题/内联折叠导航栏与 `LiquidTabSearchOrb` 独立搜索球扩展）复刻 iOS 26/27 悬浮流体标签栏、分栏导航、侧边栏与底部悬浮工具栏，具备三重背景透镜放大与反向几何零重影裁切。',
      'ナビゲーションコンポーネント（`LiquidNavigationBar`・`LiquidTabSearchOrb` 拡張を含む）は iOS 26/27 のフローティングタブバー・分割表示・サイドバー・下部ツールバーを、三重背景レンズ拡大とゴースト防止カットアウトで再現します。',
      '탐색 및 도구 막대 컴포넌트(`LiquidNavigationBar`, `LiquidTabSearchOrb` 확장 포함)는 삼중 백드롭 렌즈 확대와 잔상 방지 컷아웃으로 iOS 26/27 플로팅 탭 바, 분할 보기, 사이드바, 하단 도구 모음을 구현합니다.',
      'Les composants de navigation — y compris les titres réduits/larges de `LiquidNavigationBar` et l’extension d’orbe de recherche détaché `LiquidTabSearchOrb` — reproduisent les barres d’onglets en verre suspendues iOS 26/27, vues scindées, barres latérales et barres d’outils flottantes avec grossissement par triple lentille et découpe géométrique anti-fantôme.',
      'רכיבי הניווט — כולל כותרות גדולות/מתקפלות ב-`LiquidNavigationBar` והרחבת כדור החיפוש הנפרד `LiquidTabSearchOrb` — משחזרים סרגלי לשוניות צפים, תצוגות מפוצלות, סרגלי צד וסרגלי כלים תחתונים של iOS 26/27 עם הגדלת עדשת רקע משולשת וחיתוך גיאומטרי נגד רפאים.',
    ],
    setup: [
      'Supply a scrollable background via `LiquidBackdropBox` so `LiquidTabBar` and `LiquidFloatingToolbar` refract underlying content in real time. See [Liquid Glass System](../../guides/liquid-glass/) and [Native Haptics System](../../guides/haptics/) for full configuration.',
      '使用 `LiquidBackdropBox` 包裹可滚动内容，使 `LiquidTabBar` 与 `LiquidFloatingToolbar` 实时折射底层画面；光学渲染与触觉配置详见 [流体玻璃系统](../../guides/liquid-glass/) 与 [原生触觉马达系统](../../guides/haptics/)。',
      '`LiquidBackdropBox` でスクロール可能な背景を渡すと、`LiquidTabBar` やツールバーが背後のコンテンツを屈折します。詳細は [リキッドガラスシステム](../../guides/liquid-glass/) と [ネイティブ触覚システム](../../guides/haptics/) を参照してください。',
      '`LiquidBackdropBox`로 스크롤 배경을 전달하면 `LiquidTabBar`와 도구 모음이 하단 콘텐츠를 실시간으로 굴절시킵니다. 자세한 설정은 [리퀴드 글래스 시스템](../../guides/liquid-glass/) 및 [네이티브 햅틱 시스템](../../guides/haptics/)을 참고하세요.',
      'Fournissez un arrière-plan défilant via `LiquidBackdropBox` afin que `LiquidTabBar` et `LiquidFloatingToolbar` réfractent le contenu sous-jacent en temps réel. Consultez [Système Liquid Glass](../../guides/liquid-glass/) et [Système haptique natif](../../guides/haptics/) pour la configuration complète.',
      'ספק רקע נגלל באמצעות `LiquidBackdropBox` כדי ש-`LiquidTabBar` ו-`LiquidFloatingToolbar` ישברו את התוכן שמתחת בזמן אמת. לתצורה מלאה ראה [מערכת Liquid Glass](../../guides/liquid-glass/) ו-[מערכת ההפטיקה הטבעית](../../guides/haptics/).',
    ],
    requirements: [
      [
        '`LiquidTabBar` reserves extra room around the platter so the active droplet can expand and overhang smoothly.',
        'Crossing tab slots triggers `TabBarCross` (`Selection` haptic); releasing commits with `TabBarCommit` (`Light` impact).',
        'Pair `LiquidNavigationSplitView` with adaptive width checks for phone vs tablet/desktop layouts.',
      ],
      [
        '`LiquidTabBar` 在底盘周围保留了适当空间，用于水滴膨胀与边界弹性拉出。',
        '拖滑跨槽触发 `TabBarCross`（`Selection` 触感），松手落位触发 `TabBarCommit`（`Light` 轻震）。',
        '`LiquidNavigationSplitView` 可配合窗口宽度自适应切换手机单栏与平板/桌面分栏。',
      ],
      [
        '`LiquidTabBar` は液滴の拡大・オーバードラッグ用に周囲へ余白を確保します。',
        'タブ横断で `TabBarCross`（`Selection`）、指を離すと `TabBarCommit`（`Light`）の触覚が鳴ります。',
        '`LiquidNavigationSplitView` は画面幅に応じてスマホ・タブレット/デスクトップを切り替えます。',
      ],
      [
        '`LiquidTabBar`는 액적 확대와 오버드래그를 위해 주변 여백을 유지합니다.',
        '탭을 가로지를 때 `TabBarCross`(`Selection`), 놓을 때 `TabBarCommit`(`Light`) 햅틱이 발생합니다.',
        '`LiquidNavigationSplitView`는 화면 너비에 맞춰 모바일/태블릿/데스크톱 레이아웃을 전환합니다.',
      ],
      [
        '`LiquidTabBar` réserve un espace supplémentaire autour du plateau afin que la gouttelette active puisse s’étendre et dépasser en douceur.',
        'Le passage d’un onglet à l’autre déclenche `TabBarCross` (haptique `Selection`) ; le relâchement valide avec `TabBarCommit` (impact `Light`).',
        'Associez `LiquidNavigationSplitView` à une détection de largeur adaptative pour basculer entre téléphone et tablette/bureau.',
      ],
      [
        '`LiquidTabBar` שומר מרווח נוסף סביב המשטח כדי שהטיפה הפעילה תוכל להתרחב ולגלוש בצורה חלקה.',
        'מעבר בין לשוניות מפעיל `TabBarCross` (הפטיקה `Selection`); שחרור מקבע עם `TabBarCommit` (מכה `Light`).',
        'שלב את `LiquidNavigationSplitView` עם בדיקות רוחב אדפטיביות לפריסות טלפון מול טאבלט ושולחן עבודה.',
      ],
    ],
  },
  'lists-and-containers': {
    intro: [
      'Inset-grouped containers mirror SwiftUI `List`, `Table`, `DisclosureGroup`, `GroupBox`, `LabeledContent`, and `ContentUnavailableView`. Per iOS 26 HIG, content-layer cards default to opaque `Solid` surfaces for crisp legibility.',
      '容器与列表组件对齐 SwiftUI 的 `List`、`Table`、`DisclosureGroup`、`GroupBox`、`LabeledContent` 与 `ContentUnavailableView`。遵循 iOS 26 HIG 内容层规范，默认使用高可读性的 `Solid` 表面，也可按需切换玻璃材质。',
      'コンテナ・リストは SwiftUI の `List`・`Table`・`DisclosureGroup`・`GroupBox`・`LabeledContent`・`ContentUnavailableView` に準拠します。iOS 26 HIG に従いコンテンツ層は既定で不透明な `Solid` 面になります。',
      '리스트 및 컨테이너는 SwiftUI의 `List`, `Table`, `DisclosureGroup`, `GroupBox`, `LabeledContent`, `ContentUnavailableView`에 대응합니다. iOS 26 HIG에 따라 콘텐츠 계층은 기본적으로 선명한 `Solid` 표면을 사용합니다.',
      'Les conteneurs groupés reproduisent `List`, `Table`, `DisclosureGroup`, `GroupBox`, `LabeledContent` et `ContentUnavailableView` de SwiftUI. Conformément aux directives iOS 26 HIG, les cartes de contenu utilisent par défaut des surfaces opaques `Solid` pour une lisibilité optimale.',
      'מכלים מקובצים תואמים ל-`List`, `Table`, `DisclosureGroup`, `GroupBox`, `LabeledContent` ו-`ContentUnavailableView` של SwiftUI. בהתאם להנחיות iOS 26 HIG, כרטיסי שכבת התוכן משתמשים כברירת מחדל במשטחי `Solid` אטומים לקריאות חדה.',
    ],
    setup: [
      'Pass `surfaceStyle = LiquidGlassDefaults.regular()` or `frosted()` whenever you want translucent glass containers instead of the default `solid()` content-layer card.',
      '如需将列表或卡片改为半透明玻璃质感，显式传入 `surfaceStyle = LiquidGlassDefaults.regular()` 或 `frosted()` 即可。',
      '半透明のガラス表現が必要な場合は `surfaceStyle = LiquidGlassDefaults.regular()` または `frosted()` を指定してください。',
      '반투명 유리 질감이 필요하면 `surfaceStyle = LiquidGlassDefaults.regular()` 또는 `frosted()`를 전달하세요.',
      'Passez `surfaceStyle = LiquidGlassDefaults.regular()` ou `frosted()` lorsque vous souhaitez des conteneurs en verre translucide à la place de la carte `solid()` par défaut.',
      'העבר `surfaceStyle = LiquidGlassDefaults.regular()` או `frosted()` כאשר תרצה מכלי זכוכית שקופים למחצה במקום כרטיס ה-`solid()` כברירת מחדל.',
    ],
    requirements: [
      [
        'Interactive controls inside `LiquidListRow` (such as `LiquidToggle`) consume pointer events before the row highlight triggers.',
        'Destructive list rows fire `Notification(Warning)` under `AppleNative`; standard rows stay silent unless using `Expressive`.',
        'Swipe actions are provided via `LiquidSwipeActionsRow` with automatic 42% threshold haptics.',
      ],
      [
        '`LiquidListRow` 内部的拖拽子控件（如 `LiquidToggle`）优先消费手势，不会误触发整行点击高亮。',
        '`AppleNative` 策略下危险行触发 `Notification(Warning)`，普通行保持静默（切到 `Expressive` 可开启轻触感）。',
        '左右滑动操作通过 `LiquidSwipeActionsRow` 提供，内置 42% 阈值触感反馈。',
      ],
      [
        '`LiquidListRow` 内のドラッグ操作（`LiquidToggle` 等）は親行のハイライトを誤発動させません。',
        '`AppleNative` では破壊的行が `Notification(Warning)`、通常行は無音です。',
        'スワイプ操作は `LiquidSwipeActionsRow` を使い、42% しきい値触覚が自動で鳴ります。',
      ],
      [
        '`LiquidListRow` 내부의 드래그 컨트롤(`LiquidToggle` 등)은 부모 행의 클릭 하이라이트를 오작동시키지 않습니다.',
        '`AppleNative`에서는 위험 행만 `Notification(Warning)`이 발생하며 일반 행은 무음입니다.',
        '스와이프 동작은 `LiquidSwipeActionsRow`를 사용하며 42% 임계값 햅틱이 자동 적용됩니다.',
      ],
      [
        'Les contrôles interactifs dans `LiquidListRow` (comme `LiquidToggle`) consomment les événements tactiles avant le surlignage de la ligne.',
        'Les lignes destructives déclenchent `Notification(Warning)` sous `AppleNative` ; les lignes standard restent silencieuses sauf avec `Expressive`.',
        'Les actions par balayage sont fournies par `LiquidSwipeActionsRow` avec retour haptique automatique au seuil de 42 %.',
      ],
      [
        'פקדים אינטראקטיביים בתוך `LiquidListRow` (כגון `LiquidToggle`) צורכים אירועי מצביע לפני הפעלת הדגשת השורה.',
        'שורות הרסניות מפעילות `Notification(Warning)` תחת `AppleNative`; שורות רגילות נשארות שקטות אלא אם משתמשים ב-`Expressive`.',
        'פעולות החלקה מסופקות באמצעות `LiquidSwipeActionsRow` עם משוב הפטי אוטומטי בסף של 42%.',
      ],
    ],
  },
  indicators: {
    intro: [
      'Progress indicators, radial gauges, and Opalus indicator extensions (`LiquidBadge` count/dot badges, `LiquidPageControl` interactive dots, and `LiquidPullToRefreshIndicator` refresh droplets) feature smooth spring-animated fills, multi-stop gradients, and optional floating Liquid Glass platters.',
      '状态指示与仪表盘组件（含 `LiquidBadge` 数字/圆点徽章、`LiquidPageControl` 交互式分页圆点与 `LiquidPullToRefreshIndicator` 下拉刷新水滴扩展）提供平滑弹簧进度过渡、多段渐变色以及可选的悬浮流体玻璃底座。',
      'インジケータ・ゲージと拡張コンポーネント（`LiquidBadge`・`LiquidPageControl`・`LiquidPullToRefreshIndicator`）は、滑らかなスプリング補間・マルチストップグラデーション・任意のガラス台座を備えます。',
      '상태 표시기와 게이지 및 확장 컴포넌트(`LiquidBadge`, `LiquidPageControl`, `LiquidPullToRefreshIndicator`)는 스프링 기반 진행률 보간, 다중 그라데이션 및 선택적 글래스 플래터를 지원합니다.',
      'Les indicateurs de progression, jauges radiales et extensions Opalus (`LiquidBadge`, `LiquidPageControl` et `LiquidPullToRefreshIndicator`) offrent des remplissages animés par ressort, des dégradés multipoints et des plateaux Liquid Glass flottants en option.',
      'מחווני התקדמות, מדי חוגה והרחבות המחוון של Opalus (`LiquidBadge`, `LiquidPageControl` ו-`LiquidPullToRefreshIndicator`) כוללים מילויים מונפשי קפיץ, מעברי צבע מרובי עצירות ומשטחי Liquid Glass צפים אופציונליים.',
    ],
    setup: [
      'Enable `inGlassPlatter = true` when floating indicators over photos or scrolled lists so the indicator stays legible with subtle refraction.',
      '在图片或滚动列表上方悬浮展示时，设置 `inGlassPlatter = true` 可自动包裹流体玻璃底座以保障可读性。',
      '写真やリスト上に浮かせる場合は `inGlassPlatter = true` を有効にして視認性を確保してください。',
      '사진이나 스크롤 목록 위에 띄울 때는 `inGlassPlatter = true`를 켜서 가독성을 확보하세요.',
      'Activez `inGlassPlatter = true` lorsque vous faites flotter des indicateurs au-dessus de photos ou de listes défilantes afin de préserver la lisibilité grâce à une réfraction subtile.',
      'הפעל `inGlassPlatter = true` בעת ריחוף מחוונים מעל תמונות או רשימות נגללות כדי לשמור על קריאות עם שבירה עדינה.',
    ],
    requirements: [
      [
        'Pass `progress = null` to `LiquidProgressView` for indeterminate spinner/bar loops.',
        '`LiquidGauge` clamps spring overshoot cleanly so visuals never exceed `0%..100%`.',
        '`LiquidPullToRefreshIndicator` fires a light impact once as `pullProgress` crosses `>= 1f`.',
      ],
      [
        '向 `LiquidProgressView` 传入 `progress = null` 即可切换为不定态循环动画。',
        '`LiquidGauge` 对弹簧过冲做了像素边界钳制，视觉不会越出 `0%..100%`。',
        '`LiquidPullToRefreshIndicator` 在 `pullProgress` 首次跨过 `1f` 时自动触发一次轻震反馈。',
      ],
      [
        '`LiquidProgressView` に `progress = null` を渡すと不確定ループアニメーションになります。',
        '`LiquidGauge` はスプリングのオーバーシュートをクランプし `0%..100%` 内に収めます。',
        '`LiquidPullToRefreshIndicator` は `pullProgress >= 1f` 到達時に 1 回だけ軽い触覚を鳴らします。',
      ],
      [
        '`LiquidProgressView`에 `progress = null`을 전달하면 무한 루프 로딩 모드로 전환됩니다.',
        '`LiquidGauge`는 스프링 오버슈트를 클램프하여 시각적으로 `0%..100%`를 벗어나지 않습니다.',
        '`LiquidPullToRefreshIndicator`는 `pullProgress >= 1f` 도달 시 1회 가벼운 햅틱을 발생시킵니다.',
      ],
      [
        'Passez `progress = null` à `LiquidProgressView` pour une animation indéterminée en boucle.',
        '`LiquidGauge` borne proprement le dépassement du ressort pour que l’affichage reste dans `0%..100%`.',
        '`LiquidPullToRefreshIndicator` déclenche un léger impact haptique une seule fois lorsque `pullProgress` franchit `>= 1f`.',
      ],
      [
        'העבר `progress = null` אל `LiquidProgressView` עבור אנימציית טעינה אינסופית בלתי מוגדרת.',
        '`LiquidGauge` תוחם את גלישת הקפיץ כך שהתצוגה לעולם אינה חורגת מ-`0%..100%`.',
        '`LiquidPullToRefreshIndicator` מפעיל מכה קלה פעם אחת כאשר `pullProgress` חוצה `>= 1f`.',
      ],
    ],
  },
  presentations: {
    intro: [
      'Presentation overlays replicate SwiftUI `.alert`, `.confirmationDialog`, `.sheet`, `.popover`, and `.inspector` — alongside the `LiquidToast` floating notification and `LiquidTipView` TipKit card extensions — with dual declarative and coroutine-driven `SurfaceController.showLiquid*` APIs.',
      '弹窗与面板组件复刻 SwiftUI 的 `.alert`、`.confirmationDialog`、`.sheet`、`.popover` 与 `.inspector`，并包含 `LiquidToast` 浮动提示与 `LiquidTipView` TipKit 提示卡片扩展，同时支持声明式组件与基于协程的 `SurfaceController.showLiquid*` 命令式 API。',
      'プレゼンテーションは SwiftUI の `.alert`・`.confirmationDialog`・`.sheet`・`.popover`・`.inspector` と、`LiquidToast`・`LiquidTipView` 拡張を備え、宣言的 API とコルーチン駆動の `SurfaceController.showLiquid*` を両立します。',
      '대화상자 및 패널은 SwiftUI의 `.alert`, `.confirmationDialog`, `.sheet`, `.popover`, `.inspector`와 `LiquidToast`, `LiquidTipView` 확장을 제공하며 선언형 API와 코루틴 기반 `SurfaceController.showLiquid*`를 모두 지원합니다.',
      'Les superpositions de présentation reproduisent `.alert`, `.confirmationDialog`, `.sheet`, `.popover` et `.inspector` de SwiftUI — avec les extensions `LiquidToast` et `LiquidTipView` — via des API à la fois déclaratives et basées sur les coroutines `SurfaceController.showLiquid*`.',
      'שכבות ההצגה משחזרות את `.alert`, `.confirmationDialog`, `.sheet`, `.popover` ו-`.inspector` של SwiftUI — לצד ההרחבות `LiquidToast` ו-`LiquidTipView` — עם ממשקי API דקלרטיביים לצד ממשקי `SurfaceController.showLiquid*` מבוססי Coroutines.',
    ],
    setup: [
      'Wrap your app root with `SurfaceHost` (from `opalus-ui-core`) to use `useSurface().showLiquidPopover`, `showLiquidAlert`, `showLiquidSheet`, and `showLiquidConfirmationDialog`. See [Async Dialogs & SurfaceHost](../../guides/surface-dialogs/) for full details.',
      '在应用根部包裹 `opalus-ui-core` 提供的 `SurfaceHost`，即可使用 `useSurface().showLiquidPopover`、`showLiquidAlert`、`showLiquidSheet` 等挂起函数；完整架构详见 [异步弹窗与 SurfaceHost](../../guides/surface-dialogs/)。',
      'アプリのルートを `SurfaceHost` で囲むと `useSurface().showLiquidPopover` や `showLiquidAlert` 等の suspend API を利用できます。詳細は [非同期ダイアログと SurfaceHost](../../guides/surface-dialogs/) を参照してください。',
      '앱 루트를 `SurfaceHost`로 감싸면 `useSurface().showLiquidPopover`, `showLiquidAlert` 등의 suspend API를 사용할 수 있습니다. 자세한 내용은 [비동기 다이얼로그 및 SurfaceHost](../../guides/surface-dialogs/)를 참고하세요.',
      'Enveloppez la racine de votre application avec `SurfaceHost` (de `opalus-ui-core`) pour utiliser `useSurface().showLiquidPopover`, `showLiquidAlert`, `showLiquidSheet` et `showLiquidConfirmationDialog`. Voir [Dialogues asynchrones et SurfaceHost](../../guides/surface-dialogs/) pour tous les détails.',
      'עטוף את שורש האפליקציה ב-`SurfaceHost` (מתוך `opalus-ui-core`) כדי להשתמש ב-`useSurface().showLiquidPopover`, `showLiquidAlert`, `showLiquidSheet` ו-`showLiquidConfirmationDialog`. לפרטים מלאים ראה [דיאלוגים אסינכרוניים ו-SurfaceHost](../../guides/surface-dialogs/).',
    ],
    requirements: [
      [
        '`LiquidPopover` and `LiquidMenu` use draw-phase `LiquidSurfaceMorph` and `CompositingStrategy.ModulateAlpha` so trigger and card shadows fade smoothly without square clipping.',
        '`LiquidToast` fires semantic `Success` / `Warning` / `Error` notification haptics automatically when popping in.',
        '`LiquidTipView` supports `visible: Boolean = true` for iOS TipKit animated enter/exit transitions.',
      ],
      [
        '`LiquidPopover` 与 `LiquidMenu` 采用绘制阶段 `LiquidSurfaceMorph` 与 `CompositingStrategy.ModulateAlpha`，确保触发器与卡片阴影对称渐变且无方形裁切。',
        '`LiquidToast` 弹出时按 `LiquidToastTone` 自动触发 `Success` / `Warning` / `Error` 通知马达波形。',
        '`LiquidTipView` 支持 `visible: Boolean = true` 参数，驱动 iOS TipKit 风格的渐显展开与收起动画。',
      ],
      [
        '`LiquidPopover` と `LiquidMenu` は `LiquidSurfaceMorph` と `ModulateAlpha` により、角のある影切れなく滑らかに影が変化します。',
        '`LiquidToast` は表示時に `tone` に応じて `Success` / `Warning` / `Error` の通知触覚を自動発動します。',
        '`LiquidTipView` は `visible: Boolean = true` で iOS TipKit 風の開閉アニメーションを行います。',
      ],
      [
        '`LiquidPopover`와 `LiquidMenu`는 `LiquidSurfaceMorph`와 `ModulateAlpha`로 사각형 그림자 잘림 없이 부드럽게 전환됩니다.',
        '`LiquidToast`는 표시 시 `tone`에 따라 `Success` / `Warning` / `Error` 알림 햅틱을 자동 실행합니다.',
        '`LiquidTipView`는 `visible: Boolean = true`로 iOS TipKit 스타일 열기/닫기 애니메이션을 제공합니다.',
      ],
      [
        '`LiquidPopover` et `LiquidMenu` utilisent `LiquidSurfaceMorph` en phase de dessin et `CompositingStrategy.ModulateAlpha` pour des ombres fondues sans découpe carrée.',
        '`LiquidToast` déclenche automatiquement les retours haptiques sémantiques `Success` / `Warning` / `Error` lors de son apparition.',
        '`LiquidTipView` prend en charge `visible: Boolean = true` pour des transitions d’entrée/sortie animées de style iOS TipKit.',
      ],
      [
        '`LiquidPopover` ו-`LiquidMenu` משתמשים ב-`LiquidSurfaceMorph` בשלב הציור וב-`CompositingStrategy.ModulateAlpha` כך שצללי הטריגר והכרטיס דוהים בצורה חלקה ללא חיתוך מרובע.',
        '`LiquidToast` מפעיל אוטומטית משוב הפטי סמנטי מסוג `Success` / `Warning` / `Error` בעת ההופעה.',
        '`LiquidTipView` תומך ב-`visible: Boolean = true` עבור מעברי כניסה ויציאה מונפשים בסגנון iOS TipKit.',
      ],
    ],
  },
  'glass-effects': {
    intro: [
      'Low-level optical primitives powering the entire library: `LiquidGlassSurface` (`.glassEffect`) and `LiquidMetaballContainer` (`GlassEffectContainer`) with GPU SDF smooth-union shaders, three render quality tiers, and built-in automatic prewarming.',
      '驱动整个组件库的底层光学原语：`LiquidGlassSurface`（对应 `.glassEffect`）与 `LiquidMetaballContainer`（对应 `GlassEffectContainer`），内置 GPU SDF 融球着色器、三档渲染画质与自动预热管线。',
      'ライブラリ全体を支える光学プリミティブ：`LiquidGlassSurface`（`.glassEffect`）と `LiquidMetaballContainer`（`GlassEffectContainer`）。GPU SDF 融合シェーダー・3 段階画質・自動事前準備を内蔵します。',
      '전체 라이브러리를 구동하는 광학 프리미티브: `LiquidGlassSurface`(`.glassEffect`)와 `LiquidMetaballContainer`(`GlassEffectContainer`). GPU SDF 융합 셰이더, 3단계 화질, 자동 예열을 내장합니다.',
      'Primitives optiques bas niveau au cœur de toute la bibliothèque : `LiquidGlassSurface` (`.glassEffect`) et `LiquidMetaballContainer` (`GlassEffectContainer`), avec shaders GPU SDF d’union fluide, trois niveaux de qualité de rendu et préchauffage automatique intégré.',
      'פרימיטיבים אופטיים ברמה נמוכה המניעים את כל הספרייה: `LiquidGlassSurface` (`.glassEffect`) ו-`LiquidMetaballContainer` (`GlassEffectContainer`), עם הצללות GPU SDF לאיחוד חלק, שלוש רמות איכות עיבוד וחימום מוקדם אוטומטי מובנה.',
    ],
    setup: [
      'Configure global optics, quality tier (`Liquid`, `Frosted`, `Solid`), shader prewarming (`prewarmShaders = true`), and native haptics (`hapticsPolicy = LiquidHapticsPolicy.AppleNative`) directly on `LiquidTheme`. For deep dives, see [Liquid Glass System](../../guides/liquid-glass/) and [Layout & Scroll Effects](../../guides/layout-effects/).',
      '直接在 `LiquidTheme` 上统一配置全局光学参数、三档画质（`Liquid` / `Frosted` / `Solid`）、自动着色器预热（`prewarmShaders = true`）与原生马达策略（`hapticsPolicy = LiquidHapticsPolicy.AppleNative`）。深入说明详见 [流体玻璃系统](../../guides/liquid-glass/) 与 [同心圆角与滚动边缘效果](../../guides/layout-effects/)。',
      '`LiquidTheme` で画質（`Liquid` / `Frosted` / `Solid`）、シェーダー自動事前準備（`prewarmShaders = true`）、ネイティブ触覚（`hapticsPolicy = LiquidHapticsPolicy.AppleNative`）を一括設定できます。詳細は [リキッドガラスシステム](../../guides/liquid-glass/) と [レイアウト・スクロール効果](../../guides/layout-effects/) を参照してください。',
      '`LiquidTheme`에서 화질(`Liquid` / `Frosted` / `Solid`), 셰이더 자동 예열(`prewarmShaders = true`), 네이티브 햅틱(`hapticsPolicy = LiquidHapticsPolicy.AppleNative`)을 일괄 설정할 수 있습니다. 자세한 내용은 [리퀴드 글래스 시스템](../../guides/liquid-glass/)과 [레이아웃 및 스크롤 효과](../../guides/layout-effects/)를 참고하세요.',
      'Configurez l’optique globale, le niveau de qualité (`Liquid`, `Frosted`, `Solid`), le préchauffage des shaders (`prewarmShaders = true`) et l’haptique native (`hapticsPolicy = LiquidHapticsPolicy.AppleNative`) directement sur `LiquidTheme`. Pour approfondir, consultez [Système Liquid Glass](../../guides/liquid-glass/) et [Effets de mise en page et de défilement](../../guides/layout-effects/).',
      'הגדר אופטיקה גלובלית, רמת איכות (`Liquid`, `Frosted`, `Solid`), חימום מוקדם של הצללות (`prewarmShaders = true`) והפטיקה טבעית (`hapticsPolicy = LiquidHapticsPolicy.AppleNative`) ישירות ב-`LiquidTheme`. להעמקה ראה [מערכת Liquid Glass](../../guides/liquid-glass/) ו-[אפקטי פריסה וגלילה](../../guides/layout-effects/).',
    ],
    requirements: [
      [
        '`LiquidRenderQuality.Liquid` (renamed from `Ultra`) enables full refraction, chromatic aberration, and Metaball fusion.',
        '`LiquidGlassPrewarm` runs automatically inside `LiquidTheme` with `0×0` layout footprint and `64dp × 48dp` inner draw bounds, then self-unmounts once per process.',
        'Never include a glass surface inside its own `layerBackdrop` capture to avoid recursive feedback loops.',
      ],
      [
        '`LiquidRenderQuality.Liquid`（原 `Ultra`）启用完整折射、色散与 Metaball 融球融合效果。',
        '`LiquidTheme` 内置零占位 `LiquidGlassPrewarm`（外层 `0×0`、内层真实 `64dp × 48dp`），单进程分 3 阶段错帧预热后自动卸载。',
        '不要将玻璃表面自身包含在其采样的 `layerBackdrop` 内，以免引发递归采样。',
      ],
      [
        '`LiquidRenderQuality.Liquid`（旧 `Ultra`）は完全な屈折・色収差・メタボール融合を有効にします。',
        '`LiquidTheme` は `0×0` レイアウト占用の `LiquidGlassPrewarm` を自動実行し、プロセスごとに 1 回だけ事前準備後にアンマウントします。',
        'ガラス面自身をサンプリング対象の `layerBackdrop` に含めないでください。',
      ],
      [
        '`LiquidRenderQuality.Liquid`(구 `Ultra`)는 전체 굴절, 색수차, 메타볼 융합을 활성화합니다.',
        '`LiquidTheme`는 `0×0` 레이아웃 점유의 `LiquidGlassPrewarm`을 프로세스당 1회 자동 실행 후 해제합니다.',
        '유리 표면 자체를 샘플링 대상 `layerBackdrop`에 포함하지 마세요.',
      ],
      [
        '`LiquidRenderQuality.Liquid` (anciennement `Ultra`) active la réfraction complète, l’aberration chromatique et la fusion métaballe.',
        '`LiquidGlassPrewarm` s’exécute automatiquement dans `LiquidTheme` avec une empreinte de mise en page `0×0` et une zone de dessin interne `64dp × 48dp`, puis se démonte une fois par processus.',
        'N’incluez jamais une surface en verre dans sa propre capture `layerBackdrop` afin d’éviter toute boucle récursive.',
      ],
      [
        '`LiquidRenderQuality.Liquid` (ששמו הקודם היה `Ultra`) מפעיל שבירה מלאה, סטייה כרומטית ואיחוד מטאבול.',
        '`LiquidGlassPrewarm` פועל אוטומטית בתוך `LiquidTheme` עם טביעת פריסה `0×0` וגבולות ציור פנימיים של `64dp × 48dp`, ולאחר מכן מסיר את עצמו פעם אחת לכל תהליך.',
        'לעולם אל תכלול משטח זכוכית בתוך לכידת ה-`layerBackdrop` של עצמו כדי למנוע לולאות משוב רקורסיביות.',
      ],
    ],
  },
};
