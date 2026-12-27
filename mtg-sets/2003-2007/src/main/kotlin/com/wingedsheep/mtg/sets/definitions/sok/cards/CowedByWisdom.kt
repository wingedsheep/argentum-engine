package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CowedByWisdom = card("Cowed by Wisdom") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block unless its controller pays {1} for each card in your hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttackOrBlockUnlessPay(amount = DynamicAmounts.cardsInYourHand())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "5"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b81b329-4ef5-4b55-9fe7-9ed69477e96b.jpg?1783944173"
    }
}
