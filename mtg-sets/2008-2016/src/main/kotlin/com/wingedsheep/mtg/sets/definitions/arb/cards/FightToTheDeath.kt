package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

/**
 * Fight to the Death
 * {R}{W}
 * Instant
 *
 * Destroy all blocking creatures and all blocked creatures.
 *
 * One [Effects.DestroyAll] over a single creature filter whose state predicate is
 * `Or(IsBlocking, IsBlocked)`, so both halves of combat are destroyed simultaneously. `IsBlocked`
 * keeps an attacker's blocked status after its blockers leave combat, matching the printed "blocked
 * creatures". Unblocked attackers and creatures outside combat are untouched.
 */
val FightToTheDeath = card("Fight to the Death") {
    manaCost = "{R}{W}"
    colorIdentity = "RW"
    typeLine = "Instant"
    oracleText = "Destroy all blocking creatures and all blocked creatures."

    spell {
        effect = Effects.DestroyAll(
            GameObjectFilter.Creature.withStatePredicate(
                StatePredicate.Or(listOf(StatePredicate.IsBlocking, StatePredicate.IsBlocked))
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Michael Komarck"
        flavorText = "When a battlefield falls silent, it's rarely due to a cease-fire."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/5552ca9b-0245-4f91-9646-a5b5443863a2.jpg"
    }
}
