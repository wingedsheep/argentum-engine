package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dissipation Field — Scars of Mirrodin #32
 * {2}{U}{U} · Enchantment
 *
 * Whenever a permanent deals damage to you, return it to its owner's hand.
 *
 * Dread's "you are dealt damage by a source matching X" trigger (`Triggers.you.isDealtDamage`) with
 * the damage source bound as the triggering entity, filtered to permanents — any damage, any
 * controller (the ruling), never a spell. The bounce is guarded with `fromZone = BATTLEFIELD`: a
 * permanent that already left (Mogg Fanatic sacrificed to ping you) is a new object, so nothing
 * returns from the graveyard.
 */
val DissipationField = card("Dissipation Field") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a permanent deals damage to you, return it to its owner's hand."

    triggeredAbility {
        trigger = Triggers.you.isDealtDamage(GameObjectFilter.Permanent)
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.HAND, fromZone = Zone.BATTLEFIELD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Matt Cavotta"
        flavorText = "\"Strike me once, shame on you. Strike me twice . . . Well, let's just see if you can.\"\n" +
            "—Kara Vrist, Neurok agent"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/247694c5-5813-4256-9fd8-478d4be52081.jpg?1783941739"
        ruling(
            "2011-01-01",
            "The ability triggers whenever you're dealt any damage (not just combat damage) by any permanent " +
                "(not just creatures). This includes permanents you control."
        )
    }
}
