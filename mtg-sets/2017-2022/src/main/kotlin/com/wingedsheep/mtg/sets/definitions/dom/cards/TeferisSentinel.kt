package com.wingedsheep.mtg.sets.definitions.dom.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats

val TeferisSentinel = card("Teferi's Sentinel") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 2
    toughness = 6
    oracleText = "As long as you control a Teferi planeswalker, this creature gets +4/+0."

    staticAbility {
        condition = Conditions.YouControl(GameObjectFilter.Planeswalker.withSubtype("Teferi"))
        ability = ModifyStats(4, 0, Filters.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "273"
        artist = "Titus Lunter"
        flavorText = "\"Long ago, I enchanted an army of statues to guard Zhalfir. My homeland is gone, but its protectors remain.\"\n—Teferi"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/058304f4-f08a-4b3a-ae74-c06f4968c99a.jpg?1783934937"
    }
}
