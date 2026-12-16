package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mwonvuli Acid-Moss
 * {2}{G}{G}
 * Sorcery
 * Destroy target land. Search your library for a Forest card, put that card onto the battlefield
 * tapped, then shuffle.
 */
val MwonvuliAcidMoss = card("Mwonvuli Acid-Moss") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Destroy target land. Search your library for a Forest card, put that card onto the battlefield tapped, then shuffle."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.Destroy(land) then
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Land.withSubtype(Subtype.FOREST),
                destination = SearchDestination.BATTLEFIELD,
                entersTapped = true
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "207"
        artist = "Randy Gallegos"
        flavorText = "\"Life gives way to death, and death to new life. Nature feeds upon her own decay.\"\n—Ezrith, druid of the Dark Hours"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/6841dbf6-5023-4612-bbd7-182fd35b05c8.jpg"
    }
}
