package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val SpaceMarineScout = card("Space Marine Scout") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Astartes Scout"
    power = 2
    toughness = 1
    oracleText = "First strike, vigilance\n" +
        "Concealed Position — When this creature enters, if an opponent controls more lands than you, you " +
        "may search your library for a Plains card, put it onto the battlefield tapped, then shuffle."

    keywords(Keyword.FIRST_STRIKE, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.OpponentControlsMoreLands
        optional = true
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Land.withSubtype("Plains"),
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Games Workshop"
        flavorText = "Through blood and battle, scouts are forged from raw recruits into the Imperium's finest."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d7c6801-2c75-435c-a16b-a30b8c3a6be2.jpg?1783920944"
        ruling("2022-10-07", "Space Marine Scout's triggered ability has an \"intervening if clause,\" which means that it checks to see whether or not an opponent controls more lands than you both when it triggers and when it resolves. If it isn't true both times, you won't search your library for a Plains card.")
    }
}
