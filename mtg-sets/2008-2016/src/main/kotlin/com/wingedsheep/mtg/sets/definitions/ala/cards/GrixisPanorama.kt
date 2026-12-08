package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Grixis Panorama — Shards of Alara #224. One of ALA's shard Panorama lands: taps for {C},
 * or pays {1} and sacrifices to fetch a basic Island, Swamp, or Mountain tapped.
 */
val GrixisPanorama = card("Grixis Panorama") {
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}, {T}, Sacrifice this land: Search your library for a basic Island, Swamp, or Mountain card, put it onto the battlefield tapped, then shuffle."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand.withAnyOfSubtypes(
                listOf(Subtype.ISLAND, Subtype.SWAMP, Subtype.MOUNTAIN)
            ),
            count = 1,
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true,
            shuffleAfter = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "224"
        artist = "Nils Hamm"
        flavorText = "There is no height above Grixis that is free from the stench of death."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca30ea9e-9302-4dd0-a572-b5c6e6894851.jpg?1783942533"
    }
}
