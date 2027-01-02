---
title: Compiler la documentation
---

Utilisez JDK 21 et Node.js 22. Sous Windows, double-cliquez sur `scripts/build-docs.cmd`. Avec PowerShell, exécutez depuis la racine du dépôt :

```powershell
./scripts/build-docs.ps1
```

Le script compile d’abord la démo Compose WebAssembly, copie ses ressources navigateur dans `docs-site/public/compose`, installe les dépendances Astro si nécessaire, puis lance la compilation de production Starlight.

Pour le développement local :

```powershell
./scripts/build-docs.ps1 -Dev
```
