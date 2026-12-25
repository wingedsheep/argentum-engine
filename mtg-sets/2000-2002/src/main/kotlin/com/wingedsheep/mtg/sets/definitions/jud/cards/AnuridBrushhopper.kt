package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AnuridBrushhopper = card("Anurid Brushhopper") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Frog Beast"
    power = 3
    toughness = 4
    oracleText = "Discard two cards: Exile this creature. Return it to the battlefield under its owner's control at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Discard(count = 2)
        effect = Patterns.Exile.exileUntilEndStep(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b09204c7-3e3d-484a-a4f7-da1b818e3884.jpg"
    }
}
