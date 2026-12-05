package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Drana, Kalastria Bloodchief — Rise of the Eldrazi #107
 * {3}{B}{B}
 * Legendary Creature — Vampire Shaman
 * 4/4
 * Flying
 * {X}{B}{B}: Target creature gets -0/-X until end of turn and Drana gets +X/+0 until end of turn.
 *
 * One targeted ability: if the target is illegal on resolution the whole ability fizzles, so
 * Drana gets no bonus (ruling 2010-06-15) — the engine's default for a single-target ability.
 */
val DranaKalastriaBloodchief = card("Drana, Kalastria Bloodchief") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Vampire Shaman"
    power = 4
    toughness = 4
    oracleText = "Flying\n{X}{B}{B}: Target creature gets -0/-X until end of turn and Drana gets +X/+0 until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{X}{B}{B}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.fixed(0), -DynamicAmounts.xValue(), creature) then
            Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.fixed(0), EffectTarget.Self)
        description = "{X}{B}{B}: Target creature gets -0/-X until end of turn and Drana gets +X/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Mike Bierek"
        flavorText = "\"If our former masters would have us kneel again, they shall feel our defiance " +
            "slashed across their membranes.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/c/aca8d295-e8e9-4213-bc9b-f1acf57fb520.jpg?1783941986"
        ruling("2010-06-15", "The value of X may exceed the targeted creature's toughness. Drana's bonus is based on the value of X, regardless of what the targeted creature's toughness was.")
        ruling("2010-06-15", "If the targeted creature is an illegal target by the time the ability resolves, the ability doesn't resolve. Drana won't get the bonus.")
        ruling("2010-06-15", "You may target Drana itself with its ability. For example, if you do and X is 3, Drana will become 7/1 until end of turn.")
    }
}
