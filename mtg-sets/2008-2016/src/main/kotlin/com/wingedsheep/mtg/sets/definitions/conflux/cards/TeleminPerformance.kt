package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination

/**
 * Telemin Performance — Conflux #35
 * {3}{U}{U} · Sorcery
 *
 * Target opponent reveals cards from the top of their library until they reveal a creature card.
 * That player puts all noncreature cards revealed this way into their graveyard, then you put the
 * creature card onto the battlefield under your control.
 *
 * Canonical printing: Conflux, the card's only printing.
 *
 * Mind Funeral's `gatherUntilMatch` walk aimed at the targeted opponent, split with `exclude`:
 * every revealed card but the creature goes to that player's graveyard, then the creature moves
 * onto the battlefield under the caster's control (`ToZone(BATTLEFIELD)` defaults to Player.You).
 * With no creature card left, the walk reveals the whole library and all of it is milled.
 */
val TeleminPerformance = card("Telemin Performance") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals cards from the top of their library until they reveal a creature card. " +
        "That player puts all noncreature cards revealed this way into their graveyard, then you put the " +
        "creature card onto the battlefield under your control."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val (creature, allRevealed) = gatherUntilMatch(GameObjectFilter.Creature, player = opponent.asPlayer)
            reveal(allRevealed)
            val rest = exclude(allRevealed, minus = creature)
            toGraveyard(rest, player = opponent.asPlayer)
            move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3ac0f1fb-0ada-4b3c-b9bd-654ffc0a167d.jpg?1783942486"
        ruling(
            "2009-02-01",
            "If there are no creature cards in the targeted opponent's library, that player will put their " +
                "entire library into their graveyard."
        )
    }
}
