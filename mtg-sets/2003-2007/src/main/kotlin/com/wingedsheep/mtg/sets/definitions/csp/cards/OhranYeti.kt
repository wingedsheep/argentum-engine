package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OhranYeti = card("Ohran Yeti") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Snow Creature — Yeti"
    power = 3
    toughness = 3
    oracleText = "{2}{S}: Target snow creature gains first strike until end of turn. ({S} can be paid with one mana from a snow source.)"

    activatedAbility {
        cost = Costs.Mana("{2}{S}")
        val creature = target(TargetFilter(GameObjectFilter.Creature.snow()))
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Wayne Reynolds"
        flavorText = "When a snowdrift shows you its eyes, it's already too late."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d6cfa21-75b1-4380-b0fc-a7450699660f.jpg?1783943336"
    }
}
