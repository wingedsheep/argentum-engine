package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Decimator Web — Mirrodin Besieged #105
 * {4} · Artifact
 *
 * {4}, {T}: Target opponent loses 2 life, gets a poison counter, then mills six cards.
 *
 * One targeted opponent threaded through Caress of Phyrexia's life-loss + poison shape and
 * Millstone's targeted mill, in Oracle order.
 */
val DecimatorWeb = card("Decimator Web") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}: Target opponent loses 2 life, gets a poison counter, then mills six cards."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        val opponent = target(Targets.Opponent)
        effect = Effects.LoseLife(2, opponent) then
            Effects.AddCounters(CounterType.POISON, 1, opponent) then
            Patterns.Library.mill(6, opponent)
        description = "Target opponent loses 2 life, gets a poison counter, then mills six cards."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Daniel Ljunggren"
        flavorText = "Mycosynth grew unfettered beneath the black lacuna, metastasizing into a matrix of noxious energy."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa1fe29f-cf84-45d3-b8fe-e4de1d2bebbf.jpg?1783941370"
    }
}
