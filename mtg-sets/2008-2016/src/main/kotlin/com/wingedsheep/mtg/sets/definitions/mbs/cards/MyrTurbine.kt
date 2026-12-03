package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Myr Turbine
 * {5}
 * Artifact
 * {T}: Create a 1/1 colorless Myr artifact creature token.
 * {T}, Tap five untapped Myr you control: Search your library for a Myr creature card, put it onto
 * the battlefield, then shuffle.
 *
 * The five Myr are tapped as a cost, so freshly made (summoning-sick) Myr tokens can pay it — the
 * tap symbol is only on the Turbine itself.
 */
val MyrTurbine = card("Myr Turbine") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Create a 1/1 colorless Myr artifact creature token.\n" +
        "{T}, Tap five untapped Myr you control: Search your library for a Myr creature card, put it onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Myr"),
            artifactToken = true
        )
        description = "{T}: Create a 1/1 colorless Myr artifact creature token."
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.TapPermanents(5, GameObjectFilter.Permanent.withSubtype(Subtype.MYR))
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Creature.withSubtype(Subtype.MYR),
            destination = SearchDestination.BATTLEFIELD,
        )
        description = "{T}, Tap five untapped Myr you control: Search your library for a Myr creature card, put it onto the battlefield, then shuffle."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Randis Albion"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71a76840-47f7-4e1e-b68b-00cb7da98cdf.jpg"
    }
}
