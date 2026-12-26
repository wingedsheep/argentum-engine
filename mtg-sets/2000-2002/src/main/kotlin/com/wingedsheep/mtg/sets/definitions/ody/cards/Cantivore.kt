package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Cantivore = card("Cantivore") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Lhurgoyf"
    oracleText = "Vigilance\n" +
        "Cantivore's power and toughness are each equal to the number of enchantment cards in all graveyards."

    keywords(Keyword.VIGILANCE)

    dynamicStats(DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Enchantment))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5243fc3-176b-44a3-9f1a-ab069a08757a.jpg?1783945281"
    }
}
