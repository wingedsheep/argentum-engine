package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val WildernessElemental = card("Wilderness Elemental") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Elemental"
    toughness = 3
    oracleText = "Trample\n" +
        "Wilderness Elemental's power is equal to the number of nonbasic lands your opponents control."

    keywords(Keyword.TRAMPLE)

    dynamicPower(DynamicAmounts.count(Player.EachOpponent, Zone.BATTLEFIELD, GameObjectFilter.NonbasicLand))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Anthony S. Waters"
        flavorText = "\"Don't be so quick to reclaim the thawing lands. They might have acquired a taste for freedom.\"\n—Taaveti of Kelsinko, elvish hunter"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b63632a0-1493-4a72-917c-aae1600c6230.jpg?1783943320"
    }
}
