package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Glimmerpost — Scars of Mirrodin #227
 * Land — Locus
 *
 * When this land enters, you gain 1 life for each Locus on the battlefield.
 * {T}: Add {C}.
 *
 * The Locus count is taken on resolution and includes Glimmerpost itself.
 */
val Glimmerpost = card("Glimmerpost") {
    manaCost = ""
    colorIdentity = ""
    typeLine = "Land — Locus"
    oracleText = "When this land enters, you gain 1 life for each Locus on the battlefield.\n{T}: Add {C}."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Land.withSubtype("Locus")).count()
        )
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "227"
        artist = "Matt Cavotta"
        flavorText = "What once spied upon Mirrodin from above now waits below for another to assume control."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b63efb6-249c-4f57-9af1-baffe938520c.jpg?1783941691"
    }
}
