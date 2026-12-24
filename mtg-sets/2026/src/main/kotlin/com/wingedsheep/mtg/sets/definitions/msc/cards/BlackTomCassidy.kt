package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val BlackTomCassidy = card("Black Tom Cassidy") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Villain"
    power = 1
    toughness = 3
    oracleText = "{T}: Add {G}. If you control another Mutant, you gain 1 life."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN) then
            Effects.If(Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Mutant"), excludeSelf = true), Effects.GainLife(1))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "715"
        artist = "Raoul Vitale"
        flavorText = "\"I talk to the dirt and the dirt talks back. And you listen to Black Tom—the dirt knows everything.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/8/084275b3-4a51-46dc-adbc-e2d0a59d3545.jpg?1783903040"
    }
}
