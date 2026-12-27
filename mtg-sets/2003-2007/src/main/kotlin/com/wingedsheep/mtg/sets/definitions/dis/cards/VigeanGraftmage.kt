package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VigeanGraftmage = card("Vigean Graftmage") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Wizard Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 2 (This creature enters with two +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "{1}{U}: Untap target creature with a +1/+1 counter on it."

    graft(2)

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        val creature = target(TargetFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.Untap(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c75901c-fe69-49b8-b491-879e9adf7902.jpg?1783943434"
    }
}
