package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Lust for War
 * {2}{R}
 * Enchantment — Aura
 * Enchant creature
 * Whenever enchanted creature becomes tapped, this Aura deals 3 damage to that creature's controller.
 * Enchanted creature attacks each combat if able.
 *
 * Psychic Venom's trigger on a creature plus Uncontrollable Anger's must-attack. The cause-agnostic
 * `becomesTapped()` fires on any tap, attacking included (per the ruling); the attachment trigger
 * binds the enchanted creature as the triggering entity, so "that creature's controller" is
 * [EffectTarget.ControllerOfTriggeringEntity].
 */
val LustForWar = card("Lust for War") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nWhenever enchanted creature becomes tapped, this Aura deals 3 damage to that creature's controller.\nEnchanted creature attacks each combat if able."
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        effect = Effects.DealDamage(3, EffectTarget.ControllerOfTriggeringEntity)
    }

    staticAbility {
        ability = MustAttack(GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "157"
        artist = "Raymond Swanland"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c8fa150-383d-448c-8e14-f24f65e13770.jpg?1783941972"
        ruling("2010-06-15", "Lust for War's triggered ability triggers when the enchanted creature becomes tapped for any reason, not just when it attacks.")
        ruling("2010-06-15", "If, during its controller's declare attackers step, the enchanted creature is tapped, is affected by a spell or ability that says it can't attack, or is affected by \"summoning sickness,\" then that creature doesn't attack. If there's a cost associated with having that creature attack, its controller isn't forced to pay that cost, so the creature doesn't have to attack in that case either.")
    }
}
