package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val DeepGnomeTerramancer = card("Deep Gnome Terramancer") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gnome Wizard"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "Mold Earth — Whenever one or more lands enter under an opponent's control without being played, " +
        "you may search your library for a Plains card, put it onto the battlefield tapped, then shuffle. " +
        "Do this only once each turn."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Land.opponentControls()).enter(excludePlayedLands = true)
        effectOncePerTurn = true
        effect = Effects.May(Patterns.Library.searchLibrary(GameObjectFilter.Land.withSubtype("Plains"), 1, SearchDestination.BATTLEFIELD, entersTapped = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "607"
        artist = "David Sladek"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac23a376-4b3a-4316-b3e2-2e25ca2b5e76.jpg?1783922543"
    }
}
