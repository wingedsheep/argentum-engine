package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Aerie Ouphes
 * {4}{G}
 * Creature — Ouphe
 * 3/3
 * Sacrifice this creature: It deals damage equal to its power to target creature with flying.
 * Persist
 *
 * The damage reads the Ouphes' last-known power ([DynamicAmounts.sourcePower]), so a persisted
 * Ouphes (2/2 with a -1/-1 counter) deals 2 the second time round.
 */
val AerieOuphes = card("Aerie Ouphes") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ouphe"
    power = 3
    toughness = 3
    oracleText = "Sacrifice this creature: It deals damage equal to its power to target creature with flying.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.PERSIST)

    activatedAbility {
        cost = Costs.SacrificeSelf
        val flier = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), flier)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2e4cb09-c99f-4a17-a6fd-55c9a169a808.jpg"
    }
}
