package com.wingedsheep.engine.handlers.effects.permanent

import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ExecutorModule
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GainAllActivatedAbilitiesOfExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantActivatedAbilityExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantActivatedAbilityToGroupExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantEmbalmExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantEscapeExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantFlashbackExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantHarmonizeExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantKeywordExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantReplacementEffectExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantStaticAbilityExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantStateTriggeredAbilityExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantToEnchantedCreatureTypeGroupExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantTriggeredAbilityExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.IncrementAbilityResolutionCountExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.MarkEnduringReturnExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.LevelUpClassExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.RemoveAllAbilitiesExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.RemoveKeywordExecutor
import com.wingedsheep.engine.handlers.effects.permanent.attachments.AttachEquipmentExecutor
import com.wingedsheep.engine.handlers.effects.permanent.attachments.AttachTargetEquipmentToCreatureExecutor
import com.wingedsheep.engine.handlers.effects.permanent.attachments.AttachToChosenHostExecutor
import com.wingedsheep.engine.handlers.effects.permanent.attachments.UnattachEquipmentExecutor
import com.wingedsheep.engine.handlers.effects.permanent.attachments.BecomeAuraExecutor
import com.wingedsheep.engine.handlers.effects.permanent.attachments.EnchantPutOntoBattlefieldExecutor
import com.wingedsheep.engine.handlers.effects.permanent.attachments.GrantExileOnLeaveExecutor
import com.wingedsheep.engine.handlers.effects.permanent.control.ExchangeControlExecutor
import com.wingedsheep.engine.handlers.effects.permanent.control.GainControlByActivePlayerExecutor
import com.wingedsheep.engine.handlers.effects.permanent.control.GainControlByRankExecutor
import com.wingedsheep.engine.handlers.effects.permanent.control.GainControlExecutor
import com.wingedsheep.engine.handlers.effects.permanent.control.GiveControlToTargetPlayerExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.AddCountersExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.AddCountersToCollectionExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.AddDynamicCountersExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.PutSameCountersExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.MoveCountersEachKindMissingExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.MoveCountersExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.MoveChosenCountersToTargetExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.DistributeCountersAmongFilteredExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.DistributeCountersAmongTargetsExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.DoubleCountersExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.GrantCounterPlacementModifierExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.DistributeCountersFromSelfExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.ProliferateExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.RemoveAllCountersExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.RemoveAllCountersOfTypeExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.RemoveAnyNumberOfCountersExecutor
import com.wingedsheep.engine.handlers.effects.permanent.counters.RemoveCountersExecutor
import com.wingedsheep.engine.handlers.effects.permanent.protection.ChooseColorThenExecutor
import com.wingedsheep.engine.handlers.effects.permanent.protection.GrantCantBeBlockedByChosenColorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.protection.GrantHexproofFromChosenColorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.protection.GrantProtectionFromChosenColorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.protection.GrantKeywordVariantsSharedByGroupExecutor
import com.wingedsheep.engine.handlers.effects.permanent.protection.GrantProtectionFromChosenCardTypeExecutor
import com.wingedsheep.engine.handlers.effects.permanent.protection.GrantProtectionFromColorlessOrChosenColorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.stats.ModifyStatsExecutor
import com.wingedsheep.engine.handlers.effects.permanent.stats.SwitchPowerToughnessExecutor
import com.wingedsheep.engine.handlers.effects.permanent.stats.SetBaseStatsExecutor
import com.wingedsheep.engine.handlers.effects.permanent.phasing.PerformPhasingExecutor
import com.wingedsheep.engine.handlers.effects.permanent.phasing.PhaseOutExecutor
import com.wingedsheep.engine.handlers.effects.permanent.phasing.PhaseOutUntilLeavesExecutor
import com.wingedsheep.engine.handlers.effects.permanent.phasing.PhaseInLinkedToSourceExecutor
import com.wingedsheep.engine.handlers.effects.permanent.tapping.TapUntapCollectionExecutor
import com.wingedsheep.engine.handlers.effects.permanent.room.LockDoorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.room.UnlockDoorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.tapping.EnterTappedExecutor
import com.wingedsheep.engine.handlers.effects.permanent.tapping.TapUntapExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.AddCardTypeExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.AddColorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.AddCreatureTypeExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.AddSubtypeExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.AnimateLandExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeChosenManaColorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeArtifactExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeCreatureExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeCreatureTypeExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomePreparedExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.UnprepareExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeSaddledExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeCrewedExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeMonstrousExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeRenownedExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.EmitKeywordCostPaidEventExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeSolvedExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ChangeCreatureTypeTextExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ChangeWordInTextExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ChooseColorForTargetExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.LoseAllCreatureTypesExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.MassAnimateExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ChangeColorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ChangeColorToChosenExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ChangeGroupColorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.BecomeCopyOfLinkedExileExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ExchangeTextBoxesExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.EachPermanentBecomesCopyOfTargetExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.SetCreatureSubtypesExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.SetGroupCreatureSubtypesExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.SetLandTypeExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ExileAndReturnTransformedExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.MeldEffectExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ReturnSelfFromExileTransformedExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.ReturnSelfFromZoneTransformedExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.TransformEffectExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.FlipEffectExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.TurnFaceDownExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.TurnFaceUpExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.RevealFaceDownPermanentExecutor
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.core.EffectResult

