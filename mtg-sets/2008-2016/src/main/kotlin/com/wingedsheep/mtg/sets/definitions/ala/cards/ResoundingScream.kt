package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Resounding Scream
 * {2}{B}
 * Sorcery
 * Target player discards a card at random.
 * Cycling {5}{U}{B}{R} ({5}{U}{B}{R}, Discard this card: Draw a card.)
 * When you cycle this card, target player discards two cards at random.
 *
 * The black member of the Alara "Resounding" cycle: a `spell { }` body, [KeywordAbility.cycling] for
 * the wedge-coloured cycling cost, and a `Triggers.self.isCycled()` triggered ability carrying the
 * larger effect. Both halves use [Patterns.Hand.discardRandom], the same composition as Hymn to
 * Tourach; the trigger has no printed "you may", so it is mandatory.
 */
val ResoundingScream = card("Resounding Scream") {
    manaCost = "{2}{B}"
    colorIdentity = "BRU"
    typeLine = "Sorcery"
    oracleText = "Target player discards a card at random.\n" +
        "Cycling {5}{U}{B}{R} ({5}{U}{B}{R}, Discard this card: Draw a card.)\n" +
        "When you cycle this card, target player discards two cards at random."

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardRandom(1, t)
    }

    keywordAbility(KeywordAbility.cycling("{5}{U}{B}{R}"))

    triggeredAbility {
        trigger = Triggers.self.isCycled()
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardRandom(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64d27eb7-2d3b-4daf-9cf6-c254fdacceb0.jpg?1783942565"
    }
}
