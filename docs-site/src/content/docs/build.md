---
title: Build the documentation
---

Use JDK 21 and Node.js 22. On Windows, double-click `scripts/build-docs.cmd`. With PowerShell, run from the repository root:

```powershell
./scripts/build-docs.ps1
```

The script builds the Compose WebAssembly demo first, copies its browser assets to `docs-site/public/compose`, installs the Astro dependencies when needed, and runs the Starlight production build.

For local development:

```powershell
./scripts/build-docs.ps1 -Dev
```
