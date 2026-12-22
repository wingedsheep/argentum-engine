package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RevealFirstDrawEachTurn

val Rowen = card("Rowen") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Reveal the first card you draw each turn. Whenever you reveal a basic land card this way, draw a " +
        "card."

    staticAbility { ability = RevealFirstDrawEachTurn() }

    triggeredAbility {
        trigger = Triggers.you.revealsFirstDraw(GameObjectFilter.BasicLand)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Jon J Muth"
        flavorText = "\"I've dreamt of a second harvest but fear I will not see it.\"\n—Asmira, Holy Avenger"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07144d84-f7f3-4101-805d-07cce8342a64.jpg?1783946981"
        ruling("2004-10-04", "The first sentence is a continuous ability. You reveal the card when you draw it, during the resolution of any draw effect. The second sentence is a triggered ability, and thus will wait until the entire draw effect finishes resolving before you do it.")
    }
}
