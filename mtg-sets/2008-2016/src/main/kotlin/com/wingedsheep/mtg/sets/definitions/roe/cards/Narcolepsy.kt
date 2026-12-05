package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Narcolepsy
 * {1}{U}
 * Enchantment — Aura
 * Enchant creature
 * At the beginning of each upkeep, if enchanted creature is untapped, tap it.
 *
 * "Each upkeep" fires in every player's upkeep; the untapped check is an intervening-if, checked
 * both when the trigger would fire and again on resolution (Volition Reins' composition).
 */
val Narcolepsy = card("Narcolepsy") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of each upkeep, if enchanted creature is untapped, tap it."
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.EnchantedPermanentMatches(GameObjectFilter.Any.untapped())
        effect = Effects.Tap(EffectTarget.EnchantedCreature)
        description = "At the beginning of each upkeep, if enchanted creature is untapped, tap it."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Johann Bodin"
        flavorText = "\"It's so cute when it's sleeping, isn't it? Actually, it's still as abhorrent as ever, " +
            "but at least it's not trying to kill us.\"\n—Noyan Dar, Tazeem lullmage"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a88e502e-2421-46fb-b880-a9000930e6d9.jpg?1783941993"
    }
}
