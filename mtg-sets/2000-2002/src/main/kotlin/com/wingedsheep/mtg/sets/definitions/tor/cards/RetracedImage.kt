package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination

/**
 * Retraced Image — Torment #46
 * {U} · Sorcery
 *
 * Reveal a card in your hand, then put that card onto the battlefield if it has the same name as a
 * permanent.
 *
 * Any card may be revealed, matching or not, and a match has to be put onto the battlefield. "A
 * permanent" is any player's. An instant or sorcery card stays in hand even if a permanent has its
 * name (CR 400.4a), and so does an Aura with nothing to enchant (CR 303.4g).
 */
val RetracedImage = card("Retraced Image") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Reveal a card in your hand, then put that card onto the battlefield if it has the same name " +
        "as a permanent."

    spell {
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND)
            val revealed = chooseExactly(
                1,
                from = hand,
                prompt = "Reveal a card in your hand. It enters the battlefield if it has the same name as a permanent.",
                selectedLabel = "Reveal",
            )
            reveal(revealed, fromZone = Zone.HAND)
            val matching = filter(revealed, GameObjectFilter.Permanent.sharingNameWithPermanent())
            move(matching, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c62fa778-ce44-4a3e-958a-91dfe5398944.jpg?1783945161"
    }
}
