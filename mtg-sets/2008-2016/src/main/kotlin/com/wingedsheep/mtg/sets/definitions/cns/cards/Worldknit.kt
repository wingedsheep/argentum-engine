package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Worldknit = card("Worldknit") {
    colorIdentity = ""
    typeLine = "Conspiracy"
    oracleText = "(Start the game with this conspiracy face up in the command zone.)\n" +
        "As long as every card in your card pool started the game in your library or in the command zone, lands you control have \"{T}: Add one mana of any color.\""

    conspiracy = Conspiracy(needsEntirePool = true)

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            effect = Effects.AddAnyColorMana()
            manaAbility = true
            timing = TimingRule.ManaAbility
        }, GroupFilter(GameObjectFilter.Land.youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Adam Paquette"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f1fe849-b407-4252-b175-3f4afbbcea1b.jpg?1783939379"
        ruling("2014-05-29", "Your card pool includes every card you drafted or received after the draft because of Deal Broker. It doesn't include any cards removed from the draft with Cogwork Grinder.")
        ruling("2016-08-23", "A conspiracy's static and triggered abilities function as long as that conspiracy is face-up in the command zone.")
        ruling("2016-08-23", "Conspiracies aren't legal for any sanctioned Constructed format, but may be included in other Limited formats, such as Cube Draft.")
        ruling("2016-08-23", "Conspiracies are colorless, have no mana cost, and can't be cast as spells.")
        ruling("2016-08-23", "You can look at any player's face-up conspiracies at any time. You'll also know how many face-down conspiracies a player has in the command zone, although you won't know what they are.")
        ruling("2016-08-23", "Conspiracies are never put into your deck. Instead, you put any number of conspiracies from your card pool into the command zone as the game begins. These conspiracies are face up unless they have hidden agenda, in which case they begin the game face down.")
        ruling("2016-08-23", "You don't have to play with any conspiracy you draft. However, you have only one opportunity to put conspiracies into the command zone, as the game begins. You can't put conspiracies into the command zone after this point.")
        ruling("2016-08-23", "A conspiracy doesn't count as a card in your deck for purposes of meeting minimum deck size requirements. (In most drafts, the minimum deck size is 40 cards.)")
    }
}
