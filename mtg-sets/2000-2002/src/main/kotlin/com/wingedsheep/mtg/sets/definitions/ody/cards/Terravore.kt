package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Terravore = card("Terravore") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Lhurgoyf"
    oracleText = "Trample\n" +
        "Terravore's power and toughness are each equal to the number of land cards in all graveyards."

    keywords(Keyword.TRAMPLE)

    dynamicStats(DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Land))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "278"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c39c412b-2f21-483a-b744-5d55bc007c0d.jpg?1783945208"
        ruling("2022-12-08", "The ability that defines Terravore’s power and toughness works in all zones, not only the battlefield.")
    }
}
