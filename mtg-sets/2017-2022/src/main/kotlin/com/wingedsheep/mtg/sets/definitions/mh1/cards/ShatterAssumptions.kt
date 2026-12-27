package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val ShatterAssumptions = card("Shatter Assumptions") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Target opponent reveals their hand and discards all colorless nonland cards.\n" +
        "• Target opponent reveals their hand and discards all multicolored cards."

    spell {
        modal {
            mode("Target opponent reveals their hand and discards all colorless nonland cards") {
                val player = target(Targets.Opponent)
                effect = Effects.Pipeline {
                    val hand = gather(Zone.HAND, player.asPlayer)
                    reveal(hand)
                    discard(filter(hand, GameObjectFilter.Nonland.withCardPredicate(CardPredicate.IsColorless)), player.asPlayer)
                }
            }
            mode("Target opponent reveals their hand and discards all multicolored cards") {
                val player = target(Targets.Opponent)
                effect = Effects.Pipeline {
                    val hand = gather(Zone.HAND, player.asPlayer)
                    reveal(hand)
                    discard(filter(hand, GameObjectFilter.Multicolored), player.asPlayer)
                }
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "106"
        artist = "Chuck Lukacs"
        flavorText = "Rigid minds are the first to break."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f224f64-513f-4c01-9b1b-bb89e366f1c4.jpg?1783933121"
    }
}
