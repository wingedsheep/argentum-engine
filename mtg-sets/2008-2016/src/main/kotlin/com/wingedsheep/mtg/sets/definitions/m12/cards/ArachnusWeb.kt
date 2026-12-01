package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Arachnus Web — Magic 2012 #163
 * {2}{G} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature can't attack or block, and its activated abilities can't be activated.
 * At the beginning of the end step, if enchanted creature's power is 4 or greater, destroy this Aura.
 *
 * - The lock is Arrest's three statics: attack, block and activation locks scoped to the host
 *   (no mana-ability carve-out, so `PreventActivatedAbilities` stays on all abilities).
 * - "The end step" has no possessive — every end step, so `Triggers.anyPlayer.beginningOf(END)`.
 *   The power check is an intervening "if" (Domestication's shape): tested as the step begins and
 *   again on resolution, against the host's projected power.
 */
val ArachnusWeb = card("Arachnus Web") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block, and its activated abilities can't be activated.\n" +
        "At the beginning of the end step, if enchanted creature's power is 4 or greater, destroy this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = PreventActivatedAbilities(
            filter = GameObjectFilter.Permanent.attachedToBySource(),
        )
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.propertyOf(EffectTarget.EnchantedCreature, EntityNumericProperty.Power),
            ComparisonOperator.GTE,
            4
        )
        effect = Effects.Destroy(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e4900b0-f934-42d9-92fb-0bb16d2e8bb1.jpg?1783941063"
        ruling("2017-03-14", "Arachnus Web's triggered ability checks at the beginning of each end step, not just yours.")
        ruling(
            "2017-03-14",
            "If the enchanted creature's power isn't 4 or greater when the end step begins, the last ability won't trigger at all."
        )
        ruling(
            "2017-03-14",
            "If Arachnus Web's last ability triggers, but the enchanted creature's power is reduced to 3 or less before " +
                "the ability resolves, the ability will have no effect. Arachnus Web won't be destroyed."
        )
        ruling(
            "2017-03-14",
            "If Arachnus Web enters the battlefield attached to an attacking or blocking creature (due to Arachnus " +
                "Spinner's ability, for example), that creature will continue to attack or block."
        )
    }
}
