package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Vampiric Link — Planar Chaos #92
 * {B} · Enchantment — Aura
 *
 * Enchant creature
 * Whenever enchanted creature deals damage, you gain that much life.
 *
 * The colorshifted Spirit Link: a triggered ability of the Aura, not lifelink, so the life goes to
 * the Aura's controller.
 */
val VampiricLink = card("Vampiric Link") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature deals damage, you gain that much life."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
        description = "Whenever enchanted creature deals damage, you gain that much life."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Kev Walker"
        flavorText = "The familiar's fangs deliver the master's bite."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9be1058-0668-4938-8801-e9a98464651c.jpg?1783943149"
        ruling(
            "2008-04-01",
            "You gain life for all damage which is not prevented, regardless of what the creature damages " +
                "(player or another creature) or the toughness of the blocking creature. If you put this on a " +
                "5/5 and it is blocked by a 1/1, you still gain 5 life."
        )
    }
}
