package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MarneusCalgar = card("Marneus Calgar") {
    manaCost = "{2}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Astartes Warrior"
    power = 3
    toughness = 5
    oracleText = "Double strike\n" +
        "Master Tactician — Whenever one or more tokens you control enter, draw a card.\n" +
        "Chapter Master — {6}: Create two 2/2 white Astartes Warrior creature tokens with vigilance."

    keywords(Keyword.DOUBLE_STRIKE)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Permanent.token().youControl()).enter()
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Mana("{6}")
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 2,
            creatureTypes = setOf("Astartes", "Warrior"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.VIGILANCE),
            imageUri = "https://cards.scryfall.io/normal/front/2/0/2077e1c1-744b-4379-b4ab-220642873c2d.jpg?1783920668"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7517e8e-b424-4731-ba9d-6132bdefa6bf.jpg?1783920949"
    }
}
