package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

/**
 * Patrician's Scorn
 * {3}{W}
 * Instant
 * If you've cast another white spell this turn, you may cast this spell without paying its mana cost.
 * Destroy all enchantments.
 *
 * "Without paying its mana cost" is an alternative cost of {0} (CR 118.9). The condition is
 * evaluated while the cast is offered and validated, before this spell is recorded in the turn's
 * cast history (as Talara's Battalion relies on), so "at least one white spell cast this turn"
 * is exactly "another white spell". Casts count, not resolutions: a white spell still on the
 * stack, or one that was countered, unlocks it.
 */
val PatriciansScorn = card("Patrician's Scorn") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "If you've cast another white spell this turn, you may cast this spell without paying " +
        "its mana cost.\nDestroy all enchantments."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        condition = Conditions.YouCastSpellsThisTurn(
            atLeast = 1,
            filter = GameObjectFilter.Any.withColor(Color.WHITE),
        ),
    )

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Enchantment)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "John Avon"
        flavorText = "Lady Farisa's contempt of tawdry kitsch grew even more infamous after her death."
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4edfd70c-2923-4813-bf14-04194518163c.jpg?1783943123"
    }
}
