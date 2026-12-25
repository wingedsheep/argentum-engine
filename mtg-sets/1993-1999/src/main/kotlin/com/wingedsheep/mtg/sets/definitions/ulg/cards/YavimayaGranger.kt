package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val YavimayaGranger = card("Yavimaya Granger") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf"
    power = 2
    toughness = 2
    oracleText = "Echo {2}{G} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, you may search your library for a basic land card, put that card onto " +
        "the battlefield tapped, then shuffle."

    echo(ManaCost.parse("{2}{G}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.BasicLand,
                destination = SearchDestination.BATTLEFIELD,
                entersTapped = true
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Henry Van Der Linde"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05414a41-b50c-49b6-9c27-f3170017d9b0.jpg?1783946224"
        ruling("2004-10-04", "Because the “search” requires you to find a card with certain characteristics, you don’t have to find the card if you don’t want to.")
    }
}
