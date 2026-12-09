package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Wicker Warcrawler
 * {5}
 * Artifact Creature — Scarecrow
 * 6/6
 * Whenever this creature attacks or blocks, put a -1/-1 counter on it at end of combat.
 *
 * "Attacks or blocks" is two triggers, each creating an end-of-combat delayed trigger that puts the
 * counter on the Warcrawler itself.
 */
val WickerWarcrawler = card("Wicker Warcrawler") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow"
    power = 6
    toughness = 6
    oracleText = "Whenever this creature attacks or blocks, put a -1/-1 counter on it at end of combat."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self),
        )
    }

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "269"
        artist = "Carl Critchlow"
        flavorText = "It's the twisted creation of a kithkin diviner who dreamed of very large crows."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/488e7c73-62bc-4d51-bcb6-8126ec559b41.jpg"
    }
}
