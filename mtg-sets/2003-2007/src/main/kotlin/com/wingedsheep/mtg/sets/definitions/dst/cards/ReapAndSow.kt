package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ReapAndSow = card("Reap and Sow") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Destroy target land.\n" +
        "• Search your library for a land card, put that card onto the battlefield, then shuffle.\n" +
        "Entwine {1}{G} (Choose both if you pay the entwine cost.)"

    entwine("{1}{G}")

    spell {
        entwineModal {
            mode("Destroy target land") {
                val land = target(TargetFilter.Land)
                effect = Effects.Destroy(land)
            }
            mode("Search your library for a land card and put it onto the battlefield") {
                effect = Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Land,
                    destination = SearchDestination.BATTLEFIELD
                )
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "81"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff6c4ae7-8509-47a2-bc28-d131b1e6676c.jpg?1783944434"
    }
}
