package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val RampartArchitect = card("Rampart Architect") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant Advisor"
    power = 3
    toughness = 4
    oracleText = "Whenever this creature enters or attacks, create a 1/3 white Wall creature token with defender.\n" +
        "Whenever a creature you control with defender dies, you may search your library for a basic land " +
        "card, put that card onto the battlefield tapped, then shuffle."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.CreateToken(
            power = 1, toughness = 3, count = 1,
            creatureTypes = setOf("Wall"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.DEFENDER),
            imageUri = "https://cards.scryfall.io/normal/front/9/b/9b154f90-cc26-4e45-b751-854e2017cd40.jpg?1783906806"
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withKeyword(Keyword.DEFENDER)).dies()
        optional = true
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Eelis Kyttanen"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20f533fc-51d0-49bd-afcc-81b8b3ff9749.jpg?1783907165"
    }
}
