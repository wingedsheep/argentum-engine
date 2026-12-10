package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Put Away — Shadowmoor #48
 * {2}{U}{U} · Instant
 *
 * Counter target spell. You may shuffle up to one target card from your graveyard into your library.
 *
 * Canonical printing: Shadowmoor, the card's first printing.
 *
 * Trap Essence / Devious Cover-Up's shape: the spell target is declared first because the counter
 * reads the first chosen target, and the graveyard card is an optional ("up to one") second target.
 * The steps are sequential, so an uncounterable spell still lets the shuffle happen (ruling). The
 * "you may" is asked only when a graveyard card was targeted and is still there — with no card
 * chosen there is nothing to shuffle, and no prompt.
 */
val PutAway = card("Put Away") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. You may shuffle up to one target card from your graveyard into your library."

    spell {
        target(TargetFilter.SpellOnStack)
        val card = target(
            TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD),
            optional = true
        )
        effect = Effects.CounterSpell() then
            Effects.If(
                Conditions.TargetMatchesFilter(GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD), card),
                then = Effects.May(
                    Effects.Move(card, Zone.LIBRARY, ZonePlacement.Shuffled),
                    prompt = "Shuffle the targeted card from your graveyard into your library?"
                )
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "Matt Cavotta"
        flavorText = "Kithkin spellbottlers spend half their time preserving old memories and the other half punishing the new."
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c17dff9e-23f7-4b12-95e7-aa1c00ab3d18.jpg?1783942759"
        ruling(
            "2008-05-01",
            "If you choose to target a card in your graveyard, Put Away will have two targets. If either one of " +
                "the targets becomes illegal, Put Away will continue to resolve and affect the other target."
        )
        ruling(
            "2008-05-01",
            "If the targeted spell can't be countered, that spell will remain on the stack. Put Away will " +
                "continue to resolve. If you targeted a card in your graveyard, you still get to shuffle it into your library."
        )
        ruling(
            "2008-05-01",
            "You must choose all the targets at the time you cast Put Away. You can't use it to counter your own " +
                "spell and then shuffle that card into your library because at the time you choose targets, the " +
                "spell isn't in your graveyard yet."
        )
    }
}
