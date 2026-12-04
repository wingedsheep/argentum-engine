package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Primal Cocoon — Magic 2011 #191
 * {G} · Enchantment — Aura
 *
 * Enchant creature
 * At the beginning of your upkeep, put a +1/+1 counter on enchanted creature.
 * When enchanted creature attacks or blocks, sacrifice this Aura.
 *
 * Both triggers stay on the Aura, so "your upkeep" is the Aura controller's upkeep (not
 * necessarily the creature's controller — the 2010-08-15 ruling), and the sacrifice is the Aura's
 * own ([SacrificeSelfEffect]) rather than the creature's. The combat half is Imprison's
 * `Triggers.or(attached.attacks(), attached.blocks())` shape. The counters stay on the creature
 * after the Aura is gone.
 */
val PrimalCocoon = card("Primal Cocoon") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of your upkeep, put a +1/+1 counter on enchanted creature.\n" +
        "When enchanted creature attacks or blocks, sacrifice this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.EnchantedCreature)
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.attached.attacks(), Triggers.attached.blocks())
        effect = SacrificeSelfEffect
        description = "When enchanted creature attacks or blocks, sacrifice this Aura."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "191"
        artist = "Daniel Ljunggren"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a75889d-8746-4516-934b-efce9c48dc70.jpg?1783941794"
        ruling(
            "2010-08-15",
            "Primal Cocoon's first triggered ability triggers at the beginning of the upkeep of Primal " +
                "Cocoon's controller (who is not necessarily the enchanted creature's controller).",
        )
        ruling(
            "2010-08-15",
            "The counters are put on the creature, not on Primal Cocoon. They'll stay on the creature even " +
                "after Primal Cocoon is sacrificed or otherwise stops enchanting that creature.",
        )
    }
}
