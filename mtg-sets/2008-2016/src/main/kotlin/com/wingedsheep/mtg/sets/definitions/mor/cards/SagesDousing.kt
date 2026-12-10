package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sage's Dousing — Morningtide #48
 * {2}{U} · Kindred Instant — Wizard
 *
 * Counter target spell unless its controller pays {3}. If you control a Wizard, draw a card.
 *
 * The draw is independent of the counter: it happens whether or not {3} was paid (ruling).
 */
val SagesDousing = card("Sage's Dousing") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Kindred Instant — Wizard"
    oracleText = "Counter target spell unless its controller pays {3}. If you control a Wizard, draw a card."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{3}") then
            Effects.If(
                condition = Conditions.ControlPermanentOfType(Subtype.WIZARD),
                then = Effects.DrawCards(1),
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Richard Sardinha"
        flavorText = "\"Curse these merrows and their meddling! Since coming near the river, I can't so " +
            "much as sneeze without being soaked.\"\n—Ashling the Pilgrim"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75ccd5f6-b363-433f-9e98-f65e10b10bc9.jpg?1783942796"
        ruling(
            "2008-04-01",
            "If you control a Wizard, you draw a card regardless of whether the targeted spell was " +
                "countered or {3} was paid."
        )
    }
}
