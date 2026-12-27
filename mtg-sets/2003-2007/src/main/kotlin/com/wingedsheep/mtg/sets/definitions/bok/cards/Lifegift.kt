package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Lifegift = card("Lifegift") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a land enters, you may gain 1 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land).enters()
        effect = Effects.May(Effects.GainLife(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "John Matson"
        flavorText = "\"Walk the world and you'll find your soul; search your soul and you'll discover the world.\"\n—Diary of Azusa"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27eaba1c-3137-4419-bf90-eb287a7c736e.jpg?1783944183"
    }
}
