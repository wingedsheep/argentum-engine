package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rage Forger — Morningtide #97
 * {2}{R} · Creature — Elemental Shaman · 2/2
 *
 * When this creature enters, put a +1/+1 counter on each other Shaman creature you control.
 * Whenever a creature you control with a +1/+1 counter on it attacks, you may have that creature
 * deal 1 damage to target player or planeswalker.
 *
 * The ETB is Thalia's Lieutenant's "each other" fan-out ([Effects.ForEachInGroup] with
 * `excludeSelf`). The attack trigger is Byrke's `withCounter` attacker filter; the target is
 * chosen when the trigger goes on the stack and the "you may" is asked on resolution. The damage
 * comes from the attacking creature itself (`damageSource = TriggeringEntity`), not from Rage
 * Forger.
 */
val RageForger = card("Rage Forger") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Shaman"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, put a +1/+1 counter on each other Shaman creature you control.\n" +
        "Whenever a creature you control with a +1/+1 counter on it attacks, you may have that creature " +
        "deal 1 damage to target player or planeswalker."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(
                GameObjectFilter.Creature.withSubtype(Subtype.SHAMAN).youControl(),
                excludeSelf = true,
            ),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity),
        )
        description = "When this creature enters, put a +1/+1 counter on each other Shaman creature you control."
    }

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Creature.youControl().withCounter(CounterType.PLUS_ONE_PLUS_ONE)
        ).attacks()
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.May(
            Effects.DealDamage(1, victim, damageSource = EffectTarget.TriggeringEntity)
        )
        description = "Whenever a creature you control with a +1/+1 counter on it attacks, you may have " +
            "that creature deal 1 damage to target player or planeswalker."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Dominick Domingo"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe140361-93b2-4382-b85e-8c263d2f446e.jpg?1783942785"
    }
}
