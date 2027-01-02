// Component guide definitions in [en, zh, ja, ko, fr, he] order.
export const guidesPart1 = {
  "LiquidButton": {
    "shortDesc": [
      "Liquid Glass button with 7 material styles and spring press physics.",
      "提供 7 种材质样式与弹簧按压物理的流体玻璃按钮。",
      "7 種のマテリアルとばね押下物理を備えた流体ガラスボタン。",
      "7가지 재질 스타일과 스프링 누름 물리를 갖춘 리퀴드 글래스 버튼.",
      "Bouton Liquid Glass avec 7 styles de matériau et physique d’appui à ressort.",
      "כפתור Liquid Glass עם 7 סגנונות חומר ופיזיקת לחיצה קפיצית."
    ],
    "useCase": [
      "Primary & secondary actions",
      "主要与次要操作",
      "主要・補助アクション",
      "주요 및 보조 동작",
      "Actions principales et secondaires",
      "פעולות ראשיות ומשניות"
    ],
    "summary": [
      "`LiquidButton` is the core action control aligned with SwiftUI `Button` and `.buttonStyle(.glass / .glassProminent)`. It supports 7 material styles (`Glass`, `GlassProminent`, `Secondary`, `Solid`, `Clear`, `Tinted`, `Plain`), elastic finger-pull deformation, inertia caustic sheen, and automatic black/white contrast for any RGB `tint`.",
      "`LiquidButton` 是对齐 SwiftUI `Button` 与 `.buttonStyle(.glass / .glassProminent)` 的核心操作按钮，内置 `Glass`、`GlassProminent`、`Secondary`、`Solid`、`Clear`、`Tinted`、`Plain` 7 种材质，具备按压微膨胀、拖拽回弹与任意 RGB 主题色的亮度自适应前景色。",
      "`LiquidButton` は SwiftUI `Button` に準拠したコアアクションボタンです。`Solid` を含む 7 種のスタイル、押下時の膨張と弾性ドラッグ、任意の RGB `tint` に応じた自動コントラスト調整を備えます。",
      "`LiquidButton`은 SwiftUI `Button`에 대응하는 핵심 동작 버튼입니다. `Solid`를 포함한 7가지 스타일, 탄성 누름/드래그 물리 및 임의 RGB `tint` 자동 명암 대비를 지원합니다.",
      "`LiquidButton` est le contrôle d’action principal aligné sur `Button` et `.buttonStyle(.glass / .glassProminent)` de SwiftUI. Il prend en charge 7 styles de matériau (`Glass`, `GlassProminent`, `Secondary`, `Solid`, `Clear`, `Tinted`, `Plain`), la déformation élastique au glisser du doigt, l’éclat caustique par inertie et le contraste automatique noir/blanc pour toute teinte RVB `tint`.",
      "`LiquidButton` הוא פקד הפעולה המרכזי התואם ל-`Button` ול-`.buttonStyle(.glass / .glassProminent)` של SwiftUI. הוא תומך ב-7 סגנונות חומר (`Glass`, `GlassProminent`, `Secondary`, `Solid`, `Clear`, `Tinted`, `Plain`), עיוות אלסטי במשיכת אצבע, ברק קאוסטי אינרציאלי וניגודיות אוטומטית שחור/לבן לכל גוון RGB ב-`tint`."
    ],
    "highlights": [
      [
        "7 styles including opaque `Solid`, plus `Confirm`, `Cancel`, and `Destructive` roles.",
        "Optional hold-to-repeat via `repeatBehavior` (450ms delay, 110ms interval).",
        "Silent under `AppleNative` except `Destructive` (`Warning`); enable soft taps with `Expressive` or `withOverrides`."
      ],
      [
        "支持包含不透明 `Solid` 在内的 7 种材质与 `Confirm` / `Cancel` / `Destructive` 语义角色。",
        "通过 `repeatBehavior` 支持长按连发（延迟 450ms，间隔 110ms）。",
        "`AppleNative` 下仅危险按钮触发 `Warning` 马达；切到 `Expressive` 或 `withOverrides` 可开启轻触感。"
      ],
      [
        "不透明 `Solid` を含む 7 スタイルと `Confirm` / `Cancel` / `Destructive` ロール。",
        "`repeatBehavior` による長押しリピート（450ms 遅延、110ms 間隔）。",
        "`AppleNative` では破壊的ロールのみ `Warning`、通常は `Expressive` や `withOverrides` で有効化。"
      ],
      [
        "불투명 `Solid` 포함 7가지 스타일과 `Confirm` / `Cancel` / `Destructive` 역할.",
        "`repeatBehavior`로 길게 눌러 반복 실행(450ms 대기, 110ms 간격).",
        "`AppleNative`에서는 위험 버튼만 `Warning` 햅틱, 일반 버튼은 `Expressive` 또는 `withOverrides`로 활성화."
      ],
      [
        "7 styles dont le mode opaque `Solid`, plus les rôles `Confirm`, `Cancel` et `Destructive`.",
        "Répétition par appui prolongé en option via `repeatBehavior` (délai 450 ms, intervalle 110 ms).",
        "Silencieux sous `AppleNative` sauf `Destructive` (`Warning`) ; activez les clics doux avec `Expressive` ou `withOverrides`."
      ],
      [
        "7 סגנונות כולל `Solid` אטום, וכן תפקידי `Confirm`, `Cancel` ו-`Destructive`.",
        "חזרה בלחיצה ממושכת אופציונלית דרך `repeatBehavior` (השהיה של 450ms, מרווח של 110ms).",
        "שקט תחת `AppleNative` מלבד `Destructive` (`Warning`); ניתן להפעיל הקשות עדינות עם `Expressive` או `withOverrides`."
      ]
    ],
    "usage": "var count by remember { mutableIntStateOf(0) }\nLiquidButton(\n    onClick = { count++ },\n    style = LiquidButtonStyle.GlassProminent\n) {\n    Text(\"Pressed $count times\")\n}"
  },
  "LiquidEditButton": {
    "shortDesc": [
      "Edit / Done toggle button with smooth single-capsule crossfade.",
      "单胶囊色值与内容交叉渐变的 Edit / Done 切换按钮。",
      "単一カプセルで色とラベルが滑らかに遷移する編集切替ボタン。",
      "단일 캡슐 색상과 콘텐츠가 부드럽게 전환되는 편집 토글 버튼.",
      "Bouton bascule Modifier / Terminé avec fondu fluide sur capsule unique.",
      "כפתור החלפה עריכה / סיום עם מעבר חלק בגלולה אחת."
    ],
    "useCase": [
      "Toggle list editing mode",
      "切换列表编辑状态",
      "リスト編集モード切替",
      "목록 편집 모드 전환",
      "Basculer le mode édition d’une liste",
      "החלפת מצב עריכה ברשימה"
    ],
    "summary": [
      "`LiquidEditButton` mirrors SwiftUI `EditButton`, transitioning seamlessly between `Edit` (`Glass`) and `Done` (`GlassProminent`). It animates surface, border, and foreground colors with `animateColorAsState(tween(220))` on a single `LiquidButton` capsule plus inner `AnimatedContent` crossfade to prevent double-capsule jitter.",
      "`LiquidEditButton` 对齐 SwiftUI `EditButton`，在单颗 `LiquidButton` 胶囊内通过 `animateColorAsState(tween(220))` 平滑淡变背景、边框与文字色，配合内部 `AnimatedContent` 交叉淡入淡出，彻底消除双胶囊切换抖动。",
      "`LiquidEditButton` は SwiftUI `EditButton` に準拠し、単一カプセル上で背景・枠・文字色を 220ms で滑らかに補間しつつアイコンと文字をクロスフェードさせます。",
      "`LiquidEditButton`은 SwiftUI `EditButton`에 대응하며 단일 캡슐의 배경, 테두리, 텍스트 색상을 220ms 동안 부드럽게 전환하고 아이콘과 문구를 크로스페이드합니다.",
      "`LiquidEditButton` reproduit `EditButton` de SwiftUI en passant de manière fluide entre `Edit` (`Glass`) et `Done` (`GlassProminent`). Il anime les couleurs de surface, bordure et premier plan via `animateColorAsState(tween(220))` sur une seule capsule `LiquidButton` afin d’éviter tout saut visuel.",
      "`LiquidEditButton` משחזר את `EditButton` של SwiftUI במעבר חלק בין `Edit` (`Glass`) ל-`Done` (`GlassProminent`). הוא מנפיש את צבעי המשטח, המסגרת והחזית באמצעות `animateColorAsState(tween(220))` על גלולת `LiquidButton` יחידה כדי למנוע ריצוד."
    ],
    "highlights": [
      [
        "Leave `style = null` for automatic animated transitions between `Glass` and `GlassProminent`.",
        "Eliminates layout jitter during rapid `isEditing` toggles.",
        "Inherits `LiquidButton` press physics and `LiquidHapticSource.Button` policy."
      ],
      [
        "保持 `style = null` 即可自动在 `Glass` 与 `GlassProminent` 间平滑渐变。",
        "快速切换 `isEditing` 时无双胶囊重叠或水平抖动。",
        "复用 `LiquidButton` 按压物理与 `LiquidHapticSource.Button` 马达策略。"
      ],
      [
        "`style = null` のままにすると `Glass` ↔ `GlassProminent` の色遷移が自動で有効になります。",
        "高速な `isEditing` 切り替えでも二重カプセルや揺れが発生しません。",
        "`LiquidButton` の押下物理と `LiquidHapticSource.Button` ポリシーを継承します。"
      ],
      [
        "`style = null` 유지 시 `Glass` ↔ `GlassProminent` 색상 전환이 자동 적용됩니다.",
        "빠른 `isEditing` 전환에도 이중 캡슐 겹침이나 흔들림이 없습니다.",
        "`LiquidButton` 누름 물리와 `LiquidHapticSource.Button` 정책을 상속합니다."
      ],
      [
        "Laissez `style = null` pour des transitions automatiques entre `Glass` et `GlassProminent`.",
        "Élimine les secousses de mise en page lors de bascules rapides de `isEditing`.",
        "Hérite de la physique d’appui de `LiquidButton` et de la politique `LiquidHapticSource.Button`."
      ],
      [
        "השאר `style = null` למעבר מונפש אוטומטי בין `Glass` ל-`GlassProminent`.",
        "מונע ריצוד בפריסה בעת החלפה מהירה של `isEditing`.",
        "יורש את פיזיקת הלחיצה של `LiquidButton` ואת מדיניות `LiquidHapticSource.Button`."
      ]
    ],
    "usage": "var isEditing by remember { mutableStateOf(false) }\nLiquidEditButton(\n    isEditing = isEditing,\n    onToggle = { isEditing = it }\n)"
  },
  "LiquidPasteButton": {
    "shortDesc": [
      "Semantic clipboard paste action button.",
      "语义化剪贴板粘贴快捷按钮。",
      "セマンティックな貼り付けアクションボタン。",
      "시맨틱 클립보드 붙여넣기 버튼.",
      "Bouton sémantique de collage depuis le presse-papiers.",
      "כפתור סמנטי להדבקה מהלוח."
    ],
    "useCase": [
      "Quick clipboard paste",
      "快捷粘贴操作",
      "クリップボード貼り付け",
      "빠른 붙여넣기",
      "Collage rapide depuis le presse-papiers",
      "הדבקה מהירה מהלוח"
    ],
    "summary": [
      "`LiquidPasteButton` mirrors SwiftUI `PasteButton` as a pre-styled `LiquidButton` with a built-in paste glyph and localized action label. It preserves full Liquid Glass optics, press swell, and `LiquidTheme` theming.",
      "`LiquidPasteButton` 对齐 SwiftUI `PasteButton`，内置粘贴图标与语义标签，复用 `LiquidButton` 的全部流体玻璃材质、按压膨胀与主题配色能力。",
      "`LiquidPasteButton` は SwiftUI `PasteButton` 準拠のペースト用ショートカットボタンで、アイコンと `LiquidButton` の流体ガラス表現をそのまま利用できます。",
      "`LiquidPasteButton`은 SwiftUI `PasteButton`에 대응하는 붙여넣기 단축 버튼으로 아이콘과 `LiquidButton`의 리퀴드 글래스 표현을 그대로 활용합니다.",
      "`LiquidPasteButton` reproduit `PasteButton` de SwiftUI sous forme de `LiquidButton` pré-stylisé avec icône de collage intégrée et libellé personnalisable. Il conserve toute l’optique Liquid Glass et le thème `LiquidTheme`.",
      "`LiquidPasteButton` משחזר את `PasteButton` של SwiftUI כ-`LiquidButton` מעוצב מראש עם סמל הדבקה מובנה ותווית הניתנת להתאמה. הוא שומר על מלוא האופטיקה של Liquid Glass והעיצוב של `LiquidTheme`."
    ],
    "highlights": [
      [
        "Built-in paste glyph aligned with iOS semantic actions.",
        "Defaults to `LiquidButtonStyle.GlassProminent` / `Small` sizing.",
        "Supports all `LiquidButton` styles and `LiquidTheme` tints."
      ],
      [
        "内置符合 iOS 规范的粘贴矢量图标。",
        "直接委托 `LiquidButton`，支持全部样式与尺寸档位。",
        "自动继承主题强调色与触觉反馈策略。"
      ],
      [
        "iOS 準拠のペーストアイコンを内蔵。",
        "`LiquidButton` に委譲し、全スタイル・サイズに対応。",
        "テーマ色と触覚ポリシーを自動継承。"
      ],
      [
        "iOS 규격 붙여넣기 아이콘 내장.",
        "`LiquidButton`에 위임해 모든 스타일과 크기 지원.",
        "테마 색상과 햅틱 정책 자동 상속."
      ],
      [
        "Icône de collage intégrée alignée sur les actions sémantiques iOS.",
        "Utilise par défaut `LiquidButtonStyle.GlassProminent` en taille `Small`.",
        "Prend en charge tous les styles `LiquidButton` et teintes `LiquidTheme`."
      ],
      [
        "סמל הדבקה מובנה התואם לפעולות הסמנטיות של iOS.",
        "ברירת המחדל היא `LiquidButtonStyle.GlassProminent` בגודל `Small`.",
        "תומך בכל סגנונות `LiquidButton` ובגווני `LiquidTheme`."
      ]
    ],
    "usage": "LiquidPasteButton(\n    onPaste = { /* read clipboard */ },\n    label = \"Paste\"\n)"
  },
  "LiquidLink": {
    "shortDesc": [
      "Hyperlink-styled Liquid button with external link glyph.",
      "带外链图标的流体语义链接按钮。",
      "外部リンクアイコン付きのリンクボタン。",
      "외부 링크 아이콘이 포함된 시맨틱 링크 버튼.",
      "Bouton Liquid stylisé en lien hypertexte avec icône de lien externe.",
      "כפתור Liquid בסגנון קישור עם סמל קישור חיצוני."
    ],
    "useCase": [
      "Open URLs or external docs",
      "打开外部链接与文档",
      "URL や外部ドキュメントを開く",
      "외부 URL 및 문서 열기",
      "Ouvrir des URL ou une documentation externe",
      "פתיחת כתובות URL או תיעוד חיצוני"
    ],
    "summary": [
      "`LiquidLink` mirrors SwiftUI `Link` with a compact plain button layout and an inline open-in-new icon. Use it inside lists, forms, or footers to open external pages without adding heavy chrome.",
      "`LiquidLink` 对齐 SwiftUI `Link`，默认采用轻量 `Plain` 样式与外链图标，适合放在列表、设置页脚或说明卡片中打开外部链接。",
      "`LiquidLink` は SwiftUI `Link` 準拠の軽量リンクボタンで、`Plain` スタイルと外部リンクアイコンを備えます。",
      "`LiquidLink`는 SwiftUI `Link`에 대응하는 경량 링크 버튼으로 `Plain` 스타일과 외부 링크 아이콘을 제공합니다.",
      "`LiquidLink` reproduit `Link` de SwiftUI avec une mise en page compacte `Plain` et une icône d’ouverture externe intégrée. Idéal dans les listes, formulaires ou pieds de page sans alourdir l’interface.",
      "`LiquidLink` משחזר את `Link` של SwiftUI בפריסת כפתור `Plain` קומפקטית עם סמל פתיחה חיצונית. מתאים לרשימות, טפסים וכותרות תחתונות ללא עומס חזותי."
    ],
    "highlights": [
      [
        "Compact `Plain` default avoids visual clutter.",
        "Pairs crisp label typography with `LiquidGlyphOpenInNew`.",
        "Customizable `style` and `size` to promote into a glass pill when needed."
      ],
      [
        "默认 `Plain` 轻量样式，避免干扰正文层级。",
        "内置 `LiquidGlyphOpenInNew` 矢量图标。",
        "支持按需切换 `style` / `size` 升级为玻璃胶囊。"
      ],
      [
        "既定 `Plain` で本文を妨げない軽量表示。",
        "`LiquidGlyphOpenInNew` アイコンを内蔵。",
        "必要に応じて `style` / `size` でガラスカプセルに変更可能。"
      ],
      [
        "기본 `Plain` 스타일로 본문 시각 부담을 줄임.",
        "`LiquidGlyphOpenInNew` 아이콘 내장.",
        "필요 시 `style` / `size`로 유리 캡슐로 전환 가능."
      ],
      [
        "Style `Plain` compact par défaut pour éviter toute surcharge visuelle.",
        "Associe une typographie nette à `LiquidGlyphOpenInNew`.",
        "Paramètres `style` et `size` personnalisables pour le transformer en capsule de verre."
      ],
      [
        "סגנון `Plain` קומפקטי כברירת מחדל למניעת עומס חזותי.",
        "משלב טיפוגרפיה חדה עם `LiquidGlyphOpenInNew`.",
        "ניתן להתאים `style` ו-`size` כדי להפוך אותו לגלולת זכוכית לפי צורך."
      ]
    ],
    "usage": "LiquidLink(\n    label = \"Opalus Documentation\",\n    onOpen = { /* open URL */ }\n)"
  },
  "LiquidShareLink": {
    "shortDesc": [
      "Semantic share button with iOS share glyph.",
      "带 iOS 分享图标的语义操作按钮。",
      "iOS 共有アイコン付きの共有ボタン。",
      "iOS 공유 아이콘이 포함된 공유 버튼.",
      "Bouton de partage sémantique avec icône de partage iOS.",
      "כפתור שיתוף סמנטי עם סמל השיתוף של iOS."
    ],
    "useCase": [
      "Trigger share sheet or export",
      "唤起分享面板或导出",
      "共有シートや書き出し",
      "공유 시트 및 내보내기",
      "Ouvrir la feuille de partage ou exporter",
      "פתיחת תפריט שיתוף או ייצוא"
    ],
    "summary": [
      "`LiquidShareLink` mirrors SwiftUI `ShareLink` with an integrated share glyph and `Glass` capsule styling. Connect `onShare` to your platform share sheet, clipboard export, or custom dialog.",
      "`LiquidShareLink` 对齐 SwiftUI `ShareLink`，内置分享图标与玻璃胶囊外观，点击回调 `onShare` 可直接连接平台系统分享面板或导出逻辑。",
      "`LiquidShareLink` は SwiftUI `ShareLink` 準拠の共有ボタンです。`onShare` に各プラットフォームの共有シートや書き出し処理を接続します。",
      "`LiquidShareLink`는 SwiftUI `ShareLink`에 대응하는 공유 버튼입니다. `onShare`에 플랫폼 공유 시트나 내보내기 로직을 연결합니다.",
      "`LiquidShareLink` reproduit `ShareLink` de SwiftUI avec icône de partage intégrée et style capsule `Glass`. Reliez `onShare` à la feuille de partage système, au presse-papiers ou à votre dialogue personnalisé.",
      "`LiquidShareLink` משחזר את `ShareLink` של SwiftUI עם סמל שיתוף מובנה ועיצוב גלולת `Glass`. חבר את `onShare` לגיליון השיתוף של המערכת, ללוח או לתיבת דו-שיח מותאמת."
    ],
    "highlights": [
      [
        "Built-in `LiquidGlyphShare` icon with balanced spacing.",
        "Delegates directly to `LiquidButton` for fluid press physics.",
        "Works seamlessly inside toolbars, headers, and cards."
      ],
      [
        "内置 `LiquidGlyphShare` 分享图标与协调间距。",
        "直接复用 `LiquidButton` 流体按压动效。",
        "适合放入工具栏、导航栏与详情卡片。"
      ],
      [
        "`LiquidGlyphShare` を適切な余白で配置。",
        "`LiquidButton` の押下物理をそのまま利用。",
        "ツールバーやヘッダー、カード内で自然に馴染みます。"
      ],
      [
        "`LiquidGlyphShare` 아이콘과 균형 잡힌 간격.",
        "`LiquidButton`의 누름 물리를 그대로 사용.",
        "도구 모음, 헤더, 카드 안에서 자연스럽게 어울립니다."
      ],
      [
        "Icône `LiquidGlyphShare` intégrée avec espacement équilibré.",
        "Délègue directement à `LiquidButton` pour une physique d’appui fluide.",
        "S’intègre naturellement dans les barres d’outils, en-têtes et cartes."
      ],
      [
        "סמל `LiquidGlyphShare` מובנה עם ריווח מאוזן.",
        "מבוסס ישירות על `LiquidButton` לפיזיקת לחיצה חלקה.",
        "משתלב בטבעיות בסרגלי כלים, כותרות וכרטיסים."
      ]
    ],
    "usage": "LiquidShareLink(\n    label = \"Share\",\n    onShare = { /* invoke platform share sheet */ }\n)"
  },
  "LiquidControlGroup": {
    "shortDesc": [
      "Joined capsule cluster for tightly related actions.",
      "将相关操作合并在同一玻璃胶囊内的控件组。",
      "関連アクションを 1 つのガラスカプセルにまとめるグループ。",
      "연관 동작을 하나의 유리 캡슐에 묶는 컨트롤 그룹.",
      "Capsule unifiée regroupant plusieurs actions étroitement liées.",
      "גלולה מאוחדת לקבוצת פעולות קשורות."
    ],
    "useCase": [
      "Cut / Copy / Paste clusters",
      "剪切 / 复制 / 粘贴操作组",
      "コピー・共有等のまとめ",
      "복사/공유 등 묶음 동작",
      "Groupes Couper / Copier / Coller",
      "קבוצות גזירה / העתקה / הדבקה"
    ],
    "summary": [
      "`LiquidControlGroup` mirrors SwiftUI `ControlGroup`, grouping adjacent actions inside one shared refractive glass capsule separated by hairline dividers. Individual items retain crisp press highlights without fragmenting the optical backdrop.",
      "`LiquidControlGroup` 对齐 SwiftUI `ControlGroup`，将多个关联操作合并进同一块折射玻璃胶囊并用细分割线分隔，兼顾紧凑布局与连续光学边缘。",
      "`LiquidControlGroup` は SwiftUI `ControlGroup` 準拠で、複数の関連操作を 1 枚の屈折ガラスカプセルにまとめ、細い区切り線で整理します。",
      "`LiquidControlGroup`은 SwiftUI `ControlGroup`에 대응하며 여러 연관 동작을 하나의 굴절 유리 캡슐에 얇은 구분선과 함께 배치합니다.",
      "`LiquidControlGroup` reproduit `ControlGroup` de SwiftUI en réunissant des actions adjacentes dans une unique capsule de verre réfractif séparée par de fins filets. Chaque élément conserve un retour visuel net sans fragmenter l’optique.",
      "`LiquidControlGroup` משחזר את `ControlGroup` של SwiftUI ומאחד פעולות סמוכות בתוך גלולת זכוכית שוברת אחת עם קווי הפרדה דקים. כל פריט שומר על הדגשת לחיצה חדה בלי לפצל את הרקע האופטי."
    ],
    "highlights": [
      [
        "Single unified `LiquidGlassSurface` prevents double borders.",
        "DSL scope exposes `Item(...)` and `Divider()`.",
        "Supports `enabled` state per item and custom `dimensions` / `physics`."
      ],
      [
        "共享单一玻璃表面，避免相邻按钮产生双边框。",
        "作用域 DSL 提供清晰的 `Item(...)` 与 `Divider()`。",
        "支持单项禁用及自定义间距与按压物理。"
      ],
      [
        "単一ガラス表面で二重ボーダーを回避。",
        "スコープ DSL に `Item(...)` と `Divider()` を用意。",
        "項目ごとの無効化や寸法・物理の調整が可能。"
      ],
      [
        "단일 유리 표면으로 이중 테두리를 방지.",
        "스코프 DSL로 `Item(...)` 및 `Divider()` 제공.",
        "항목별 비활성화 및 크기/물리 커스터마이즈 지원."
      ],
      [
        "Une seule `LiquidGlassSurface` unifiée évite les doubles bordures.",
        "La portée DSL expose `Item(...)` et `Divider()`.",
        "Prend en charge l’état `enabled` par élément ainsi que `dimensions` et `physics`."
      ],
      [
        "משטח `LiquidGlassSurface` מאוחד אחד מונע מסגרות כפולות.",
        "ממשק ה-DSL חושף `Item(...)` ו-`Divider()`.",
        "תומך במצב `enabled` לכל פריט וב-`dimensions` / `physics` מותאמים."
      ]
    ],
    "usage": "LiquidControlGroup {\n    Item(onClick = { copy() }) { Text(\"Copy\") }\n    Divider()\n    Item(onClick = { share() }) { Text(\"Share\") }\n    Divider()\n    Item(onClick = { more() }) { Text(\"More\") }\n}"
  },
  "LiquidMenu": {
    "shortDesc": [
      "Morphing glass menu with sections, shortcuts, and nested submenus.",
      "从按钮液态展开、支持分组与子菜单的流体菜单。",
      "ボタンから液状に展開し、セクションやサブメニューに対応するメニュー。",
      "버튼에서 액체처럼 펼쳐지며 섹션과 서브메뉴를 지원하는 메뉴.",
      "Menu en verre à morphing avec sections, raccourcis et sous-menus imbriqués.",
      "תפריט זכוכית עם מורפינג, מקטעים, קיצורי מקשים ותתי-תפריטים."
    ],
    "useCase": [
      "Action & sort dropdowns",
      "操作菜单与排序选项",
      "アクション・並び替え選択",
      "동작 및 정렬 드롭다운",
      "Menus déroulants d’actions et de tri",
      "תפריטי פעולות ומיון"
    ],
    "summary": [
      "`LiquidMenu` mirrors SwiftUI `Menu`, melting seamlessly from a resting `LiquidButton` into an elevated floating glass menu card. It supports section headers, checkmarks, destructive dividers, keyboard shortcuts, inline drill-in submenus, `primaryAction` long-press, and smooth `CompositingStrategy.ModulateAlpha` shadow ramps.",
      "`LiquidMenu` 对齐 SwiftUI `Menu`，静止态为原生 `LiquidButton`，点击后通过绘制阶段 `LiquidSurfaceMorph` 平滑熔化展开为悬浮玻璃菜单。支持分组标题、勾选、危险项分割线、快捷键标签、内联多级子菜单及 `primaryAction` 长按展开。",
      "`LiquidMenu` は SwiftUI `Menu` 準拠で、ボタンから浮遊ガラスメニューへ滑らかに変形します。セクション・チェックマーク・破壊的区切り・ショートカット・ネストサブメニュー・`primaryAction` に対応します。",
      "`LiquidMenu`는 SwiftUI `Menu`에 대응하며 버튼에서 떠 있는 유리 메뉴로 자연스럽게 변형됩니다. 섹션, 체크마크, 위험 항목 구분선, 단축키, 중첩 서브메뉴 및 `primaryAction`을 지원합니다.",
      "`LiquidMenu` reproduit `Menu` de SwiftUI en se métamorphosant en douceur depuis un `LiquidButton` vers une carte de menu flottante en verre. Il prend en charge les sections, coches, séparateurs destructifs, raccourcis clavier, sous-menus intégrés et ombres fondues `CompositingStrategy.ModulateAlpha`.",
      "`LiquidMenu` משחזר את `Menu` של SwiftUI ומתרחב במורפינג חלק מ-`LiquidButton` לכרטיס תפריט זכוכית צף. הוא תומך בכותרות מקטעים, סימני אישור, מפרידים הרסניים, קיצורי מקשים, תתי-תפריטים פנימיים וצללי `CompositingStrategy.ModulateAlpha`."
    ],
    "highlights": [
      [
        "Zero per-frame recomposition via draw-phase `LiquidSurfaceMorph` and `ModulateAlpha` shadows.",
        "Inline nested submenus (`subItems`) with `‹ Back` navigation.",
        "`AppleNative` fires `MenuTrigger` (`Medium`) on long-press, `Selection` on items, and `Warning` on destructive rows."
      ],
      [
        "绘制阶段 `LiquidSurfaceMorph` + `ModulateAlpha` 阴影渐变，弹出收起零卡顿、无方形阴影。",
        "支持 `subItems` 内联钻取二级子菜单与返回导航。",
        "`AppleNative` 自动触发长按 `Medium`、菜单项 `Selection` 与危险项 `Warning` 触感。"
      ],
      [
        "描画フェーズ `LiquidSurfaceMorph` と `ModulateAlpha` により滑らかな影遷移を実現。",
        "`subItems` によるインラインサブメニューと戻る遷移に対応。",
        "`AppleNative` で長押し `Medium`・項目 `Selection`・破壊的項目 `Warning` を自動再生。"
      ],
      [
        "그리기 단계 `LiquidSurfaceMorph`와 `ModulateAlpha`로 부드러운 그림자 전환 구현.",
        "`subItems` 기반 인라인 서브메뉴와 뒤로 이동 지원.",
        "`AppleNative`에서 길게 누름 `Medium`, 항목 `Selection`, 위험 항목 `Warning` 햅틱 자동 재생."
      ],
      [
        "Zéro recomposition par image grâce à `LiquidSurfaceMorph` en phase de dessin et aux ombres `ModulateAlpha`.",
        "Sous-menus imbriqués (`subItems`) avec bouton de retour personnalisable.",
        "Sous `AppleNative`, émet `MenuTrigger` (`Medium`) à l’appui long, `Selection` sur les éléments et `Warning` sur les actions destructives."
      ],
      [
        "אפס הרכבה מחדש בכל פריים בזכות `LiquidSurfaceMorph` בשלב הציור וצללי `ModulateAlpha`.",
        "תתי-תפריטים פנימיים (`subItems`) עם ניווט חזרה הניתן להתאמה.",
        "תחת `AppleNative` מפעיל `MenuTrigger` (`Medium`) בלחיצה ארוכה, `Selection` בפריטים ו-`Warning` בפעולות הרסניות."
      ]
    ],
    "usage": "var expanded by remember { mutableStateOf(false) }\nLiquidMenu(\n    expanded = expanded,\n    onExpandedChange = { expanded = it },\n    items = listOf(\n        LiquidMenuItem(\"Duplicate\", trailingLabel = \"⌘D\") { },\n        LiquidMenuItem(\"Delete\", destructive = true) { }\n    )\n) { Text(\"Actions\") }"
  },
  "LiquidContextMenu": {
    "shortDesc": [
      "Long-press / right-click lifted preview with floating glass actions.",
      "长按/右键轻抬目标并弹出悬浮玻璃操作菜单。",
      "長押し・右クリックで対象を持ち上げメニューを表示。",
      "길게 누르기/우클릭 시 대상을 들어 올려 메뉴를 표시.",
      "Aperçu soulevé par appui long ou clic droit avec menu d’actions flottant.",
      "תצוגה מוגבהת בלחיצה ארוכה או קליק ימני עם תפריט פעולות צף."
    ],
    "useCase": [
      "Card & row contextual actions",
      "卡片与列表项右键/长按菜单",
      "カード・行のコンテキスト操作",
      "카드 및 행 컨텍스트 동작",
      "Actions contextuelles sur cartes et lignes",
      "פעולות הקשר לכרטיסים ושורות"
    ],
    "summary": [
      "`LiquidContextMenu` mirrors SwiftUI `.contextMenu`, elevating the target element with a soft spring scale on long-press (touch) or secondary click (desktop) and presenting a floating Liquid Glass action menu with `ContextMenu` (`Medium`, `0.90f`) Taptic feedback.",
      "`LiquidContextMenu` 对齐 SwiftUI `.contextMenu`，移动端长按或桌面端右键点击时轻轻抬起目标元素并弹出悬浮玻璃操作菜单，同时自动触发原版 `ContextMenu`（`Medium`, `0.90f`）触感震动。",
      "`LiquidContextMenu` は SwiftUI `.contextMenu` に準拠し、長押しや右クリックで対象を軽く持ち上げて浮遊ガラスメニューを開き、中強度の触覚を鳴らします。",
      "`LiquidContextMenu`는 SwiftUI `.contextMenu`에 대응하며 길게 누르기나 우클릭 시 대상을 부드럽게 들어 올려 유리 메뉴를 열고 중간 강도 햅틱을 발생시킵니다.",
      "`LiquidContextMenu` reproduit `.contextMenu` de SwiftUI en soulevant l’élément cible avec une mise à l’échelle élastique par appui long (tactile) ou clic secondaire (bureau) et en affichant un menu Liquid Glass flottant avec retour Taptic `ContextMenu` (`Medium`, `0.90f`).",
      "`LiquidContextMenu` משחזר את `.contextMenu` של SwiftUI, מגביה את רכיב היעד באנימציית קפיץ בלחיצה ארוכה (מגע) או לחיצה ימנית (שולחן עבודה) ומציג תפריט Liquid Glass צף עם משוב Taptic מסוג `ContextMenu` (`Medium`, `0.90f`)."
    ],
    "highlights": [
      [
        "Supports both touch long-press and desktop right-click.",
        "Smooth lift spring runs on `liquidSmoothScale` without re-measuring siblings.",
        "Built-in `Impact(Medium, 0.90f)` haptic on open under `AppleNative`."
      ],
      [
        "同时支持移动端长按与桌面端右键触发。",
        "目标抬起缩放使用 `liquidSmoothScale`，不影响周围布局。",
        "`AppleNative` 打开瞬间自动触发 `Impact(Medium, 0.90f)` 马达反馈。"
      ],
      [
        "タッチ長押しとデスクトップ右クリックの両対応。",
        "持ち上げスケールは周囲レイアウトを揺らさず滑らかに動作。",
        "`AppleNative` で表示時に `Impact(Medium, 0.90f)` 触覚を自動発動。"
      ],
      [
        "터치 길게 누르기와 데스크톱 우클릭 동시 지원.",
        "들어 올림 확대는 주변 레이아웃을 흔들지 않음.",
        "`AppleNative`에서 열릴 때 `Impact(Medium, 0.90f)` 햅틱 자동 실행."
      ],
      [
        "Prend en charge l’appui long tactile et le clic droit sur ordinateur.",
        "L’animation de soulèvement utilise `liquidSmoothScale` sans remesurer les éléments voisins.",
        "Retour haptique `Impact(Medium, 0.90f)` intégré à l’ouverture sous `AppleNative`."
      ],
      [
        "תומך בלחיצה ארוכה במגע ובקליק ימני בשולחן עבודה.",
        "אנימציית ההגבהה רצה על `liquidSmoothScale` ללא מדידה מחדש של שכנים.",
        "משוב הפטי `Impact(Medium, 0.90f)` מובנה בפתיחה תחת `AppleNative`."
      ]
    ],
    "usage": "LiquidContextMenu(\n    actions = listOf(\n        LiquidContextMenuAction(\"Pin\") { },\n        LiquidContextMenuAction(\"Delete\", role = LiquidButtonRole.Destructive) { }\n    )\n) {\n    Text(\"Hold or right-click\")\n}"
  },
  "LiquidTextField": {
    "shortDesc": [
      "Refractive single-line or multi-line text input (Compose 1.13 state API).",
      "折射玻璃单行/多行文本输入框（Compose 1.13 状态 API）。",
      "屈折ガラスの単行・複数行テキスト入力欄（Compose 1.13 準拠）。",
      "굴절 유리 한 줄/여러 줄 텍스트 입력창(Compose 1.13 상태 API).",
      "Champ de texte réfractif mono-ligne ou multi-ligne (API d’état Compose 1.13).",
      "שדה טקסט שובר אור לשורה אחת או מרובת שורות (Compose 1.13)."
    ],
    "useCase": [
      "Forms, emails, and settings",
      "表单、邮箱与设置输入",
      "フォーム・メール・設定入力",
      "폼, 이메일 및 설정 입력",
      "Formulaires, e-mails et réglages",
      "טפסים, דוא״ל והגדרות"
    ],
    "summary": [
      "`LiquidTextField` mirrors SwiftUI `TextField` with `Capsule`, `RoundedBorder`, and `Clear` glass styles, animated focus/error borders, an inline clear button, and IME submit handling. It has been migrated to Compose 1.13 state-based `BasicTextField` with `OutputTransformation?`.",
      "`LiquidTextField` 对齐 SwiftUI `TextField`，提供 `Capsule`、`RoundedBorder` 与 `Clear` 三种玻璃样式、焦点/错误边框动画、清除按钮与键盘提交回调，并已迁移至 Compose 1.13 状态驱动 `BasicTextField`（使用 `OutputTransformation?` 替代旧 `VisualTransformation`）。",
      "`LiquidTextField` は SwiftUI `TextField` に準拠し、3 つのスタイル・フォーカス/エラー枠アニメーション・クリアボタンを備えます。Compose 1.13 の状態ベース `BasicTextField` と `OutputTransformation?` に対応済みです。",
      "`LiquidTextField`는 SwiftUI `TextField`에 대응하며 3가지 스타일, 포커스/오류 테두리 애니메이션, 지우기 버튼을 제공합니다. Compose 1.13 상태 기반 `BasicTextField` 및 `OutputTransformation?`으로 마이그레이션되었습니다.",
      "`LiquidTextField` reproduit `TextField` de SwiftUI avec les styles `Capsule`, `RoundedBorder` et `Clear`, bordures de focus/erreur animées, bouton d’effacement intégré et gestion de validation clavier. Il repose sur `BasicTextField` piloté par état de Compose 1.13 avec `OutputTransformation?`.",
      "`LiquidTextField` משחזר את `TextField` של SwiftUI עם סגנונות `Capsule`, `RoundedBorder` ו-`Clear`, מסגרות מיקוד ושגיאה מונפשות, כפתור ניקוי מובנה וטיפול בשליחת מקלדת. מבוסס על `BasicTextField` של Compose 1.13 עם `OutputTransformation?`."
    ],
    "highlights": [
      [
        "Migrated to Compose 1.13 `OutputTransformation?` (zero deprecation warnings).",
        "Built-in label, validation `errorText`, leading/trailing icons, and clear button.",
        "Adapts border contrast automatically for dark mode and `increaseContrast`."
      ],
      [
        "已迁移至 Compose 1.13 `OutputTransformation?`，零废弃 API 警告。",
        "内置标题、校验错误提示、前后置图标与一键清除按钮。",
        "自动适配深浅色模式与 `increaseContrast` 高对比度无障碍边框。"
      ],
      [
        "Compose 1.13 の `OutputTransformation?` 移行済み（非推奨警告ゼロ）。",
        "ラベル・エラー表示・前後アイコン・クリアボタンを内蔵。",
        "ダークモードと `increaseContrast` に自動対応。"
      ],
      [
        "Compose 1.13 `OutputTransformation?` 적용 완료(deprecated 경고 없음).",
        "레이블, 오류 문구, 앞/뒤 아이콘, 지우기 버튼 내장.",
        "다크 모드 및 `increaseContrast` 자동 대응."
      ],
      [
        "Migré vers `OutputTransformation?` de Compose 1.13 (aucun avertissement d’obsolescence).",
        "Libellé intégré, `errorText` de validation, icônes début/fin et bouton d’effacement.",
        "Adapte automatiquement le contraste des bordures en mode sombre et `increaseContrast`."
      ],
      [
        "מעודכן ל-`OutputTransformation?` של Compose 1.13 ללא אזהרות יישון.",
        "תווית מובנית, הודעת שגיאה `errorText`, סמלי התחלה/סוף וכפתור ניקוי.",
        "מתאים אוטומטית את ניגודיות המסגרת למצב כהה ול-`increaseContrast`."
      ]
    ],
    "usage": "var email by remember { mutableStateOf(\"\") }\nLiquidTextField(\n    value = email,\n    onValueChange = { email = it },\n    label = \"Apple ID\",\n    placeholder = \"name@icloud.com\"\n)"
  },
  "LiquidSecureField": {
    "shortDesc": [
      "Masked password input built on `BasicSecureTextField`.",
      "基于 `BasicSecureTextField` 的流体玻璃密码输入框。",
      "`BasicSecureTextField` ベースのパスワード入力欄。",
      "`BasicSecureTextField` 기반 보안 비밀번호 입력창.",
      "Champ mot de passe masqué basé sur `BasicSecureTextField`.",
      "שדה סיסמה מוסתר המבוסס על `BasicSecureTextField`."
    ],
    "useCase": [
      "Passwords & API tokens",
      "密码与密钥输入",
      "パスワード・トークン入力",
      "비밀번호 및 토큰 입력",
      "Mots de passe et jetons d’API",
      "סיסמאות ואסימוני API"
    ],
    "summary": [
      "`LiquidSecureField` mirrors SwiftUI `SecureField` using Compose 1.13 `BasicSecureTextField` for secure character masking, paired with an optional trailing `Show / Hide` reveal toggle and Liquid Glass surface styling.",
      "`LiquidSecureField` 对齐 SwiftUI `SecureField`，底层采用 Compose 1.13 `BasicSecureTextField` 实现安全掩码输入，内置可选的 `Show / Hide` 明文切换按钮与完整流体玻璃外观。",
      "`LiquidSecureField` は Compose 1.13 の `BasicSecureTextField` による安全なマスク入力と、`Show / Hide` 表示切替を備えた SwiftUI `SecureField` 互換入力欄です。",
      "`LiquidSecureField`는 Compose 1.13 `BasicSecureTextField`로 안전한 마스킹 입력과 `Show / Hide` 표시 전환을 제공하는 SwiftUI `SecureField` 호환 입력창입니다.",
      "`LiquidSecureField` reproduit `SecureField` de SwiftUI à l’aide de `BasicSecureTextField` (Compose 1.13) pour masquer les caractères, accompagné d’un bouton de visibilité personnalisable (`revealToggle`) et d’une surface Liquid Glass.",
      "`LiquidSecureField` משחזר את `SecureField` של SwiftUI באמצעות `BasicSecureTextField` (Compose 1.13) להסתרת תווים, בשילוב מתג חשיפה הניתן להתאמה מלאה (`revealToggle`) ומשטח Liquid Glass."
    ],
    "highlights": [
      [
        "Uses Compose 1.13 `BasicSecureTextField` (no legacy password transformation).",
        "Optional inline `Show / Hide` visibility toggle.",
        "Full parity with `LiquidTextField` labels, error states, and glass styles."
      ],
      [
        "基于 Compose 1.13 `BasicSecureTextField`，告别旧版密码变换 API。",
        "内置可选的 `Show / Hide` 密文可见性切换。",
        "与 `LiquidTextField` 保持一致的标签、校验错误与玻璃样式。"
      ],
      [
        "Compose 1.13 `BasicSecureTextField` 準拠。",
        "任意の `Show / Hide` 表示切替を内蔵。",
        "`LiquidTextField` と共通のラベル・エラー・ガラス表現。"
      ],
      [
        "Compose 1.13 `BasicSecureTextField` 기반.",
        "선택적 `Show / Hide` 표시 전환 내장.",
        "`LiquidTextField`와 동일한 레이블, 오류, 유리 스타일."
      ],
      [
        "Basé sur `BasicSecureTextField` de Compose 1.13 sans transformation mot de passe obsolète.",
        "Bouton d’affichage/masquage intégré entièrement personnalisable via `revealToggle`.",
        "Parité complète avec `LiquidTextField` pour les libellés, erreurs et styles de verre."
      ],
      [
        "מבוסס על `BasicSecureTextField` של Compose 1.13 ללא טרנספורמציית סיסמה ישנה.",
        "מתג הצגה/הסתרה מובנה הניתן להתאמה אישית מלאה דרך `revealToggle`.",
        "תאימות מלאה ל-`LiquidTextField` בתוויות, מצבי שגיאה וסגנונות זכוכית."
      ]
    ],
    "usage": "var password by remember { mutableStateOf(\"\") }\nLiquidSecureField(\n    value = password,\n    onValueChange = { password = it },\n    placeholder = \"Password\",\n    revealToggle = { revealed, onToggle ->\n        IconButton(onClick = onToggle) {\n            Icon(\n                imageVector = if (revealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,\n                contentDescription = if (revealed) \"Hide password\" else \"Show password\"\n            )\n        }\n    }\n)"
  },
  "LiquidTextEditor": {
    "shortDesc": [
      "Multi-line glass text editor with optional character counter.",
      "支持字数统计的多行流体玻璃文本编辑器。",
      "文字数カウンター付きの複数行ガラスエディタ。",
      "글자 수 표시를 지원하는 여러 줄 유리 편집기.",
      "Éditeur de texte multi-ligne en verre avec compteur de caractères optionnel.",
      "עורך טקסט מרובה שורות מזכוכית עם מונה תווים אופציונלי."
    ],
    "useCase": [
      "Notes, bios, and comments",
      "备注、简介与评论编辑",
      "メモ・プロフィール・コメント",
      "메모, 소개 및 댓글 작성",
      "Notes, biographies et commentaires",
      "הערות, תיאורים ותגובות"
    ],
    "summary": [
      "`LiquidTextEditor` mirrors SwiftUI `TextEditor`, providing a scrollable rounded Liquid Glass surface for longer prose with placeholder text, focus ring transitions, and an optional live `characterLimit` counter.",
      "`LiquidTextEditor` 对齐 SwiftUI `TextEditor`，提供适合长文本编辑的可滚动圆角玻璃容器，支持占位提示、焦点边框过渡与可选的实时字数上限计数。",
      "`LiquidTextEditor` は SwiftUI `TextEditor` 準拠の複数行エディタで、プレースホルダー・フォーカス枠遷移・任意の文字数上限カウンターを備えます。",
      "`LiquidTextEditor`는 SwiftUI `TextEditor`에 대응하는 여러 줄 편집기로 플레이스홀더, 포커스 테두리 전환 및 선택적 글자 수 제한 카운터를 지원합니다.",
      "`LiquidTextEditor` reproduit `TextEditor` de SwiftUI en offrant une surface Liquid Glass arrondie et défilante pour les textes longs, avec texte indicatif, anneau de focus animé et compteur `characterLimit` en direct.",
      "`LiquidTextEditor` משחזר את `TextEditor` של SwiftUI ומספק משטח Liquid Glass מעוגל ונגלל לטקסטים ארוכים, עם מציין מקום, טבעת מיקוד מונפשת ומונה `characterLimit` בזמן אמת."
    ],
    "highlights": [
      [
        "Scrollable multi-line editor backed by Compose 1.13 state-based text fields.",
        "Optional `characterLimit` with live remaining/exceeded display.",
        "Adapts cleanly to `Liquid`, `Frosted`, and `Solid` render quality tiers."
      ],
      [
        "基于 Compose 1.13 状态驱动文本框，支持顺畅滚动编辑。",
        "可选 `characterLimit` 实时展示字数与超限提示。",
        "完整兼容 `Liquid`、`Frosted` 与 `Solid` 三档画质。"
      ],
      [
        "Compose 1.13 状態ベース入力による快適な複数行編集。",
        "任意の `characterLimit` で文字数をリアルタイム表示。",
        "`Liquid`・`Frosted`・`Solid` 全画質に対応。"
      ],
      [
        "Compose 1.13 상태 기반 입력으로 부드러운 여러 줄 편집.",
        "선택적 `characterLimit` 실시간 글자 수 표시.",
        "`Liquid`, `Frosted`, `Solid` 모든 화질 지원."
      ],
      [
        "Éditeur multi-ligne défilant reposant sur les champs d’état de Compose 1.13.",
        "Option `characterLimit` avec affichage dynamique du compteur restant ou dépassé.",
        "S’adapte proprement aux niveaux de rendu `Liquid`, `Frosted` et `Solid`."
      ],
      [
        "עורך מרובה שורות נגלל המבוסס על שדות המצב של Compose 1.13.",
        "פרמטר `characterLimit` אופציונלי עם תצוגת תווים בזמן אמת.",
        "מסתגל בצורה חלקה לרמות העיבוד `Liquid`, `Frosted` ו-`Solid`."
      ]
    ],
    "usage": "var notes by remember { mutableStateOf(\"\") }\nLiquidTextEditor(\n    value = notes,\n    onValueChange = { notes = it },\n    placeholder = \"Write a note...\",\n    characterLimit = 180\n)"
  },
  "LiquidSearchBar": {
    "shortDesc": [
      "Search capsule with two-way metaball Cancel split, tokens, and scopes.",
      "支持双向融球取消分离、Token 与范围筛选的搜索栏。",
      "双方向メタボール分離・トークン・スコープ対応の検索バー。",
      "양방향 메타볼 취소 분리, 토큰 및 범위 필터 검색 창.",
      "Barre de recherche à séparation métaballe bidirectionnelle, jetons et portées.",
      "שורת חיפוש עם פיצול מטאבול דו-כיווני, אסימונים וסרגל תחומים."
    ],
    "useCase": [
      "Search & filter lists",
      "列表搜索与多维筛选",
      "リスト検索と絞り込み",
      "목록 검색 및 필터링",
      "Rechercher et filtrer des listes",
      "חיפוש וסינון רשימות"
    ],
    "summary": [
      "`LiquidSearchBar` mirrors SwiftUI `.searchable` with `.searchScopes` and `.searchSuggestions`. When focused, a `Cancel` pill smoothly buds off via a two-way metaball liquid bridge (`dampingRatio = 0.86f, stiffness = 135f`, zero horizontal jitter) and merges seamlessly back on dismiss.",
      "`LiquidSearchBar` 完整对齐 SwiftUI `.searchable`、`.searchScopes` 与 `.searchSuggestions`。展开/收起时取消按钮通过双向液态融球桥平稳分离与融合（已消除水平抖动），支持内联过滤 `tokens`、搜索范围栏与自动补全建议。",
      "`LiquidSearchBar` は SwiftUI `.searchable` 準拠で、展開・縮小時にキャンセルボタンが揺れのない双方向メタボール橋で分離・融合します。インライン `tokens` やスコープ、検索候補も備えます。",
      "`LiquidSearchBar`는 SwiftUI `.searchable`에 대응하며 확장/축소 시 취소 버튼이 수평 흔들림 없는 양방향 메타볼 브리지로 분리·융합됩니다. 인라인 `tokens`, 범위 막대, 추천 검색어도 지원합니다.",
      "`LiquidSearchBar` reproduit `.searchable` de SwiftUI avec `.searchScopes` et `.searchSuggestions`. Lors du focus, la capsule d’annulation se détache via un pont liquide métaballe bidirectionnel adapté dynamiquement à sa largeur et se refusionne sans saccade à la fermeture.",
      "`LiquidSearchBar` משחזר את `.searchable` של SwiftUI עם `.searchScopes` ו-`.searchSuggestions`. בעת מיקוד, כפתור הביטול נפרד בגשר מטאבול דו-כיווני המותאם דינמית לרוחבו ומתמזג חזרה בצורה חלקה בסגירה."
    ],
    "highlights": [
      [
        "Jitter-free two-way metaball Cancel split/merge on `End` or `Start` side.",
        "Supports inline removable `tokens`, segmented `scopes`, and autocomplete `suggestions`.",
        "Built-in clear button, optional voice mic trigger, and Compose 1.13 state text field."
      ],
      [
        "`End` / `Start` 双向无抖动融球取消按钮分离与吸附。",
        "支持内联可删除 `tokens`、分段 `scopes` 与补全建议弹层。",
        "内置清除按钮、可选语音听写入口及 Compose 1.13 状态输入框。"
      ],
      [
        "左右どちら側でも揺れのない双方向メタボール分離・融合。",
        "削除可能 `tokens`・`scopes`・検索候補ポップオーバー対応。",
        "クリアボタン・音声入力トリガー・Compose 1.13 入力を内蔵。"
      ],
      [
        "좌우 방향 모두 흔들림 없는 양방향 메타볼 분리/융합.",
        "삭제 가능한 `tokens`, `scopes`, 추천 검색어 팝오버 지원.",
        "지우기 버튼, 음성 입력 버튼, Compose 1.13 입력 내장."
      ],
      [
        "Séparation/fusion métaballe fluide côté `End` ou `Start` avec largeur dynamique du bouton Annuler.",
        "Prend en charge les `tokens` supprimables, `scopes` segmentés et `suggestions` d’autocomplétion.",
        "Bouton d’effacement intégré, déclencheur vocal optionnel et slot composable `cancelContent`."
      ],
      [
        "פיצול ומיזוג מטאבול חלק בצד `End` או `Start` עם התאמה דינמית לרוחב כפתור הביטול.",
        "תומך באסימונים (`tokens`) הניתנים להסרה, תחומי סינון (`scopes`) והצעות השלמה (`suggestions`).",
        "כפתור ניקוי מובנה, כפתור מיקרופון אופציונלי וחריץ Composable מותאם `cancelContent`."
      ]
    ],
    "usage": "var query by remember { mutableStateOf(\"\") }\nLiquidSearchBar(\n    query = query,\n    onQueryChange = { query = it },\n    placeholder = \"Search\",\n    cancelText = \"Cancel\"\n)"
  },
  "LiquidToggle": {
    "shortDesc": [
      "Wide iOS 26/27 droplet switch with refractive drag lens.",
      "带折射拖拽透镜的 iOS 26/27 宽胶囊流体开关。",
      "屈折ドラッグレンズ付き iOS 26/27 ワイドカプセルスイッチ。",
      "굴절 드래그 렌즈가 적용된 iOS 26/27 와이드 캡슐 스위치.",
      "Interrupteur gouttelette large iOS 26/27 avec lentille réfractive au glisser.",
      "מתג טיפה רחב בסגנון iOS 26/27 עם עדשה שוברת אור בגרירה."
    ],
    "useCase": [
      "Binary on/off settings",
      "开关类设置项",
      "オン/オフ設定切り替え",
      "켜기/끄기 설정 전환",
      "Réglages binaires activé/désactivé",
      "הגדרות הפעלה/כיבוי"
    ],
    "summary": [
      "`LiquidToggle` mirrors iOS 26/27 `64×28.dp` wide capsule switches. Pressing or dragging lifts the thumb into a translucent refractive glass droplet with 4-substep spring inertia, discrete threshold track coloring, and native `AppleNative` Taptic feedback (`TOGGLE_ON/OFF` on Android 34+).",
      "`LiquidToggle` 还原 iOS 26/27 `64×28.dp` 宽胶囊开关，按住或拖动时滑块膨胀为半透明折射玻璃水滴，拥有 4 子步弹簧惯性与到位变色效果，并在切换瞬间触发原版 `AppleNative` 马达（Android 34+ 原生 `TOGGLE_ON/OFF`）。",
      "`LiquidToggle` は iOS 26/27 の `64×28.dp` スイッチを再現し、押下・ドラッグで屈折ガラス液滴へ変形。4 サブステップ慣性とネイティブ触覚（Android 34+ `TOGGLE_ON/OFF`）を備えます。",
      "`LiquidToggle`은 iOS 26/27 `64×28.dp` 스위치를 구현하며 누르거나 끌 때 굴절 유리 액적으로 변형됩니다. 4서브스텝 관성과 네이티브 햅틱(Android 34+ `TOGGLE_ON/OFF`)을 제공합니다.",
      "`LiquidToggle` reproduit l’interrupteur capsule large `64×28.dp` d’iOS 26/27. L’appui ou le glisser élève le curseur en gouttelette réfractive avec physique à ressort en 4 sous-étapes et retour haptique natif `AppleNative` (`TOGGLE_ON/OFF` sur Android 34+).",
      "`LiquidToggle` משחזר את מתג הגלולה הרחב `64×28.dp` של iOS 26/27. לחיצה או גרירה הופכת את הידית לטיפת זכוכית שוברת אור עם פיזיקת קפיץ ב-4 תת-צעדים ומשוב הפטי טבעי `AppleNative` (`TOGGLE_ON/OFF` באנדרואיד 34+)."
    ],
    "highlights": [
      [
        "Refractive active droplet lens with smooth `tanh` rubber-band overhang.",
        "Calls `prepare()` on touch down; fires `Impact(Light, 0.75f)` once per flip.",
        "Consumes drag events cleanly so parent `LiquidListRow` never falsely highlights."
      ],
      [
        "激活态折射水滴透镜配合平滑 `tanh` 越界阻尼回弹。",
        "按下即调用 `prepare()`，单次切换仅震动 1 次（`Impact(Light, 0.75f)`）。",
        "手势事件独立消费，拖动时不会误触发父级 `LiquidListRow` 按压态。"
      ],
      [
        "屈折液滴レンズと滑らかな `tanh` オーバーハング。",
        "押下時 `prepare()` を実行し、切替ごとに 1 回だけ `Impact(Light, 0.75f)` を発火。",
        "ドラッグイベントを消費し、親 `LiquidListRow` の誤ハイライトを防止。"
      ],
      [
        "굴절 액적 렌즈와 부드러운 `tanh` 오버행.",
        "터치 시 `prepare()` 호출, 전환당 1회 `Impact(Light, 0.75f)` 실행.",
        "드래그 이벤트를 소비해 부모 `LiquidListRow` 오작동을 방지."
      ],
      [
        "Lentille gouttelette réfractive active avec dépassement élastique `tanh`.",
        "Appelle `prepare()` au contact et émet `Impact(Light, 0.75f)` à chaque bascule.",
        "Consomme proprement le glisser afin de ne pas déclencher le surlignage d’une `LiquidListRow` parente."
      ],
      [
        "עדשת טיפה שוברת אור עם גמישות `tanh` בקצוות.",
        "קורא ל-`prepare()` בנגיעה ומפעיל `Impact(Light, 0.75f)` בכל החלפה.",
        "צורך אירועי גרירה בצורה נקייה כדי למנוע הדגשה שגויה של `LiquidListRow` עוטף."
      ]
    ],
    "usage": "var enabled by remember { mutableStateOf(true) }\nLiquidToggle(\n    checked = enabled,\n    onCheckedChange = { enabled = it }\n)"
  },
  "LiquidSlider": {
    "shortDesc": [
      "Slim fluid slider with discrete ticks and boundary haptics.",
      "带离散刻度与边界硬碰撞触感的流体滑块。",
      "目盛りと端衝突触覚を備えた流体スライダー。",
      "눈금과 끝점 충돌 햅틱을 갖춘 리퀴드 슬라이더.",
      "Curseur fluide fin avec graduations discrètes et haptique de borne.",
      "מחוון דק ונוזלי עם שנתות בדידות ומשוב הפטי בקצוות."
    ],
    "useCase": [
      "Volume, brightness, scrubbers",
      "音量、亮度与连续调节",
      "音量・明るさ・シーク調整",
      "음량, 밝기 및 연속 조절",
      "Volume, luminosité, barres de défilement",
      "עוצמת שמע, בהירות וציר זמן"
    ],
    "summary": [
      "`LiquidSlider` mirrors SwiftUI `Slider` with a slim `5.dp` rail, optional discrete `steps` ticks below the track, `minimumValueLabel` / `maximumValueLabel` slots, and an elevated glass droplet thumb. Crossing ticks fires `Selection` haptics while hitting `0%` or `100%` fires a crisp `Rigid` boundary impact.",
      "`LiquidSlider` 对齐 SwiftUI `Slider`，配备 `5.dp` 纤细轨道、轨下圆点刻度、首尾数值插槽与悬浮玻璃水滴滑块。滑过刻度自动触发 `Selection` 滴答触感，撞击 `0%` / `100%` 边界触发 `Rigid` 硬碰撞马达。",
      "`LiquidSlider` は `5.dp` 細身トラックと目盛り、両端ラベル、屈折液滴つまみを備えます。目盛り通過で `Selection`、両端到達で `Rigid` 衝突触覚を自動発動します。",
      "`LiquidSlider`는 `5.dp` 슬림 트랙, 눈금, 양단 라벨, 굴절 액적 썸을 제공합니다. 눈금 통과 시 `Selection`, 양 끝 도달 시 `Rigid` 충돌 햅틱이 자동 실행됩니다.",
      "`LiquidSlider` reproduit `Slider` de SwiftUI avec un rail fin de `5.dp`, graduations `steps` optionnelles, slots `minimumValueLabel` / `maximumValueLabel` et curseur gouttelette en verre. Le passage des crans émet `Selection` et les bornes `0%`/`100%` déclenchent un impact `Rigid`.",
      "`LiquidSlider` משחזר את `Slider` של SwiftUI עם מסילה דקה של `5.dp`, שנתות `steps` אופציונליות, חריצי `minimumValueLabel` / `maximumValueLabel` וידית טיפת זכוכית. מעבר שנתות מפעיל `Selection` ופגיעה בקצוות `0%`/`100%` מפעילה מכת `Rigid`."
    ],
    "highlights": [
      [
        "4-substep spring droplet motion with smooth `tanh` boundary overhang.",
        "Built-in `SliderStep` (`Selection`) and `SliderBoundary` (`Rigid`, `0.70f`) haptics.",
        "Supports arbitrary RGB `tint` and `onEditingChanged` lifecycle callbacks."
      ],
      [
        "4 子步弹簧水滴追踪与平滑 `tanh` 边界弹性拉伸。",
        "内置刻度 `Selection` 与边界 `Rigid(0.70f)` 原版触感及按下 `prepare()` 预热。",
        "支持任意 RGB 轨道配色与 `onEditingChanged` 拖拽状态回调。"
      ],
      [
        "4 サブステップ液滴追従と滑らかな `tanh` 弾性。",
        "目盛り `Selection` と端 `Rigid(0.70f)` 触覚および押下 `prepare()` を内蔵。",
        "任意の RGB `tint` と `onEditingChanged` に対応。"
      ],
      [
        "4서브스텝 액적 추적과 부드러운 `tanh` 탄성.",
        "눈금 `Selection`, 끝점 `Rigid(0.70f)` 햅틱 및 누름 `prepare()` 내장.",
        "임의 RGB `tint`와 `onEditingChanged` 지원."
      ],
      [
        "Mouvement de gouttelette à ressort en 4 sous-étapes avec dépassement élastique `tanh`.",
        "Haptique intégrée `SliderStep` (`Selection`) et `SliderBoundary` (`Rigid`, `0.70f`).",
        "Prend en charge toute teinte RVB `tint` et le rappel `onEditingChanged`."
      ],
      [
        "תנועת טיפה קפיצית ב-4 תת-צעדים עם גמישות קצה `tanh`.",
        "הפטיקה מובנית `SliderStep` (`Selection`) ו-`SliderBoundary` (`Rigid`, `0.70f`).",
        "תומך בכל צבע RGB ב-`tint` ובפונקציית מחזור החיים `onEditingChanged`."
      ]
    ],
    "usage": "var value by remember { mutableFloatStateOf(0.55f) }\nLiquidSlider(\n    value = value,\n    onValueChange = { value = it },\n    steps = 3\n)"
  },
  "LiquidStepper": {
    "shortDesc": [
      "Split-action integer stepper with wrap-around and auto-repeat.",
      "支持循环与长按连发的流体玻璃步进器。",
      "ループ・長押し連打対応のガラスステッパー。",
      "순환 및 길게 누름 반복을 지원하는 유리 스테퍼.",
      "Sélecteur pas à pas entier avec bouclage et répétition automatique.",
      "בורר צעדים למספרים שלמים עם מחזוריות וחזרה אוטומטית."
    ],
    "useCase": [
      "Quantities, timers, counters",
      "数量、人数与参数微调",
      "数量・タイマー・数値調整",
      "수량, 타이머 및 수치 조절",
      "Quantités, minuteurs et compteurs",
      "כמויות, טיימרים ומונים"
    ],
    "summary": [
      "`LiquidStepper` mirrors SwiftUI `Stepper` with paired `−` / `+` segments inside a refractive capsule, supporting `valueRange`, `step`, `wraps`, and hold-to-repeat. Stepping triggers `Increase` / `Decrease` haptics while hitting a clamped bound fires `Warning`.",
      "`LiquidStepper` 对齐 SwiftUI `Stepper`，在单颗玻璃胶囊内集成 `−` / `+` 按钮，支持 `valueRange`、自定义 `step`、循环 `wraps` 与长按连发。增减触发 `Increase` / `Decrease` 触感，触达上下界触发 `Warning`。",
      "`LiquidStepper` は SwiftUI `Stepper` 準拠で、`valueRange`・`step`・`wraps`・長押しリピートに対応。増減で `Increase` / `Decrease`、限界到達で `Warning` 触覚が鳴ります。",
      "`LiquidStepper`는 SwiftUI `Stepper`에 대응하며 `valueRange`, `step`, `wraps`, 길게 눌러 반복을 지원합니다. 증감 시 `Increase` / `Decrease`, 경계 도달 시 `Warning` 햅틱이 발생합니다.",
      "`LiquidStepper` reproduit `Stepper` de SwiftUI avec deux segments `−` / `+` dans une capsule réfractive, prenant en charge `valueRange`, `step`, `wraps` et la répétition par appui prolongé. Chaque pas émet `Increase` / `Decrease` et les bornes déclenchent `Warning`.",
      "`LiquidStepper` משחזר את `Stepper` של SwiftUI עם זוג מקטעי `−` / `+` בתוך גלולה שוברת אור, עם תמיכה ב-`valueRange`, `step`, `wraps` וחזרה בלחיצה ארוכה. כל צעד מפעיל `Increase` / `Decrease` והגעה לגבול מפעילה `Warning`."
    ],
    "highlights": [
      [
        "Crisp glyph pull deformation that tracks finger drag and snaps cleanly to rest.",
        "Automatic `Increase`, `Decrease`, and `StepperBoundary` (`Warning`) haptics.",
        "Supports `wraps = true` for cyclic ranges such as hours and minutes."
      ],
      [
        "内置图标拖拽牵引与弹性复位动效。",
        "自动触发 `Increase`、`Decrease` 与边界 `Warning` 原生马达反馈。",
        "支持 `wraps = true` 循环数值（如小时/分钟选择）。"
      ],
      [
        "ドラッグに追従して滑らかに戻るアイコン変形。",
        "`Increase`・`Decrease`・境界 `Warning` 触覚を自動発動。",
        "`wraps = true` で時・分のような循環値に対応。"
      ],
      [
        "드래그를 따라 부드럽게 복귀하는 아이콘 변형.",
        "`Increase`, `Decrease`, 경계 `Warning` 햅틱 자동 실행.",
        "`wraps = true`로 시/분 같은 순환 범위 지원."
      ],
      [
        "Déformation réactive des symboles qui suit le doigt puis revient nettement au repos.",
        "Retours haptiques automatiques `Increase`, `Decrease` et `StepperBoundary` (`Warning`).",
        "Prend en charge `wraps = true` pour les plages cycliques (heures, minutes)."
      ],
      [
        "עיוות חד של הסמלים העוקב אחר גרירת האצבע וחוזר למנוחה.",
        "הפטיקה אוטומטית `Increase`, `Decrease` ו-`StepperBoundary` (`Warning`).",
        "תומך ב-`wraps = true` לטווחים מחזוריים כגון שעות ודקות."
      ]
    ],
    "usage": "var count by remember { mutableIntStateOf(3) }\nLiquidStepper(\n    value = count,\n    onValueChange = { count = it },\n    valueRange = 0..10\n)"
  },
  "LiquidPicker": {
    "shortDesc": [
      "Menu, segmented, or 3D wheel picker with selection ticks.",
      "支持菜单、分段与滚轮样式的流体选择器。",
      "メニュー・セグメント・ホイール形式のピッカー。",
      "메뉴, 세그먼트, 휠 스타일을 지원하는 피커.",
      "Sélecteur en menu, segmenté ou roue 3D avec crans haptiques.",
      "בורר בסגנון תפריט, מקטעים או גלגל תלת-ממדי עם תחושת שנתות."
    ],
    "useCase": [
      "Choose one option from a list",
      "从列表中单选配置项",
      "リストから単一項目を選択",
      "목록에서 단일 항목 선택",
      "Choisir une option dans une liste",
      "בחירת אפשרות אחת מתוך רשימה"
    ],
    "summary": [
      "`LiquidPicker` mirrors SwiftUI `Picker` across `Menu`, `Wheel`, and `Segmented` styles. In `Wheel` mode it renders a snapping cylindrical scroll drum that calls `prepare()` as scrolling begins and fires a crisp `Selection` tick on every crossed item.",
      "`LiquidPicker` 对齐 SwiftUI `Picker`，支持菜单与 3D 滚轮等样式。滚轮模式内置吸附滚动与起滚 `prepare()` 预热，每划过一格自动触发清脆的 `Selection` 滴答触感。",
      "`LiquidPicker` は SwiftUI `Picker` 準拠で、メニューやホイール表示に対応します。ホイールではスクロール開始時に `prepare()`、各項目通過ごとに `Selection` 触覚を鳴らします。",
      "`LiquidPicker`는 SwiftUI `Picker`에 대응하며 메뉴 및 휠 스타일을 지원합니다. 휠 모드에서는 스크롤 시작 시 `prepare()`, 항목 이동마다 `Selection` 햅틱을 발생시킵니다.",
      "`LiquidPicker` reproduit `Picker` de SwiftUI en styles `Menu`, `Wheel` et `Segmented`. En mode `Wheel`, il affiche un tambour cylindrique magnétique qui appelle `prepare()` au début du défilement et émet un cran `Selection` à chaque élément franchi.",
      "`LiquidPicker` משחזר את `Picker` של SwiftUI בסגנונות `Menu`, `Wheel` ו-`Segmented`. במצב `Wheel` הוא מציג גלגל גלילה תלת-ממדי שקורא ל-`prepare()` בתחילת הגלילה ומפעיל נקישת `Selection` בכל פריט שנחצה."
    ],
    "highlights": [
      [
        "Snapping lazy wheel with 3D perspective alpha/scale falloff.",
        "Automatic `PickerWheel` `Selection` haptics on scroll ticks and item taps.",
        "Use `LiquidWheelPickerContent` or `SurfaceController.showLiquidPicker` directly with zero double glass shells."
      ],
      [
        "支持中心吸附与透视缩放透明度的滚轮列表。",
        "滚动过格与点选均触发 `PickerWheel` `Selection` 原版触感。",
        "提供无外壳 `LiquidWheelPickerContent` 与命令式 `SurfaceController.showLiquidPicker`，直接弹出且绝不双层套壳。"
      ],
      [
        "スナップ付き 3D 遠近ホイール表示。",
        "スクロール目盛りとタップで `PickerWheel` `Selection` 触覚を発火。",
        "外枠なしの `LiquidWheelPickerContent` と `SurfaceController.showLiquidPicker` で二重ガラスを回避。"
      ],
      [
        "스냅과 3D 원근 축소가 적용된 휠 리스트.",
        "스크롤 눈금과 탭 시 `PickerWheel` `Selection` 햅틱 실행.",
        "외곽선 없는 `LiquidWheelPickerContent`와 `SurfaceController.showLiquidPicker`로 이중 유리 방지."
      ],
      [
        "Roue magnétique avec atténuation d’opacité et d’échelle en perspective 3D.",
        "Haptique `PickerWheel` (`Selection`) automatique lors du défilement et du clic.",
        "Utilisez `LiquidWheelPickerContent` ou `SurfaceController.showLiquidPicker` sans double coque de verre."
      ],
      [
        "גלגל גלילה נצמד עם דעיכת שקיפות וגודל בפרספקטיבה תלת-ממדית.",
        "הפטיקת `PickerWheel` (`Selection`) אוטומטית בגלילה ובהקשה.",
        "ניתן להטמיע ישירות `LiquidWheelPickerContent` או `SurfaceController.showLiquidPicker` ללא מעטפת כפולה."
      ]
    ],
    "usage": "val options = listOf(\"1080p\", \"2K\", \"4K\", \"8K\")\nvar selected by remember { mutableIntStateOf(2) }\nval surface = useSurface()\nval scope = rememberCoroutineScope()\n\n// Inline wheel picker\nLiquidPicker(\n    items = options,\n    selectedIndex = selected,\n    onSelectedIndexChange = { i, _ -> selected = i },\n    style = LiquidPickerStyle.Wheel\n)\n\n// Imperative Surface API (opens panel directly, no nested trigger)\nLiquidButton(onClick = {\n    scope.launch {\n        surface.showLiquidPicker(\n            items = options,\n            selectedIndex = selected,\n            style = LiquidPickerStyle.Wheel\n        )?.let { selected = it }\n    }\n}) { Text(options[selected]) }"
  },
  "LiquidDatePicker": {
    "shortDesc": [
      "Compact, fixed-height Graphical, and Wheel date/time picker.",
      "紧凑气泡、固定高度日历网格与滚轮日期时间选择器。",
      "コンパクト・固定高さカレンダー・ホイール日付ピッカー。",
      "콤팩트, 고정 높이 달력 격자 및 휠 날짜/시간 선택기.",
      "Sélecteur de date et d’heure en modes Compact, Graphique à hauteur fixe et Roue.",
      "בורר תאריך ושעה במצבים קומפקטי, גרפי בגובה קבוע וגלגל."
    ],
    "useCase": [
      "Schedule dates & times",
      "日程日期与时间选择",
      "日付と時刻の選択",
      "일정 날짜 및 시간 선택",
      "Planifier des dates et horaires",
      "קביעת תאריכים ושעות"
    ],
    "summary": [
      "`LiquidDatePicker` mirrors SwiftUI `DatePicker` with `Compact`, `Graphical`, and `Wheel` styles across `Date`, `HourAndMinute`, and `DateAndTime` components. `Graphical` mode caps width at `340.dp` and always renders 6 week rows (42 cells) so month navigation never causes surface height jumps.",
      "`LiquidDatePicker` 对齐 SwiftUI `DatePicker`，支持 `Compact`、`Graphical` 与 `Wheel` 三种样式。`Graphical` 日历面板最大宽度限制为 `340.dp` 并始终保持 6 周固定网格（42 格），切换月份表面高度零突变，点选日期与切月箭头均带 `AppleNative` 触感。",
      "`LiquidDatePicker` は `Compact`・`Graphical`・`Wheel` に対応。`Graphical` は最大幅 `340.dp`・固定 6 週グリッドで月切替時の高さ変化を排除し、日付選択・月移動に `Selection` 触覚を鳴らします。",
      "`LiquidDatePicker`는 `Compact`, `Graphical`, `Wheel` 스타일을 지원합니다. `Graphical` 모드는 최대 너비 `340.dp`와 고정 6주 격자로 월 이동 시 높이 점프를 없애고 날짜/월 변경 시 `Selection` 햅틱을 발생시킵니다.",
      "`LiquidDatePicker` reproduit `DatePicker` de SwiftUI avec les styles `Compact`, `Graphical` et `Wheel` pour `Date`, `HourAndMinute` et `DateAndTime`. Le mode `Graphical` limite sa largeur à `340.dp` sur 6 semaines fixes (42 cases) pour éviter tout saut de hauteur.",
      "`LiquidDatePicker` משחזר את `DatePicker` של SwiftUI בסגנונות `Compact`, `Graphical` ו-`Wheel` לרכיבי `Date`, `HourAndMinute` ו-`DateAndTime`. מצב `Graphical` מוגבל לרוחב `340.dp` עם 6 שורות שבועיות קבועות למניעת קפיצות גובה."
    ],
    "highlights": [
      [
        "Fixed 6-week `Graphical` grid (`max = 340.dp`, `36.dp` rows) prevents height jumping.",
        "Selection haptics fire on day taps, month arrows, and embedded time steppers.",
        "Embed bare `LiquidDatePickerContent` or call `SurfaceController.showLiquidDatePicker` directly without nested triggers."
      ],
      [
        "`Graphical` 固定 6 周网格（最大 `340.dp`，行高 `36.dp`），切换月份绝不跳高。",
        "点选日期、切换月份与调整时间步进均触发 `AppleNative` 触感。",
        "提供无外壳裸内容 `LiquidDatePickerContent` 与一步式 `SurfaceController.showLiquidDatePicker`，彻底与 trigger 解耦。"
      ],
      [
        "固定 6 週グリッド（最大 `340.dp`・行高 `36.dp`）で高さジャンプを解消。",
        "日付タップ・月矢印・時刻ステッパーで `AppleNative` 触覚を発火。",
        "外枠なしの `LiquidDatePickerContent` と `SurfaceController.showLiquidDatePicker` でトリガーから完全分離。"
      ],
      [
        "고정 6주 격자(최대 `340.dp`, 행 높이 `36.dp`)로 높이 점프 제거.",
        "날짜 탭, 월 화살표, 시간 스테퍼에 `AppleNative` 햅틱 실행.",
        "외곽선 없는 `LiquidDatePickerContent`와 `SurfaceController.showLiquidDatePicker`로 트리거와 분리."
      ],
      [
        "Grille `Graphical` fixe de 6 semaines (`max = 340.dp`, lignes `36.dp`) sans saut de hauteur.",
        "Haptique de sélection sur les jours, flèches de mois et sélecteurs d’heure intégrés.",
        "Intégrez `LiquidDatePickerContent` ou appelez `SurfaceController.showLiquidDatePicker` directement."
      ],
      [
        "רשת `Graphical` קבועה של 6 שבועות (`max = 340.dp`, שורות `36.dp`) ללא קפיצות גובה.",
        "משוב הפטי בהקשה על ימים, חצי חודשים ובקרי שעה מובנים.",
        "ניתן להטמיע ישירות `LiquidDatePickerContent` או להפעיל `SurfaceController.showLiquidDatePicker`."
      ]
    ],
    "usage": "var date by remember { mutableStateOf(LiquidLocalDate(2026, 12, 26)) }\nvar time by remember { mutableStateOf(LiquidLocalTime(9, 41)) }\nval surface = useSurface()\nval scope = rememberCoroutineScope()\n\n// Inline graphical card\nLiquidDatePicker(\n    date = date,\n    onDateChange = { date = it },\n    time = time,\n    onTimeChange = { time = it },\n    style = LiquidDatePickerStyle.Graphical,\n    components = LiquidDatePickerComponents.DateAndTime\n)\n\n// Imperative Surface API (opens panel directly, no nested trigger)\nLiquidButton(onClick = {\n    scope.launch {\n        surface.showLiquidDatePicker(\n            initialDate = date,\n            initialTime = time,\n            components = LiquidDatePickerComponents.DateAndTime\n        )?.let { date = it }\n    }\n}) { Text(date.formatShort()) }"
  },
  "LiquidColorPicker": {
    "shortDesc": [
      "Rainbow-ring color picker with Grid, Spectrum, and RGB Sliders.",
      "内置色板、色谱与 RGB 滑块的彩虹圆环颜色选择器。",
      "グリッド・スペクトラム・スライダー対応のカラーピッカー。",
      "그리드, 스펙트럼, 슬라이더를 갖춘 색상 선택기.",
      "Sélecteur de couleur à anneau arc-en-ciel avec Grille, Spectre et Curseurs RVB.",
      "בורר צבע עם טבעת קשת, רשת דוגמיות, ספקטרום ומחווני RGB."
    ],
    "useCase": [
      "Theme accents & drawing colors",
      "主题色与画笔颜色选择",
      "テーマ色・描画色選択",
      "테마 및 그리기 색상 선택",
      "Couleurs d’accentuation et outils de dessin",
      "צבעי ערכת נושא וכלי ציור"
    ],
    "summary": [
      "`LiquidColorPicker` mirrors SwiftUI `ColorPicker`, displaying a rainbow-ring swatch trigger that opens a `LiquidPopover` with `Grid`, `Spectrum`, and `Sliders` tabs. Swatch selection and trigger taps automatically dispatch `ColorPicker` `Selection` haptics.",
      "`LiquidColorPicker` 对齐 SwiftUI `ColorPicker`，彩虹圆环触发器可打开包含 `Grid`、`Spectrum` 与 `Sliders` 三个页签的玻璃气泡面板，并内置色板点选 `Selection` 触感反馈。",
      "`LiquidColorPicker` は SwiftUI `ColorPicker` 準拠で、`Grid`・`Spectrum`・`Sliders` タブ付きのポップオーバーを開き、スウォッチ選択で `Selection` 触覚を鳴らします。",
      "`LiquidColorPicker`는 SwiftUI `ColorPicker`에 대응하며 `Grid`, `Spectrum`, `Sliders` 탭 팝오버를 열고 스와치 선택 시 `Selection` 햅틱을 발생시킵니다.",
      "`LiquidColorPicker` reproduit `ColorPicker` de SwiftUI avec un déclencheur à anneau arc-en-ciel ouvrant un `LiquidPopover` doté des onglets `Grid`, `Spectrum` et `Sliders` (et du paramètre `supportsOpacity` en 0.6.0).",
      "`LiquidColorPicker` משחזר את `ColorPicker` של SwiftUI ומציג טבעת צבעים הפותחת `LiquidPopover` עם לשוניות `Grid`, `Spectrum` ו-`Sliders` (כולל הפרמטר `supportsOpacity` בגרסה 0.6.0)."
    ],
    "highlights": [
      [
        "Three input modes: preset swatch grid, 2D hue-saturation spectrum, and RGB/Alpha sliders.",
        "Supports `LiquidColorPickerStyle.Compact` (trigger) and `Inline` (direct card).",
        "Embed bare `LiquidColorPickerContent` or call `SurfaceController.showLiquidColorPicker` directly (like `UIColorPickerViewController`)."
      ],
      [
        "内置预设色板、二维色相饱和度色谱与 RGB/透明度滑块三种选色模式。",
        "支持 `LiquidColorPickerStyle.Compact`（圆环触发）与 `Inline`（内联卡片）。",
        "提供无外壳裸内容 `LiquidColorPickerContent` 与一步式 `SurfaceController.showLiquidColorPicker`（对齐 UIKit 解耦体验）。"
      ],
      [
        "グリッド・2D スペクトラム・RGB/アルファスライダーの 3 モードを内蔵。",
        "`LiquidColorPickerStyle.Compact` と `Inline` の両スタイルに対応。",
        "外枠なしの `LiquidColorPickerContent` と `SurfaceController.showLiquidColorPicker` で直接表示可能。"
      ],
      [
        "그리드, 2D 스펙트럼, RGB/투명도 슬라이더 3가지 모드 내장.",
        "`LiquidColorPickerStyle.Compact` 및 `Inline` 스타일 지원.",
        "외곽선 없는 `LiquidColorPickerContent`와 `SurfaceController.showLiquidColorPicker`로 직접 표시 가능."
      ],
      [
        "Trois modes de saisie : grille prédéfinie, spectre teinte-saturation 2D et curseurs RVB/Opacité.",
        "Prend en charge `LiquidColorPickerStyle.Compact` (déclencheur) et `Inline` (carte directe).",
        "Intégrez `LiquidColorPickerContent` ou appelez `SurfaceController.showLiquidColorPicker` directement."
      ],
      [
        "שלושה מצבי קלט: רשת דוגמיות, ספקטרום גוון-רוויה דו-ממדי ומחווני RGB/אטימות.",
        "תומך ב-`LiquidColorPickerStyle.Compact` (טריגר) וב-`Inline` (כרטיס ישיר).",
        "ניתן להטמיע ישירות `LiquidColorPickerContent` או לקרוא ל-`SurfaceController.showLiquidColorPicker`."
      ]
    ],
    "usage": "var color by remember { mutableStateOf(Color(0xFF007AFF)) }\nval surface = useSurface()\nval scope = rememberCoroutineScope()\n\n// Compact swatch trigger\nLiquidColorPicker(\n    selectedColor = color,\n    onColorChange = { color = it },\n    label = \"Accent\"\n)\n\n// Imperative Surface API (opens panel directly, no nested trigger)\nLiquidButton(onClick = {\n    scope.launch {\n        surface.showLiquidColorPicker(\n            initialColor = color,\n            onColorChange = { color = it }\n        )?.let { color = it }\n    }\n}) { Text(\"Pick Color\") }"
  }
};
