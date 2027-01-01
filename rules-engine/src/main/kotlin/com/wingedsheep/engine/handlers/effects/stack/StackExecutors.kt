package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ExecutorModule
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.stack.SpellCounterer
import com.wingedsheep.engine.registry.CardRegistry

/**
 * Module providing all stack-related effect executors.
 */
class StackExecutors(
    private val zones: ZoneTransitionService,
    private val amountEvaluator: DynamicAmountEvaluator,
    private val cardRegistry: CardRegistry,
    private val counterer: SpellCounterer,
    private val targetFinder: TargetFinder,
    private val executeEffect: (GameState, Effect, EffectContext) -> EffectResult
) : ExecutorModule {
    override fun executors(): List<EffectExecutor<*>> = listOf(
        CounterEffectExecutor(amountEvaluator, cardRegistry, counterer, executeEffect),
        ExileTargetSpellExecutor(counterer, amountEvaluator),
        ResumeDelayedSpellExecutor(cardRegistry),
        ExileSpellsOnStackExecutor(counterer),
        CounterAllOnStackExecutor(counterer, zones.predicateEvaluator),
        WardCounterEffectExecutor(zones, cardRegistry, counterer),
        ChangeSpellTargetExecutor(targetFinder = targetFinder),
        ChangeTargetExecutor(targetFinder = targetFinder),
        StormCopyEffectExecutor(targetFinder = targetFinder),
        CopyTargetSpellExecutor(dynamicAmountEvaluator = amountEvaluator, targetFinder = targetFinder),
        CopyEachTargetSpellExecutor(targetFinder = targetFinder),
        CopyForOtherPossibleTargetsExecutor(targetFinder = targetFinder, predicateEvaluator = zones.predicateEvaluator),
        CopyTargetTriggeredAbilityExecutor(targetFinder = targetFinder),
        CopyTargetSpellOrAbilityExecutor(dynamicAmountEvaluator = amountEvaluator, targetFinder = targetFinder),
        CopyNextSpellCastExecutor(),
        CopyEachSpellCastExecutor(),
        GrantNextSpellRiderExecutor(),
        MakeSpellUncounterableExecutor(),
        GrantNextSpellResolveDestinationExecutor(),
        GrantNextSpellAffinityExecutor(),
        GrantNextSpellKeywordExecutor(),
        GrantAlternativeCastThisTurnExecutor(),
        GrantOneSpellAnyManaTypeExecutor(),
        ModifySpellCostsExecutor(amountEvaluator),
        ReselectTargetRandomlyExecutor(targetFinder = targetFinder),
        ChangeTriggeringObjectTargetsExecutor(targetFinder = targetFinder),
        GrantKeywordToSpellExecutor(),
        ChangeSpellXExecutor(),
        MarkSpellExileWithCountersExecutor(),
        MarkSpellExileOnResolveExecutor(),
        EncodeOnCreatureExecutor(),
        ReturnSpellToOwnersHandExecutor(cardRegistry),
        ReturnSpellOrPermanentToOwnersHandExecutor(zones, cardRegistry, targetFinder = targetFinder)
    )
}
