package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Psychic Miasma — Scars of Mirrodin #76
 * {1}{B} · Sorcery
 *
 * Target player discards a card. If a land card is discarded this way, return Psychic Miasma to
 * its owner's hand.
 *
 * - The target player chooses the discard from their own hand; the chosen card stays named in its
 *   collection after the move, so the land check reads exactly the card discarded this way (the
 *   Civilized Scholar shape). An empty hand discards nothing, so nothing returns.
 * - The return happens *during* resolution: `CardSource.Entity(EffectTarget.Self)` gathers the
 *   resolving spell off the stack and moves it to its **owner's** hand, so CR 608.2n's "put it
 *   into its owner's graveyard" then finds nothing to move (ruling; the Hanabi Blast shape).
 */
val PsychicMiasma = card("Psychic Miasma") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards a card. If a land card is discarded this way, return " +
        "Psychic Miasma to its owner's hand."

    spell {
        val victim = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, victim.asPlayer))
            val discarded = chooseExactly(
                1,
                from = hand,
                chooser = Chooser.TargetPlayer,
                prompt = "Choose a card to discard",
            )
            discard(discarded, victim.asPlayer)
            run(
                Effects.If(
                    condition = whenMatches(discarded, GameObjectFilter.Land),
                    then = Effects.Pipeline {
                        toHand(gather(CardSource.Entity(EffectTarget.Self)), Player.OwnerOfSource)
                    },
                )
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Svetlin Velinov"
        flavorText = "\"A mind may be steeled against madness, but all battlements fall in time.\"\n" +
            "—Jin-Gitaxias, Core Augur"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd9c3267-7988-416c-85a4-0e314e42ddb9.jpg?1783941728"
        ruling(
            "2011-01-01",
            "If a land card is discarded this way, Psychic Miasma is returned to its owner's hand from " +
                "the stack. It finishes resolving, but it isn't put into the graveyard."
        )
    }
}
