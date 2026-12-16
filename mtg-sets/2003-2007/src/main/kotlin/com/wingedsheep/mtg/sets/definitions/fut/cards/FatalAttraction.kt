package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Fatal Attraction
 * {2}{R}
 * Enchantment — Aura
 *
 * Enchant creature
 * When this Aura enters, it deals 2 damage to enchanted creature.
 * At the beginning of your upkeep, this Aura deals 4 damage to enchanted creature.
 */
val FatalAttraction = card("Fatal Attraction") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, it deals 2 damage to enchanted creature.\n" +
        "At the beginning of your upkeep, this Aura deals 4 damage to enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DealDamage(2, EffectTarget.EnchantedCreature)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(4, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "98"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/930ff9ec-6b97-445e-b274-7c8c5fe0c0fc.jpg?1783943108"
    }
}
