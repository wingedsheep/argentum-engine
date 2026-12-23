package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val EmpyrialArmor = card("Empyrial Armor") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+1 for each card in your hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility {
        val handSize = DynamicAmounts.cardsInYourHand()
        ability = GrantDynamicStats(GroupFilter.attachedCreature(), handSize, handSize)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "D. Alexander Gregory"
        flavorText = "\"An angel appeared in the smoldering skies above the fray, her clothes as flames, her armor as fire.\"\n—\"Hymn of Angelfire\""
        imageUri = "https://cards.scryfall.io/normal/front/5/5/5518a79f-bcae-417a-b01b-b6ff572be0be.jpg?1783946749"
        ruling("2004-10-04", "The value of X is recalculated constantly, so this card’s bonus varies as the number of cards in your hand varies.")
    }
}
