package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Virulent Wound — Mirrodin Besieged #57
 * {B} · Instant
 *
 * Put a -1/-1 counter on target creature. When that creature dies this turn, its controller gets a
 * poison counter.
 *
 * The Searing Blood shape: the counter, then an entity-scoped delayed `Triggers.self.dies()` bound to
 * the target via `watchedTarget`, `fireOnce` for the printed "When", expiring at end of turn. The
 * delayed trigger exists before state-based actions run, so a 1/1 killed by the counter itself still
 * triggers it. "Its controller" is the dead creature's last-known controller, read through
 * `ControllerOfTriggeringEntity` (the Noxious Assault poison shape).
 */
val VirulentWound = card("Virulent Wound") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Put a -1/-1 counter on target creature. When that creature dies this turn, its " +
        "controller gets a poison counter."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, creature) then
            Effects.CreateDelayedTrigger(
                effect = Effects.AddCounters(CounterType.POISON, 1, EffectTarget.ControllerOfTriggeringEntity),
                trigger = Triggers.self.dies(),
                watchedTarget = creature,
                fireOnce = true,
                expiry = DelayedTriggerExpiry.EndOfTurn,
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Whit Brachna"
        flavorText = "Sadly, the extent of Gerkk's healing knowledge was \"don't pick at it.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7ae09e1a-c257-45e9-88c8-7b1a7a6d714b.jpg?1783941381"
        ruling(
            "2011-06-01",
            "If the creature is not put into a graveyard on the turn Virulent Wound resolves, its " +
                "controller won't get a poison counter."
        )
    }
}
