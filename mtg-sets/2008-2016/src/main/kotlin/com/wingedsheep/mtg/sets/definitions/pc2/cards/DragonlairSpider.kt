package com.wingedsheep.mtg.sets.definitions.pc2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DragonlairSpider = card("Dragonlair Spider") {
    manaCost = "{2}{R}{R}{G}{G}"
    colorIdentity = "GR"
    typeLine = "Creature — Spider"
    power = 5
    toughness = 6
    oracleText = "Reach\n" +
        "Whenever an opponent casts a spell, create a 1/1 green Insect creature token."

    keywords(Keyword.REACH)
    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        effect = Effects.CreateToken(1, 1, setOf(Color.GREEN), setOf("Insect"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87"
        artist = "Carl Critchlow"
        flavorText = "Swarms thrive in its nest, feeding on leathery bits of discarded wing."
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56a23047-04c8-4f37-8296-f489370859aa.jpg?1783940602"
        ruling("2012-06-01", "The triggered ability will resolve and the Insect will be created before the spell that caused it to trigger resolves.")
        ruling("2012-06-01", "The triggered ability won’t be affected if the spell that caused it to trigger is countered.")
    }
}
