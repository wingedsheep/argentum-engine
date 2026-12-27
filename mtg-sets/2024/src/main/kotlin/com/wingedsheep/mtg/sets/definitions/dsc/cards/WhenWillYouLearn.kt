package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val WhenWillYouLearn = card("When Will You Learn?") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, each opponent exiles the top card of their library. You may cast any number of spells from among cards exiled this way without paying their mana costs."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Pipeline {
            val exiled = collectFrom(Player.EachOpponent) { gather(CardSource.TopOfLibrary(1)) }
            exile(exiled)
            castSpellsForFree(exiled)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "358"
        artist = "Jana Heidersdorf"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/7035e079-df40-4cbc-ad89-837a1c99320c.jpg?1783909531"
        ruling("2017-06-13", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2017-06-13", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs, such as emerge costs. You can, however, pay additional costs. If the card has any mandatory additional costs, such as that of Tormenting Voice, you must pay those to cast the card.")
        ruling("2017-06-13", "Now you have learned.")
        ruling("2017-06-13", "You must cast any of the exiled cards you wish to cast for free while this scheme's ability is resolving. You can't wait until later in the turn. Any cards not cast this way remain exiled for the rest of the game. The spells will be added to the stack in the order that you cast them. ")
        ruling("2017-06-13", "If the owner of one of the exiled cards leaves the game, that card leaves the game as well.")
    }
}
