package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HeliumSquirter = card("Helium Squirter") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beast Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 3 (This creature enters with three +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "{1}: Target creature with a +1/+1 counter on it gains flying until end of turn."

    graft(3)

    activatedAbility {
        cost = Costs.Mana("{1}")
        val creature = target(TargetFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.GrantKeyword(Keyword.FLYING, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/764e3d28-1876-46da-b927-b98089d62776.jpg?1783943437"
    }
}
