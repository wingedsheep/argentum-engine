package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Kookus = card("Kookus") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Djinn"
    power = 3
    toughness = 5
    oracleText = "Trample\n" +
        "At the beginning of your upkeep, if you don't control a creature named Keeper of Kookus, this " +
        "creature deals 3 damage to you and attacks this turn if able.\n" +
        "{R}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.Not(Conditions.YouControl(GameObjectFilter.Creature.named("Keeper of Kookus")))
        effect = Effects.DealDamage(3, EffectTarget.Controller) then
            Effects.MarkMustAttackThisTurn(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
        description = "{R}: This creature gets +1/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Scott Hampton"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fb90922-99d2-4b36-9039-bb806fd01756.jpg?1783946987"
    }
}
