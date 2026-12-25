package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val BecomeTheAvalanche = card("Become the Avalanche") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Draw a card for each creature you control with power 4 or greater. Then creatures you control get " +
        "+X/+X until end of turn, where X is the number of cards in your hand."

    spell {
        val creatures = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.powerAtLeast(4)).count()
        val hand = DynamicAmounts.cardsInYourHand()
        effect = Effects.DrawCards(creatures) then
            Patterns.Group.modifyStatsForAll(hand, hand, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Slawomir Maniak"
        flavorText = "\"You had your warning. Now you get *us*.\"\n—Eshki Dragonclaw"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f49b7b11-ce78-44c4-98c2-dc8e2332c667.jpg?1783907168"
    }
}
