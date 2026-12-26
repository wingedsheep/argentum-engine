package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.RemoveCountersEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * "When this Aura enters, put six +1/+1 counters on enchanted creature. At the beginning of your
 * upkeep, … remove a +1/+1 counter from it" (Shape of the Wiitigo): the removal takes back, a little
 * at a time, what the Aura itself gave. It is how the gift fades, never an answer to the host, so
 * the readers see the script [without] it. Read on its own, the drain made the Aura repeatable
 * removal and left the enchant slot torn between help and harm.
 *
 * Only a removal smaller than the entry's gift of the same counter counts: an attachment that takes
 * counters it never gave, or at least as many as it gave, keeps its harmful reading.
 */
internal object HostCounterFade {

    private val HOSTS = setOf<EffectTarget>(
        EffectTarget.EnchantedCreature, EffectTarget.EnchantedPermanent, EffectTarget.EquippedCreature,
    )

    /** [script] with every such removal taken out of its triggered abilities; [script] itself when it has none. */
    fun without(script: CardScript): CardScript {
        val given = givenOnEntry(script)
        if (given.isEmpty()) return script
        val triggers = script.triggeredAbilities.map { trigger ->
            val effect = strip(trigger.effect, given)
            if (effect === trigger.effect) trigger else trigger.copy(effect = effect)
        }
        return if (triggers == script.triggeredAbilities) script else script.copy(triggeredAbilities = triggers)
    }

    private fun givenOnEntry(script: CardScript): Map<CounterType, Int> = script.triggeredAbilities
        .filter {
            it.binding == TriggerBinding.SELF && (it.trigger as? EventPattern.ZoneChangeEvent)?.to == Zone.BATTLEFIELD
        }
        .flatMap { EffectWalker.leaves(it.effect) }
        .filterIsInstance<AddCountersEffect>()
        .filter { it.target in HOSTS && TargetPolarityAnalyzer.counterPolarity(it.counterType) == TargetPolarity.BENEFICIAL }
        .groupBy({ it.counterType }, { it.count })
        .mapValues { (_, counts) -> counts.sum() }

    private fun strip(effect: Effect, given: Map<CounterType, Int>): Effect = when {
        fades(effect, given) -> NOTHING
        effect is CompositeEffect -> {
            val parts = effect.effects.map { strip(it, given) }
            if (parts.indices.all { parts[it] === effect.effects[it] }) effect else effect.copy(effects = parts)
        }
        effect is GatedEffect -> {
            val then = strip(effect.then, given)
            val otherwise = effect.otherwise?.let { strip(it, given) }
            if (then === effect.then && otherwise === effect.otherwise) effect
            else effect.copy(then = then, otherwise = otherwise.takeUnless { it === NOTHING })
        }
        else -> effect
    }

    private fun fades(effect: Effect, given: Map<CounterType, Int>): Boolean =
        effect is RemoveCountersEffect && effect.target in HOSTS &&
            (effect.count as? DynamicAmount.Fixed)?.let { it.amount < (given[effect.counterType] ?: 0) } == true

    private val NOTHING: Effect = CompositeEffect(emptyList())
}
