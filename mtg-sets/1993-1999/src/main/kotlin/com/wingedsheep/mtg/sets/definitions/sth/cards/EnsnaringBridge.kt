package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val EnsnaringBridge = card("Ensnaring Bridge") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Creatures with power greater than the number of cards in your hand can't attack."

    staticAbility {
        ability = CantAttack(GroupFilter(GameObjectFilter.Creature.compareNumericProperty(
            CardNumericProperty.POWER, ComparisonOperator.GT, DynamicAmounts.cardsInYourHand()
        )))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "133"
        artist = "Pete Venters"
        flavorText = "\"I expected a fight, but I didn't expect it from the building itself.\"\n—Gerrard"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27d838a1-2739-45f7-a856-6202334fa76a.jpg?1783946540"
        ruling("2020-08-07", "Ensnaring Bridge's effect checks the number of cards in your hand only while a player (including you) is declaring attackers. Once a creature has legally attacked, changing its power or the number of cards in your hand won't remove it from combat.")
    }
}
