package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinBomb = card("Goblin Bomb") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may flip a coin. If you win the flip, put a fuse counter on " +
        "this enchantment. If you lose the flip, remove a fuse counter from this enchantment.\n" +
        "Remove five fuse counters from this enchantment and sacrifice it: It deals 20 damage to target " +
        "player or planeswalker."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.FlipCoin(
                wonEffect = Effects.AddCounters(CounterType.FUSE, 1, EffectTarget.Self),
                lostEffect = Effects.RemoveCounters(CounterType.FUSE, 1, EffectTarget.Self)
            ),
            prompt = "Flip a coin for a fuse counter?"
        )
        description = "At the beginning of your upkeep, you may flip a coin. If you win the flip, put a fuse counter on this enchantment. If you lose the flip, remove a fuse counter from this enchantment."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.RemoveCounterFromSelf(CounterType.FUSE, 5), Costs.SacrificeSelf)
        val recipient = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(20, recipient)
        description = "Remove five fuse counters from this enchantment and sacrifice it: It deals 20 damage to target player or planeswalker."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97e8a436-9fd0-409f-a020-0f9f41602d50.jpg?1783946726"
        ruling("2004-10-04", "Nothing happens if you are instructed to remove a fuse counter from an empty card.")
    }
}
