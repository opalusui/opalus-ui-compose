---
title: ארכיטקטורה
description: כיצד Markdown ו-Compose WebAssembly פועלים יחד באתר התיעוד.
---

האתר בנוי משתי שכבות עצמאיות:

1. Astro Starlight מעבד Markdown, ניווט, חיפוש, קטעי קוד ודפים סטטיים.
2. חבילת Compose Multiplatform WebAssembly מריצה דוגמאות חיות בתוך iframe.

מתוך עמוד רכיב תחת `components/`, מטמיעים את ההדגמה באמצעות המזהה שלה:

```md
<div class="compose-demo" style="height: 240px">
  <iframe src="../../../compose/index.html?id=button&amp;lang=he" title="LiquidButton" loading="lazy"></iframe>
</div>
```

ה-iframe טוען את `compose/index.html?id=button` תחת כתובת הבסיס של האתר. נקודת הכניסה של Compose קוראת את פרמטר השאילתה ובוחרת את ההדגמה הרשומה. לכן האירועים, האנימציות, המחוות והמצב מטופלים ישירות על ידי Compose עצמו.

הפרדה זו שומרת על עריכת תיעוד פשוטה תוך הבטחה שההתנהגות האינטראקטיבית זהה לחלוטין לספריית ה-Kotlin שבאפליקציות.
