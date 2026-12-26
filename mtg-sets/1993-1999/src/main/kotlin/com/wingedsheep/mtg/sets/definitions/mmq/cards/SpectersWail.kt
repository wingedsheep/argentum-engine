package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SpectersWail = card("Specter's Wail") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards a card at random."

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardRandom(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "164"
        artist = "Randy Gallegos"
        flavorText = "As he gritted his teeth to focus through the pain, Tahngarth glanced at Takara. She seemed completely unaffected."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1637b62-e364-4250-aad5-841c6a47a11e.jpg?1783945945"
    }
}
