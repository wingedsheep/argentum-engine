package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SimicRagworm = card("Simic Ragworm") {
    manaCost = "{3}{G}"
    colorIdentity = "UG"
    typeLine = "Creature — Worm"
    power = 3
    toughness = 3
    oracleText = "{U}: Untap this creature."

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Nick Percival"
        flavorText = "\"Infused with autochthon blood for size and hellion cells for speed, the ragworm is perfect for clearing the undergardens of both rats and vagrants.\"\n—Yolov, Simic bioengineer"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa1f4b84-dd5d-4f5f-808e-26ef9414b38a.jpg?1783943409"
    }
}
