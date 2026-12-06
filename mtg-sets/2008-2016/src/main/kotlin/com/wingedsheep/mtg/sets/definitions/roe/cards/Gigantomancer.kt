package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Gigantomancer
 * {7}{G}
 * Creature — Human Shaman
 * 1/1
 *
 * {1}: Target creature you control has base power and toughness 7/7 until end of turn.
 *
 * Authored to `oracle-assay compile`: a `{1}` activated ability whose effect is
 * [Effects.SetBasePowerAndToughness] (layer 7b, so pumps and counters still apply on top) on one
 * "creature you control" target, until end of turn.
 */
val Gigantomancer = card("Gigantomancer") {
    manaCost = "{7}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Shaman"
    power = 1
    toughness = 1
    oracleText = "{1}: Target creature you control has base power and toughness 7/7 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}")
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.SetBasePowerAndToughness(7, 7, creature, Duration.EndOfTurn)
        description = "{1}: Target creature you control has base power and toughness 7/7 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "184"
        artist = "Chippy"
        flavorText = "\"All life is driven by an indomitable will to survive. I simply turn that into something more . . . tangible.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af25e35c-d1a4-4c10-8574-82babaaac4fd.jpg?1783941966"
    }
}
