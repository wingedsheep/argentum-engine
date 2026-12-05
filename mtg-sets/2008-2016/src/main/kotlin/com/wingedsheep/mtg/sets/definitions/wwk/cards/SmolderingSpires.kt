package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Smoldering Spires — Worldwake #143 (canonical printing)
 * Land
 *
 * This land enters tapped.
 * When this land enters, target creature can't block this turn.
 * {T}: Add {R}.
 */
val SmolderingSpires = card("Smoldering Spires") {
    manaCost = ""
    colorIdentity = "R"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "When this land enters, target creature can't block this turn.\n" +
        "{T}: Add {R}."

    replacementEffect(EntersTapped())

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(t)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "143"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad1b05db-4475-49cd-99a3-5e5640c6da9b.jpg"
    }
}
