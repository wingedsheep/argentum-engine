package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val KagemarosClutch = card("Kagemaro's Clutch") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets -X/-X, where X is the number of cards in your hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        val penalty = 0 - DynamicAmounts.cardsInYourHand()
        ability = GrantDynamicStats(GroupFilter.attachedCreature(), penalty, penalty)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74"
        artist = "Pat Lee"
        flavorText = "The mist was thick, cloying, and constricting. Shiro fought his way to fresh air only to look back and see his comrades fallen on the battlefield behind him."
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fe4bb8d-bed8-4373-af9d-9332de910e06.jpg?1783944155"
    }
}
