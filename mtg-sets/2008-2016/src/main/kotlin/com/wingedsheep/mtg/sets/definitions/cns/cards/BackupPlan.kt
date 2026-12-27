package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.Rarity

val BackupPlan = card("Backup Plan") {
    colorIdentity = ""
    typeLine = "Conspiracy"
    oracleText = "(Start the game with this conspiracy face up in the command zone.)\n" +
        "Draw an additional hand of seven cards as the game begins. Before taking mulligans, shuffle all but one of your hands into your library."

    conspiracy = Conspiracy(additionalHands = 1)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "David Palumbo"
        flavorText = "\"In the market for an alternative, friend?\""
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84c5a45a-adc2-41f9-893c-58a03bebbf0c.jpg?1783939382"
        ruling("2014-05-29", "The effect of Backup Plan is cumulative. If you have two in your command zone to start the game, you'll draw three hands of seven cards and shuffle all but one of them into your library.")
        ruling("2014-05-29", "If, through a combination of Backup Plan and/or other conspiracies, you have fewer cards in your deck than you must draw as the game begins, you'll lose the game when state-based actions are checked during the upkeep of the first turn.")
        ruling("2016-08-23", "A conspiracy's static and triggered abilities function as long as that conspiracy is face-up in the command zone.")
        ruling("2016-08-23", "You can look at any player's face-up conspiracies at any time. You'll also know how many face-down conspiracies a player has in the command zone, although you won't know what they are.")
        ruling("2016-08-23", "A conspiracy doesn't count as a card in your deck for purposes of meeting minimum deck size requirements. (In most drafts, the minimum deck size is 40 cards.)")
        ruling("2016-08-23", "Conspiracies are never put into your deck. Instead, you put any number of conspiracies from your card pool into the command zone as the game begins. These conspiracies are face up unless they have hidden agenda, in which case they begin the game face down.")
        ruling("2016-08-23", "Conspiracies are colorless, have no mana cost, and can't be cast as spells.")
        ruling("2016-08-23", "You don't have to play with any conspiracy you draft. However, you have only one opportunity to put conspiracies into the command zone, as the game begins. You can't put conspiracies into the command zone after this point.")
        ruling("2016-08-23", "Conspiracies aren't legal for any sanctioned Constructed format, but may be included in other Limited formats, such as Cube Draft.")
    }
}
