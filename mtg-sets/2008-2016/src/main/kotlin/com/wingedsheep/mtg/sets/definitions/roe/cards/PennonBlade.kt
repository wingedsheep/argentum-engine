package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats

/**
 * Pennon Blade — Rise of the Eldrazi #221
 * {3} · Artifact — Equipment
 *
 * Equipped creature gets +1/+1 for each creature you control.
 * Equip {4}
 *
 * A [GrantDynamicStats] over the equipped creature whose bonus counts the creatures the Blade's
 * controller controls ([DynamicAmounts.creaturesYouControl]) — the same shape as Hedron Matrix.
 */
val PennonBlade = card("Pennon Blade") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+1 for each creature you control.\n" +
        "Equip {4}"

    staticAbility {
        ability = GrantDynamicStats(
            filter = Filters.EquippedCreature,
            powerBonus = DynamicAmounts.creaturesYouControl(),
            toughnessBonus = DynamicAmounts.creaturesYouControl()
        )
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "221"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7a64a1b-4816-4d8f-a8ba-ba39c92c61ec.jpg?1783941955"
    }
}
