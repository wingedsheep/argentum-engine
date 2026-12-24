package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val Lobotomy = card("Lobotomy") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "Target player reveals their hand, then you choose a card other than a basic land card from it. " +
        "Search that player's graveyard, hand, and library for all cards with the same name as the chosen " +
        "card and exile them. Then that player shuffles."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            // 1. Target player reveals their hand.
            run(Effects.RevealHand(player))
            // 2. Gather their hand so the controller can choose a card.
            val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer))
            // 3. You choose a card other than a basic land card.
            val chosen = chooseExactly(
                1, from = hand,
                filter = GameObjectFilter(cardPredicates = listOf(CardPredicate.Not(CardPredicate.IsBasicLand))),
                prompt = "Choose a card other than a basic land card",
                alwaysPrompt = true,
                showAllCards = true
            )
            // 4. Record the chosen card's name.
            val chosenName = storeCardName(chosen)
            // 5. Find every card of that name across their graveyard, hand, and library.
            val toExile = gather(
                CardSource.FromMultipleZones(
                    zones = listOf(Zone.GRAVEYARD, Zone.HAND, Zone.LIBRARY),
                    player = player.asPlayer,
                    filter = GameObjectFilter.Any.namedFromVariable(chosenName)
                ),
                search = true
            )
            // 6. Exile them.
            exile(toExile, owner = player.asPlayer)
            // 7. That player shuffles.
            run(Effects.ShuffleLibrary(target = player))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "267"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee7ba92d-d327-4b1c-be40-708c5abb27df.jpg?1783946609"
        ruling("2005-02-01", "The copies must be found if they are in publicly viewable zones. Finding copies while searching private zones is optional.")
        ruling("2004-10-04", "If the player has no cards in their hand, you still get to look through their deck, but you do not get to exile any cards.")
        ruling("2004-10-04", "You only get to pick one card from the player’s hand.")
        ruling("2004-10-04", "It exiles the chosen card plus all others in the hand, library, and graveyard. Some people thought the chosen card was not exiled due to some vague wording.")
        ruling("2004-10-04", "Does not affect cards on the battlefield.")
    }
}
