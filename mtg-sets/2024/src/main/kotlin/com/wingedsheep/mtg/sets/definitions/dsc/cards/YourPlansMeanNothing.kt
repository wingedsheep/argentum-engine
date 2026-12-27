package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val YourPlansMeanNothing = card("Your Plans Mean Nothing") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, any number of target players each discard their hands. Each opponent draws cards equal to the number of cards that player discarded minus one. Then if you discarded a card this way, draw seven cards."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        target(TargetPlayer(unlimited = true))
        effect = Effects.Pipeline {
            val hands = gather(Zone.HAND, Player.EachTargetedPlayer)
            discard(hands)
            forEachPlayer(Player.EachOpponent) {
                val theirs = filter(hands, GameObjectFilter.Any.ownedByYou())
                run(Effects.DrawCards(DynamicAmounts.nonNegative(theirs.count - 1)))
            }
            ifNotEmpty(hands, filter = GameObjectFilter.Any.ownedByYou()) {
                run(Effects.DrawCards(7))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "367"
        artist = "Fernando Falcone"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da74c6be-978f-4c0d-962f-a55d5e9d2742.jpg?1783909528"
        ruling("2024-09-20", "Players who didn't discard cards this way won't draw any cards.")
    }
}
