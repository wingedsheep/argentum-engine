package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PulseOfTheDross = card("Pulse of the Dross") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player reveals three cards from their hand and you choose one of them. That player " +
        "discards that card. Then if that player has more cards in hand than you, return Pulse of the " +
        "Dross to its owner's hand."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            val revealed = chooseExactly(
                3, hand, chooser = Chooser.TargetPlayer, prompt = "Choose three cards to reveal"
            )
            reveal(revealed, fromZone = Zone.HAND)
            val chosen = chooseExactly(1, revealed, prompt = "Choose a card to discard")
            discard(chosen, t.asPlayer)
            ifThen(Conditions.CompareAmounts(
                DynamicAmounts.count(t.asPlayer, Zone.HAND),
                ComparisonOperator.GT,
                DynamicAmounts.cardsInYourHand()
            )) {
                run(Effects.ReturnToHand(EffectTarget.Self))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Paolo Parente"
        flavorText = "Before tyrants or torturers, there was evil."
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb8b1d0a-2c78-4173-b7ed-d7f3a0502fe7.jpg?1783944442"
    }
}
