package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val Revivify = card("Revivify") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Roll a d20 and add the number of creature cards in your graveyard that were put there from the " +
        "battlefield this turn.\n" +
        "1—14 | Return all creature cards in your graveyard that were put there from the battlefield this " +
        "turn to your hand.\n" +
        "15+ | Return those cards from your graveyard to the battlefield."

    spell {
        effect = Effects.Pipeline {
            val fallen = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature.putIntoGraveyardFromBattlefieldThisTurn())
            val result = rollDiceResult(sides = 20, modifier = fallen.count)
            ifThen(Conditions.CompareAmounts(result.amount, ComparisonOperator.LT, 15)) {
                toHand(fallen)
            }
            ifThen(Conditions.CompareAmounts(result.amount, ComparisonOperator.GTE, 15)) {
                move(fallen, CardDestination.ToZone(Zone.BATTLEFIELD))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Caio Monteiro"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d21fb27-e821-4ce1-8f34-fc5d6c69d779.jpg?1783926256"
    }
}
