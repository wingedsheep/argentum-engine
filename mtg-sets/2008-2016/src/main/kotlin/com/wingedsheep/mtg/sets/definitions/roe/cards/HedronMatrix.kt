package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hedron Matrix — Rise of the Eldrazi #218
 * {4} · Artifact — Equipment
 *
 * Equipped creature gets +X/+X, where X is its mana value.
 * Equip {4}
 *
 * A [GrantDynamicStats] over the equipped creature whose bonus reads that creature's mana value
 * ([DynamicAmounts.manaValueOf] on [EffectTarget.EquippedCreature], resolved through the Matrix's
 * attachment link) — the same shape as Civic Saber's color count.
 */
val HedronMatrix = card("Hedron Matrix") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +X/+X, where X is its mana value.\n" +
        "Equip {4}"

    staticAbility {
        ability = GrantDynamicStats(
            filter = Filters.EquippedCreature,
            powerBonus = DynamicAmounts.manaValueOf(EffectTarget.EquippedCreature),
            toughnessBonus = DynamicAmounts.manaValueOf(EffectTarget.EquippedCreature)
        )
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "218"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f26a7d8-3bc5-4666-a0dc-c5fbd68f9441.jpg?1783941956"
    }
}
