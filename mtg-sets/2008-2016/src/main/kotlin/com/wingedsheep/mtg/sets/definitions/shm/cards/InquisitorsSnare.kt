package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Inquisitor's Snare — Shadowmoor #8
 * {1}{W} · Instant
 *
 * Prevent all damage target attacking or blocking creature would deal this turn. If that creature
 * is black or red, destroy it.
 *
 * Soul Parry's source-keyed [Effects.PreventAllDamageDealtBy] shield (all damage, not just combat)
 * followed by Lightning Dart's resolution-time colour check on the same target.
 */
val InquisitorsSnare = card("Inquisitor's Snare") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage target attacking or blocking creature would deal this turn. " +
        "If that creature is black or red, destroy it."

    spell {
        val creature = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.PreventAllDamageDealtBy(creature) then
            Effects.If(
                condition = Conditions.TargetMatchesFilter(
                    Filters.Creature.withAnyColor(Color.BLACK, Color.RED),
                    creature
                ),
                then = Effects.Destroy(creature)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Michael Sutfin"
        flavorText = "Driven by their paranoia, kithkin inflict on their foes all the agonies they " +
            "believe would have been inflicted on them."
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c607ec00-2d44-485e-ad85-24c0c7a284f9.jpg?1783942768"
        ruling("2008-05-01", "The prevention effect applies even after the creature leaves the battlefield.")
    }
}
