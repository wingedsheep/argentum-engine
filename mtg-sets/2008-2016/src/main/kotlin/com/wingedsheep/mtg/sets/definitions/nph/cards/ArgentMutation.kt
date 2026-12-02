package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Argent Mutation
 * {2}{U}
 * Instant
 *
 * Target permanent becomes an artifact in addition to its other types until end of turn.
 * Draw a card.
 *
 * Same Layer 4 type-add as Liquimetal Coating, followed by a cantrip.
 */
val ArgentMutation = card("Argent Mutation") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target permanent becomes an artifact in addition to its other types until end of turn.\n" +
        "Draw a card."

    spell {
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.AddCardType("ARTIFACT", permanent, Duration.EndOfTurn) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "27"
        artist = "Jana Schirmer & Johannes Voss"
        flavorText = "\"My world is corrupted beyond cleansing. I must prevent this from happening to others.\"\n—Karn"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/507fa5fd-2aa5-4721-a059-2c8c3056a4ca.jpg?1783941322"
        ruling(
            "2011-06-01",
            "You can target an artifact with Argent Mutation. When it resolves, you'll simply draw a card."
        )
        ruling(
            "2011-06-01",
            "If the permanent is an illegal target when Argent Mutation tries to resolve, it won't " +
                "resolve and none of its effects will happen. You won't draw a card."
        )
    }
}
