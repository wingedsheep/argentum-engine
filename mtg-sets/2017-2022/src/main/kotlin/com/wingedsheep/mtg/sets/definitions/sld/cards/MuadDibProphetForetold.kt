package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary

val MuadDibProphetForetold = card("Muad'Dib, Prophet Foretold") {
    manaCost = "{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Human Noble Warrior"
    power = 3
    toughness = 3
    oracleText = "You may look at the top card of your library any time.\n" +
        "Landfall — Whenever a land you control enters, you may mill a card.\n" +
        "Delirium — As long as there are four or more card types among cards in your graveyard, you may play the top card of your library."

    staticAbility {
        ability = LookAtTopOfLibrary()
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = Effects.May(Patterns.Library.mill(1))
        description = "Landfall — Whenever a land you control enters, you may mill a card."
    }

    staticAbility {
        condition = Conditions.Delirium()
        ability = PlayLandsAndCastFilteredFromTopOfLibrary(spellFilter = GameObjectFilter.Any)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2918"
        artist = "Lixin Yin"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/3259dcf4-ed05-4d7e-93ed-d9b17f8e2a8a.jpg?1796205048"
    }
}
