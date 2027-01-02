---
title: "סקירת מעברים ואנימציות"
description: "סקירה מלאה של 17 מעברי העמוד המובנים ב-Opalus UI Compose, ה-DSL המותאם, מחוות אינטראקטיביות, מורפינג ממקור תואם וגשר Navigation 3."
---

Opalus UI Compose כולל מנוע מעברי ניווט בלתי תלוי בנתב ומואץ GPU בתוך `opalus-ui-core` (`io.github.opalusui.opalus.ui.animation` ו-`io.github.opalusui.opalus.ui.navigation`), בשילוב גשר רשמי ל-Jetpack Navigation 3 (`opalus-ui-adapter-nav3`). כל מעבר פועל ישירות על `graphicsLayer` ללא הרכבה מחדש בפריים, עם קטיעת מחווה באמצע תנועה ופיזיקה אותנטית של iOS ו-Material 3.

## מגרש משחקים אינטראקטיבי ל-17 הערכות

החלף בין כל 17 ערכות `OpalusPageTransitions` למטה, הפעל הילוך איטי **3×** כדי לבחון את עקומות התנועה ועיגול הפינות, וגרור ישירות בתצוגה המקדימה כדי לבדוק חזרה אינטראקטיבית.

<div class="compose-demo" style="height: 540px"><iframe src="../../../compose/index.html?id=transitionOverview&amp;lang=he" title="All 17 Opalus Page Transitions" loading="lazy"></iframe></div>

## ארכיטקטורת המערכת במבט אחד

<div class="opalus-diagram">
<svg viewBox="0 0 760 404" role="img" aria-label="ארכיטקטורת מערכת המעברים של Opalus וגשר Nav3" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="12" width="736" height="92" rx="12" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="26" y="34" font-size="12" font-weight="700" fill="var(--sl-color-accent-high)">Layer 1 · Router &amp; Nav3 Bridge (opalus-ui-adapter-nav3)</text>
  <rect x="26" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNavDisplay</text>
  <text x="138" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Maps NavEntry backStack + metadata</text>

  <rect x="268" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNav3Metadata</text>
  <text x="380" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Per-entry transition / sourceId</text>

  <rect x="510" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">NavigationEventHandler</text>
  <text x="622" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Predictive back -&gt; externalBackProgress</text>

  <line x1="138" y1="104" x2="138" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="104" x2="380" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="104" x2="622" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="132" width="736" height="92" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="154" font-size="12" font-weight="700" fill="var(--sl-color-white)">Layer 2 · Navigation Compositor (opalus-ui-core · navigation)</text>
  <rect x="26" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="138" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusTransitionHost</text>
  <text x="138" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">LayerRecord stack · transitionSpec · LocalOpalus*</text>

  <rect x="268" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">BackGestureController</text>
  <text x="380" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusSwipeBack · NestedScroll · Handoff</text>

  <rect x="510" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SourceRegistry</text>
  <text x="622" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusMatchedTransitionSource · Alignment</text>

  <line x1="138" y1="224" x2="138" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="224" x2="380" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="224" x2="622" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="252" width="736" height="140" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="274" font-size="12" font-weight="700" fill="var(--sl-color-white)">Layer 3 · Physics Engines &amp; GPU Renderer (opalus-ui-core · animation + navigation)</text>
  <rect x="26" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SlideTransitionEngine</text>
  <text x="138" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Push · M3 · Depth · Blur · Fade</text>

  <rect x="268" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">ZoomPhysicsEngine</text>
  <text x="380" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">2D spring · Pinch · Re-grab</text>

  <rect x="510" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="622" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="622" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusTransition {} · OpalusLayerScope</text>

  <rect x="26" y="342" width="708" height="38" rx="8" fill="var(--sl-color-accent)" opacity="0.14" stroke="var(--sl-color-accent)"/>
  <text x="380" y="365" text-anchor="middle" font-size="11.5" font-weight="700" fill="var(--sl-color-accent-high)">TransitionRenderer · GPU graphicsLayer + CompositingStrategy.Offscreen + Scrim / Shadow / Blur / Morph Clip</text>

</svg>
</div>

להעמקה ב-`LayerRecord`, במכונת המצבים `TransitionPhase`, בניתוב מחוות וב-`OpalusNavDisplay`, ראה [ארכיטקטורת מערכת וגשר Nav3](../architecture/).

## מטריצת ייחוס מלאה ל-17 הערכות

