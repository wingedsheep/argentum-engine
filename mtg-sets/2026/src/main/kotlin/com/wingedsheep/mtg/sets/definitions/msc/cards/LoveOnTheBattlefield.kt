package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LoveOnTheBattlefield = card("Love on the Battlefield") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Enchantment"
    oracleText = "Whenever you attack with exactly two creatures, those creatures gain first strike until end of " +
        "turn, then draw a card. Whenever either of those creatures deals combat damage to a player this " +
        "combat, put a +1/+1 counter on it."

    triggeredAbility {
        trigger = Triggers.you.attacks(minAttackers = 2)
        triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.creaturesAttackedThisCombat(Player.You), ComparisonOperator.EQ, 2)
        effect = Effects.ForEachInCollection(
            CollectionSlot.TriggerCaptured,
            Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.IterationEntity) then Effects.CreateDelayedTrigger(
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                watchedTarget = EffectTarget.IterationEntity, expiry = DelayedTriggerExpiry.EndOfCombat,
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity)
            )
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87"
        artist = "Stephanie Hans"
        flavorText = "\"They want to tear us apart, Vizh. We won't let them. We can't.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f2e65ff-27ae-4dfc-bf17-66f0c4949699.jpg?1783903268"
    }
}