/**
 * Module providing all permanent-related effect executors.
 *
 * Executors are organized into topical subpackages by concern:
 *  - `counters/` — counter placement and removal
 *  - `control/` — control-changing effects
 *  - `types/` — card type, creature type, color changes
 *  - `attachments/` — equipment / aura attachment bookkeeping
 *  - `stats/` — power/toughness modification
 *  - `abilities/` — granting/removing abilities and keywords
 *  - `tapping/` — tap/untap state changes
 *  - `protection/` — color protection
 */
class PermanentExecutors(
    /**
     * The registry's re-entrant entry point, so ExploreEffectExecutor / ConniveEffectExecutor can
     * re-issue their action as a Composite(prefixEffect, action) when a ModifyKeywordAction
     * replacement (CR 614) applies, and so the connive pipeline itself can be run.
     */
    private val recursion: (GameState, Effect, EffectContext) -> EffectResult,
    private val zones: ZoneTransitionService,
    private val decisionHandler: DecisionHandler = DecisionHandler(),
    private val amountEvaluator: DynamicAmountEvaluator,
    private val cardRegistry: CardRegistry
) : ExecutorModule {
    private val staticAbilityHandler = StaticAbilityHandler(cardRegistry)

    override fun executors(): List<EffectExecutor<*>> = listOf(
        PutStickerExecutor(recursion, amountEvaluator),
        // counters
        com.wingedsheep.engine.handlers.effects.permanent.counters.AddCountersWithLimitExecutor(amountEvaluator),
        AddCountersExecutor(predicateEvaluator = zones.predicateEvaluator),
        com.wingedsheep.engine.handlers.effects.permanent.counters.AdaptExecutor(predicateEvaluator = zones.predicateEvaluator),
        com.wingedsheep.engine.handlers.effects.permanent.counters.AdaptAsThoughNoCountersExecutor(),
        AddDynamicCountersExecutor(amountEvaluator = amountEvaluator),
        com.wingedsheep.engine.handlers.effects.permanent.counters.AddCountersUpToExecutor(amountEvaluator = amountEvaluator),
        com.wingedsheep.engine.handlers.effects.permanent.counters.AddCountersOfChosenKindExecutor(predicateEvaluator = zones.predicateEvaluator),
        com.wingedsheep.engine.handlers.effects.permanent.counters.RemoveCountersOfIteratedKindExecutor(amountEvaluator = amountEvaluator),
        PutSameCountersExecutor(predicateEvaluator = zones.predicateEvaluator),
        AddCountersToCollectionExecutor(amountEvaluator = amountEvaluator),
        DoubleCountersExecutor(predicateEvaluator = zones.predicateEvaluator),
        GrantCounterPlacementModifierExecutor(),
        RemoveCountersExecutor(amountEvaluator = amountEvaluator),
        RemoveAnyNumberOfCountersExecutor(amountEvaluator = amountEvaluator),
        com.wingedsheep.engine.handlers.effects.permanent.counters.PayCountersExecutor(),
        com.wingedsheep.engine.handlers.effects.permanent.counters.RemoveCountersFromAmongExecutor(amountEvaluator.predicates),
        com.wingedsheep.engine.handlers.effects.permanent.counters.PayExactCountersExecutor(amountEvaluator),
        com.wingedsheep.engine.handlers.effects.permanent.counters.ConvertCountersToTokensExecutor(),
        MoveCountersEachKindMissingExecutor(predicateEvaluator = zones.predicateEvaluator),
        MoveCountersExecutor(amountEvaluator = amountEvaluator),
        com.wingedsheep.engine.handlers.effects.permanent.counters.MoveAllCountersExecutor(predicateEvaluator = zones.predicateEvaluator),
        MoveChosenCountersToTargetExecutor(predicates = zones.predicateEvaluator, recursion = recursion),
        RemoveAllCountersExecutor(),
        RemoveAllCountersOfTypeExecutor(),
        DistributeCountersFromSelfExecutor(),
        DistributeCountersAmongTargetsExecutor(amountEvaluator = amountEvaluator),
        DistributeCountersAmongFilteredExecutor(amountEvaluator = amountEvaluator),
        ProliferateExecutor(predicateEvaluator = zones.predicateEvaluator),
        com.wingedsheep.engine.handlers.effects.permanent.counters.EmitKeywordCounterEventExecutor(predicateEvaluator = zones.predicateEvaluator),
        // control
        ExchangeControlExecutor(),
        GainControlExecutor(),
        GainControlByActivePlayerExecutor(),
        GainControlByRankExecutor(recursion),
        GiveControlToTargetPlayerExecutor(),
        // types
        AddCardTypeExecutor(),
        AddColorExecutor(),
        AddCreatureTypeExecutor(),
        AddSubtypeExecutor(),
        SetLandTypeExecutor(),
        AnimateLandExecutor(),
        BecomeArtifactExecutor(),
        BecomeChosenManaColorExecutor(),
        BecomeCreatureExecutor(amountEvaluator = amountEvaluator),
        BecomeSaddledExecutor(),
        BecomeCrewedExecutor(),
        BecomeRenownedExecutor(),
        EmitKeywordCostPaidEventExecutor(),
        BecomeMonstrousExecutor(amountEvaluator),
        BecomeSolvedExecutor(),
        BecomePreparedExecutor(cardRegistry),
        UnprepareExecutor(),
        BecomeCreatureTypeExecutor(),
        ChangeCreatureTypeTextExecutor(decisionHandler),
        ChangeWordInTextExecutor(decisionHandler),
        ChooseColorForTargetExecutor(decisionHandler),
        ChangeColorExecutor(),
        ChangeColorToChosenExecutor(),
        ChangeGroupColorExecutor(predicateEvaluator = zones.predicateEvaluator),
        EachPermanentBecomesCopyOfTargetExecutor(predicateEvaluator = zones.predicateEvaluator, cardRegistry = cardRegistry),
        BecomeCopyOfLinkedExileExecutor(cardRegistry),
        ExchangeTextBoxesExecutor(cardRegistry),
        LoseAllCreatureTypesExecutor(),
        MassAnimateExecutor(predicateEvaluator = zones.predicateEvaluator),
        SetCreatureSubtypesExecutor(),
        SetGroupCreatureSubtypesExecutor(predicateEvaluator = zones.predicateEvaluator),
        TransformEffectExecutor(zones, cardRegistry),
        FlipEffectExecutor(cardRegistry),
        ReturnSelfFromExileTransformedExecutor(zones, cardRegistry),
        ReturnSelfFromZoneTransformedExecutor(zones, cardRegistry),
        ExileAndReturnTransformedExecutor(zones, cardRegistry),
        MeldEffectExecutor(zones, cardRegistry),
        TurnFaceDownExecutor(cardRegistry),
        TurnFaceUpExecutor(cardRegistry),
        RevealFaceDownPermanentExecutor(),
        // attachments
        AttachEquipmentExecutor(zones.predicateEvaluator, cardRegistry),
        AttachTargetEquipmentToCreatureExecutor(zones.predicateEvaluator, cardRegistry),
        AttachToChosenHostExecutor(zones.predicateEvaluator, cardRegistry),
        EnchantPutOntoBattlefieldExecutor(zones.predicateEvaluator, cardRegistry),
        BecomeAuraExecutor(zones.predicateEvaluator, cardRegistry),
        UnattachEquipmentExecutor(),
        GrantExileOnLeaveExecutor(),
        // stats
        ModifyStatsExecutor(amountEvaluator),
        SetBaseStatsExecutor(amountEvaluator),
        SwitchPowerToughnessExecutor(),
        // abilities
        GrantActivatedAbilityExecutor(),
        GainAllActivatedAbilitiesOfExecutor(cardRegistry),
        GrantActivatedAbilityToGroupExecutor(predicateEvaluator = zones.predicateEvaluator),
        GrantEmbalmExecutor(),
        GrantFlashbackExecutor(),
        GrantEscapeExecutor(cardRegistry),
        GrantHarmonizeExecutor(),
        GrantKeywordExecutor(),
        GrantStaticAbilityExecutor(),
        GrantReplacementEffectExecutor(cardRegistry, amountEvaluator),
        RemoveKeywordExecutor(),
        GrantToEnchantedCreatureTypeGroupExecutor(),
        GrantStateTriggeredAbilityExecutor(),
        GrantTriggeredAbilityExecutor(),
        RemoveAllAbilitiesExecutor(),
        LevelUpClassExecutor(staticAbilityHandler),
        IncrementAbilityResolutionCountExecutor(),
        MarkEnduringReturnExecutor(),
        ExploreEffectExecutor(zones, recursion),
        EmitExploredEventExecutor(),
        // connive (CR 701.50) — same shape as explore: the executor consults
        // ModifyKeywordAction replacements and delegates the pipeline through [recursion]
        ConniveEffectExecutor(recursion, predicateEvaluator = zones.predicateEvaluator),
        EmitConnivedEventExecutor(),
        // tapping
        TapUntapExecutor(),
        EnterTappedExecutor(predicateEvaluator = zones.predicateEvaluator),
        TapUntapCollectionExecutor(),
        // rooms / doors
        UnlockDoorExecutor(staticAbilityHandler),
        LockDoorExecutor(staticAbilityHandler),
        // soulbond
        PairWithSourceExecutor(),
        // planeswalkers
        AllowLoyaltyActivationsThisTurnExecutor(),
        // phasing
        PerformPhasingExecutor(cardRegistry, zones.predicateEvaluator),
        PhaseOutExecutor(),
        PhaseOutUntilLeavesExecutor(),
        PhaseInLinkedToSourceExecutor(cardRegistry, zones.predicateEvaluator),
        // protection
        ChooseColorThenExecutor(decisionHandler),
        GrantHexproofFromChosenColorExecutor(),
        GrantProtectionFromChosenColorExecutor(),
        GrantKeywordVariantsSharedByGroupExecutor(predicateEvaluator = zones.predicateEvaluator),
        GrantProtectionFromChosenCardTypeExecutor(),
        GrantProtectionFromColorlessOrChosenColorExecutor(),
        GrantCantBeBlockedByChosenColorExecutor()
    )
}
