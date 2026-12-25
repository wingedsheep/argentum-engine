package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OriginOfThor = card("Origin of Thor") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — You may discard a card. If you do, draw two cards.\n" +
        "II — Whenever you cast a spell this turn, put a +1/+1 counter on target creature you control.\n" +
        "III — Target creature you control deals damage equal to its power to each opponent."

    sagaChapter(1) {
        effect = Effects.May(Effects.IfYouDo(Effects.Discard(1), Effects.DrawCards(2)))
    }

    sagaChapter(2) {
        effect = Effects.CreateDelayedTrigger(trigger = Triggers.you.casts(), expiry = DelayedTriggerExpiry.EndOfTurn) {
            val creature = target(TargetFilter.CreatureYouControl)
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
        }
    }

    sagaChapter(3) {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.DealDamage(DynamicAmounts.powerOf(t), EffectTarget.PlayerRef(Player.EachOpponent), damageSource = t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "701"
        artist = "Serena Malyon"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbe89f07-999c-437a-8b4a-d3901a1fc0ba.jpg?1784182948"
    }
}
