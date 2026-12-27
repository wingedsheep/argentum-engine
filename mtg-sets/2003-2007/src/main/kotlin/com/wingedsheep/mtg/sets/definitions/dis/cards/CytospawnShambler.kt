package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CytospawnShambler = card("Cytospawn Shambler") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 6 (This creature enters with six +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "{G}: Target creature with a +1/+1 counter on it gains trample until end of turn."

    graft(6)

    activatedAbility {
        cost = Costs.Mana("{G}")
        val creature = target(TargetFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "82"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17c87c15-742b-47fb-9d4c-0a985cc1e15a.jpg?1783943413"
    }
}
