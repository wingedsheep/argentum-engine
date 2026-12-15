package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Venarian Glimmer
 * {X}{U}
 * Instant
 * Target player reveals their hand. You choose a nonland card with mana value X or less from it.
 * That player discards that card.
 *
 * Duress's shape, with the pick's filter capped by the spell's X — read at resolution from the
 * effect context, so cards above X are shown but can't be chosen.
 */
val VenarianGlimmer = card("Venarian Glimmer") {
    manaCost = "{X}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target player reveals their hand. You choose a nonland card with mana value X or less from it. That player discards that card."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(player))
            val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer))
            val toDiscard = chooseExactly(
                1,
                from = hand,
                chooser = Chooser.Controller,
                filter = GameObjectFilter.Nonland.manaValueAtMostDynamic(DynamicAmounts.xValue()),
                prompt = "Choose a nonland card with mana value X or less to discard",
                alwaysPrompt = true,
                showAllCards = true
            )
            discard(toDiscard, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "John Avon"
        flavorText = "Dream of nothing, and wake to a dream come true."
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5cfab012-f57a-4018-bfe3-8eac073f6ee8.jpg?1783943158"
        ruling("2014-02-01", "If you target yourself with this spell, you must reveal your entire hand to the other players just as any other player would.")
    }
}
