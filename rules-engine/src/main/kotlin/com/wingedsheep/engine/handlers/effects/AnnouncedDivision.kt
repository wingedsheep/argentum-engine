package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CastTimeCapture
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.DistributeCountersAmongTargetsEffect
import com.wingedsheep.sdk.scripting.effects.DividedDamageEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.PreventDamageEffect
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * A division its controller announces as the spell or ability is put on the stack (CR 601.2d;
 * CR 603.3d for triggered abilities): "N damage divided as you choose among …", "distribute N
 * counters among …" or "prevent the next N damage … to any number of targets, divided as you choose". One reading shared by the activation path (legal actions + validation) and the
 * triggered-ability path, so a sequence like Ajani, Sleeper Agent's −3 ("distribute three +1/+1
 * counters …. They gain vigilance …") announces its division the same way wherever it appears.
 *
 * The announced map rides on the stack object (`damageDistribution`, shared by all three)
 * and reaches the executor as `EffectContext.damageDistribution`.
 */
object AnnouncedDivision {

    /**
     * The effect whose division is announced: the whole effect, the one divided step of a sequence,
     * or the divided payoff of a gate (Kuldotha Flamefiend — its targets are chosen now, so their
     * division is announced now too, whether or not the gate later opens). Null when there is none,
     * or more than one to tell apart — those divide at resolution instead.
     */
    fun of(effect: Effect): Effect? {
        fun divisions(e: Effect): List<Effect> = when (e) {
            is DividedDamageEffect, is DistributeCountersAmongTargetsEffect -> listOf(e)
            is PreventDamageEffect -> if (e.dividedAmongTargets) listOf(e) else emptyList()
            is CompositeEffect -> e.effects.flatMap(::divisions)
            is GatedEffect -> divisions(e.then) + (e.otherwise?.let(::divisions) ?: emptyList())
            else -> emptyList()
        }
        return divisions(effect).singleOrNull()
    }

    /**
     * The division an *activated ability* announces with its activation (CR 601.2d). An "up to"
     * division ([isPartial]) is not one of them: only triggered abilities print it (Lathiel, the
     * Bounteous Dawn), so the activation flow collects exact divisions only and an up-to one on an
     * activation divides at resolution, as a partial [com.wingedsheep.engine.core.DistributeDecision].
     */
    fun ofActivation(effect: Effect): Effect? = of(effect)?.takeUnless(::isPartial)

    /**
     * Whether [division] is "up to" its total (Lathiel, the Bounteous Dawn: "distribute up to that
     * many +1/+1 counters") — the controller may assign less than the whole pool, and announces a
     * division even for a single target, since how many it gets is still a choice.
     */
    fun isPartial(division: Effect): Boolean =
        (division as? DistributeCountersAmongTargetsEffect)?.upTo == true

    /**
     * The division a *spell* announces as it is cast (CR 601.2d): a top-level divided-damage effect,
     * or a counter division anywhere in the spell's sequence (Undercity Upheaval: "distribute X +1/+1
     * counters among any number of target creatures you control … creatures you control gain
     * vigilance"), a divided prevention shield anywhere in it (Remedy), or a divided-damage step scoped to one of the spell's target requirements (Magma
     * Opus). A split that lets a target get nothing (`minPerTarget = 0` — Wicked Slumber's
     * "put a stun counter on either of them" twice) isn't a division: it is made at resolution among
     * the targets still legal then; neither is an "up to" division ([isPartial]), which only triggered
     * abilities print. Null when the spell divides nothing at cast.
     */
    fun ofSpell(spellEffect: Effect?): Effect? = when {
        spellEffect == null -> null
        spellEffect is DividedDamageEffect -> spellEffect
        else -> of(spellEffect)?.takeIf {
            // Divided damage inside a sequence is announced when it is scoped to one of the
            // spell's target requirements (Magma Opus: "… divided as you choose among any number of
            // targets. Tap two target permanents. …"); an unscoped one keeps dividing at resolution.
            (it is DividedDamageEffect && it.among != null) || preventsDamage(it) ||
                (it is DistributeCountersAmongTargetsEffect && it.minPerTarget >= 1 && !it.upTo)
        }
    }

    /**
     * Which of the announced targets [division] divides among: the flat-list slice of the one
     * requirement it is scoped to ([DividedDamageEffect.among]), given how many targets each of
     * [requirements] holds ([groupCounts]) — or every target when it isn't scoped.
     */
    fun <T> dividedTargets(
        division: Effect,
        requirements: List<TargetRequirement>,
        groupCounts: List<Int>,
        targets: List<T>
    ): List<T> {
        val group = groupIndex(division, requirements) ?: return targets
        val start = groupCounts.take(group).sum()
        return targets.drop(start).take(groupCounts.getOrElse(group) { 0 })
    }

    /** The index among [requirements] of the requirement [division] is scoped to; null when it divides among every target. */
    fun groupIndex(division: Effect, requirements: List<TargetRequirement>): Int? =
        among(division)
            ?.let { id -> requirements.indexOfFirst { it.id == id } }
            ?.takeIf { it >= 0 }

    private fun among(division: Effect): String? =
        (division as? DividedDamageEffect)?.among ?: (division as? DistributeCountersAmongTargetsEffect)?.among

    /** The targets [division] divides among, read off [context]: its own requirement's when it is scoped, else every target. */
    fun recipients(division: Effect, context: EffectContext): List<ChosenTarget> = among(division)?.let { id ->
        context.pipeline.namedTargets.filterKeys { it == id || it.startsWith("$id[") }.values.distinct()
    } ?: context.targets

