package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Biting Tether
 * {4}{U}
 * Enchantment — Aura
 * Enchant creature
 * You control enchanted creature.
 * At the beginning of your upkeep, put a -1/-1 counter on enchanted creature.
 */
val BitingTether = card("Biting Tether") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "You control enchanted creature.\n" +
        "At the beginning of your upkeep, put a -1/-1 counter on enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.EnchantedCreature)
        description = "At the beginning of your upkeep, put a -1/-1 counter on enchanted creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "29"
        artist = "Thomas Denmark"
        flavorText = "A chain of lies as strong as steel."
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52ed9c9f-37d1-4f33-b62f-11ed2c208763.jpg?1783942763"
    }
}
