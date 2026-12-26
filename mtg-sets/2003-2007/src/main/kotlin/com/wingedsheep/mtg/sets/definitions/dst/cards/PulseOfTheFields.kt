package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PulseOfTheFields = card("Pulse of the Fields") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "You gain 4 life. Then if an opponent has more life than you, return Pulse of the Fields to its " +
        "owner's hand."

    spell {
        val mine = DynamicAmounts.lifeTotal(Player.You)
        effect = Effects.GainLife(4) then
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
        collectorNumber = "11"
        artist = "Paolo Parente"
        flavorText = "Before religion or civilization, there was order."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdedff5d-4c5d-4120-9d9a-4bb5b0b2d2f2.jpg?1783944452"
    }
}
