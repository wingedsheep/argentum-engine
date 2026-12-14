package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Serra's Boon
 * {2}{W}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +1/+2 as long as it's white. Otherwise, it gets -2/-1.
 *
 * Two mutually exclusive conditional statics gated on the enchanted creature's projected colours,
 * so the bonus flips the moment the creature becomes, or stops being, white.
 */
val SerrasBoon = card("Serra's Boon") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+2 as long as it's white. Otherwise, it gets -2/-1."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 2, Filters.EnchantedCreature)
        condition = Conditions.EnchantedPermanentMatches(GameObjectFilter.Any.withColor(Color.WHITE))
    }

    staticAbility {
        ability = ModifyStats(-2, -1, Filters.EnchantedCreature)
        condition = Conditions.Not(
            Conditions.EnchantedPermanentMatches(GameObjectFilter.Any.withColor(Color.WHITE))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Steven Belledin"
        flavorText = "\"The light of an angel's glance is warm, but her fixed stare blinds and burns.\"\n" +
            "—Calexis, deacon of the New Order of Serra"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b869a77-dd1c-46bb-9360-5a0c69a193c0.jpg?1783943168"
    }
}