    /**
     * The division to record when [division] has exactly one of [recipients]: there is nothing to
     * ask, but its share is still announced (CR 601.2d: "among one or more targets"), so a [total]
     * that moves before resolution no longer changes it. Null when the player has to be asked, and
     * when the pool is already fixed on the stack object.
     */
    fun soleShare(division: Effect, recipients: List<ChosenTarget>, total: () -> Int): Map<EntityId, Int>? {
        when (pool(division)) {
            null, is DynamicAmount.Fixed, is DynamicAmount.XValue, is DynamicAmount.CapturedAtCast -> return null
            else -> Unit
        }
        if (isPartial(division) || minPerTarget(division) < 1) return null
        val sole = recipients.map { it.toEntityId() }.distinct().singleOrNull() ?: return null
        return mapOf(sole to total())
    }

    /** The amount [division] divides, as written; null for a printed number of damage. */
    private fun pool(division: Effect): DynamicAmount? = when (division) {
        is DividedDamageEffect -> division.dynamicTotal
        is DistributeCountersAmongTargetsEffect -> division.totalCounters
        is PreventDamageEffect -> division.amount
        else -> null
    }

    /**
     * The amount [division] divides, evaluated now — a dynamic total reads [context]'s X.
     *
     * [captures] are the spell's "as you cast this spell" captures (CR 601.2i). The division is
     * announced while the spell is still being cast (CR 601.2d), before those numbers are frozen onto
     * the stack object, so a total that *is* a capture (Undercity Upheaval: "distribute X +1/+1
     * counters …, where X is the number of creature cards in your graveyard as you cast this spell")
     * is read from the capture's own amount instead of the not-yet-recorded value.
     */
    fun total(
        state: GameState,
        division: Effect,
        context: EffectContext,
        amounts: DynamicAmountEvaluator,
        captures: List<CastTimeCapture> = emptyList()
    ): Int {
        fun evaluate(amount: DynamicAmount): Int {
            val captured = (amount as? DynamicAmount.CapturedAtCast)
                ?.let { ref -> captures.firstOrNull { it.captureName == ref.captureName } }
            return amounts.evaluate(state, captured?.value ?: amount, context)
        }
        return when (division) {
            is DividedDamageEffect -> division.dynamicTotal?.let(::evaluate) ?: division.totalDamage
            is DistributeCountersAmongTargetsEffect -> evaluate(division.totalCounters)
            is PreventDamageEffect -> division.amount?.let(::evaluate) ?: 0
            else -> error("Not a divided effect: ${division::class.simpleName}")
        }.coerceAtLeast(0)
    }

    /**
     * The "as you cast this spell" captures (CR 601.2i) the pool of the division [spellEffect]
     * announces at cast is read from — Undercity Upheaval's "x", Monstrous Onslaught's "x". Only a
     * total that *is* a capture counts, exactly the reading [total] makes.
     *
     * A copy of the spell keeps these and only these (see
     * [com.wingedsheep.engine.mechanics.stack.StackPlacement.putSpellCopy]): the division is a decision
     * the copy inherits (CR 707.10), so the pool it divides travels with it, while every other capture
     * describes a cast the copy never had.
     */
    fun poolCaptures(spellEffect: Effect?): Set<String> {
        val division = ofSpell(spellEffect) ?: return emptySet()
        return setOfNotNull((pool(division) as? DynamicAmount.CapturedAtCast)?.captureName)
    }

    /** The least each chosen target may be assigned — 1 for damage and prevention (CR 601.2d), the effect's own floor for counters. */
    fun minPerTarget(division: Effect): Int = when (division) {
        is DistributeCountersAmongTargetsEffect -> division.minPerTarget
        else -> 1
    }

    /** Whether the shares are prevention shields *on* the targets (Angel of Salvation) rather than something dealt to them. */
    fun preventsDamage(division: Effect): Boolean = division is PreventDamageEffect

    /** Whether the shares are damage dealt to the targets. */
    fun dealsDamage(division: Effect): Boolean = division is DividedDamageEffect

    /**
     * Whether a cast among two or more targets must arrive with [division] announced. Damage and
     * prevention must; a counter pool may read an {X} that can't be priced before it is chosen, and
     * then divides at resolution.
     */
    fun mustBeAnnouncedAtCast(division: Effect): Boolean = division is DividedDamageEffect || preventsDamage(division)

    /**
     * What is being divided, as the player reads it: null for damage (the client's default), the
     * printed counter name for counters ("+1/+1 counter"), "damage prevention" for a divided shield.
     */
    fun unit(division: Effect): String? = when (division) {
        is DistributeCountersAmongTargetsEffect -> "${division.counterType.printed} counter"
        is PreventDamageEffect -> PREVENTION_UNIT
        else -> null
    }

    /** The question put to the player who divides [total] among [targetCount] targets. */
    fun prompt(division: Effect, total: Int, targetCount: Int): String {
        val among = if (targetCount == 1) "1 target" else "$targetCount targets"
        val unit = unit(division)
        return when {
            unit == null -> "Divide $total damage among $among"
            preventsDamage(division) -> "Divide $total $unit among $among"
            else -> "Distribute ${if (isPartial(division)) "up to " else ""}$total $unit${if (total != 1) "s" else ""} among $among"
        }
    }

    /** The [unit] of a divided prevention shield; the client words and colours it as protection. */
    const val PREVENTION_UNIT = "damage prevention"
}
