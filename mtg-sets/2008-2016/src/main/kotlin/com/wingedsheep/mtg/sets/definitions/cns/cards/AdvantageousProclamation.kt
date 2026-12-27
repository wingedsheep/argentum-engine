package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.Rarity

val AdvantageousProclamation = card("Advantageous Proclamation") {
    colorIdentity = ""
    typeLine = "Conspiracy"
    oracleText = "(Start the game with this conspiracy face up in the command zone.)\n" +
        "Your minimum deck size is reduced by five."

    conspiracy = Conspiracy(deckReduction = 5)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "1"
        artist = "Izzy"
        flavorText = "\"The beneficent council deems you worthy of favor. They hope this doesn't provoke envy from your peers.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8c37fe8-43b3-454e-a70b-5b0d0f396a33.jpg?1783939381"
        ruling("2014-05-29", "The effect of Advantageous Proclamation is cumulative. If you have two in your command zone to start the game, your minimum deck size is reduced by ten, and so on.")
        ruling("2014-05-29", "In Limited formats (including Conspiracy Draft), the minimum deck size is generally 40 cards. With Advantageous Proclamation, your Conspiracy Draft deck must contain at least 35 cards.")
        ruling("2016-08-23", "You can look at any player's face-up conspiracies at any time. You'll also know how many face-down conspiracies a player has in the command zone, although you won't know what they are.")
        ruling("2016-08-23", "You don't have to play with any conspiracy you draft. However, you have only one opportunity to put conspiracies into the command zone, as the game begins. You can't put conspiracies into the command zone after this point.")
        ruling("2016-08-23", "Conspiracies are colorless, have no mana cost, and can't be cast as spells.")
        ruling("2016-08-23", "A conspiracy's static and triggered abilities function as long as that conspiracy is face-up in the command zone.")
        ruling("2016-08-23", "A conspiracy doesn't count as a card in your deck for purposes of meeting minimum deck size requirements. (In most drafts, the minimum deck size is 40 cards.)")
        ruling("2016-08-23", "Conspiracies are never put into your deck. Instead, you put any number of conspiracies from your card pool into the command zone as the game begins. These conspiracies are face up unless they have hidden agenda, in which case they begin the game face down.")
        ruling("2016-08-23", "Conspiracies aren't legal for any sanctioned Constructed format, but may be included in other Limited formats, such as Cube Draft.")
    }
}
