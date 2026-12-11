package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Recross the Paths — Morningtide #133
 * {2}{G} · Sorcery
 *
 * Reveal cards from the top of your library until you reveal a land card. Put that card onto the
 * battlefield and the rest on the bottom of your library in any order. Clash with an opponent. If you
 * win, return Recross the Paths to its owner's hand.
 *
 * Clifftop Lookout's reveal-until-land pipeline (untapped, controller-ordered bottom), then Research the
 * Deep's clash rebuy: on a win, `CardSource.Entity(EffectTarget.Self)` moves the resolving spell to its
 * owner's hand, so the CR 608.2n graveyard step finds nothing to move. The nonland cards go to the bottom
 * before the clash, as the rulings require.
 */
val RecrossThePaths = card("Recross the Paths") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Reveal cards from the top of your library until you reveal a land card. Put that card onto " +
        "the battlefield and the rest on the bottom of your library in any order. Clash with an opponent. " +
        "If you win, return Recross the Paths to its owner's hand. (Each clashing player reveals the top " +
        "card of their library, then puts that card on their choice of the top or bottom. A player wins if " +
        "their card had a greater mana value.)"

    spell {
        effect = Effects.Pipeline {
            val (revealedLand, allRevealed) = gatherUntilMatch(GameObjectFilter.Land)
            reveal(allRevealed)
            // allRevealed includes the matched land, so subtract it before bottoming.
            val nonLandRevealed = exclude(allRevealed, minus = revealedLand)
            move(revealedLand, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(nonLandRevealed, order = CardOrder.ControllerChooses)
        } then
            Patterns.Mechanic.clash(
                Effects.Pipeline {
                    toHand(gather(CardSource.Entity(EffectTarget.Self)), Player.OwnerOfSource)
                }
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0bfe1d8e-ae3c-4144-a44b-e13ab33da95c.jpg?1783942777"
        ruling(
            "2008-04-01",
            "If you win the clash, the spell moves from the stack to your hand as part of its resolution. " +
                "It never hits the graveyard. If you don't win the clash, the spell is put into the graveyard " +
                "from the stack as normal."
        )
        ruling(
            "2008-04-01",
            "If the spell is countered or doesn't resolve for any reason (for example, if all its targets " +
                "become illegal), none of its effects happen. There is no clash, and the spell card won't be " +
                "returned to your hand."
        )
        ruling("2008-04-01", "You put the revealed nonland cards on the bottom of your library before you clash.")
        ruling(
            "2008-04-01",
            "If you have only nonland cards in your library, you reveal your entire library (one card at a " +
                "time), rearrange it however you like, and then clash."
        )
    }
}
