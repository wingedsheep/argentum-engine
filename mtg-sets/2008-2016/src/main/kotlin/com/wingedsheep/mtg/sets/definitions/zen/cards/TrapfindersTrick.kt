package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Trapfinder's Trick
 * {1}{U}
 * Sorcery
 * Target player reveals their hand and discards all Trap cards.
 *
 * Amnesia's reveal-then-discard-all pipeline with the filter narrowed to the Trap subtype. The
 * discard is a real `MoveType.Discard`, so discard triggers see it.
 */
val TrapfindersTrick = card("Trapfinder's Trick") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player reveals their hand and discards all Trap cards."

    spell {
        val targetPlayer = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(targetPlayer))
            val traps = gather(
                CardSource.FromZone(
                    zone = Zone.HAND,
                    player = targetPlayer.asPlayer,
                    filter = GameObjectFilter.Any.withSubtype("Trap"),
                )
            )
            discard(traps, targetPlayer.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "Philip Straub"
        flavorText = "\"At some point, every trapfinder will lose a hunk of flesh. It's just a question of " +
            "how much—and whether it'll grow back.\"\n—Arhana, Kazandu trapfinder"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c9dfda7-c034-478e-a52a-e4a272c7d160.jpg?1783942159"
    }
}
