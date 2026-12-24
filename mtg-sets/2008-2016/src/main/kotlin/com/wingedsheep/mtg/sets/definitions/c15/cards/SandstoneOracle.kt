package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val SandstoneOracle = card("Sandstone Oracle") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Sphinx"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "When this creature enters, choose an opponent. If that player has more cards in hand than you, " +
        "draw cards equal to the difference."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ChooseOpponent() then
            Effects.DrawCards(
                DynamicAmounts.nonNegative(
                    DynamicAmounts.count(Player.ChosenOpponent, Zone.HAND) - DynamicAmounts.cardsInYourHand()
                )
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6fd4961-531b-4ac8-a4e3-c0baff48d651.jpg?1783938105"
        ruling("2020-11-10", "You choose an opponent while Sandstone Oracle's ability is resolving. No player may take actions between the time you make this choice and the time you draw cards.")
        ruling("2020-11-10", "To draw cards equal to the difference, first determine how many cards you'll draw, then draw that many cards, as modified by replacement effects. For example, if you have two cards in hand and the chosen opponent has five, Thought Reflection will cause you to draw six cards instead of three.")
    }
}
