package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val JuniperOrderAdvocate = card("Juniper Order Advocate") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 1
    toughness = 2
    oracleText = "As long as this creature is untapped, green creatures you control get +1/+1."

    staticAbility {
        ability = ConditionalStaticAbility(
            condition = Conditions.SourceIsUntapped,
            ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withColor(Color.GREEN).youControl()))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "6"
        artist = "Douglas Shuler"
        flavorText = "\"In these troubled times, we alone carry the hope of reconciliation between Elf and Human.\"\n—Jaeuhl Carthalion, Juniper Order Advocate"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/9185d10f-7368-4b40-b4a6-baf46c616c34.jpg?1783947202"
        ruling("2008-10-01", "If Juniper Order Advocate somehow becomes green, its ability will affect itself.")
    }
}
