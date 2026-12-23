package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinSkiPatrol = card("Goblin Ski Patrol") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "{1}{R}: This creature gets +2/+0 and gains flying. Its controller sacrifices it at the beginning " +
        "of the next end step. Activate only once and only if you control a snow Mountain."

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self, Duration.Permanent) then
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self, Duration.Permanent) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.SacrificeTarget(EffectTarget.Self, sacrificedByItsController = true))
        restrictions = listOf(
            ActivationRestriction.Once,
            ActivationRestriction.OnlyIfCondition(
                Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN).snow())
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "190"
        artist = "Mark Poole"
        flavorText = "\"AIIIEEEE!\"\n—Ib Halfheart, Goblin Tactician"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fde1c8b5-1e01-4920-8d02-bf80d5b238c5.jpg?1783947488"
        ruling("2008-10-01", "Goblin Ski Patrol's ability may be activated only once in the entire game. If its ability is activated and then it changes controllers, its ability may not be activated again, and its new controller will still have to sacrifice it at the beginning of the End step.")
    }
}
