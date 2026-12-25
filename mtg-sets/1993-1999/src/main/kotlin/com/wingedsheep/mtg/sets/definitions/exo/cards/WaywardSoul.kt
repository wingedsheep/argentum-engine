package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WaywardSoul = card("Wayward Soul") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "{U}: Put this creature on top of its owner's library."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.PutOnTopOfLibrary(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "M. W. Kaluta & DiTerlizzi"
        flavorText = "\"no home no heart no hope\"\n—Stronghold graffito"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28f96d5d-1d16-40bb-aaa7-8a7dd465d37b.jpg?1783946521"
    }
}
