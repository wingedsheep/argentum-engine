package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Strip Bare — Shadowmoor #24 (canonical printing, only printing)
 * {W} · Instant
 *
 * Destroy all Auras and Equipment attached to target creature.
 *
 * [CardSource.AttachedTo] gathers every Aura and Equipment on the targeted creature at
 * resolution, then the pipeline destroys them all at once. Any creature is a legal target,
 * including one with nothing attached; the creature itself is untouched.
 */
val StripBare = card("Strip Bare") {
    manaCost = "{W}"
    typeLine = "Instant"
    oracleText = "Destroy all Auras and Equipment attached to target creature."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val attachments = gather(
                CardSource.AttachedTo(
                    host = creature,
                    filter = GameObjectFilter.Permanent
                        .withAnySubtype(Subtype.AURA.value, Subtype.EQUIPMENT.value),
                )
            )
            destroy(attachments)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Ralph Horsley"
        flavorText = "\"All glamers lifted, all lies revealed, all flesh exposed.\"\n—Awylla, elvish safewright"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51173fa1-7cd4-4093-982a-db0d46564a8a.jpg?1783942764"
    }
}
