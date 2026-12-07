package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lightning Reaver
 * {3}{B}{R}
 * Creature — Zombie Beast
 * 3/3
 * Haste; fear
 * Whenever this creature deals combat damage to a player, put a charge counter on it.
 * At the beginning of your end step, this creature deals damage equal to the number of charge
 * counters on it to each opponent.
 */
val LightningReaver = card("Lightning Reaver") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Zombie Beast"
    power = 3
    toughness = 3
    oracleText = "Haste; fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "Whenever this creature deals combat damage to a player, put a charge counter on it.\n" +
        "At the beginning of your end step, this creature deals damage equal to the number of charge " +
        "counters on it to each opponent."

    keywords(Keyword.HASTE, Keyword.FEAR)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.DealDamage(
            DynamicAmounts.countersOnSelf(CounterType.CHARGE),
            EffectTarget.PlayerRef(Player.EachOpponent)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Cyril Van Der Haegen"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24a0860d-d3b9-4a00-a8cb-617bc317b93d.jpg"
    }
}
