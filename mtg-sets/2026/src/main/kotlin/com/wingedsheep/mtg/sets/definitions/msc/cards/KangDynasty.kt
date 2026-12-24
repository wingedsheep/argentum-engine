package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KangDynasty = card("Kang Dynasty") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I, II — For each opponent, tap up to one target creature that player controls. Goad those " +
        "creatures. Until your next turn, whenever any of those creatures deals combat damage to a player, " +
        "draw a card.\n" +
        "III — Target creature you control gets +1/+1 until end of turn for each card in your hand and " +
        "can't be blocked this turn."

    sagaChapter(1) {
        targets(
            TargetFilter(GameObjectFilter.Creature.opponentControls()),
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true
        )
        effect = Effects.ForEachTarget(
            Effects.Tap(EffectTarget.ContextTarget(0)),
            Effects.Goad(EffectTarget.ContextTarget(0)),
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                watchedTarget = EffectTarget.ContextTarget(0),
                expiry = DelayedTriggerExpiry.UntilControllersNextTurn,
                effect = Effects.DrawCards(1)
            )
        )
    }

    sagaChapter(2) {
        targets(
            TargetFilter(GameObjectFilter.Creature.opponentControls()),
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true
        )
        effect = Effects.ForEachTarget(
            Effects.Tap(EffectTarget.ContextTarget(0)),
            Effects.Goad(EffectTarget.ContextTarget(0)),
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                watchedTarget = EffectTarget.ContextTarget(0),
                expiry = DelayedTriggerExpiry.UntilControllersNextTurn,
                effect = Effects.DrawCards(1)
            )
        )
    }

    sagaChapter(3) {
        val creature = target(TargetFilter.CreatureYouControl)
        val size = DynamicAmounts.cardsInYourHand()
        effect = Effects.ModifyStats(size, size, creature) then
            Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Serena Malyon"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e4223df-c9fc-410a-913a-17bbfd054b57.jpg?1783903292"
    }
}
