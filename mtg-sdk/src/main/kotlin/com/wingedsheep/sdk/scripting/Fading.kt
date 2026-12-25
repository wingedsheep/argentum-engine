package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.RemoveCountersEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Fading N (CR 702.32a) as pure data: "This permanent enters with N fade counters on it" and "At
 * the beginning of your upkeep, remove a fade counter from this permanent. If you can't, sacrifice
 * the permanent."
 *
 * Supplied by the engine from the keyword, like [Vanishing]. The difference is the end: losing the
 * last counter does nothing, and the upkeep that finds none left sacrifices it.
 */
object Fading {

    private val hasFadeCounter = EntityMatches(
        EffectTarget.Self,
        GameObjectFilter.Any.copy(statePredicates = listOf(StatePredicate.HasCounter(CounterType.FADE))),
    )

    /** The upkeep trigger. [instance] tells apart the abilities of a permanent with fading twice. */
    fun upkeepCountdown(instance: Int = 0): TriggeredAbility = TriggeredAbility(
        id = AbilityId(if (instance == 0) "fading_countdown" else "fading_countdown_$instance"),
        trigger = EventPattern.StepEvent(Step.UPKEEP, Player.You),
        binding = TriggerBinding.SELF,
        activeZones = setOf(Zone.BATTLEFIELD),
        effect = GatedEffect(
            gate = Gate.WhenCondition(hasFadeCounter),
            then = RemoveCountersEffect(CounterType.FADE, DynamicAmount.Fixed(1), EffectTarget.Self),
            otherwise = SacrificeTargetEffect(EffectTarget.Self),
        ),
        descriptionOverride = "At the beginning of your upkeep, remove a fade counter from this permanent. " +
            "If you can't, sacrifice the permanent.",
    )

    /** How many times [cardDef] prints fading. */
    fun printedInstances(cardDef: CardDefinition): Int = printed(cardDef).size

    /** "This permanent enters with N fade counters on it", or null if [cardDef] has no fading. */
    fun printedEntry(cardDef: CardDefinition): EntersWithCounters? =
        printed(cardDef).sumOf { it.n }.takeIf { it > 0 }
            ?.let { EntersWithCounters(counterType = CounterType.FADE, count = it, selfOnly = true) }

    private fun printed(cardDef: CardDefinition): List<KeywordAbility.Numeric> =
        cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Numeric>().filter { it.keyword == Keyword.FADING }
}
