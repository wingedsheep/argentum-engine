package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Monomania
 * {3}{B}{B}
 * Sorcery
 * Target player chooses a card in their hand and discards the rest.
 *
 * The targeted player (not the caster) picks the one card they keep; every other card in their
 * hand is discarded together. With one or zero cards in hand the choice is forced and nothing is
 * discarded.
 */
val Monomania = card("Monomania") {
    manaCost = "{3}{B}{B}"
    typeLine = "Sorcery"
    oracleText = "Target player chooses a card in their hand and discards the rest."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline(
            descriptionOverride = "Target player chooses a card in their hand and discards the rest."
        ) {
            val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer))
            val (_, rest) = chooseExactlySplit(
                count = 1,
                from = hand,
                chooser = Chooser.TargetPlayer,
                prompt = "Choose a card to keep. You discard the rest of your hand.",
                selectedLabel = "Keep",
                remainderLabel = "Discard"
            )
            discard(rest, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "James Ryman"
        flavorText = "\"What do vermin cling to when all hope is lost?\"\n—Sorin Markov"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6af53d7f-7f02-4c35-b6f4-7365d121ba54.jpg?1783941080"

        ruling("2011-09-22", "If there are one or zero cards in the player's hand, they will discard no cards.")
    }
}
