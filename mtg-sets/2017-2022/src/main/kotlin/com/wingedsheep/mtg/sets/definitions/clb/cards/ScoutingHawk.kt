package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val ScoutingHawk = card("Scouting Hawk") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Keen Sight — When this creature enters, if an opponent controls more lands than you, search your " +
        "library for a basic Plains card, put it onto the battlefield tapped, then shuffle."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.OpponentControlsMoreLands
        effect = Patterns.Library.searchLibrary(GameObjectFilter.BasicLand.withSubtype("Plains"), 1, SearchDestination.BATTLEFIELD, entersTapped = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Ilse Gort"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bce2209e-7a5c-4394-876c-e0f68cfba9ca.jpg?1783922803"
    }
}
