package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ICallForSlaughter = card("I Call for Slaughter") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, create three 1/1 red Devil creature tokens with \"When this token dies, it deals 1 damage to any target.\" They gain haste until end of turn. If a source you control would deal damage this turn, it deals that much damage plus 1 instead."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.CreateToken(
            count = 3,
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Devil"),
            triggeredAbilities = listOf(
                grantedTriggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = Effects.DealDamage(1, target(Targets.Any))
                }
            )
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens,
            Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)
        ) then Effects.AmplifyDamageThisTurn(
            DynamicAmounts.fixed(1),
            EventPattern.DamageEvent(source = GameObjectFilter.Any.youControl())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "337"
        artist = "Pavel Kolomeyets"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16964704-2beb-4c65-a59e-17f31d273a5b.jpg?1783909549"
        ruling("2024-09-20", "If damage dealt by a source you control is being divided or assigned among multiple permanents and/or players, that damage is divided or assigned before adding 1. For example, if you attack with a 5/5 creature with trample and it's blocked by a 2/2 creature, you can assign 2 damage to the blocker and 3 damage to the defending player. Those amounts are then modified to 3 and 4, respectively.")
    }
}
