package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Brackwater Elemental
 * {2}{U}
 * Creature — Elemental
 * 4/4
 * When this creature attacks or blocks, sacrifice it at the beginning of the next end step.
 * Unearth {2}{U}
 *
 * Same shape as `ktk/cards/MarduBlazebringer.kt` (one trigger per half of the "attacks or blocks"
 * disjunction, each scheduling a `SacrificeSelfEffect` delayed trigger), with the delay at the end
 * step instead of end of combat.
 */
val BrackwaterElemental = card("Brackwater Elemental") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "When this creature attacks or blocks, sacrifice it at the beginning of the next end step.\n" +
        "Unearth {2}{U} ({2}{U}: Return this card from your graveyard to the battlefield. It gains " +
        "haste. Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = SacrificeSelfEffect
        )
    }

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = SacrificeSelfEffect
        )
    }

    unearth("{2}{U}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e324d70f-a6ca-4003-8420-83035fd4cd00.jpg"
    }
}
