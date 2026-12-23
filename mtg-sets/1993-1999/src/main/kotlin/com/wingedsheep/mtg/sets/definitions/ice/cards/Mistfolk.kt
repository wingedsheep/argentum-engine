package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Mistfolk = card("Mistfolk") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 2
    oracleText = "{U}: Counter target spell that targets this creature."

    activatedAbility {
        cost = Costs.Mana("{U}")
        target(TargetFilter(GameObjectFilter.Any.targetsMatching(GameObjectFilter.Any.sourceItself()), zone = Zone.STACK))
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Quinton Hoover"
        flavorText = "\"Although my official log will state there is no evidence pointing to the existence of the Mistfolk, my certainty is lessened by the cursed consistency of the expedition's eyewitness accounts.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f3f4d4e-ca4a-4fba-b9fd-cd1d9457cfa1.jpg?1783947512"
    }
}
