package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.references.Player

val TaintedPact = card("Tainted Pact") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Exile the top card of your library. You may put that card into your hand unless it has the same " +
        "name as another card exiled this way. Repeat this process until you put a card into your hand or " +
        "you exile two cards with the same name, whichever comes first."

    spell {
        effect = Effects.Pipeline {
            repeatAccumulating { previous ->
                val top = gather(CardSource.TopOfLibrary(1), lookAudience = LookAudience.None)
                exile(top)
                val seen = listOf(previous, top)
                // Keep both counts for the stop check, whose scope sees only this pass’s outputs.
                val unique = Conditions.CompareAmounts(
                    storeNumber(DynamicAmounts.distinctNamesIn(seen)).amount, ComparisonOperator.EQ,
                    storeNumber(DynamicAmounts.distinctEntitiesIn(seen)).amount
                )
                ifThen(unique) {
                    val chosen = chooseUpTo(
                        1, top, prompt = "Put the exiled card into your hand or continue?",
                        selectedLabel = "Put into your hand", remainderLabel = "Leave in exile"
                    )
                    toHand(chosen)
                }
                top to RepeatCondition.WhileCondition(Conditions.All(
                    unique,
                    whenMatches(top, GameObjectFilter.Any.currentlyIn(Zone.EXILE)),
                    Conditions.CompareAmounts(DynamicAmounts.count(Player.You, Zone.LIBRARY), ComparisonOperator.GT, 0)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c513f51b-a0db-4c08-8acc-1e91060b93b7.jpg?1797246712"
    }
}
