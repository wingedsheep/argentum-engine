package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DiscordantSpirit = card("Discordant Spirit") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "At the beginning of each end step, if it's an opponent's turn, put a +1/+1 counter on this " +
        "creature for each 1 damage dealt to you this turn.\n" +
        "At the beginning of your end step, remove all +1/+1 counters from this creature."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.IsOpponentsTurn
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.damageReceivedThisTurn(), EffectTarget.Self
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.RemoveAllCountersOfType(CounterType.PLUS_ONE_PLUS_ONE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "261"
        artist = "Alan Rabinowitz"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be67b950-dfe3-4159-aa53-63df25d2a926.jpg?1783947054"
        ruling("2006-05-01", "In Two-Headed Giant, triggers only once per end of turn, not once for each player.")
        ruling("2004-10-04", "This will not count damage that was prevented.")
    }
}
