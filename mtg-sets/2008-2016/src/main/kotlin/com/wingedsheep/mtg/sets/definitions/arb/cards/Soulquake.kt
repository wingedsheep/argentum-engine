package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Soulquake — Alara Reborn #30
 * {3}{U}{U}{B}{B} · Sorcery
 *
 * Return all creatures on the battlefield and all creature cards in graveyards to their
 * owners' hands.
 *
 * Canonical printing: Alara Reborn, the card's only printing.
 *
 * One gather across both zones (every player's battlefield and graveyard, creature filter read
 * off projected state on the battlefield) and one batch move to hand, so the bounced creatures
 * and the graveyard creature cards leave together — a creature bounced by this spell is never
 * in a graveyard to be swept up a second time. Every card goes to its *owner's* hand: the move
 * routes a permanent leaving the battlefield, and any card bound for a hand, by owner.
 */
val Soulquake = card("Soulquake") {
    manaCost = "{3}{U}{U}{B}{B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "Return all creatures on the battlefield and all creature cards in graveyards to their owners' hands."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(
                CardSource.FromMultipleZones(
                    zones = listOf(Zone.BATTLEFIELD, Zone.GRAVEYARD),
                    player = Player.Each,
                    filter = GameObjectFilter.Creature,
                )
            )
            toHand(creatures)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Warren Mahy"
        flavorText = "The Maelstrom sent a wave of raw mana through the battlefield, carrying off the fighting and fallen alike."
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b3a7470-b93e-4c3a-ab1c-0a4dd401e95a.jpg?1783942436"
    }
}
