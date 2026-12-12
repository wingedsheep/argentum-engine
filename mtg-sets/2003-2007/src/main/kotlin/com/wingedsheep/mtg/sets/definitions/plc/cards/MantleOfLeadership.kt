package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Mantle of Leadership — Planar Chaos #9
 * {1}{W} · Enchantment — Aura
 *
 * Flash (You may cast this spell any time you could cast an instant.)
 * Enchant creature
 * Whenever a creature enters, enchanted creature gets +2/+2 until end of turn.
 *
 * Any player's creature entering triggers it.
 */
val MantleOfLeadership = card("Mantle of Leadership") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Enchant creature\n" +
        "Whenever a creature enters, enchanted creature gets +2/+2 until end of turn."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).enters()
        effect = Effects.ModifyStats(2, 2, EffectTarget.EnchantedCreature)
        description = "Whenever a creature enters, enchanted creature gets +2/+2 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ef5d122-cf18-42c3-be24-cfd92bd18be9.jpg?1783943169"
    }
}
