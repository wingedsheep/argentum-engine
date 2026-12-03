package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Flesh-Eater Imp — Mirrodin Besieged #42
 * {3}{B} · Creature — Phyrexian Imp · 2/2
 *
 * Flying
 * Infect
 * Sacrifice a creature: This creature gets +1/+1 until end of turn.
 *
 * "Sacrifice a creature" accepts any creature you control, the Imp included (as Bloodthrone Vampire).
 */
val FleshEaterImp = card("Flesh-Eater Imp") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Imp"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "Sacrifice a creature: This creature gets +1/+1 until end of turn."

    keywords(Keyword.FLYING, Keyword.INFECT)

    activatedAbility {
        cost = Costs.Sacrifice(Filters.Creature)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Johann Bodin"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d5ee9f3-80fe-43b0-be5b-0c93103e1077.jpg?1783941384"
    }
}
