package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.references.Player

val StrongholdGambit = card("Stronghold Gambit") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player chooses a card in their hand. Then each player reveals their chosen card. The owner " +
        "of each creature card revealed this way with the lowest mana value puts it onto the battlefield."

    spell {
        effect = Effects.Pipeline {
            val choices = collectFrom(Player.ActivePlayerFirst) {
                chooseExactly(1, gather(Zone.HAND), prompt = "Choose a card from your hand to reveal")
            }
            reveal(choices)
            val cheapest = filter(choices, CollectionFilter.LeastManaValue, matching = GameObjectFilter.Creature)
            move(cheapest, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d18050e-9aad-471e-a6ae-66e5fa2bbb6f.jpg?1783945817"
        ruling("2004-10-04", "Creature cards which are revealed but are not the lowest cost, or any non-creature cards revealed remain in their owners’ hands and stop being revealed.")
        ruling("2004-10-04", "You don’t have to choose a creature card, but choosing a non creature does nothing except maybe bluff your opponent.")
    }
}
