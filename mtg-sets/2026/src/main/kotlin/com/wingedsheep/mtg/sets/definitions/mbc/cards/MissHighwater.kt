package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MissHighwater = card("Miss Highwater") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Demon Advisor"
    power = 5
    toughness = 3
    oracleText = "Menace\n" +
        "Whenever Miss Highwater deals combat damage to a player who doesn't have a contract counter, they " +
        "may discard their hand. If they do, they draw seven cards and get a contract counter. For as long " +
        "as they have a contract counter, when they lose the game, for each artifact and creature they " +
        "controlled, create a token that's a copy of it."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.playerCounterCount(CounterType.CONTRACT, Player.TriggeringPlayer), ComparisonOperator.EQ, 0
        )
        effect = Effects.May(
            Patterns.Hand.discardHand(EffectTarget.PlayerRef(Player.TriggeringPlayer)) then
                Effects.DrawCards(7, EffectTarget.PlayerRef(Player.TriggeringPlayer)) then
                Effects.AddCounters(CounterType.CONTRACT, 1, EffectTarget.PlayerRef(Player.TriggeringPlayer)) then
                Effects.CreateDelayedTrigger(
                    trigger = Triggers.anyPlayer.losesGame(
                        requiredCounter = CounterType.CONTRACT,
                        capture = GameObjectFilter.CreatureOrArtifact
                    ),
                    watchedTarget = EffectTarget.PlayerRef(Player.TriggeringPlayer),
                    expiry = DelayedTriggerExpiry.Never,
                    fireOnce = true,
                    effect = Effects.ForEachInCollection(
                        CollectionSlot.TriggerCaptured,
                        Effects.CreateTokenCopyOfTarget(EffectTarget.IterationEntity)
                    )
                ),
            decisionMaker = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            prompt = "Discard your hand, draw seven cards, and get a contract counter?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Marius Bota"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b00ba77-e409-4410-a47a-7fd0a81b27f1.jpg?1792739835"
    }
}
