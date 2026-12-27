package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SporebackTroll = card("Sporeback Troll") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Troll Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 2 (This creature enters with two +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "{1}{G}: Regenerate target creature with a +1/+1 counter on it."

    graft(2)

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        val creature = target(TargetFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.Regenerate(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18bdca24-3beb-4d0d-b3bc-b98c23316fe7.jpg?1783943407"
    }
}
