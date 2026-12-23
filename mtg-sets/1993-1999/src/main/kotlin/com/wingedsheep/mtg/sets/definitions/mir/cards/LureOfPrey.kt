package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val LureOfPrey = card("Lure of Prey") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Cast this spell only if an opponent cast a creature spell this turn.\n" +
        "You may put a green creature card from your hand onto the battlefield."

    spell {
        castOnlyIf(Conditions.CompareAmounts(
            DynamicAmounts.spellsCastThisTurn(Player.EachOpponent, GameObjectFilter.Creature),
            ComparisonOperator.GT, 0
        ))
        effect = Patterns.Hand.putFromHand(
            filter = GameObjectFilter.Creature.withColor(Color.GREEN),
            prompt = "You may put a green creature card from your hand onto the battlefield"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "227"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/7165f1d8-7b31-4a81-aab4-c6cd4ff2e67d.jpg?1783947065"
        ruling("2007-05-01", "Putting the card onto the battlefield is optional. When the ability resolves, you can choose not to.")
        ruling("2004-10-04", "Does work for artifact creatures cast by your opponent.")
    }
}
