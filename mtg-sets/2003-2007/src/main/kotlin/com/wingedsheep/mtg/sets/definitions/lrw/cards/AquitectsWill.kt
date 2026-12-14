package com.wingedsheep.mtg.sets.definitions.lrw.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Aquitect's Will
 * {U}
 * Kindred Sorcery — Merfolk
 *
 * Put a flood counter on target land. That land is an Island in addition to its other types for
 * as long as it has a flood counter on it. If you control a Merfolk, draw a card.
 *
 * The Island half belongs to the resolved spell and lasts while the land keeps its counter
 * ([Duration.WhileAffectedHasCounter], CR 611.2b). Losing the counter ends the effect for good:
 * putting another one on does not bring it back.
 *
 * `AddSubtype("Island")` gives the land the intrinsic `{T}: Add {U}` (CR 305.6); it keeps its own
 * land types and abilities.
 *
 * "If you control a Merfolk" is the bare tribal noun, so it reads *permanents* rather than
 * creatures — Lorwyn's Kindred noncreature Merfolk (Merrow Commerce, a resolved Kindred permanent)
 * count, and the check happens on resolution, after the counter is placed.
 */
val AquitectsWill = card("Aquitect's Will") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Kindred Sorcery — Merfolk"
    oracleText = "Put a flood counter on target land. That land is an Island in addition to its " +
        "other types for as long as it has a flood counter on it. If you control a Merfolk, draw a card."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.AddCounters(CounterType.FLOOD, 1, land) then
            Effects.AddSubtype(
                subtype = "Island",
                target = land,
                duration = Duration.WhileAffectedHasCounter(CounterType.FLOOD)
            ) then
            Effects.If(
                condition = Conditions.YouControl(GameObjectFilter.Any.withSubtype("Merfolk")),
                then = Effects.DrawCards(1)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Jeff Easley"
        flavorText = "There is nowhere on Lorwyn that the Merrow Lanes cannot go."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd13d2c1-3db7-4fdc-9321-57c9d6e8c3ae.jpg?1783942906"
    }
}
