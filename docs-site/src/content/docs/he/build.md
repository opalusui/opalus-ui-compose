---
title: בניית אתר התיעוד
---

השתמש ב-JDK 21 וב-Node.js 22. ב-Windows ניתן ללחוץ פעמיים על `scripts/build-docs.cmd`. באמצעות PowerShell, הרץ משורש המאגר:

```powershell
./scripts/build-docs.ps1
```

הסקריפט מקמפל תחילה את הדגמת ה-Compose WebAssembly, מעתיק את קובצי הדפדפן אל `docs-site/public/compose`, מתקין את תלויות Astro לפי הצורך ומריץ את בניית הייצור של Starlight.

לפיתוח מקומי:

```powershell
./scripts/build-docs.ps1 -Dev
```