ערכה (`OpalusPageTransitions.*`) | ערך `Effect` | עקומה / קפיץ | החלקה כברירת מחדל | מורפינג מקור | שימוש מיטבי
---|---|---|---|---|---
`Ios.Push` | `Effect.IosPush` | דעיכה אקספוננציאלית 400ms (`τ=61ms`), פרלקסה `0.30f`, פינה `28.dp` | `SwipeDirection.End` (`Anywhere`) | לא | ניווט היררכי תקני של iOS
`Ios.PushLeadingEdge` | `Effect.IosPush` | זהה ל-`Ios.Push` | `SwipeDirection.End` (`LeadingEdge`) | לא | מסכים עם קרוסלות אופקיות או Pager
`Ios.Zoom` | `Effect.IosZoom` | קפיץ 360ms (`k=361, ζ=1.0`), גרירה 2D + צביטה + תפיסה חוזרת | `SwipeDirection.Down` + End + Pinch | **כן** | הרחבת כרטיס גיבור / תמונה / גלריה בסגנון iOS 18+
`Ios.FullScreenCover` | `Effect.Slide` | קפיץ 420ms (`k=522.35, ζ=1.0`), הצללה 18% | `SwipeDirection.Down` | לא | מסך מודאלי מלא בסגנון iOS
`Material3.ContainerTransform` | `Effect.ContainerTransform` | קפיץ מרוסן 480ms (פינה `28.dp`) | `SwipeDirection.End` | **כן** | מורפינג מכרטיס/FAB למסך מלא ב-Material 3
`Material3.SharedAxisX` | `Effect.MaterialSharedAxisX` | קפיץ 460ms, תנועת X `36.dp`, דעיכת smoothstep | `SwipeDirection.End` | לא | שלבים אופקיים ומסכי היכרות
`Material3.SharedAxisY` | `Effect.MaterialSharedAxisY` | קפיץ 460ms, תנועת Y `36.dp`, דעיכת smoothstep | `SwipeDirection.End` | לא | ניווט היררכי אנכי
`Material3.SharedAxisZ` | `Effect.MaterialSharedAxisZ` | קפיץ 460ms, יוצא `1.08x` / נכנס `0.90x` | `SwipeDirection.End` | לא | זום עומק אב-בן ללא ציר מרחבי
`Material3.FadeThrough` | `Effect.MaterialFadeThrough` | קפיץ 460ms, דעיכה עוקבת + `0.92x -> 1.0x` | `SwipeDirection.End` | לא | יעדים עצמאיים ברמה עליונה (לשוניות)
`Material3.Fade` | `Effect.MaterialFade` | 200ms כניסה / 80ms יציאה, `0.80x -> 1.0x` | `SwipeDirection.End` | לא | דיאלוגים ושכבות קלות
`HorizontalDepthPush` | `Effect.DepthPush` | קפיץ 420ms, רקע `0.93x`, פרלקסה `0.12f` | `SwipeDirection.End` | לא | דחיפת כרטיסים אופקית עם עומק
`VerticalDepthPush` | `Effect.BottomPush` | קפיץ 420ms, רקע `0.96x`, פרלקסה `0.22f` | `SwipeDirection.Down` | לא | הצגת גיליון מלמטה עם עומק
`CardExpansion` | `Effect.CardLift` | קפיץ קופצני 420ms (`bounce=0.14`), גיבוי `56.dp` | `SwipeDirection.Down` | **כן** | הרחבת כרטיס אלסטית וקופצנית
`BlurCrossfade` | `Effect.SoftFocus` | קפיץ 420ms, טשטוש GPU `12.dp` / `14.dp` | `SwipeDirection.End` | לא | מעברי זכוכית ומדיה רכים
`VerticalFadeThrough` | `Effect.DesktopVertical` | קפיץ 420ms, דעיכה עוקבת + הזזה `24.dp` | `SwipeDirection.End` | לא | החלפת תוכן עדינה בשולחן עבודה/טאבלט
`Crossfade` | `Effect.Fade` | החלפת שקיפות 280ms | `SwipeDirection.End` | לא | דעיכה מינימלית
`None` | `Effect.None` | מעבר מיידי 0ms | מושבת | לא | תנועה מופחתת / קפיצה מיידית

## מפת התיעוד

- **[ארכיטקטורת מערכת וגשר Nav3](../architecture/)**: תרשימים, מכונת מצבים, `OpalusTransitionHost`, `OpalusNavDisplay` ו-`transitionSpec`.
- **[בניית מעברים מותאמים אישית (מדריך DSL)](../custom-transitions/)**: מדריך בן 7 שלבים עבור `opalusTransition {}`, `OpalusLayerScope`, `OpalusTransitionRenderer` ומתכונים מוכנים.
- **[מעברי iOS](../ios-transitions/)**: `Ios.Push`, `Ios.PushLeadingEdge`, `Ios.Zoom`, `Ios.FullScreenCover` וטבלאות הפרמטרים המלאות.
- **[מעברי Material 3](../material3-transitions/)**: `ContainerTransform`, `SharedAxisX/Y/Z`, `FadeThrough`, `Fade`.
- **[מעברי עומק, טשטוש, כרטיסים וכלים](../depth-and-utility-transitions/)**: `HorizontalDepthPush`, `VerticalDepthPush`, `CardExpansion`, `BlurCrossfade`, `VerticalFadeThrough`, `Crossfade`, `None`.
- **[מחוות אינטראקטיביות, מורפינג מקור והעברה](../gestures-and-handoff/)**: `opalusSwipeBack`, `excludeSwipeBack`, `OpalusBackGestureEvent`, `opalusTransitionHandoff`, `rememberOpalusMovableLayer`.
