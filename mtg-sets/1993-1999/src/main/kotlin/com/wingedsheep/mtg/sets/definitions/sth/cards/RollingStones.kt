package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RollingStones = card("Rolling Stones") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Wall creatures can attack as though they didn't have defender."

    staticAbility {
        ability = CanAttackDespiteDefender(filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Wall")))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "John Matson"
        flavorText = "Walls collapse and kill people all the time. Some are just more aggressive about it."
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd27e9c9-0a47-4fa3-9da5-1993f20305c2.jpg?1783946573"
    }
}
