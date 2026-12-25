package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val NoeticScales = card("Noetic Scales") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of each player's upkeep, return to its owner's hand each creature that player " +
        "controls with power greater than the number of cards in their hand."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        val oversized = GameObjectFilter.Creature.youControl().compareNumericProperty(
            CardNumericProperty.POWER, ComparisonOperator.GT, DynamicAmounts.cardsInYourHand()
        )
        effect = Effects.ForEachPlayer(Player.ActivePlayer, Patterns.Group.returnAllToHand(GroupFilter(oversized)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "304"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18506777-cd69-42f6-99c9-cde9b0958868.jpg?1783946304"
        ruling("2004-10-04", "The number of cards in hand is counted on resolution of the ability.")
    }
}
