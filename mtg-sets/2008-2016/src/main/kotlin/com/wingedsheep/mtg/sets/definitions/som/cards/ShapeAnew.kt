package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Shape Anew — Scars of Mirrodin #43
 * {3}{U} · Sorcery
 *
 * The controller of target artifact sacrifices it, then reveals cards from the top of their
 * library until they reveal an artifact card. That player puts that card onto the battlefield,
 * then shuffles all other cards revealed this way into their library.
 *
 * Reweave's shape without its "if the player does" gate: the sacrifice is the target's own
 * controller's (`sacrificedByItsController`), and the reveal runs regardless of whether it
 * happened (ruling — Tajuru Preserver). "That player" is [Player.ControllerOf] the artifact,
 * read from last-known information once it has left the battlefield. The revealed cards never
 * leave the library, so "shuffles all other cards revealed this way into their library" is a
 * shuffle of that library — which also covers the ruling that it is shuffled even when the first
 * card revealed is the artifact, and when no artifact card is found at all.
 */
val ShapeAnew = card("Shape Anew") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "The controller of target artifact sacrifices it, then reveals cards from the top " +
        "of their library until they reveal an artifact card. That player puts that card onto the " +
        "battlefield, then shuffles all other cards revealed this way into their library."

    spell {
        val t = target(TargetFilter.Artifact)
        val thatPlayer = Player.ControllerOf("target artifact")
        effect = Effects.SacrificeTarget(t, sacrificedByItsController = true) then
            Effects.Pipeline {
                val (found, allRevealed) = gatherUntilMatch(GameObjectFilter.Artifact, player = thatPlayer)
                reveal(allRevealed, fromZone = Zone.LIBRARY, toZone = Zone.BATTLEFIELD)
                move(found, CardDestination.ToZone(Zone.BATTLEFIELD, player = thatPlayer))
                run(Effects.ShuffleLibrary(EffectTarget.TargetController))
            }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3d5462e-f60c-4550-b29e-4d9f9cd72385.jpg?1783941737"
        ruling("2011-01-01", "If the targeted artifact is an illegal target by the time Shape Anew resolves, the spell doesn't resolve. Nothing else happens.")
        ruling("2011-01-01", "If the first card the player reveals is an artifact card, they will still have to shuffle their library even though no other cards were revealed this way.")
        ruling("2011-01-01", "If there are no artifact cards in the player's library, all the cards in that library are revealed, then the library is shuffled. (The targeted artifact remains sacrificed.)")
        ruling("2011-01-01", "If the targeted artifact's controller can't sacrifice it (due to Tajuru Preserver, perhaps), the other effects of the spell will still happen.")
    }
}
