package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Volition Reins — Scars of Mirrodin #53
 * {3}{U}{U}{U} · Enchantment — Aura
 * Enchant permanent
 * When this Aura enters, if enchanted permanent is tapped, untap it.
 * You control enchanted permanent.
 *
 * Confiscate plus an intervening-if ETB: the tapped check reads the permanent the Aura is
 * attached to, so an untapped host never triggers it (ruling) and a host untapped before
 * resolution removes it from the stack.
 */
val VolitionReins = card("Volition Reins") {
    manaCost = "{3}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant permanent\n" +
        "When this Aura enters, if enchanted permanent is tapped, untap it.\n" +
        "You control enchanted permanent."

    auraTarget = TargetObject(filter = TargetFilter.Permanent)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.EntityMatches(EffectTarget.EnchantedPermanent, GameObjectFilter.Any.tapped())
        effect = Effects.Untap(EffectTarget.EnchantedPermanent)
    }

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Svetlin Velinov"
        flavorText = "\"Glorifying the will is a mistake. It is simply one more force to be mastered.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa8fa025-56e6-4d24-a615-a51b6be937e9.jpg?1783941734"
        ruling("2011-01-01", "Volition Reins may target and may enchant an untapped permanent.")
        ruling("2011-01-01", "If the enchanted permanent is untapped as Volition Reins enters, the triggered ability won't trigger at all.")
        ruling("2011-01-01", "Gaining control of a permanent doesn't cause you to gain control of any Auras or Equipment attached to it.")
    }
}
