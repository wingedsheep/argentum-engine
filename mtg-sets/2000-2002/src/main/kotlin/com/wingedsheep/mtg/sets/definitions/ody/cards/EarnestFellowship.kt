package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EarnestFellowship = card("Earnest Fellowship") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Each creature has protection from each of its colors."

    for (color in Color.entries) {
        staticAbility {
            ability = GrantProtection(
                color, GroupFilter(GameObjectFilter.Creature.withColor(color, fixedColor = true)), fixedColor = true
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Heather Hudson"
        flavorText = "\"The world has enough strife as it is. Where would we be if we turned against each other?\"\n—Pianna, nomad captain"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/66392169-5c6f-46bf-b0df-5670e40aecd9.jpg?1783945282"
    }
}
