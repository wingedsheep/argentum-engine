package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ForceOfRage = card("Force of Rage") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "If it's not your turn, you may exile a red card from your hand rather than pay this spell's mana cost.\n" +
        "Create two 3/1 red Elemental creature tokens with trample and haste. Sacrifice those tokens at the beginning of your next upkeep."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                count = 1,
                filter = GameObjectFilter.Any.withColor(Color.RED),
                fromZone = CostZone.HAND
            )
        ),
        condition = Conditions.IsNotYourTurn
    )

    spell {
        effect = Effects.CreateToken(
            power = 3, toughness = 1, count = 2,
            colors = setOf(Color.RED), creatureTypes = setOf("Elemental"),
            keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE)
        ) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP, fireOnPlayer = EffectTarget.Controller,
            expiry = DelayedTriggerExpiry.Never, fireOnce = true,
            carry = listOf(CollectionSlot.CreatedTokens),
            effect = Effects.Pipeline {
                sacrifice(filter(CollectionSlot.CreatedTokens, GameObjectFilter.Permanent.youControl()))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Clint Cearley"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0aaa2d10-3725-4b3a-94fe-3c6648db9a2a.jpg?1783933113"
    }
}
