package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lost Hours
 * {1}{B}
 * Sorcery
 *
 * Target player reveals their hand. You choose a nonland card from it. That player puts that
 * card into their library third from the top.
 *
 * "Third from the top" is 0-indexed position 2; with zero or one card left in that library the
 * card simply ends up on the bottom (the move inserts at min(depth, library size)). A hand with
 * no nonland card leaves nothing chosen, and the per-card move then runs zero times.
 */
val LostHours = card("Lost Hours") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player reveals their hand. You choose a nonland card from it. " +
        "That player puts that card into their library third from the top."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(player))
            val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer))
            val chosen = chooseExactly(
                1,
                from = hand,
                chooser = Chooser.Controller,
                filter = GameObjectFilter.Nonland,
                prompt = "Choose a nonland card to put into that player's library third from the top",
                selectedLabel = "Third from the top",
                alwaysPrompt = true,
                showAllCards = true
            )
            run(
                Effects.ForEachInCollection(
                    chosen,
                    Effects.Move(EffectTarget.IterationEntity, Zone.LIBRARY, fromZone = Zone.HAND, positionFromTop = 2)
                )
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Jon Foster"
        flavorText = "\"Your thoughts do not interest me nearly as much as the absence thereof.\"\n—Gorghul, augur of skulls"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4dfff4a8-43ae-41d4-acca-998234f9df35.jpg?1783943114"
        ruling("2014-02-01", "If you target yourself with this spell, you must reveal your entire hand to the other players just as any other player would.")
        ruling("2007-05-01", "If the player has zero or one card left in their library, the card is put on the bottom of that library.")
    }
}
