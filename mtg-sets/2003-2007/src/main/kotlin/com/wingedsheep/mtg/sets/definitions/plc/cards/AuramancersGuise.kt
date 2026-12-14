package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.values.AttachmentKind

/**
 * Auramancer's Guise — Planar Chaos #34
 * {2}{U}{U} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +2/+2 for each Aura attached to it and has vigilance.
 *
 * The count covers every Aura on the creature, whoever controls it, including the Guise itself.
 */
val AuramancersGuise = card("Auramancer's Guise") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2 for each Aura attached to it and has vigilance."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val bonus = DynamicAmounts.attachmentsOnEnchantedCreature(AttachmentKind.AURA) * 2
    staticAbility {
        ability = GrantDynamicStats(
            filter = Filters.EnchantedCreature,
            powerBonus = bonus,
            toughnessBonus = bonus
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, Filters.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Greg Staples"
        flavorText = "\"Consider not what the mask hides, but what it can reveal.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c787368d-d208-4aac-936d-b0c189d1cd90.jpg?1783943163"
        ruling("2007-02-01", "Auramancer’s Guise counts itself when determining the power and toughness bonus.")
    }
}
