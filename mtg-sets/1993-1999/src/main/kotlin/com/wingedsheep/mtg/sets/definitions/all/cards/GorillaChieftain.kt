package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GorillaChieftain = card("Gorilla Chieftain") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ape"
    power = 3
    toughness = 3
    oracleText = "{1}{G}: Regenerate this creature."

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94a"
        artist = "Quinton Hoover"
        flavorText = "\"Oh, no—not *you* again?!\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47f1eedd-7021-4cce-a808-2e9384a5ef15.jpg?1783947170"
    }
}
