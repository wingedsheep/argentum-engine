package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Pith Driller
 * {4}{B/P}
 * Artifact Creature — Phyrexian Horror
 * 2/4
 * ({B/P} can be paid with either {B} or 2 life.)
 * When this creature enters, put a -1/-1 counter on target creature.
 */
val PithDriller = card("Pith Driller") {
    manaCost = "{4}{B/P}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Phyrexian Horror"
    power = 2
    toughness = 4
    oracleText = "({B/P} can be paid with either {B} or 2 life.)\n" +
        "When this creature enters, put a -1/-1 counter on target creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28e960c6-6da0-4679-87eb-55bac890e0c6.jpg?1783941311"
    }
}
