package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectEntryController
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gather Specimens
 * {3}{U}{U}{U}
 * Instant
 * If a creature would enter the battlefield under an opponent's control this turn, it enters under
 * your control instead.
 *
 * Grants a creature-filtered [RedirectEntryController] for the turn, anchored to the caster. The
 * engine applies it before every other replacement that modifies how the creature enters, at every
 * entry seam — a resolving creature spell (whose as-enters choices the new controller makes), a
 * creature put onto the battlefield by an effect, a creature token being created, a land creature
 * played. Two opposing players' grants send the creature back to its original controller.
 */
val GatherSpecimens = card("Gather Specimens") {
    manaCost = "{3}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "If a creature would enter the battlefield under an opponent's control this turn, " +
        "it enters under your control instead."

    spell {
        effect = Effects.GrantReplacementEffect(
            replacement = RedirectEntryController(
                appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature, to = Zone.BATTLEFIELD)
            ),
            target = EffectTarget.Self,
            duration = Duration.EndOfTurn,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Michael Bruinsma"
        flavorText = "\"It's free to do whatever it wants. I've merely told it what that is.\"\n—Xorin, Architect of Will"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbadf982-f22e-4f4f-b5c9-ac387f25c15f.jpg?1783942574"
    }
}
