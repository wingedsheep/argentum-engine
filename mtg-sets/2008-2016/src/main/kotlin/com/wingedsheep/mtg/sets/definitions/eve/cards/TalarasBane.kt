package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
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
 * Talara's Bane
 * {1}{B}
 * Sorcery
 *
 * Target opponent reveals their hand. You choose a green or white creature card from it. You gain
 * life equal to that creature card's toughness, then that player discards that card.
 *
 * Duress's reveal-and-choose pipeline narrowed to green or white creature cards. The life gain reads
 * the chosen card's toughness while it is still in the opponent's hand (per the ruling, a "*"
 * toughness is defined there too), and only then is the card discarded. If no green or white
 * creature card is revealed, nothing is gained or discarded.
 */
val TalarasBane = card("Talara's Bane") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals their hand. You choose a green or white creature card from it. " +
        "You gain life equal to that creature card's toughness, then that player discards that card."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(opponent))
            val opponentHand = gather(CardSource.FromZone(Zone.HAND, opponent.asPlayer))
            val chosen = chooseExactly(
                1,
                from = opponentHand,
                chooser = Chooser.Controller,
                filter = GameObjectFilter.Creature.withAnyColor(Color.GREEN, Color.WHITE),
                prompt = "Choose a green or white creature card — you gain life equal to its toughness, then it's discarded",
                selectedLabel = "Discard",
                alwaysPrompt = true,
                showAllCards = true,
            )
            ifNotEmpty(chosen) {
                run(Effects.GainLife(DynamicAmounts.nonNegative(DynamicAmounts.toughnessOf(chosen.asTarget))))
                discard(chosen, opponent.asPlayer)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Joshua Hagler"
        flavorText = "\"Your thoughts betray you.\"\n—Illulia of Nighthearth"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd68e4c4-0216-4f58-a3ce-3432ab5830c6.jpg?1783942685"
        ruling("2008-08-01", "If the creature card has \"*\" in its power or toughness, the ability that defines \"*\" works in all zones. Note that the card is in the opponent's hand when Talara's Bane checks its toughness.")
    }
}
