package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.scripting.CounterRemovalAmount
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter
import com.wingedsheep.sdk.scripting.RedirectDamage
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.events.AmountFilter
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Reads a standing damage-prevention shield over its controller's side: "if a source an opponent
 * controls would deal damage to you, prevent 1 of that damage" (Protection of the Hekma), "prevent
 * all damage that would be dealt to you and permanents you control by sources with the chosen name"
 * (Gideon's Intervention).
 *
 * Read by whom the damage would land on, never by card name: every recipient the shield covers must
 * be its controller or a permanent they control. A prevention that also (or only) covers the
 * opponent's side — Fog-shaped "prevent all combat damage", "prevent damage to creatures your
 * opponents control" — shields them as much as us, and is not read as ours. A creature's shield
 * over itself alone ("prevent all damage that would be dealt to this creature") is part of its body,
 * which the combat simulation already sees, and is left out.
 *
 * A redirect onto the shield's own body is the same shield: "all damage that would be dealt to you
 * and other permanents you control is dealt to this creature instead" (Palisade Giant, Ancient
 * Adamantoise, Martyrs of Korlis) keeps the damage off us and our other permanents, soaked by a
 * high-toughness body. So is one onto the permanent it is attached to — Pariah's "all damage that
 * would be dealt to you is dealt to enchanted creature instead", Pariah's Shield's "equipped
 * creature": the host soaks it, ours or (an Aura on an opponent's creature) theirs. A redirect
 * elsewhere (Harsh Judgment's "to that spell's controller") is not.
 *
 * So is an "instead" whose whole rest is counters on the shield itself — Force Bubble's "if damage
 * would be dealt to you, put that many depletion counters on this enchantment instead": the
 * enchantment soaks the damage. A rest that costs us something else (sacrificing permanents, losing
 * life) is a trade, not a shield.
 */
internal object DamageShields {
    /** Where a [RedirectDamage] shield sends the damage: its own body, or the permanent it is attached to. */
    private val SOAKERS = setOf(EffectTarget.Self, EffectTarget.EnchantedCreature, EffectTarget.EquippedCreature)

    fun reads(replacement: ReplacementEffect): Boolean {
        val pattern = when (replacement) {
            is PreventDamage -> replacement.appliesTo
            is RedirectDamage -> if (replacement.redirectTo in SOAKERS) replacement.appliesTo else return false
            is ReplaceDamageWith -> if (soaksIntoItself(replacement)) replacement.appliesTo else return false
            else -> return false
        }
        val event = pattern as? EventPattern.DamageEvent ?: return false
        return oursOnly(event.recipient)
    }

    /**
     * A creature's standing "prevent all" over damage to itself alone, from any source — "if combat
     * damage would be dealt to this creature, prevent that damage" (Gloom Surgeon), "if damage would
     * be dealt to this creature, prevent that damage" (Phyrexian Vindicator). Kept out of [reads]
     * (the combat simulation already sees it), but it makes the body nearly unkillable in combat, so
     * the draft heuristic prices it: [SELF_COMBAT_SHIELD_VALUE] against combat damage only,
     * [SELF_SHIELD_VALUE] against all damage, 0 when it isn't such a shield. A partial, gated or
     * source-limited prevention is not.
     *
     * One that spends a single counter per damage event — "prevent that damage. Remove a +1/+1
     * counter from this creature" (Phantom Wurm) — is the same shield with a clock on it,
     * [COUNTER_SHIELD_VALUE]. One that spends as many counters as the damage (Magma Pummeler) is
     * only the toughness those counters already give.
     */
    fun selfShieldValue(replacement: ReplacementEffect): Double {
        if (replacement is PreventDamageByRemovingCounter) {
            val event = replacement.appliesTo as? EventPattern.DamageEvent ?: return 0.0
            val everyDamage = event.recipient == Recipient.Self && event.source == GameObjectFilter.Any &&
                event.amount == AmountFilter.Any && event.damageType is DamageType.Any
            return if (everyDamage && replacement.removalAmount == CounterRemovalAmount.One) COUNTER_SHIELD_VALUE else 0.0
        }
        val prevent = replacement as? PreventDamage ?: return 0.0
        if (prevent.amount != null || prevent.half || prevent.allBut != null || prevent.restrictions.isNotEmpty()) return 0.0
        val event = prevent.appliesTo as? EventPattern.DamageEvent ?: return 0.0
        if (event.recipient != Recipient.Self || event.source != GameObjectFilter.Any ||
            event.amount != AmountFilter.Any) return 0.0
        return when (event.damageType) {
            is DamageType.Combat -> SELF_COMBAT_SHIELD_VALUE
            is DamageType.Any -> SELF_SHIELD_VALUE
            else -> 0.0
        }
    }

    private fun soaksIntoItself(replacement: ReplaceDamageWith): Boolean =
        EffectWalker.leaves(replacement.replacementEffect).toList().let { leaves ->
            leaves.isNotEmpty() && leaves.all {
                (it is AddCountersEffect && it.target == EffectTarget.Self) ||
                    (it is AddDynamicCountersEffect && it.target == EffectTarget.Self)
            }
        }

    /** Never dies in combat and kills what it blocks over time — about a strong keyword's worth. */
    private const val SELF_COMBAT_SHIELD_VALUE = 0.6

    /** Survives several fights, shrinking each time. */
    private const val COUNTER_SHIELD_VALUE = 0.5

    /** Also proof against burn: only destroy/exile effects and -X/-X answer it. */
    private const val SELF_SHIELD_VALUE = 0.8

    private fun oursOnly(recipient: Recipient): Boolean = when (recipient) {
        is Recipient.Player -> recipient.player == Player.You
        is Recipient.Object -> recipient.filter.controllerPredicate == ControllerPredicate.ControlledByYou
        is Recipient.AnyOf -> recipient.options.all(::oursOnly)
        Recipient.AnotherPlayer -> false
    }
}
