package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quest for the Gemblades
 * {1}{G}
 * Enchantment
 * Whenever a creature you control deals combat damage to a creature, you may put a quest counter on
 * this enchantment.
 * Remove a quest counter from this enchantment and sacrifice it: Put four +1/+1 counters on target
 * creature.
 *
 * The counter trigger is a per-event damage observer: it fires once per (source, recipient) combat
 * damage event, so one creature damaging two blockers, or two of your creatures damaging one
 * creature, each trigger separately (2009-10-01 ruling).
 */
val QuestForTheGemblades = card("Quest for the Gemblades") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control deals combat damage to a creature, you may put a quest counter on this enchantment.\n" +
        "Remove a quest counter from this enchantment and sacrifice it: Put four +1/+1 counters on target creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyCreature)
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
        description = "Whenever a creature you control deals combat damage to a creature, you may put a quest counter on this enchantment."
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.RemoveCounterFromSelf(CounterType.QUEST, 1),
            Costs.SacrificeSelf,
        )
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 4, t)
        description = "Remove a quest counter from this enchantment and sacrifice it: Put four +1/+1 counters on target creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "177"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea12a160-9c05-4f66-bd80-035ea52f415b.jpg?1783942133"
        ruling(
            "2009-10-01",
            "When the first ability resolves, you may put just one quest counter on Quest for the Gemblades. It doesn't matter how much damage the source dealt.",
        )
        ruling(
            "2009-10-01",
            "The first ability will trigger multiple times if a creature you control deals combat damage to multiple creatures, and/or if multiple creatures you control each deal combat damage to a single creature.",
        )
    }
}
