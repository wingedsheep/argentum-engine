package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val WhirlpoolDrake = card("Whirlpool Drake") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, shuffle the cards from your hand into your library, then draw that " +
        "many cards.\n" +
        "When this creature dies, shuffle the cards from your hand into your library, then draw that many " +
        "cards."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Hand.wheelEffect(Player.You)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Patterns.Hand.wheelEffect(Player.You)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e866093-89a3-458d-8ebc-de805ef7885e.jpg?1783945351"
    }
}
