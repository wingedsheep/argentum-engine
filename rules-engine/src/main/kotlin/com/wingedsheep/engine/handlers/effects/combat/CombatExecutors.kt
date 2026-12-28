package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ExecutorModule

/**
 * Module providing all combat-related effect executors.
 */
class CombatExecutors(
    private val amountEvaluator: DynamicAmountEvaluator,
    private val cardRegistry: com.wingedsheep.engine.registry.CardRegistry
) : ExecutorModule {
    override fun executors(): List<EffectExecutor<*>> = listOf(
        RandomizedBlockerPilesExecutor(),
        RestrictBlockingToSameSectorExecutor(),
        MustBeBlockedExecutor(),
        ProvokeExecutor(),
        ForceBlockExecutor(),
        PreventDamageExecutor(amountEvaluator),
        PreventNextDamageLeavingAmountExecutor(amountEvaluator),
        GrantCantBeBlockedExceptByColorExecutor(predicateEvaluator = amountEvaluator.predicates),
        GrantCantBeBlockedExceptByExecutor(),
        GrantCantBeBlockedExceptByCollectionExecutor(),
        TauntExecutor(),
        ProhibitTargetingExecutor(),
        CantAttackGroupExecutor(amountEvaluator),
        MustAttackGroupExecutor(amountEvaluator),
        MustBlockGroupExecutor(amountEvaluator),
        AttacksWithoutTappingGroupExecutor(amountEvaluator),
        CantBlockGroupExecutor(amountEvaluator),
        CantBeBlockedGroupExecutor(amountEvaluator),
        CantAttackExecutor(),
        CantBlockExecutor(),
        RemoveFromCombatExecutor(),
        ReselectAttackDefenderExecutor(),
        BecomeBlockingExecutor(),
        BecomeBlockedExecutor(),
        SwapBlockingAssignmentsExecutor(cardRegistry, predicateEvaluator = amountEvaluator.predicates),
        OpponentGuessesTopCardKindExecutor(),
        PlayerGuessesConditionExecutor(),
        MarkMustAttackExecutor(),
        MarkMustBlockExecutor(),
        GoadExecutor(),
        CanAttackDespiteDefenderThisTurnExecutor(),
        RedirectNextDamageExecutor(amountEvaluator),
        RedirectDamageFromChosenSourceExecutor(amountEvaluator),
        RedirectCombatDamageToControllerExecutor(),
        GrantAttackBlockTaxPerCreatureTypeExecutor(),
        GrantKeywordToAttackersBlockedByExecutor(),
        SuspectExecutor(),
        RemoveSuspectedExecutor()
    )
}
