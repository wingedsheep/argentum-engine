package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DeathStroke = card("Death Stroke") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target tapped creature."

    spell {
        val t = target(TargetFilter.Creature.tapped())
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Colin MacNeil"
        flavorText = "For a sharp second, Selenia froze, and Crovax's blade found home. As the angel shattered like glass, Crovax felt his mind collapse—the curse had been fulfilled."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/7478a471-3bd2-4038-a4eb-70c38a43afa9.jpg?1783946563"
    }
}
