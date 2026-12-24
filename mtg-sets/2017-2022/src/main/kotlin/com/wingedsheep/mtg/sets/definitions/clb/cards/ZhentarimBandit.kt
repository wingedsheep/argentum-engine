package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ZhentarimBandit = card("Zhentarim Bandit") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Halfling Rogue"
    power = 2
    toughness = 1
    oracleText = "Whenever this creature attacks, you may pay 1 life. If you do, create a Treasure token. (It's an " +
        "artifact with \"{T}, Sacrifice this token: Add one mana of any color.\")"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.May(Effects.IfYouDo(Effects.PayLife(1), Effects.CreateTreasure()))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "158"
        artist = "Cristi Balanescu"
        flavorText = "\"The Zhentarim are ruthless, unscrupulous, and dishonest. But I must admit, they are effective.\"\n—Commander Liara Portyr"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd1a27c1-ff44-47a7-991d-c294e30eea34.jpg?1783922749"
    }
}
