package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val MultaniMaroSorcerer = card("Multani, Maro-Sorcerer") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Elemental Sorcerer"
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "Multani's power and toughness are each equal to the total number of cards in all players' hands."

    keywords(Keyword.SHROUD)

    dynamicStats(DynamicAmounts.zone(Player.Each, Zone.HAND).count())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Daren Bader"
        flavorText = "\"To make peace with the forest, make peace with me.\"\n—Multani, to Urza"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d6cc98b-b376-40af-8308-198bab00b2b1.jpg?1783946229"
    }
}
