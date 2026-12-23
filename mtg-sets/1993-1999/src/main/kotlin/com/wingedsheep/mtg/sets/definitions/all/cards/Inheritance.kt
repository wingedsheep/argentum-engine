package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Inheritance = card("Inheritance") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature dies, you may pay {3}. If you do, draw a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies()
        effect = Effects.MayPay(ManaCost.parse("{3}"), Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Kaja Foglio"
        flavorText = "\"More than lessons may be gained from the past.\"\n—Halvor Arensson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fe88de7-b226-4a43-9662-8b408e4281d3.jpg?1783947203"
        ruling("2008-10-01", "If Inheritance and a creature are each put into a graveyard from the battlefield at the same time, Inheritance’s ability will trigger.")
    }
}
