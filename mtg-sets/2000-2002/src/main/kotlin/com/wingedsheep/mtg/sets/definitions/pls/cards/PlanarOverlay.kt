package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val PlanarOverlay = card("Planar Overlay") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Each player chooses a land they control of each basic land type. Return those lands to their " +
        "owners' hands."

    spell {
        effect = Effects.Pipeline {
            val chosen = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                val lands = gather(filter = GameObjectFilter.Land, player = Player.You)
                // Choose independently, then return each selected land only once.
                val types = listOf("Plains", "Island", "Swamp", "Mountain", "Forest")
                val unchosen = types.fold(lands) { rest, type ->
                    val selected = chooseExactly(
                        1, from = lands, filter = GameObjectFilter.Land.withSubtype(type, fixedWord = true),
                        prompt = "Choose a $type", useTargetingUI = true
                    )
                    exclude(rest, selected)
                }
                listOf(exclude(lands, unchosen))
            }.single()
            move(chosen, CardDestination.ToZone(Zone.HAND), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Ron Walotsky"
        flavorText = "The Phyrexians don't want to conquer Dominaria. They want to remake it."
        imageUri = "https://cards.scryfall.io/normal/front/1/3/1315fef0-234e-44f5-a7a3-bf3db78943c3.jpg?1783945624"
        ruling("2004-10-04", "If you have a land which counts as multiple land types, you can choose that land as each of those types. For example, a dual land could be chosen as two of your land types.")
    }
}
