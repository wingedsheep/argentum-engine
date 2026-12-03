package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Gore Vassal
 * {2}{W}
 * Creature — Phyrexian Dog
 * 2/1
 * Sacrifice this creature: Put a -1/-1 counter on target creature. Then if that creature's
 * toughness is 1 or greater, regenerate it.
 *
 * The toughness check runs at resolution, after the counter lands, against the projected
 * toughness — so a creature the counter brings to 0 toughness gets no shield (and dies to the
 * state-based action, which regeneration couldn't stop anyway).
 */
val GoreVassal = card("Gore Vassal") {
    manaCost = "{2}{W}"
    typeLine = "Creature — Phyrexian Dog"
    power = 2
    toughness = 1
    oracleText = "Sacrifice this creature: Put a -1/-1 counter on target creature. " +
        "Then if that creature's toughness is 1 or greater, regenerate it."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t) then
            Effects.If(
                Conditions.EntityMatches(t, GameObjectFilter.Creature.toughnessAtLeast(1)),
                Effects.Regenerate(t)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Matt Cavotta"
        flavorText = "\"Rid them of their unfaithful organs. Bring new hearts to the unbelievers.\"\n" +
            "—*Tome of Machines*, verse 1703"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2889bba-58a8-46e1-959c-0fd38c1732f9.jpg?1783941393"
    }
}
