package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hex Parasite
 * {1}
 * Artifact Creature — Phyrexian Insect
 * 1/1
 * {X}{B/P}: Remove up to X counters from target permanent. For each counter removed this way, this
 * creature gets +1/+0 until end of turn. ({B/P} can be paid with either {B} or 2 life.)
 *
 * The counters removed are what the target carried before the removal less what it carries after.
 */
val HexParasite = card("Hex Parasite") {
    manaCost = "{1}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Phyrexian Insect"
    power = 1
    toughness = 1
    oracleText = "{X}{B/P}: Remove up to X counters from target permanent. For each counter removed this way, " +
        "this creature gets +1/+0 until end of turn. ({B/P} can be paid with either {B} or 2 life.)"

    activatedAbility {
        cost = Costs.Mana("{X}{B/P}")
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.Pipeline {
            val before = storeNumber(DynamicAmounts.countersOn(permanent, null))
            run(Effects.RemoveCountersUpTo(DynamicAmounts.xValue(), permanent))
            run(
                Effects.ModifyStats(
                    before.amount - DynamicAmounts.countersOn(permanent, null),
                    DynamicAmounts.fixed(0),
                    EffectTarget.Self
                )
            )
        }
        description = "{X}{B/P}: Remove up to X counters from target permanent. For each counter removed this way, " +
            "this creature gets +1/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Raymond Swanland"
        flavorText = "Drawn by power, fueled by conquest."
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43502078-5349-4e29-8e7d-277654a9a71e.jpg?1783941295"
        ruling(
            "2011-06-01",
            "You may choose a value for X that's greater than the number of counters on the targeted permanent. " +
                "However, Hex Parasite only gets the bonus for counters actually removed."
        )
        ruling(
            "2011-06-01",
            "If the permanent has multiple kinds of counters, you choose how many of each to remove when the ability resolves."
        )
    }
}
