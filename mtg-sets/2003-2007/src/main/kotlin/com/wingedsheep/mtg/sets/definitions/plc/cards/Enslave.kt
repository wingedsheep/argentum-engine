package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Enslave
 * {4}{B}{B}
 * Enchantment — Aura
 * Enchant creature
 * You control enchanted creature.
 * At the beginning of your upkeep, enchanted creature deals 1 damage to its owner.
 *
 * The creature, not the Aura, is the source of the damage, and its *owner* takes it — normally the
 * player it was taken from. Both are read as last-known information once the creature or the Aura
 * has left with the trigger on the stack (CR 608.2h).
 */
val Enslave = card("Enslave") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "You control enchanted creature.\n" +
        "At the beginning of your upkeep, enchanted creature deals 1 damage to its owner."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(
            1,
            EffectTarget.PlayerRef(Player.OwnerOf("enchanted creature", EffectTarget.EnchantedCreature)),
            damageSource = EffectTarget.EnchantedCreature,
        )
        description = "At the beginning of your upkeep, enchanted creature deals 1 damage to its owner."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c6283e1-e4f1-4ff6-be01-b66ab623e0ac.jpg?1783943154"
    }
}
