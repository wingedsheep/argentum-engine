package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val YouVeBeenCaughtStealing = card("You've Been Caught Stealing") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Threaten the Merchant — Each creature blocks this turn if able.\n" +
        "• Bribe the Guards — You create a Treasure token for each opponent who was dealt damage this " +
        "turn. (It's an artifact with \"{T}, Sacrifice this token: Add one mana of any color.\")"

    spell {
        modal(chooseCount = 1) {
            mode("Threaten the Merchant") {
                effect = Effects.MustBlockGroup(GroupFilter.AllCreatures)
            }
            mode("Bribe the Guards") {
                effect = Effects.CreateTreasure(DynamicAmounts.countPlayersWith(Player.EachOpponent, Conditions.CompareAmounts(DynamicAmounts.damageReceivedThisTurn(Player.Candidate), ComparisonOperator.GTE, DynamicAmounts.fixed(1))))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "211"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82730ad9-26d1-4349-a1f0-10307d76ad97.jpg?1783922722"
    }
}
