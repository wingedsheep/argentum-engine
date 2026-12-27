package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.Rarity

val PowerPlay = card("Power Play") {
    colorIdentity = ""
    typeLine = "Conspiracy"
    oracleText = "(Start the game with this conspiracy face up in the command zone.)\n" +
        "You are the starting player. If multiple players would be the starting player, one of those players is chosen at random."

    conspiracy = Conspiracy(startsGame = true)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbfca319-edc4-45f2-b208-35c8112ec918.jpg?1783939380"
        ruling("2014-05-29", "If you have Power Play but aren't the starting player (because another player also had Power Play), your place in the turn order is unaffected. If you're sitting to the right of the starting player, you're going last. Not all power plays bear fruit.")
        ruling("2016-08-23", "A conspiracy's static and triggered abilities function as long as that conspiracy is face-up in the command zone.")
        ruling("2016-08-23", "You can look at any player's face-up conspiracies at any time. You'll also know how many face-down conspiracies a player has in the command zone, although you won't know what they are.")
        ruling("2016-08-23", "Conspiracies are never put into your deck. Instead, you put any number of conspiracies from your card pool into the command zone as the game begins. These conspiracies are face up unless they have hidden agenda, in which case they begin the game face down.")
        ruling("2016-08-23", "A conspiracy doesn't count as a card in your deck for purposes of meeting minimum deck size requirements. (In most drafts, the minimum deck size is 40 cards.)")
        ruling("2016-08-23", "Conspiracies aren't legal for any sanctioned Constructed format, but may be included in other Limited formats, such as Cube Draft.")
        ruling("2016-08-23", "You don't have to play with any conspiracy you draft. However, you have only one opportunity to put conspiracies into the command zone, as the game begins. You can't put conspiracies into the command zone after this point.")
        ruling("2016-08-23", "Conspiracies are colorless, have no mana cost, and can't be cast as spells.")
    }
}
