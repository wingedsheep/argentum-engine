package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val GeomancersGambit = card("Geomancer's Gambit") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target land. Its controller may search their library for a basic land card, put it onto the battlefield, then shuffle.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.Destroy(t) then Effects.ForEachPlayer(
            Player.ControllerOf("target land", t),
            Effects.May(Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, 1, SearchDestination.BATTLEFIELD))
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Adam Paquette"
        flavorText = "Telepathy changes minds, necromancy changes lives, but geomancy changes the world."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23b67031-76b8-4511-a6dc-433d9450496e.jpg?1783933112"
        ruling("2019-06-14", "If the target land is an illegal target by the time Geomancer’s Gambit tries to resolve, the spell doesn’t resolve. Its controller doesn’t search for a basic land card and you don’t draw a card. If the target is legal but not destroyed (most likely because it has indestructible), its controller does search and you do draw.")
    }
}
