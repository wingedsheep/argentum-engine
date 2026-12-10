package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Rivals' Duel
 * {3}{R}
 * Sorcery
 * Choose two target creatures that share no creature types. Those creatures fight each other.
 *
 * One two-slot creature requirement whose picks may share no creature type
 * (`noSharedCreatureType`); the two may share a controller.
 */
val RivalsDuel = card("Rivals' Duel") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose two target creatures that share no creature types. Those creatures fight each other. " +
        "(Each deals damage equal to its power to the other.)"

    spell {
        val (first, second) = targets(TargetFilter.Creature, count = 2, noSharedCreatureType = true)
        effect = Effects.Fight(first, second)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "They could agree on one thing only: one of them must die."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d2eee8b-cc55-4a65-983f-0a91d7e4494a.jpg?1783942785"
        ruling("2008-04-01", "If, by the time Rivals' Duel resolves, an effect has caused the two target creatures to share a creature type, Rivals' Duel doesn't resolve for having no legal targets.")
        ruling("2008-04-01", "The two creatures may be controlled by the same player.")
        ruling("2008-04-01", "If either one of the creatures leaves the battlefield before Rivals' Duel resolves, no damage is dealt to or by the remaining creature. If both creatures leave the battlefield before Rivals' Duel resolves, the spell doesn't resolve for having no legal targets.")
    }
}
