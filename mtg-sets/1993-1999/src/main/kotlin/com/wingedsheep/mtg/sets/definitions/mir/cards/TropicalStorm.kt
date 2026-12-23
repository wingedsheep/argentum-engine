package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TropicalStorm = card("Tropical Storm") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Tropical Storm deals X damage to each creature with flying and 1 additional damage to each blue " +
        "creature."

    spell {
        val flying = GameObjectFilter.Creature.withKeyword(Keyword.FLYING)
        val blue = GameObjectFilter.Creature.withColor(Color.BLUE)
        effect = Effects.ForEachInGroup(GroupFilter(flying or blue)) { creature ->
            val storm = DynamicAmounts.conditional(
                Conditions.EntityMatches(creature, flying), DynamicAmounts.xValue(), DynamicAmounts.fixed(0)
            )
            val bonus = DynamicAmounts.conditional(Conditions.EntityMatches(creature, blue), 1, 0)
            Effects.DealDamage(storm + bonus, creature)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "246"
        artist = "Richard Kane Ferguson"
        flavorText = "\"After the storm, I found a sea turtle dying on the sands, a blade of grass driven through its shell.\"\n—*Travelogue of Najat*"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd5f473c-e11e-4047-91f9-81b80f0a3562.jpg?1783947058"
    }
}
