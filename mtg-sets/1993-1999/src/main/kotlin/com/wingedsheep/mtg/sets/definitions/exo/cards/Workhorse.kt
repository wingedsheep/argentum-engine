package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.TimingRule

val Workhorse = card("Workhorse") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Horse"
    power = 0
    toughness = 0
    oracleText = "This creature enters with four +1/+1 counters on it.\n" +
        "Remove a +1/+1 counter from this creature: Add {C}."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 4, selfOnly = true))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2571ff7-0287-4ba2-8365-5ff08de641a2.jpg?1783946497"
    }
}
