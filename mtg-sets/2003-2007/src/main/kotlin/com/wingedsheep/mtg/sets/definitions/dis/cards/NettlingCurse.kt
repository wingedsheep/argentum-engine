package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Nettling Curse — Dissension #48
 * {2}{B} · Enchantment — Aura
 *
 * Enchant creature
 * Whenever enchanted creature attacks or blocks, its controller loses 3 life.
 * {1}{R}: Enchanted creature attacks this turn if able.
 *
 * Both abilities belong to the Aura, so the Aura's controller activates the second one even while it
 * enchants an opponent's creature; the life loss goes to the creature's controller.
 */
val NettlingCurse = card("Nettling Curse") {
    manaCost = "{2}{B}"
    colorIdentity = "BR"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature attacks or blocks, its controller loses 3 life.\n" +
        "{1}{R}: Enchanted creature attacks this turn if able."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.or(Triggers.attached.attacks(), Triggers.attached.blocks())
        effect = Effects.LoseLife(3, EffectTarget.ControllerOfTriggeringEntity)
        description = "Whenever enchanted creature attacks or blocks, its controller loses 3 life."
    }

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Effects.MarkMustAttackThisTurn(EffectTarget.EnchantedCreature)
        description = "{1}{R}: Enchanted creature attacks this turn if able."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "Jeremy Jarvis & Wayne Reynolds"
        flavorText = "\"I call them 'Poke' and 'Prod.'\"\n—Chagrach, Rakdos cursemage"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69bf458c-9e2c-4d36-90c5-d9b772f99d3c.jpg?1783943427"
    }
}
