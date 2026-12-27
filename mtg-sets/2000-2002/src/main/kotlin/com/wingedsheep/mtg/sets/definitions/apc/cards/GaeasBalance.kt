package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

val GaeasBalance = card("Gaea's Balance") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice five lands.\n" +
        "Search your library for a land card of each basic land type, put those cards onto the " +
        "battlefield, then shuffle."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Land, count = 5))

    spell {
        effect = Effects.Pipeline {
            val lands = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Land), search = true)
            val found = chooseOnePerCategory(lands, Filters.BasicLandTypes, distinctPicks = true, optional = true)
            move(found, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1ffc5f8-ff1c-4733-b046-8679fa16371b.jpg?1783945341"
        ruling("2004-10-04", "You can find a nonbasic land card this way as long as it has a basic land type, such as Stomping Ground.")
        ruling("2004-10-04", "You can fail to find a land card for any or all basic land types, even if a land card with that basic land type is in your library.")
    }
}
