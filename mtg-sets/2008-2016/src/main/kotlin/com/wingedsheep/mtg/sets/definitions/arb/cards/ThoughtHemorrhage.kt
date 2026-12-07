package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Thought Hemorrhage — Alara Reborn #47
 * {2}{B}{R} · Sorcery
 *
 * Choose a nonland card name. Target player reveals their hand. Thought Hemorrhage deals 3 damage
 * to that player for each card with the chosen name revealed this way. Search that player's
 * graveyard, hand, and library for all cards with that name and exile them. Then that player
 * shuffles.
 *
 * Canonical printing: Alara Reborn, the card's first printing.
 *
 * Inquisition's reveal-and-count fused with Memoricide's name search. The damage counts only the
 * named cards in the revealed hand, dealt as one instance before the search. Per the 2009 ruling,
 * graveyard matches must all be found (public zone), while hand and library matches are hidden-zone
 * searches the caster may fail to find — so the graveyard pile is exiled whole and the hand/library
 * pile goes through an "any number" pick.
 */
val ThoughtHemorrhage = card("Thought Hemorrhage") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Choose a nonland card name. Target player reveals their hand. Thought Hemorrhage " +
        "deals 3 damage to that player for each card with the chosen name revealed this way. Search " +
        "that player's graveyard, hand, and library for all cards with that name and exile them. " +
        "Then that player shuffles."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val chosenName = chooseCardName(pool = CardNamePool.NONLAND)
            val named = GameObjectFilter.Any.namedFromVariable(chosenName)
            run(Effects.RevealHand(player))
            val revealedMatches = gather(
                CardSource.FromZone(Zone.HAND, player = player.asPlayer, filter = named)
            )
            run(Effects.DealDamage(revealedMatches.count * 3, player))
            val inGraveyard = gather(
                CardSource.FromZone(Zone.GRAVEYARD, player = player.asPlayer, filter = named)
            )
            val inHiddenZones = gather(
                CardSource.FromMultipleZones(
                    zones = listOf(Zone.HAND, Zone.LIBRARY),
                    player = player.asPlayer,
                    filter = named
                ),
                search = true
            )
            val found = chooseAnyNumber(
                from = inHiddenZones,
                prompt = "Choose the cards with that name to exile",
                selectedLabel = "Exile"
            )
            exile(inGraveyard, owner = player.asPlayer)
            exile(found, owner = player.asPlayer)
            run(Effects.ShuffleLibrary(target = player))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2b38a7e-d7c4-40c2-ba54-ae5649589cc9.jpg?1783942432"
        ruling(
            "2009-05-01",
            "If the targeted player has multiple cards with the chosen name in their hand, the damage " +
                "dealt by Thought Hemorrhage is all considered to be the same instance of damage."
        )
        ruling(
            "2009-05-01",
            "The cards you're searching for must be found if they're in the graveyard, because that's a " +
                "zone everyone can see. Finding those cards in the hand and library is optional, though. " +
                "This is true even though the targeted player has revealed their hand."
        )
    }
}
