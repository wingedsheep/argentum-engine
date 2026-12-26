package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PulseOfTheGrid = card("Pulse of the Grid") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Draw two cards, then discard a card. Then if an opponent has more cards in hand than you, return " +
        "Pulse of the Grid to its owner's hand."

    spell {
        val mine = DynamicAmounts.cardsInYourHand()
        effect = Effects.DrawCards(2) then Effects.Discard(1) then
            Effects.If(
                condition = Conditions.CompareAmounts(
                    DynamicAmounts.greatestAmongPlayers(mine, Player.EachOpponent),
                    ComparisonOperator.GT,
                    mine
                ),
                then = Effects.ReturnToHand(EffectTarget.Self)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Wayne England"
        flavorText = "Before labs or lectures, there was insight."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6805341-fa4f-4d89-8003-b27280fadfbd.jpg?1783944447"
    }
}
