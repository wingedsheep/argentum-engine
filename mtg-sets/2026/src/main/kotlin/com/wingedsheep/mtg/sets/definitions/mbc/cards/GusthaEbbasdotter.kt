package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource

val GusthaEbbasdotter = card("Gustha Ebbasdotter") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "Protection from red\n" +
        "Whenever you cast your first spell during each opponent's turn, draw three cards, then put two " +
        "cards from your hand on top of your library in any order."

    keywordAbility(KeywordAbility.protectionFrom(Color.RED))

    triggeredAbility {
        trigger = Triggers.you.castsNth(1)
        triggerRestriction = Conditions.IsOpponentsTurn
        effect = Effects.DrawCards(3) then Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND))
            toLibraryTop(chooseExactly(2, hand))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Karl Kopinski"
        flavorText = "\"Turn your studies into uncompromising power. Only then will you be a royal mage.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9ff02aab-9532-445e-915c-3ccf71147c76.jpg?1796744270"
    }
}
