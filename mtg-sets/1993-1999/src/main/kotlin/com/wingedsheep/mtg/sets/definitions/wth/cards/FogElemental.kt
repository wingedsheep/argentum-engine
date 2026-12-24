package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Fog Elemental — Weatherlight #40
 * {2}{U} · Creature — Elemental · 4/4
 *
 * Flying
 * When this creature attacks or blocks, sacrifice it at end of combat.
 *
 * Runaway Carriage's shape: one attack trigger and one block trigger, each setting up a delayed
 * end-of-combat [SacrificeSelfEffect].
 */
val FogElemental = card("Fog Elemental") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "When this creature attacks or blocks, sacrifice it at end of combat."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = SacrificeSelfEffect
        )
    }

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = SacrificeSelfEffect
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Jon J Muth"
        flavorText = "\"I've seen fog so thick you could cut it, but none that could cut me.\"\n—Tahngarth of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28b454d0-7dc7-419f-aefa-f20f37444658.jpg?1783946742"
    }
}
