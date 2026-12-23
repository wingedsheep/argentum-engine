package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val WidespreadPanic = card("Widespread Panic") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a spell or ability causes its controller to shuffle their library, that player puts a " +
        "card from their hand on top of their library."

    triggeredAbility {
        trigger = Triggers.player(Player.ControllerOfCause).shufflesLibrary()
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.Pipeline {
                val hand = gather(Zone.HAND)
                toLibraryTop(chooseExactly(1, hand, prompt = "Choose a card to put on top of your library"))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Dave Kendall"
        flavorText = "\"How thin is the veneer of civilization! A modest measure of panic will wash it off completely.\"\n—Guard Erdrud of An Karras"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9e1b37f-8168-4dc0-858f-434ee96ff748.jpg?1783939664"
        ruling("2013-10-17", "Widespread Panic’s ability is put onto the stack after the library is shuffled.")
    }
}
