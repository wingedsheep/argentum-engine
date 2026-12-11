package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Mortal Combat
 * {2}{B}{B}
 * Enchantment
 * At the beginning of your upkeep, if twenty or more creature cards are in your graveyard, you win the game.
 *
 * Battle of Wits' shape with a graveyard creature-card threshold: the count is an intervening "if",
 * checked as the upkeep begins and again on resolution.
 */
val MortalCombat = card("Mortal Combat") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if twenty or more creature cards are in your graveyard, you win the game."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature),
            ComparisonOperator.GTE,
            20,
        )
        effect = Effects.WinGame()
        description = "At the beginning of your upkeep, if twenty or more creature cards are in your graveyard, you win the game."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Mike Ploog"
        flavorText = "The crowd roared, the fighters bled, and the dead piled high in the pits. Only the Cabal could win."
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21146226-ff05-40d5-bc4e-42f2263104b1.jpg?1783945154"
        ruling("2007-07-15", "If you don't have twenty or more creature cards in your graveyard by the time your upkeep starts, the ability won't trigger that turn.")
        ruling("2007-07-15", "Mortal Combat's ability has an \"intervening 'if' clause,\" so the condition is checked again when the triggered ability resolves. If you don't still have twenty creature cards in your graveyard, the ability does nothing.")
    }
}
