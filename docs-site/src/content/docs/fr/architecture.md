---
title: Architecture
description: Comment Markdown et Compose WebAssembly fonctionnent ensemble.
---

Le site repose sur deux couches indépendantes :

1. Astro Starlight génère le Markdown, la navigation, la recherche, les blocs de code et les pages statiques.
2. Un bundle Compose Multiplatform WebAssembly exécute les exemples interactifs dans une iframe.

Depuis une page de composant sous `components/`, intégrez la démo grâce à son identifiant :

```md
<div class="compose-demo" style="height: 240px">
  <iframe src="../../../compose/index.html?id=button&amp;lang=fr" title="LiquidButton" loading="lazy"></iframe>
</div>
```

L’iframe charge `compose/index.html?id=button` sous le chemin de base du site. Le point d’entrée Compose lit ce paramètre de requête et sélectionne la démo enregistrée. Les événements, animations, gestes et états sont donc gérés directement par Compose.

Cette séparation facilite l’édition de la documentation tout en conservant le comportement interactif exact de la bibliothèque Kotlin utilisée en production.
