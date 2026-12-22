package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience

/**
 * Psychotic Episode — Time Spiral #126
 * {1}{B}{B} · Sorcery · Common
 *
 * Target player reveals their hand and the top card of their library. You choose a card revealed
 * this way. That player puts the chosen card on the bottom of their library.
 * Madness {1}{B}
 *
 * The choice is one mandatory pick from the hand and the top card together. That pool is built by
 * subtraction: every card in the player's hand and library, minus the library cards below the top
 * one. Those two whole-zone gathers show nobody anything (`LookAudience.None`); only the hand and
 * the top card are revealed. Nothing moves except the chosen card, so an unchosen top card stays
 * where it is.
 */
val PsychoticEpisode = card("Psychotic Episode") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player reveals their hand and the top card of their library. You choose a card revealed this way. That player puts the chosen card on the bottom of their library.\n" +
        "Madness {1}{B} (If you discard this card, discard it into exile. When you do, cast it for its madness cost or put it into your graveyard.)"

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(player))
            val topCard = gather(CardSource.TopOfLibrary(1, player.asPlayer), revealed = true)

            val library = gather(
                CardSource.FromZone(Zone.LIBRARY, player.asPlayer),
                lookAudience = LookAudience.None
            )
            val belowTop = exclude(library, minus = topCard)
            val handAndLibrary = gather(
                CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.LIBRARY), player.asPlayer),
                lookAudience = LookAudience.None
            )
            val revealedThisWay = exclude(handAndLibrary, minus = belowTop)

            val chosen = chooseExactly(
                1,
                from = revealedThisWay,
                prompt = "Choose a card from that player's hand or the top of their library to put on the bottom of their library",
                selectedLabel = "Bottom of library"
            )
            toLibraryBottom(chosen, player.asPlayer)
        }
    }

    madness("{1}{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "126"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e61fbcd-b673-4d1d-bc38-a791a56a9aac.jpg?1783943229"
        ruling("2021-03-19", "You can choose any card that Psychotic Episode instructs the player to reveal, even if that card was already revealed for another effect.")
        ruling("2022-12-08", "Casting a spell with madness ignores the timing rules based on the card's card type. For example, you can cast a sorcery with madness if you discard it during an opponent's turn.")
    }
}
