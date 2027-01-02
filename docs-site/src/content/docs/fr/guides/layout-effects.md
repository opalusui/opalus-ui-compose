---
title: Coins concentriques et effets de bord de défilement
description: Coins imbriqués concentriques mathématiques et fondu de bord de défilement hors écran DstIn alignés sur SwiftUI.
---

Opalus UI fournit deux modificateurs de mise en page fondamentaux pour garantir une harmonie géométrique nette et des bords de défilement lisibles sous les barres de navigation Liquid Glass flottantes.

## `ConcentricRoundedShape`

`ConcentricRoundedShape` aligne la courbure des conteneurs imbriqués grâce à la formule concentrique exacte :

```text
R_inner = max(0, R_outer - inset)
```

Comme elle étend `CornerBasedShape`, la lentille de réfraction GPU SDF fonctionne parfaitement sur les cartes de verre imbriquées sans rupture de courbe.

Paramètre | Type | Par défaut | Description
---|---|---|---
`outerCornerRadius` | `Dp` | Requis | Rayon d’arrondi du conteneur parent.
`inset` | `Dp` | Requis | Marge uniforme soustraite au rayon externe.

```kotlin
Box(modifier = Modifier.padding(8.dp)) {
    LiquidGlassSurface(
        shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 8.dp)
    ) {
        Text("Coin concentrique 20.dp")
    }
}
```

## `Modifier.liquidScrollEdgeEffect`

Reproduit `.scrollEdgeEffectStyle(_:for:)` de SwiftUI en appliquant `CompositingStrategy.Offscreen` avec un masque alpha `BlendMode.DstIn` sur les bords supérieur et/ou inférieur d’une zone défilante. Le contenu se dissout en douceur derrière les barres d’outils suspendues et [LiquidTabBar](../../components/liquid-tab-bar/).

Paramètre | Type | Par défaut | Description
---|---|---|---
`style` | `LiquidScrollEdgeStyle` | `Automatic` | `Soft` (fondu alpha fluide en 4 étapes), `Hard` (bordure nette) ou `Hidden` (aucun masque).
`edges` | `LiquidScrollEdges` | `top = true, bottom = true` | Sélectionne les bords verticaux recevant le masque de fondu.
`extent` | `Dp` | `48.dp` | Profondeur verticale de la zone de fondu sur les bords actifs.

```kotlin
LazyColumn(
    modifier = Modifier
        .fillMaxSize()
        .liquidScrollEdgeEffect(
            style = LiquidScrollEdgeStyle.Soft,
            edges = LiquidScrollEdges(top = true, bottom = true),
            extent = 48.dp
        )
) {
    items(items) { item ->
        RowItem(item)
    }
}
```
