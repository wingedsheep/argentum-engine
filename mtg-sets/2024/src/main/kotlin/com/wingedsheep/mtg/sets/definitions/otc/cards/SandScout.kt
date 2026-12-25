package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val SandScout = card("Sand Scout") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Scout"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, if an opponent controls more lands than you, search your library for a " +
        "Desert card, put it onto the battlefield tapped, then shuffle.\n" +
        "Whenever one or more land cards are put into your graveyard from anywhere, create a 1/1 red, " +
        "green, and white Sand Warrior creature token. This ability triggers only once each turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.OpponentControlsMoreLands
        effect = Patterns.Library.searchLibrary(
            GameObjectFilter.Any.withSubtype(Subtype.DESERT),
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true
        )
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Land).putIntoYourGraveyard()
        oncePerTurn = true
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Sand", "Warrior"),
            colors = setOf(Color.RED, Color.GREEN, Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/f/3/f3e51b4d-3859-48c2-a409-0fc096a6d484.jpg?1783911675"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Olena Richards"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e63ba7e6-87a9-49ef-bddc-60543edfd726.jpg?1783911971"
        ruling("2024-04-12", "Sand Scout must be on the battlefield for its last ability to trigger. If it is put into your graveyard at the same time as one or more land cards you own, its ability won’t trigger.")
    }
}
