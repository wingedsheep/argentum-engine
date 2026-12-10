package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Stream of Unconsciousness — Morningtide #52
 * {U} · Kindred Instant — Wizard
 *
 * Target creature gets -4/-0 until end of turn. If you control a Wizard, draw a card.
 *
 * The Wizard check is made on resolution, independent of the shrink (Sage's Dousing shape).
 */
val StreamOfUnconsciousness = card("Stream of Unconsciousness") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Kindred Instant — Wizard"
    oracleText = "Target creature gets -4/-0 until end of turn. If you control a Wizard, draw a card."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-4, 0, creature) then
            Effects.If(
                condition = Conditions.ControlPermanentOfType(Subtype.WIZARD),
                then = Effects.DrawCards(1),
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Rebecca Guay"
        flavorText = "Dreams are tempting because one is so powerful in them. Dreams are dangerous " +
            "because that power is a lie."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54ba05db-6b09-4b6a-b7fe-13c1e1058e25.jpg?1783942796"
    }
}
