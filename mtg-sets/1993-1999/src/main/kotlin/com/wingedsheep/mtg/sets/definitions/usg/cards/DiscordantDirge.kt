package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DiscordantDirge = card("Discordant Dirge") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may put a verse counter on this enchantment.\n" +
        "{B}, Sacrifice this enchantment: Look at target opponent's hand and choose up to X cards from it, " +
        "where X is the number of verse counters on this enchantment. That player discards those cards."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.VERSE, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.SacrificeSelf)
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            val chosen = chooseUpTo(
                DynamicAmounts.lastKnownSourceCounters(CounterType.VERSE), hand,
                showAllCards = true
            )
            discard(chosen, player = t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d48e753c-ba11-4aa3-9a73-584f8a7538f5.jpg?1783946345"
        ruling("2004-10-04", "Adding a counter is optional. If you forget to add one during your upkeep, you cannot back up and add one later.")
    }
}
