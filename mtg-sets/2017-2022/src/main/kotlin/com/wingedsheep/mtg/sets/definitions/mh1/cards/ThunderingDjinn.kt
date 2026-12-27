package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ThunderingDjinn = card("Thundering Djinn") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Creature — Djinn"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature attacks, it deals damage to any target equal to the number of cards you've drawn this turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.cardsDrawnThisTurn(), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "215"
        artist = "Anastasia Ovchinnikova"
        flavorText = "It strikes like a bolt from a brainstorm."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28642fbe-90c8-4beb-9950-91af28d93326.jpg?1783933079"
        ruling("2019-06-14", "If a spell or ability causes you to put cards into your hand without specifically using the word “draw,” Thundering Djinn’s effect doesn’t count them.")
    }
}
