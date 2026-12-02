package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Corrupted Resolve — New Phyrexia #32 (canonical / only printing, 2011)
 * {1}{U} · Instant
 *
 * Counter target spell if its controller is poisoned.
 *
 * "Poisoned" is one or more poison counters (the card's own ruling), read at resolution off the
 * targeted spell's controller — Bring the Ending's corrupted shape with a threshold of 1 and no
 * fallback, so an unpoisoned controller's spell is simply left on the stack.
 */
val CorruptedResolve = card("Corrupted Resolve") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell if its controller is poisoned."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.If(
            condition = Conditions.PoisonCountersAtLeast(1, Player.ControllerOf("target spell")),
            then = Effects.CounterSpell(),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "32"
        artist = "Greg Staples"
        flavorText = "\"Flesh is a sickness that infects Phyrexia.\"\n—Avaricta, Gitaxian sective"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28432161-023b-4a98-b92a-55dc6d936cd1.jpg?1783941321"
        ruling("2011-06-01", "A player is poisoned if that player has one or more poison counters.")
    }
}
