package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.TimingRule

val Mindwarper = card("Mindwarper") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 0
    toughness = 0
    oracleText = "This creature enters with three +1/+1 counters on it.\n" +
        "{2}{B}, Remove a +1/+1 counter from this creature: Target player discards a card. Activate only " +
        "as a sorcery."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardCards(1, target = t)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebe796e1-97f9-469a-a6b6-a09161058e12.jpg?1783946561"
    }
}
