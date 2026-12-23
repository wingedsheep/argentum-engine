package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AysenCrusader = card("Aysen Crusader") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    oracleText = "Aysen Crusader's power and toughness are each equal to 2 plus the number of Soldiers and Warriors " +
        "you control."

    dynamicStats(
        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withAnySubtype("Soldier", "Warrior")).count(),
        powerOffset = 2,
        toughnessOffset = 2
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "NéNé Thomas"
        flavorText = "\"A renegade rallying the rabble does not a true Crusader make.\"\n—Irini Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/7908cfdc-5ed6-48a8-a5b9-351864f8b4fd.jpg?1783947304"
        ruling("2008-10-01", "Aysen Crusader’s ability counts the number of permanents you control that are Soldiers and/or Warriors. A permanent with both creature types is counted only once.")
    }
}
