package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OlindaTheOblivious = card("Olinda the Oblivious") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Skunk Rogue"
    power = 3
    toughness = 3
    oracleText = "Whenever Olinda enters or attacks, for each opponent, put an odor counter on up to one target " +
        "creature that player controls without an odor counter on it. Each of those creatures has \"At the " +
        "beginning of your upkeep, you lose 2 life\" for as long as it has an odor counter on it. (They " +
        "continue to smell after Olinda has left the battlefield.)"

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        targets(TargetFilter(GameObjectFilter.Creature.withoutCounter(CounterType.ODOR).opponentControls()), optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent), differentControllers = true)
        effect = Effects.ForEachTarget(
            Effects.AddCounters(CounterType.ODOR, 1, EffectTarget.ContextTarget(0)),
            Effects.GrantTriggeredAbility(
                TriggeredAbility.create(
                    trigger = Triggers.you.beginningOf(Step.UPKEEP),
                    triggerRestriction = Conditions.SourceHasCounter(CounterType.ODOR),
                    effect = Effects.LoseLife(2, EffectTarget.Controller)
                ),
                EffectTarget.ContextTarget(0),
                Duration.WhileAffectedHasCounter(CounterType.ODOR)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Justin Gerard"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed522096-8db5-4205-b49f-d41230cce4d7.jpg?1792739857"
    }
}
