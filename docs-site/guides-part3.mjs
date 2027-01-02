// Component guide definitions in [en, zh, ja, ko, fr, he] order.
export const guidesPart3 = {
  "LiquidGlassSurface": {
    "shortDesc": [
      "Core `.glassEffect` material surface with 3 quality tiers & auto prewarm.",
      "核心 `.glassEffect` 玻璃容器，内置三档画质与自动预热。",
      "3 段階画質・自動事前準備を備えた `.glassEffect` 基盤。",
      "3단계 화질과 자동 예열을 갖춘 `.glassEffect` 기반 표면.",
      "Surface matériau `.glassEffect` à 3 niveaux de qualité et préchauffage auto.",
      "משטח `.glassEffect` מרכזי עם 3 רמות איכות וחימום מוקדם אוטומטי."
    ],
    "useCase": [
      "Custom glass cards & chrome",
      "自定义玻璃卡片与浮层容器",
      "カスタムガラスカード・UI 面",
      "커스텀 유리 카드 및 컨테이너",
      "Cartes de verre personnalisées et barres système",
      "כרטיסי זכוכית מותאמים וממשקי מערכת"
    ],
    "summary": [
      "`LiquidGlassSurface` mirrors SwiftUI `.glassEffect(_:in:)`. It provides `regular()`, `clear(dimmingScrim)`, `prominent(accentColor)`, `frosted()`, `solid()`, and `identity()` presets, respects `accessibility.reduceTransparency`, and runs under `LiquidTheme` with built-in automatic zero-footprint 3-stage `LiquidGlassPrewarm`.",
      "`LiquidGlassSurface` 对齐 SwiftUI `.glassEffect(_:in:)`，内置 `regular()`、`clear()`、`prominent()`、`frosted()`、`solid()` 与 `identity()` 预设。支持 `Liquid`（原 `Ultra`）/ `Frosted` / `Solid` 三档画质；`LiquidTheme` 默认开启零占位 3 阶段自动 `LiquidGlassPrewarm` 预热管线并自动卸载。",
      "`LiquidGlassSurface` は `.glassEffect(_:in:)` 準拠の基盤コンテナです。6 種のプリセットと `Liquid` / `Frosted` / `Solid` 3 段階画質に対応し、`LiquidTheme` がゼロ占用の `LiquidGlassPrewarm` を自動実行します。",
      "`LiquidGlassSurface`는 `.glassEffect(_:in:)`에 대응하는 핵심 컨테이너입니다. 6가지 프리셋과 `Liquid` / `Frosted` / `Solid` 3단계 화질을 지원하며 `LiquidTheme`가 `LiquidGlassPrewarm`을 자동 실행합니다.",
      "`LiquidGlassSurface` reproduit `.glassEffect(_:in:)` de SwiftUI. Il fournit les préréglages `regular()`, `clear(dimmingScrim)`, `prominent(accentColor)`, `frosted()`, `solid()` et `identity()`, respecte `accessibility.reduceTransparency` et bénéficie du préchauffage automatique `LiquidGlassPrewarm`.",
      "`LiquidGlassSurface` משחזר את `.glassEffect(_:in:)` של SwiftUI. הוא מספק ערכות `regular()`, `clear(dimmingScrim)`, `prominent(accentColor)`, `frosted()`, `solid()` ו-`identity()`, מכבד את `accessibility.reduceTransparency` ופועל עם חימום מוקדם אוטומטי `LiquidGlassPrewarm`."
    ],
    "highlights": [
      [
        "Full SDF refraction, 45° specular rim, chromatic aberration, and opaque WCAG fallback.",
        "`LiquidRenderQuality.Liquid` (renamed from `Ultra`), `Frosted`, and `Solid`.",
        "Automatic 3-stage `LiquidGlassPrewarm` inside `LiquidTheme(prewarmShaders = true)`."
      ],
      [
        "支持 SDF 折射、45° 高光斜边、色散以及降低透明度无障碍回退。",
        "三档渲染画质：`Liquid`（原 `Ultra`）、`Frosted`、`Solid`。",
        "`LiquidTheme(prewarmShaders = true)` 内置零占位 3 阶段自动预热并卸载。"
      ],
      [
        "SDF 屈折・斜めハイライト・色収差・透明度軽減フォールバックを内蔵。",
        "3 段階画質：`Liquid`（旧 `Ultra`）・`Frosted`・`Solid`。",
        "`LiquidTheme(prewarmShaders = true)` で 3 段階事前準備を自動実行。"
      ],
      [
        "SDF 굴절, 45° 하이라이트, 색수차 및 투명도 감소 폴백 내장.",
        "3단계 화질: `Liquid`(구 `Ultra`), `Frosted`, `Solid`.",
        "`LiquidTheme(prewarmShaders = true)`로 3단계 자동 예열 실행."
      ],
      [
        "Réfraction SDF complète, reflet spéculaire à 45°, aberration chromatique et repli WCAG opaque.",
        "Trois niveaux : `LiquidRenderQuality.Liquid` (ex-`Ultra`), `Frosted` et `Solid`.",
        "Préchauffage automatique en 3 étapes `LiquidGlassPrewarm` dans `LiquidTheme(prewarmShaders = true)`."
      ],
      [
        "שבירת SDF מלאה, הברקה בזווית 45°, סטייה כרומטית וחלופת WCAG אטומה.",
        "שלוש רמות איכות: `LiquidRenderQuality.Liquid` (לשעבר `Ultra`), `Frosted` ו-`Solid`.",
        "חימום מוקדם אוטומטי ב-3 שלבים `LiquidGlassPrewarm` בתוך `LiquidTheme(prewarmShaders = true)`."
      ]
    ],
    "usage": "LiquidGlassSurface(\n    modifier = Modifier.size(180.dp, 84.dp),\n    shape = RoundedRectangle(24.dp),\n    style = LiquidGlassDefaults.frosted(isDark = LiquidTheme.isDark)\n) {\n    Text(\"Liquid Glass\")\n}"
  },
  "LiquidMetaballContainer": {
    "shortDesc": [
      "GPU SDF smooth-union container matching `GlassEffectContainer`.",
      "对齐 `GlassEffectContainer` 的 GPU SDF 流体融球容器。",
      "`GlassEffectContainer` 準拠の GPU SDF 融合コンテナ。",
      "`GlassEffectContainer`에 대응하는 GPU SDF 융합 컨테이너.",
      "Conteneur GPU SDF d’union fluide équivalent à `GlassEffectContainer`.",
      "מכל GPU SDF לאיחוד חלק המקביל ל-`GlassEffectContainer`."
    ],
    "useCase": [
      "Fluid button & orb merging",
      "按钮与搜索球液态拉丝融合",
      "ボタン・オーブの液状融合",
      "버튼 및 오브 액체 융합",
      "Fusion fluide de boutons et d’orbes",
      "מיזוג נוזלי של כפתורים וכדורים"
    ],
    "summary": [
      "`LiquidMetaballContainer` mirrors SwiftUI `GlassEffectContainer`, merging nearby glass shapes via an order-independent GPU SDF smooth-union shader (`SkSL`/`AGSL`) with anti-bloat normal gating. Tag child surfaces with `Modifier.liquidMetaball(state, key, unionId)` to participate.",
      "`LiquidMetaballContainer` 对齐 SwiftUI `GlassEffectContainer`，通过顺序无关 GPU SDF 平滑并集着色器将邻近玻璃元素无缝拉丝融合。子组件挂载 `Modifier.liquidMetaball(state, key, unionId)` 即可自动加入融合组。",
      "`LiquidMetaballContainer` は SwiftUI `GlassEffectContainer` 準拠で、近接するガラス要素を GPU SDF シェーダーで滑らかに融合します。子要素に `Modifier.liquidMetaball` を付けるだけで参加できます。",
      "`LiquidMetaballContainer`는 SwiftUI `GlassEffectContainer`에 대응하며 인접한 유리 요소를 GPU SDF 셰이더로 자연스럽게 융합합니다. 자식 요소에 `Modifier.liquidMetaball`만 붙이면 참여할 수 있습니다.",
      "`LiquidMetaballContainer` reproduit `GlassEffectContainer` de SwiftUI en fusionnant les formes de verre proches via un shader GPU SDF (`SkSL`/`AGSL`) indépendant de l’ordre. Marquez les surfaces enfants avec `Modifier.liquidMetaball(state, key, unionId)`.",
      "`LiquidMetaballContainer` משחזר את `GlassEffectContainer` של SwiftUI וממזג צורות זכוכית סמוכות באמצעות הצללת GPU SDF (`SkSL`/`AGSL`) בלתי תלויה בסדר. סמן משטחי בן עם `Modifier.liquidMetaball(state, key, unionId)`."
    ],
    "highlights": [
      [
        "Hardware-accelerated SkSL/AGSL shader with automatic fallback on `Frosted`/`Solid`.",
        "Prewarmed automatically during Stage 2 of `LiquidGlassPrewarm`.",
        "Supports independent `unionId` groups inside a single container."
      ],
      [
        "硬件加速 SkSL/AGSL 着色器，`Frosted` / `Solid` 下自动优雅降级。",
        "已纳入 `LiquidGlassPrewarm` 第 2 阶段自动预热。",
        "同一容器内支持通过不同 `unionId` 划分独立融球分组。"
      ],
      [
        "ハードウェア加速 SkSL/AGSL シェーダー（`Frosted`/`Solid` では自動フォールバック）。",
        "`LiquidGlassPrewarm` ステージ 2 で自動事前準備。",
        "単一コンテナ内で `unionId` ごとに独立グループを定義可能。"
      ],
      [
        "하드웨어 가속 SkSL/AGSL 셰이더(`Frosted`/`Solid` 자동 폴백).",
        "`LiquidGlassPrewarm` 2단계에서 자동 예열.",
        "단일 컨테이너 안에서 `unionId`별 독립 그룹 지원."
      ],
      [
        "Shader SkSL/AGSL accéléré matériellement avec repli automatique en modes `Frosted`/`Solid`.",
        "Préchauffé automatiquement lors de l’étape 2 de `LiquidGlassPrewarm`.",
        "Prend en charge plusieurs groupes `unionId` indépendants dans un même conteneur."
      ],
      [
        "הצללת SkSL/AGSL מואצת חומרה עם מעבר אוטומטי ב-`Frosted`/`Solid`.",
        "מתחמם מראש אוטומטית בשלב 2 של `LiquidGlassPrewarm`.",
        "תומך במספר קבוצות `unionId` עצמאיות בתוך מכל אחד."
      ]
    ],
    "usage": "val groupState = rememberLiquidMetaballGroupState(spacing = 24.dp)\nLiquidMetaballContainer(state = groupState) {\n    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {\n        LiquidButton(\n            onClick = {},\n            modifier = Modifier.liquidMetaball(state = groupState, key = \"a\", unionId = \"g\")\n        ) { Text(\"Action\") }\n        LiquidIconButton(\n            onClick = {},\n            modifier = Modifier.liquidMetaball(state = groupState, key = \"b\", unionId = \"g\")\n        ) { Text(\"+\") }\n    }\n}"
  },
  "LiquidBadge": {
    "shortDesc": [
      "Dot, numeric, or short-label badge with auto-contrast text.",
      "自动适配前景色对比度的圆点/数字/短标签徽章。",
      "明度自動適応テキストを備えたドット・数値・ラベルバッジ。",
      "자동 대비 텍스트를 갖춘 점/숫자/라벨 배지.",
      "Badge point, compteur numérique ou libellé court à contraste automatique.",
      "תג נקודה, מונה מספרי או תווית קצרה עם ניגודיות אוטומטית."
    ],
    "useCase": [
      "Unread counts & status dots",
      "未读数与状态角标",
      "未読数・状態ドット",
      "읽지 않은 수 및 상태 표시",
      "Compteurs non lus et pastilles de statut",
      "מוני הודעות שלא נקראו ונקודות סטטוס"
    ],
    "summary": [
      "`LiquidBadge` mirrors SwiftUI `.badge(...)` as a compact dot (when `count` and `text` are omitted), overflow-capped counter (`99+`), or short text pill (`NEW`). Foreground color flips automatically between black and white based on RGB luminance.",
      "`LiquidBadge` 对齐 SwiftUI `.badge(...)`，无参数时渲染小圆点，传入 `count` 自动截断为 `99+`，传入 `text` 显示短标签，并依据背景亮度自动切换黑白文字色。",
      "`LiquidBadge` は SwiftUI `.badge(...)` 準拠で、ドット・`99+` カウント・短いラベルを表示し、背景の輝度に応じて文字色を自動調整します。",
      "`LiquidBadge`는 SwiftUI `.badge(...)`에 대응하며 점, `99+` 카운트, 짧은 텍스트를 표시하고 배경 밝기에 따라 글자색을 자동 선택합니다.",
      "`LiquidBadge` reproduit `.badge(...)` de SwiftUI sous forme de point compact, de compteur plafonné (`99+`) ou de courte capsule texte (`NEW`). La couleur du texte bascule automatiquement entre noir et blanc selon la luminance RVB.",
      "`LiquidBadge` משחזר את `.badge(...)` של SwiftUI כנקודה קומפקטית, מונה עם תקרת גלישה (`99+`) או גלולת טקסט קצרה (`NEW`). צבע הטקסט מתחלף אוטומטית בין שחור ללבן לפי בהירות ה-RGB."
    ],
    "highlights": [
      [
        "Three display modes: dot, numeric counter, and short text pill.",
        "Automatic luminance-adaptive foreground color for any RGB `tint`.",
        "Integrates cleanly with toolbars, tabs, and chips."
      ],
      [
        "支持圆点、数字上限截断（`maxCount+`）与短文本三种形态。",
        "任意 RGB `tint` 下自动保持清晰对比度。",
        "适合嵌入工具栏、标签栏与筛选胶囊。"
      ],
      [
        "ドット・数値（`maxCount+`）・短文ラベルの 3 モード。",
        "任意の RGB `tint` で自動コントラスト調整。",
        "ツールバー・タブ・チップと自然に連携。"
      ],
      [
        "점, 숫자(`maxCount+`), 짧은 텍스트 3가지 모드.",
        "임의 RGB `tint`에서 자동 대비 조정.",
        "도구 모음, 탭, 칩과 자연스럽게 결합."
      ],
      [
        "Trois modes d’affichage : point, compteur numérique et capsule texte courte.",
        "Couleur de premier plan adaptée automatiquement à la luminance de toute teinte `tint`.",
        "S’intègre proprement aux barres d’outils, onglets et puces."
      ],
      [
        "שלושה מצבי תצוגה: נקודה, מונה מספרי וגלולת טקסט קצרה.",
        "צבע חזית מותאם אוטומטית לבהירות של כל גוון `tint`.",
        "משתלב בצורה חלקה בסרגלי כלים, לשוניות ושבבים."
      ]
    ],
    "usage": "Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {\n    LiquidBadge()\n    LiquidBadge(count = 3)\n    LiquidBadge(count = 120)\n    LiquidBadge(text = \"NEW\", tint = Color(0xFF007AFF))\n}"
  },
  "LiquidChip": {
    "shortDesc": [
      "Selectable floating glass filter chip with press physics.",
      "带弹性按压与选中高亮的悬浮玻璃筛选标签。",
      "選択強調と弾性押下を備えたガラスフィルターチップ。",
      "선택 강조와 탄성 누름이 있는 유리 필터 칩.",
      "Puce de filtre flottante sélectionnable en verre avec physique d’appui.",
      "שבב סינון זכוכית צף הניתן לבחירה עם פיזיקת לחיצה."
    ],
    "useCase": [
      "Filters, tags, quick toggles",
      "筛选条件、标签与快捷切换",
      "フィルター・タグ選択",
      "필터, 태그 및 빠른 전환",
      "Filtres, étiquettes et bascules rapides",
      "מסננים, תגיות ומתגים מהירים"
    ],
    "summary": [
      "`LiquidChip` is a compact selectable capsule that transitions between `Regular` glass (unselected) and `Prominent` tinted glass (selected), with press swell, drag pull inertia, optional leading/trailing slots, and `Chip` `Selection` haptics.",
      "`LiquidChip` 是可交互的筛选标签胶囊，未选中为 `Regular` 玻璃、选中升级为 `Prominent` 强调玻璃，支持前置图标、后置徽章及 `Chip` `Selection` 触感反馈。",
      "`LiquidChip` は未選択 `Regular` と選択時 `Prominent` を切り替えるフィルターチップで、前後スロットと `Selection` 触覚を備えます。",
      "`LiquidChip`은 미선택 `Regular`와 선택 `Prominent` 간 전환되는 필터 칩으로 앞/뒤 슬롯과 `Selection` 햅틱을 제공합니다.",
      "`LiquidChip` est une capsule sélectionnable compacte qui passe du verre `Regular` (non sélectionné) au verre teinté `Prominent` (sélectionné), avec gonflement à la pression, inertie au glisser et haptique `Chip` `Selection`.",
      "`LiquidChip` הוא גלולה קומפקטית הניתנת לבחירה ועוברת מזכוכית `Regular` (לא נבחר) לזכוכית צבועה `Prominent` (נבחר), עם התנפחות בלחיצה, אינרציית גרירה ומשוב `Chip` `Selection`."
    ],
    "highlights": [
      [
        "Seamless switch between `Regular` and `Prominent` glass.",
        "Supports `leadingContent`, `trailingContent`, and Metaball fusion.",
        "Built-in `Chip` `Selection` haptic under `AppleNative`."
      ],
      [
        "在 `Regular` 与 `Prominent` 玻璃材质间无缝切换。",
        "支持前后置插槽与 `liquidMetaball` 融球组合。",
        "`AppleNative` 下点击自动触发 `Selection` 触感。"
      ],
      [
        "`Regular` と `Prominent` を滑らかに切替。",
        "前後スロットやメタボール融合に対応。",
        "`AppleNative` でタップ時に `Selection` 触覚を発火。"
      ],
      [
        "`Regular`와 `Prominent` 사이 매끄러운 전환.",
        "앞/뒤 슬롯 및 메타볼 융합 지원.",
        "`AppleNative`에서 탭 시 `Selection` 햅틱 실행."
      ],
      [
        "Transition fluide entre verre `Regular` et `Prominent`.",
        "Prend en charge `leadingContent`, `trailingContent` et la fusion métaballe.",
        "Haptique `Chip` (`Selection`) intégrée sous `AppleNative`."
      ],
      [
        "מעבר חלק בין זכוכית `Regular` ל-`Prominent`.",
        "תומך ב-`leadingContent`, `trailingContent` ומיזוג מטאבול.",
        "הפטיקת `Chip` (`Selection`) מובנית תחת `AppleNative`."
      ]
    ],
    "usage": "var selected by remember { mutableStateOf(false) }\nLiquidChip(selected = selected, onClick = { selected = !selected }) {\n    Text(\"Favorites\")\n}"
  },
  "LiquidIconButton": {
    "shortDesc": [
      "Circular glass orb button for icons and toolbar actions.",
      "适用于工具栏与导航栏的圆形流体玻璃图标按钮。",
      "ツールバーやナビバー向けの円形ガラスアイコンボタン。",
      "도구 모음 및 탐색 모음용 원형 유리 아이콘 버튼.",
      "Bouton orbe circulaire en verre pour icônes et actions de barre d’outils.",
      "כפתור סמל עגול מזכוכית לסמלים ופעולות בסרגל כלים."
    ],
    "useCase": [
      "Back, add, close, favorite orbs",
      "返回、新增、关闭与收藏按钮",
      "戻る・追加・閉じるボタン",
      "뒤로, 추가, 닫기 원형 버튼",
      "Boutons retour, ajout, fermeture et favoris",
      "כפתורי חזרה, הוספה, סגירה ומועדפים"
    ],
    "summary": [
      "`LiquidIconButton` renders a circular (or custom-shaped) icon-only Liquid Glass button with the same 7 material styles, elastic press physics, and `LiquidHapticSource.IconButton` routing as `LiquidButton`.",
      "`LiquidIconButton` 是圆形（或自定义形状）纯图标流体玻璃按钮，与 `LiquidButton` 共享 7 种材质样式、弹性按压物理及 `LiquidHapticSource.IconButton` 触感策略。",
      "`LiquidIconButton` は円形（または任意形状）のアイコン専用ボタンで、`LiquidButton` と同じ 7 スタイルと弾性物理を共有します。",
      "`LiquidIconButton`은 원형(또는 커스텀 모양) 아이콘 전용 버튼으로 `LiquidButton`과 동일한 7가지 스타일과 탄성 물리를 공유합니다.",
      "`LiquidIconButton` affiche un bouton Liquid Glass circulaire (ou de forme personnalisée) uniquement avec icône, disposant des 7 styles de matériau, de la physique élastique et du routage `LiquidHapticSource.IconButton`.",
      "`LiquidIconButton` מציג כפתור Liquid Glass עגול (או בצורה מותאמת) עם סמל בלבד, הכולל את כל 7 סגנונות החומר, פיזיקת הלחיצה האלסטית וניתוב `LiquidHapticSource.IconButton`."
    ],
    "highlights": [
      [
        "Supports all 7 `LiquidButtonStyle` tiers including `Solid`.",
        "Pairs seamlessly beside `LiquidTabBar` inside `LiquidMetaballContainer`.",
        "Automatic `Warning` haptic on `Destructive` role; silent on normal taps in `AppleNative`."
      ],
      [
        "完整支持包含 `Solid` 在内的 7 种材质样式。",
        "适合在 `LiquidMetaballContainer` 中与 `LiquidTabBar` 融合并排。",
        "`AppleNative` 下仅危险角色触发 `Warning` 触感。"
      ],
      [
        "`Solid` を含む全 7 スタイルに対応。",
        "`LiquidMetaballContainer` で `LiquidTabBar` と美しく融合。",
        "`AppleNative` では破壊的ロールのみ `Warning` 触覚。"
      ],
      [
        "`Solid` 포함 7가지 스타일 전체 지원.",
        "`LiquidMetaballContainer`에서 `LiquidTabBar`와 자연스럽게 융합.",
        "`AppleNative`에서는 위험 역할만 `Warning` 햅틱."
      ],
      [
        "Prend en charge les 7 styles `LiquidButtonStyle`, y compris `Solid`.",
        "S’associe parfaitement à `LiquidTabBar` dans un `LiquidMetaballContainer`.",
        "Haptique `Warning` automatique sur le rôle `Destructive` ; silencieux autrement sous `AppleNative`."
      ],
      [
        "תומך בכל 7 סגנונות `LiquidButtonStyle`, כולל `Solid`.",
        "משתלב בצורה חלקה לצד `LiquidTabBar` בתוך `LiquidMetaballContainer`.",
        "הפטיקת `Warning` אוטומטית בתפקיד `Destructive`; שקט בהקשה רגילה תחת `AppleNative`."
      ]
    ],
    "usage": "LiquidIconButton(\n    onClick = { /* action */ },\n    style = LiquidButtonStyle.Glass\n) {\n    Text(\"+\")\n}"
  },
  "LiquidNavigationBar": {
    "shortDesc": [
      "Floating iOS 26/27 top navigation bar (Inline & Large title).",
      "支持行内与大标题模式的悬浮流体顶部导航栏。",
      "インライン・ラージタイトル対応のフローティングナビバー。",
      "인라인 및 큰 제목 모드를 지원하는 플로팅 탐색 모음.",
      "Barre de navigation supérieure flottante iOS 26/27 (titre Inline et Large).",
      "סרגל ניווט עליון צף בסגנון iOS 26/27 (כותרת Inline ו-Large)."
    ],
    "useCase": [
      "Top page headers & back actions",
      "页面顶部标题与返回栏",
      "画面ヘッダー・戻る操作",
      "화면 상단 헤더 및 뒤로 버튼",
      "En-têtes de page et actions de retour",
      "כותרות עמוד ופעולות חזרה"
    ],
    "summary": [
      "`LiquidNavigationBar` mirrors SwiftUI `NavigationStack` headers with `Inline` (centered inside a floating glass bar) and `Large` (bold header below the action row) title modes, plus leading and trailing accessory slots.",
      "`LiquidNavigationBar` 对齐 SwiftUI `NavigationStack` 头部规范，支持 `Inline` 行内居中与 `Large` 大标题两种模式，并提供前导返回按钮与尾部操作插槽。",
      "`LiquidNavigationBar` は SwiftUI `NavigationStack` 準拠で、`Inline` と `Large` のタイトル表示モードおよび前後アクションスロットを備えます。",
      "`LiquidNavigationBar`는 SwiftUI `NavigationStack`에 대응하며 `Inline` 및 `Large` 제목 모드와 앞/뒤 액션 슬롯을 제공합니다.",
      "`LiquidNavigationBar` reproduit les en-têtes `NavigationStack` de SwiftUI avec les modes `Inline` et `Large` (paramètre `titleDisplayMode` en 0.6.0), ainsi que des slots accessoires `leading` et `trailing`.",
      "`LiquidNavigationBar` משחזר את כותרות `NavigationStack` של SwiftUI במצבי `Inline` ו-`Large` (פרמטר `titleDisplayMode` בגרסה 0.6.0), בתוספת חריצי עזר `leading` ו-`trailing`."
    ],
    "highlights": [
      [
        "Supports `LiquidNavigationTitleMode.Inline` and `Large`.",
        "Optional `subtitle`, `leading`, and `trailing` `RowScope` slots.",
        "Refracts scrolling content underneath via shared `Backdrop`."
      ],
      [
        "支持 `Inline` 行内与 `Large` 大标题模式切换。",
        "提供 `subtitle`、`leading` 与 `trailing` 扩展插槽。",
        "通过共享背景实时折射下方滚动内容。"
      ],
      [
        "`Inline` / `Large` モード切替に対応。",
        "`subtitle`・`leading`・`trailing` スロットを提供。",
        "共有背景で下層のスクロール内容を屈折。"
      ],
      [
        "`Inline` / `Large` 모드 전환 지원.",
        "`subtitle`, `leading`, `trailing` 슬롯 제공.",
        "공유 배경으로 하단 스크롤 콘텐츠 굴절."
      ],
      [
        "Prend en charge `LiquidNavigationTitleMode.Inline` et `Large` via `titleDisplayMode`.",
        "Slots optionnels `subtitle`, `leading` et `trailing` dans `RowScope`.",
        "Réfracte le contenu défilant en dessous via le `Backdrop` partagé."
      ],
      [
        "תומך ב-`LiquidNavigationTitleMode.Inline` ו-`Large` באמצעות `titleDisplayMode`.",
        "חריצים אופציונליים `subtitle`, `leading` ו-`trailing` בתוך `RowScope`.",
        "שובר את התוכן הנגלל מתחת דרך ה-`Backdrop` המשותף."
      ]
    ],
    "usage": "LiquidNavigationBar(\n    title = \"Library\",\n    titleMode = LiquidNavigationTitleMode.Large,\n    leading = { LiquidIconButton(onClick = { back() }) { Text(\"‹\") } }\n)"
  },
  "LiquidSegmentedControl": {
    "shortDesc": [
      "Draggable fluid segmented picker built on `LiquidTabBar`.",
      "基于 `LiquidTabBar` 的可拖滑流体分段选择器。",
      "`LiquidTabBar` 基盤のドラッグ対応セグメントコントロール。",
      "`LiquidTabBar` 기반 드래그형 세그먼트 컨트롤.",
      "Sélecteur segmenté fluide et glissable basé sur `LiquidTabBar`.",
      "בקר מקטעים נוזלי הניתן לגרירה המבוסס על `LiquidTabBar`."
    ],
    "useCase": [
      "Switch views or time ranges",
      "视图切换与时间维度选择",
      "表示切替・期間選択",
      "보기 전환 및 기간 선택",
      "Basculer entre vues ou périodes",
      "החלפה בין תצוגות או טווחי זמן"
    ],
    "summary": [
      "`LiquidSegmentedControl` mirrors SwiftUI `.pickerStyle(.segmented)` on top of `LiquidTabBar`'s droplet physics. Labels stay locked on a crisp baseline during release spring crossings, and crossing segments emits `SegmentedControl` `Selection` haptics.",
      "`LiquidSegmentedControl` 复用 `LiquidTabBar` 流体物理引擎实现分段选择器，释放回弹穿越静止点时文字基线零抖动；拖滑跨段与点击切段均独立路由至 `LiquidHapticSource.SegmentedControl` 触感源。",
      "`LiquidSegmentedControl` は `LiquidTabBar` 物理を共有し、ばね復帰中も文字ベースラインが揺れません。セグメント切替は独立した `SegmentedControl` 触覚ソースとして発動します。",
      "`LiquidSegmentedControl`은 `LiquidTabBar` 물리를 공유하며 스프링 복귀 중에도 텍스트 기준선이 흔들리지 않습니다. 전환 시 독립 `SegmentedControl` 햅틱을 발생시킵니다.",
      "`LiquidSegmentedControl` reproduit `.pickerStyle(.segmented)` de SwiftUI sur la physique de gouttelette de `LiquidTabBar`. Les libellés restent parfaitement alignés et le passage entre segments émet l’haptique `SegmentedControl` `Selection`.",
      "`LiquidSegmentedControl` משחזר את `.pickerStyle(.segmented)` של SwiftUI על גבי פיזיקת הטיפה של `LiquidTabBar`. התוויות נשארות יציבות ומעבר בין מקטעים מפעיל משוב `SegmentedControl` `Selection`."
    ],
    "highlights": [
      [
        "Supports both string labels and custom generic `itemContent` overloads.",
        "Dedicated `LiquidHapticSource.SegmentedControl` for independent policy overrides.",
        "High-contrast legibility across light, dark, and `Solid` modes."
      ],
      [
        "同时支持纯文本重载与泛型自定义 `itemContent` 重载。",
        "独立 `LiquidHapticSource.SegmentedControl` 触感来源，便于单独覆写。",
        "浅色、深色与 `Solid` 模式下均保持高对比度可读性。"
      ],
      [
        "文字列版と汎用 `itemContent` 版の両オーバーロードを提供。",
        "独立 `SegmentedControl` 触覚ソースで個別上書き可能。",
        "ライト・ダーク・`Solid` 全モードで高い視認性。"
      ],
      [
        "문자열 및 제네릭 `itemContent` 오버로드 모두 지원.",
        "독립 `SegmentedControl` 햅틱 소스로 개별 재정의 가능.",
        "라이트, 다크, `Solid` 모드 모두 높은 가독성 유지."
      ],
      [
        "Prend en charge des libellés texte ainsi qu’une surcharge générique `itemContent`.",
        "Source haptique dédiée `LiquidHapticSource.SegmentedControl` pour un réglage indépendant.",
        "Contraste élevé en modes clair, sombre et `Solid`."
      ],
      [
        "תומך הן בתוויות טקסט והן בעומס יתר גנרי `itemContent`.",
        "מקור הפטי ייעודי `LiquidHapticSource.SegmentedControl` להתאמה עצמאית.",
        "קריאות בניגודיות גבוהה במצבי בהיר, כהה ו-`Solid`."
      ]
    ],
    "usage": "var period by remember { mutableIntStateOf(1) }\nLiquidSegmentedControl(\n    items = listOf(\"Day\", \"Week\", \"Month\", \"Year\"),\n    selectedIndex = period,\n    onSelectedIndexChange = { period = it }\n)"
  },
  "LiquidPageControl": {
    "shortDesc": [
      "Pill-framed pagination indicator with animated active dot.",
      "带胶囊玻璃底座与动态伸长圆点的分页指示器。",
      "アニメーション付きドットを備えたページインジケータ。",
      "애니메이션 활성 점이 있는 페이지 컨트롤.",
      "Indicateur de pagination en capsule avec point actif animé.",
      "מחוון עמודים בגלולה עם נקודה פעילה מונפשת."
    ],
    "useCase": [
      "Onboarding & carousels",
      "引导页与轮播指示器",
      "オンボーディング・カルーセル",
      "온보딩 및 캐러셀",
      "Écrans d’accueil et carrousels",
      "מסכי היכרות וקרוסלות"
    ],
    "summary": [
      "`LiquidPageControl` mirrors UIKit `UIPageControl` inside a compact translucent capsule, smoothly expanding the active dot and triggering `PageControl` `Selection` haptics on tap.",
      "`LiquidPageControl` 对齐 iOS `UIPageControl`，在紧凑玻璃胶囊内呈现动态伸长的选中圆点，点击切换页码自动触发 `PageControl` `Selection` 触感。",
      "`LiquidPageControl` は iOS `UIPageControl` 準拠で、選択ドットを滑らかに伸縮させ、タップ切替時に `Selection` 触覚を鳴らします。",
      "`LiquidPageControl`은 iOS `UIPageControl`에 대응하며 선택 점을 부드럽게 늘리고 탭 전환 시 `Selection` 햅틱을 발생시킵니다.",
      "`LiquidPageControl` reproduit `UIPageControl` d’UIKit dans une capsule translucide compacte, étirant en douceur le point actif et déclenchant l’haptique `PageControl` `Selection` au clic.",
      "`LiquidPageControl` משחזר את `UIPageControl` של UIKit בתוך גלולה שקופה למחצה וקומפקטית, המרחיבה בעדינות את הנקודה הפעילה ומפעילה משוב `PageControl` `Selection` בלחיצה."
    ],
    "highlights": [
      [
        "Animated dot width & color transitions for active page.",
        "Interactive dot tapping invokes `onPageSelected`.",
        "Fires `LiquidHapticSource.PageControl` (`Selection`) under `AppleNative`."
      ],
      [
        "当前页圆点宽度与色值平滑动画过渡。",
        "支持直接点击圆点跳转到对应页面。",
        "`AppleNative` 下自动触发 `PageControl` `Selection` 触感。"
      ],
      [
        "現在ページのドット幅と色が滑らかに遷移。",
        "ドットタップで直接ページ移動が可能。",
        "`AppleNative` で `PageControl` `Selection` 触覚が発動。"
      ],
      [
        "현재 페이지 점 너비와 색상이 부드럽게 전환.",
        "점을 직접 탭해 페이지 이동 가능.",
        "`AppleNative`에서 `PageControl` `Selection` 햅틱 실행."
      ],
      [
        "Animation fluide de la largeur et de la couleur du point actif.",
        "Cliquer sur un point appelle `onPageSelected`.",
        "Déclenche `LiquidHapticSource.PageControl` (`Selection`) sous `AppleNative`."
      ],
      [
        "אנימציה חלקה של רוחב וצבע הנקודה הפעילה.",
        "לחיצה על נקודה מפעילה את `onPageSelected`.",
        "מפעיל `LiquidHapticSource.PageControl` (`Selection`) תחת `AppleNative`."
      ]
    ],
    "usage": "var page by remember { mutableIntStateOf(0) }\nLiquidPageControl(\n    pageCount = 5,\n    currentPage = page,\n    onPageSelected = { page = it }\n)"
  },
  "LiquidPullToRefreshIndicator": {
    "shortDesc": [
      "Stretchy pull-to-refresh droplet with threshold haptic.",
      "带弹性拉伸与刷新阈值轻震的下拉刷新水滴指示器。",
      "弾性変形としきい値触覚を備えたプル更新インジケータ。",
      "탄성 변형과 임계값 햅틱을 갖춘 당겨서 새로고침 표시기.",
      "Gouttelette élastique tirer-pour-actualiser avec haptique de seuil.",
      "טיפת משיכה לרענון גמישה עם משוב הפטי בסף ההפעלה."
    ],
    "useCase": [
      "Feed & list refresh feedback",
      "列表与信息流下拉刷新",
      "リスト更新フィードバック",
      "목록 및 피드 새로고침",
      "Actualisation de flux et de listes",
      "רענון פידים ורשימות"
    ],
    "summary": [
      "`LiquidPullToRefreshIndicator` renders a stretchy glass droplet that rotates its arrow as `pullProgress` grows and switches to a circular spinner while `isRefreshing = true`. Crossing `pullProgress >= 1f` automatically fires a crisp `Light` (`0.85f`) haptic once.",
      "`LiquidPullToRefreshIndicator` 呈现随下拉进度弹性拉伸并旋转箭头的玻璃水滴，刷新中切换为环形加载器；`pullProgress` 首次跨过 `1f` 时自动触发单次 `Light(0.85f)` 阈值触感。",
      "`LiquidPullToRefreshIndicator` は引っ張り量に応じて伸縮・回転し、`pullProgress >= 1f` 到達時に 1 回だけ `Light(0.85f)` 触覚を自動発火します。",
      "`LiquidPullToRefreshIndicator`는 당기는 정도에 따라 늘어나고 회전하며 `pullProgress >= 1f` 도달 시 1회 `Light(0.85f)` 햅틱을 자동 실행합니다.",
      "`LiquidPullToRefreshIndicator` affiche une gouttelette de verre élastique dont la flèche pivote avec `pullProgress` puis bascule vers un indicateur circulaire lorsque `isRefreshing = true`. Franchir `pullProgress >= 1f` déclenche une impulsion `Light` (`0.85f`).",
      "`LiquidPullToRefreshIndicator` מציג טיפת זכוכית גמישה המסובבת את החץ לפי `pullProgress` ועוברת למחוון טעינה עגול כאשר `isRefreshing = true`. חציית `pullProgress >= 1f` מפעילה משוב `Light` (`0.85f`) חד-פעמי."
    ],
    "highlights": [
      [
        "Elastic squash-and-stretch driven continuously by `pullProgress`.",
        "One-shot threshold haptic (`PullToRefreshThreshold`) resets below `0.85f`.",
        "Reuses `LiquidGlassSurface` and `LiquidProgressView`."
      ],
      [
        "由 `pullProgress` 连续驱动的弹性拉伸与旋转箭头。",
        "跨过 `1f` 仅触发一次阈值震动，回落至 `0.85f` 以下自动复位。",
        "直接复用 `LiquidGlassSurface` 与 `LiquidProgressView`。"
      ],
      [
        "`pullProgress` に連動した弾性ストレッチと矢印回転。",
        "`1f` 到達時の単発触覚は `0.85f` 未満で自動リセット。",
        "`LiquidGlassSurface` と `LiquidProgressView` を再利用。"
      ],
      [
        "`pullProgress`에 연동된 탄성 스트레치 및 화살표 회전.",
        "`1f` 도달 시 단발 햅틱은 `0.85f` 미만에서 자동 리셋.",
        "`LiquidGlassSurface` 및 `LiquidProgressView` 재사용."
      ],
      [
        "Déformation élastique continue pilotée par `pullProgress`.",
        "Haptique de seuil unique (`PullToRefreshThreshold`) réarmée sous `0.85f`.",
        "Réutilise `LiquidGlassSurface` et `LiquidProgressView`."
      ],
      [
        "מתיחה ודחיסה אלסטית רציפה המונעת על ידי `pullProgress`.",
        "הפטיקת סף חד-פעמית (`PullToRefreshThreshold`) המתאפסת מתחת ל-`0.85f`.",
        "מבוסס על `LiquidGlassSurface` ו-`LiquidProgressView`."
      ]
    ],
    "usage": "LiquidPullToRefreshIndicator(\n    pullProgress = pullProgress,\n    isRefreshing = isRefreshing\n)"
  },
  "LiquidSwipeActionsRow": {
    "shortDesc": [
      "Swipe-to-reveal leading/trailing row actions with threshold haptic.",
      "支持左右滑出操作胶囊与 42% 阈值触感的列表行包装器。",
      "しきい値触覚付きの左右スワイプアクション行。",
      "임계값 햅틱이 있는 좌우 스와이프 동작 행.",
      "Actions de ligne révélées par balayage début/fin avec haptique de seuil.",
      "שורת פעולות הנחשפות בהחלקה מהתחלה או מהסוף עם הפטיקת סף."
    ],
    "useCase": [
      "Delete, archive, pin row gestures",
      "删除、归档、置顶等行手势",
      "削除・アーカイブ・ピン留め",
      "삭제, 보관, 고정 행 제스처",
      "Supprimer, archiver ou épingler des lignes",
      "מחיקה, ארכיון והצמדת שורות"
    ],
    "summary": [
      "`LiquidSwipeActionsRow` mirrors SwiftUI `.swipeActions`, revealing tinted capsule buttons when dragged horizontally. It calls `prepare()` on drag start, fires `Impact(Light, 0.75f)` when crossing the 42% reveal threshold, and triggers `Impact(Medium)` on invocation.",
      "`LiquidSwipeActionsRow` 对齐 SwiftUI `.swipeActions`，水平拖拽可滑出彩色操作胶囊。起拖时自动调用 `prepare()`，跨过 42% 展开阈值触发 `Light(0.75f)` 触感，点击操作按钮触发 `Medium` 反馈。",
      "`LiquidSwipeActionsRow` は SwiftUI `.swipeActions` 準拠で、横ドラッグ開始時に `prepare()`、42% しきい値通過で `Light(0.75f)`、実行時に `Medium` 触覚を発火します。",
      "`LiquidSwipeActionsRow`는 SwiftUI `.swipeActions`에 대응하며 드래그 시작 시 `prepare()`, 42% 임계값 통과 시 `Light(0.75f)`, 실행 시 `Medium` 햅틱을 발생시킵니다.",
      "`LiquidSwipeActionsRow` reproduit `.swipeActions` de SwiftUI en révélant des boutons capsules teintés lors d’un balayage horizontal. Il appelle `prepare()` au démarrage, émet `Impact(Light, 0.75f)` au seuil de 42 % et `Impact(Medium)` lors de l’activation.",
      "`LiquidSwipeActionsRow` משחזר את `.swipeActions` של SwiftUI וחושף כפתורי גלולה צבועים בגרירה אופקית. הוא קורא ל-`prepare()` בתחילת הגרירה, מפעיל `Impact(Light, 0.75f)` בסף 42% ו-`Impact(Medium)` בעת הפעלת הפעולה."
    ],
    "highlights": [
      [
        "Supports independent `leadingActions` and `trailingActions` lists.",
        "Automatic `SwipeActionThreshold` (`Light`) and `SwipeActionInvoke` (`Medium`) haptics.",
        "Spring snaps cleanly open or closed on release."
      ],
      [
        "支持独立配置 `leadingActions` 与 `trailingActions` 两侧操作。",
        "内置 42% 阈值 `Light` 与点击 `Medium` 原生触感反馈。",
        "松手后通过弹簧平滑吸附至展开或收起态。"
      ],
      [
        "`leadingActions` / `trailingActions` を独立設定可能。",
        "42% しきい値 `Light` と実行時 `Medium` 触覚を内蔵。",
        "離すとばねで滑らかにスナップ。"
      ],
      [
        "`leadingActions` 및 `trailingActions` 독립 설정 지원.",
        "42% 임계값 `Light` 및 실행 `Medium` 햅틱 내장.",
        "손을 떼면 스프링으로 부드럽게 스냅."
      ],
      [
        "Prend en charge des listes indépendantes `leadingActions` et `trailingActions`.",
        "Haptiques automatiques `SwipeActionThreshold` (`Light`) et `SwipeActionInvoke` (`Medium`).",
        "Retour par ressort net vers l’état ouvert ou fermé au relâchement."
      ],
      [
        "תומך ברשימות עצמאיות של `leadingActions` ו-`trailingActions`.",
        "הפטיקה אוטומטית `SwipeActionThreshold` (`Light`) ו-`SwipeActionInvoke` (`Medium`).",
        "קפיץ נצמד בצורה חלקה למצב פתוח או סגור בשחרור."
      ]
    ],
    "usage": "LiquidSwipeActionsRow(\n    leadingActions = listOf(LiquidSwipeAction(\"Pin\", Color(0xFF007AFF)) { }),\n    trailingActions = listOf(LiquidSwipeAction(\"Delete\", Color.Red) { })\n) {\n    Text(\"Swipe left or right\", Modifier.fillMaxWidth().padding(16.dp))\n}"
  },
  "LiquidToast": {
    "shortDesc": [
      "Dynamic-Island-style floating toast with semantic haptics.",
      "灵动岛风格悬浮胶囊提示，内置语义通知马达波形。",
      "セマンティック触覚付きのフローティングトースト。",
      "시맨틱 햅틱을 갖춘 플로팅 토스트 알림.",
      "Notification toast flottante style Dynamic Island avec haptique sémantique.",
      "הודעת טוסט צפה בסגנון Dynamic Island עם הפטיקה סמנטית."
    ],
    "useCase": [
      "Transient saves & status alerts",
      "保存成功、警告与错误轻提示",
      "保存完了・警告・エラー通知",
      "저장 완료, 경고 및 오류 알림",
      "Confirmations fugaces et alertes de statut",
      "אישורי שמירה והתראות מצב קצרות"
    ],
    "summary": [
      "`LiquidToast` renders a floating frosted capsule notification with auto-dismiss timing and semantic tones (`Neutral`, `Info`, `Success`, `Warning`, `Error`). Popping in automatically fires matching `Success` / `Warning` / `Error` notification haptics under `AppleNative`.",
      "`LiquidToast` 是灵动岛风格的悬浮磨砂胶囊通知，支持自动消失计时与 5 种语义色调。弹出时按 `tone` 自动触发 `Success`、`Warning` 或 `Error` 原生通知马达波形（`Neutral`/`Info` 保持静默）。",
      "`LiquidToast` は自動消去と 5 種のセマンティックトーンを備えた通知カプセルで、表示時に `Success` / `Warning` / `Error` の通知触覚を自動発動します。",
      "`LiquidToast`는 자동 닫힘과 5가지 시맨틱 톤을 갖춘 알림 캡슐로 표시 시 `Success` / `Warning` / `Error` 알림 햅틱을 자동 실행합니다.",
      "`LiquidToast` affiche une notification capsule givrée flottante avec fermeture automatique et tons sémantiques (`Neutral`, `Info`, `Success`, `Warning`, `Error`). Son apparition déclenche l’haptique correspondante sous `AppleNative`.",
      "`LiquidToast` מציג התראת גלולה חלבית צפה עם סגירה אוטומטית וטונים סמנטיים (`Neutral`, `Info`, `Success`, `Warning`, `Error`). הופעתה מפעילה אוטומטית את המשוב ההפטי התואם תחת `AppleNative`."
    ],
    "highlights": [
      [
        "Spring drop-in animation with optional `subtitle` and custom `icon`.",
        "Automatic `Notification(Success / Warning / Error)` haptics on appearance.",
        "Configurable `autoDismissMillis` (pass `null` to persist)."
      ],
      [
        "平滑弹簧浮入动效，支持可选副标题与自定义图标。",
        "弹出瞬间按语义色调自动触发 `Success` / `Warning` / `Error` 通知触感。",
        "可通过 `autoDismissMillis` 自定义驻留时长（传 `null` 不自动消失）。"
      ],
      [
        "ばね演出・任意サブタイトル・カスタムアイコンに対応。",
        "表示時に `Success` / `Warning` / `Error` 通知触覚を自動再生。",
        "`autoDismissMillis` で自動消去時間を調整（`null` で常時表示）。"
      ],
      [
        "스프링 등장 애니메이션, 부제목 및 커스텀 아이콘 지원.",
        "표시 시 `Success` / `Warning` / `Error` 알림 햅틱 자동 재생.",
        "`autoDismissMillis`로 자동 닫힘 시간 조절(`null` 시 유지)."
      ],
      [
        "Animation d’apparition par ressort avec `subtitle` et `icon` personnalisés en option.",
        "Haptiques automatiques `Notification(Success / Warning / Error)` à l’affichage.",
        "Durée `autoDismissMillis` configurable (passez `null` pour la maintenir affichée)."
      ],
      [
        "אנימציית כניסה קפיצית עם `subtitle` ו-`icon` מותאמים אופציונליים.",
        "הפטיקת `Notification(Success / Warning / Error)` אוטומטית בעת ההופעה.",
        "זמן סגירה `autoDismissMillis` הניתן להגדרה (העבר `null` להשארה קבועה)."
      ]
    ],
    "usage": "var visible by remember { mutableStateOf(false) }\nLiquidToast(\n    visible = visible,\n    title = \"Saved to Library\",\n    tone = LiquidToastTone.Success,\n    onDismiss = { visible = false }\n)"
  },
  "LiquidTipView": {
    "shortDesc": [
      "TipKit-style guidance card with animated `visible` transitions.",
      "新增 `visible` 参数与 iOS TipKit 开合动画的引导提示卡片。",
      "`visible` 開閉アニメーション対応の TipKit 風ガイドカード。",
      "`visible` 열기/닫기 애니메이션을 지원하는 TipKit 팁 카드.",
      "Carte de conseil style TipKit avec transitions `visible` animées.",
      "כרטיס טיפ בסגנון TipKit עם מעברי `visible` מונפשים."
    ],
    "useCase": [
      "Feature discovery & inline hints",
      "新功能引导与上下文提示",
      "機能紹介・操作ヒント",
      "기능 안내 및 인라인 팁",
      "Découverte de fonctionnalités et conseils intégrés",
      "גילוי תכונות והדרכה בתוך המסך"
    ],
    "summary": [
      "`LiquidTipView` mirrors SwiftUI TipKit `TipView`. It now includes a **`visible: Boolean = true`** parameter driving smooth iOS TipKit `AnimatedVisibility` (fade + top-anchored scale `0.94f` + vertical expand/shrink) alongside optional inline action and dismiss orb buttons.",
      "`LiquidTipView` 对齐 SwiftUI TipKit `TipView`，新增 **`visible: Boolean = true`** 参数，内置与 iOS TipKit 一致的淡入淡出 + 顶部锚点 `0.94f` 缩放 + 垂直展开/收起动画，并支持可选操作按钮与右上角关闭圆球。",
      "`LiquidTipView` は SwiftUI TipKit `TipView` 準拠で、新設の **`visible: Boolean = true`** により iOS 同等のフェード・上部基準スケール `0.94f`・縦方向開閉アニメーションを実現します。",
      "`LiquidTipView`는 SwiftUI TipKit `TipView`에 대응하며 새로 추가된 **`visible: Boolean = true`**로 페이드 + 상단 기준 `0.94f` 스케일 + 세로 펼침/접기 애니메이션을 제공합니다.",
      "`LiquidTipView` reproduit `TipView` de SwiftUI TipKit. Il inclut un paramètre `visible: Boolean = true` pilotant une transition `AnimatedVisibility` fluide avec bouton d’action intégré et bouton de fermeture personnalisable.",
      "`LiquidTipView` משחזר את `TipView` של SwiftUI TipKit. הוא כולל פרמטר `visible: Boolean = true` המניע מעבר `AnimatedVisibility` חלק, לצד כפתור פעולה פנימי וכפתור סגירה הניתנים להתאמה."
    ],
    "highlights": [
      [
        "New `visible: Boolean = true` parameter for smooth TipKit open/close animation.",
        "Built-in tinted icon badge, optional inline CTA, and dismiss orb button.",
        "Adapts seamlessly to `frosted()` and `solid()` `surfaceStyle` presets."
      ],
      [
        "新增 `visible: Boolean = true` 参数，开关流畅无生硬跳闪。",
        "内置主题色圆底图标、可选行内操作按钮与关闭圆球。",
        "兼容 `frosted()` 与 `solid()` 等自定义 `surfaceStyle`。"
      ],
      [
        "新設 `visible: Boolean = true` で滑らかな TipKit 開閉演出。",
        "アイコンバッジ・任意アクション・閉じる丸ボタンを内蔵。",
        "`frosted()` / `solid()` のカスタム `surfaceStyle` に対応。"
      ],
      [
        "신규 `visible: Boolean = true`로 부드러운 TipKit 열기/닫기 전환.",
        "아이콘 배지, 선택적 액션 버튼 및 닫기 버튼 내장.",
        "`frosted()` / `solid()` 커스텀 `surfaceStyle` 지원."
      ],
      [
        "Paramètre `visible: Boolean = true` pour des animations d’ouverture/fermeture style TipKit.",
        "Badge d’icône teinté, bouton d’action intégré et bouton de fermeture en orbe.",
        "S’adapte parfaitement aux préréglages `frosted()` et `solid()` de `surfaceStyle`."
      ],
      [
        "פרמטר `visible: Boolean = true` לאנימציית פתיחה וסגירה חלקה בסגנון TipKit.",
        "תג סמל צבוע, כפתור פעולה אופציונלי וכפתור סגירה עגול.",
        "מסתגל בצורה מושלמת לערכות `frosted()` ו-`solid()` ב-`surfaceStyle`."
      ]
    ],
    "usage": "var showTip by remember { mutableStateOf(true) }\nLiquidTipView(\n    title = \"Switch Apps Quickly\",\n    message = \"Swipe left or right along the bottom edge.\",\n    visible = showTip,\n    onDismiss = { showTip = false }\n)"
  },
  "LiquidTabSearchOrb": {
    "shortDesc": [
      "Standalone circular search orb that expands with metaball Cancel.",
      "可从圆形图标球展开为搜索框并分离取消球的组件。",
      "円形オーブから検索バーとキャンセル球へ展開する部品。",
      "원형 오브에서 검색 창과 취소 오브로 확장되는 컴포넌트.",
      "Orbe de recherche circulaire autonome s’ouvrant avec annulation métaballe.",
      "כדור חיפוש עגול עצמאי הנפתח עם כפתור ביטול במטאבול."
    ],
    "useCase": [
      "Floating iOS 26 tab-bar search",
      "iOS 26 底部悬浮独立搜索球",
      "タブバー横の独立検索オーブ",
      "탭 바 옆 독립 검색 오브",
      "Recherche flottante de barre d’onglets iOS 26",
      "חיפוש צף לצד סרגל הלשוניות של iOS 26"
    ],
    "summary": [
      "`LiquidTabSearchOrb` mirrors iOS 26/27 detached circular search buttons sitting next to a floating tab bar. Tapping expands the orb into a full text field with a metaball `Cancel` pill, powered by Compose 1.13 state-based `BasicTextField`.",
      "`LiquidTabSearchOrb` 还原 iOS 26/27 悬浮在标签栏旁的独立圆形搜索球，点击后展开为完整搜索框并分离出融球取消胶囊，底层已迁移至 Compose 1.13 状态驱动 `BasicTextField`。",
      "`LiquidTabSearchOrb` は iOS 26/27 のタブバー横の独立検索ボタンを再現し、タップで検索入力欄とメタボールキャンセルボタンへ展開します。",
      "`LiquidTabSearchOrb`는 iOS 26/27 탭 바 옆 독립 검색 버튼을 구현하며 탭하면 검색 입력창과 메타볼 취소 버튼으로 확장됩니다.",
      "`LiquidTabSearchOrb` reproduit le bouton de recherche circulaire détaché d’iOS 26/27 placé à côté d’une barre d’onglets flottante. Un clic le déploie en champ de recherche complet avec capsule d’annulation métaballe basée sur `BasicTextField` (Compose 1.13).",
      "`LiquidTabSearchOrb` משחזר את כפתור החיפוש העגול הנפרד של iOS 26/27 שלצד סרגל הלשוניות הצף. לחיצה מרחיבה אותו לשדה חיפוש מלא עם גלולת ביטול במטאבול על בסיס `BasicTextField` (Compose 1.13)."
    ],
    "highlights": [
      [
        "Compact circular rest state saves space beside `LiquidTabBar`.",
        "Two-way metaball `Cancel` bud powered by `LiquidMetaballContainer`.",
        "Migrated to Compose 1.13 state-based `BasicTextField`."
      ],
      [
        "静止态为紧凑圆形球，节省底部导航栏横向空间。",
        "内置 `LiquidMetaballContainer` 驱动双向融球取消按钮。",
        "底层已迁移至 Compose 1.13 状态驱动 `BasicTextField`。"
      ],
      [
        "待機時はコンパクトな円形でタブバー横の余白を節約。",
        "`LiquidMetaballContainer` による双方向キャンセル分離。",
        "Compose 1.13 の状態ベース `BasicTextField` に移行済み。"
      ],
      [
        "대기 시 콤팩트한 원형으로 탭 바 옆 공간 절약.",
        "`LiquidMetaballContainer` 기반 양방향 취소 버튼 분리.",
        "Compose 1.13 상태 기반 `BasicTextField` 마이그레이션 완료."
      ],
      [
        "État de repos circulaire compact libérant de l’espace à côté de `LiquidTabBar`.",
        "Séparation/fusion métaballe dynamique du bouton Annuler pilotée par `LiquidMetaballContainer`.",
        "Migré vers `BasicTextField` d’état de Compose 1.13 avec slot `cancelContent` personnalisable."
      ],
      [
        "מצב מנוחה עגול וקומפקטי החוסך מקום לצד `LiquidTabBar`.",
        "פיצול ומיזוג מטאבול דינמי של כפתור הביטול באמצעות `LiquidMetaballContainer`.",
        "מבוסס על `BasicTextField` של Compose 1.13 עם חריץ `cancelContent` הניתן להתאמה."
      ]
    ],
    "usage": "var expanded by remember { mutableStateOf(false) }\nvar query by remember { mutableStateOf(\"\") }\nLiquidTabSearchOrb(\n    expanded = expanded,\n    onExpandedChange = { expanded = it },\n    query = query,\n    onQueryChange = { query = it }\n)"
  }
};
