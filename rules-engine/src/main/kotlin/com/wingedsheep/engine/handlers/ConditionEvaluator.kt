package com.wingedsheep.engine.handlers

import com.wingedsheep.engine.handlers.ConditionEvaluationContext.Projection
import com.wingedsheep.engine.handlers.ConditionEvaluationContext.Resolution
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.lastKnownRead
import com.wingedsheep.engine.handlers.effects.linkedexile.LinkedExileLookup
import com.wingedsheep.engine.state.CastSpellRecord
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.WasCastComponent
import com.wingedsheep.engine.state.components.stack.castFromZoneOf
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredViaAbilityComponent
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.state.components.battlefield.chosenPlayer
import com.wingedsheep.engine.state.components.battlefield.playerModes
import com.wingedsheep.engine.state.components.battlefield.CastRecordComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureType
import com.wingedsheep.engine.state.components.battlefield.chosenLandType
import com.wingedsheep.engine.state.components.battlefield.chosenModeId
import com.wingedsheep.engine.state.components.battlefield.wasKickedChoice
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.combat.PlayerAttackedThisTurnComponent
import com.wingedsheep.engine.state.components.combat.PlayerAttackersThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.identity.RingBearerComponent
import com.wingedsheep.engine.state.components.player.CombatPhaseEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.InAdditionalEndStepComponent
import com.wingedsheep.engine.state.components.player.UpkeepStepEndedThisTurnComponent
import com.wingedsheep.engine.state.components.player.LandDropsComponent
import com.wingedsheep.engine.state.components.player.PlayerTurnsTakenComponent
import com.wingedsheep.engine.state.components.player.CombatDamageReceivedThisTurnComponent
import com.wingedsheep.engine.state.components.player.WasDealtCombatDamageThisTurnComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.conditions.APlayerControlsMostOfSubtype
import com.wingedsheep.sdk.scripting.conditions.IsDay
import com.wingedsheep.sdk.scripting.conditions.IsNight
import com.wingedsheep.sdk.scripting.conditions.PermanentEnteredFaceDownThisTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerActivatedExhaustAbilitiesThisTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerAttackedPlayer
import com.wingedsheep.sdk.scripting.conditions.PlayerDrewCardsThisTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerPlayedLandThisTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerTurnedPermanentFaceUpThisTurn
import com.wingedsheep.sdk.scripting.conditions.PutCounterKindOnCreatureThisTurn
import com.wingedsheep.sdk.scripting.conditions.CounterPutOnPermanentYouControlledThisTurn
import com.wingedsheep.sdk.scripting.conditions.TriggeringEntityWas
import com.wingedsheep.sdk.scripting.conditions.TriggeringSpellCastWithoutPayingMana
import com.wingedsheep.sdk.scripting.conditions.TriggeringSpellManaSpentAtLeast
import com.wingedsheep.sdk.scripting.conditions.YouWonTheClash
import com.wingedsheep.sdk.scripting.conditions.YouControlMostOfChosenType
import com.wingedsheep.sdk.scripting.conditions.AllConditions
import com.wingedsheep.sdk.scripting.conditions.AnyCondition
import com.wingedsheep.sdk.scripting.conditions.ExiledAsCostHadSubtype
import com.wingedsheep.sdk.scripting.conditions.ThisAbilityActivatedThisTurnAtLeast
import com.wingedsheep.sdk.scripting.conditions.AnyPlayerDealtCombatDamageThisTurnAtLeast
import com.wingedsheep.sdk.scripting.conditions.Compare
import com.wingedsheep.sdk.scripting.conditions.NumberMatches
import com.wingedsheep.sdk.scripting.conditions.NumberProperty
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.SourceIsBlockingOrBlockedBySubtype
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.conditions.IsInPhase
import com.wingedsheep.sdk.scripting.conditions.IsInStep
import com.wingedsheep.sdk.scripting.conditions.IsFirstCombatPhaseOfTurn
import com.wingedsheep.sdk.scripting.conditions.IsExtraTurn
import com.wingedsheep.sdk.scripting.conditions.IsFirstEndStepOfTurn
import com.wingedsheep.sdk.scripting.conditions.IsFirstUpkeepStepOfTurn
import com.wingedsheep.sdk.scripting.conditions.IsNotYourTurn
import com.wingedsheep.sdk.scripting.conditions.IsOpponentsTurn
import com.wingedsheep.sdk.scripting.conditions.IsPlayersTurn
import com.wingedsheep.sdk.scripting.conditions.IsYourTurn
import com.wingedsheep.sdk.scripting.conditions.NotCondition
import com.wingedsheep.sdk.scripting.conditions.OpponentSpellOnStack
import com.wingedsheep.sdk.scripting.conditions.ControllerTurnsTakenAtMost
import com.wingedsheep.sdk.scripting.conditions.SourceCastForImpending
import com.wingedsheep.sdk.scripting.conditions.SourceReturnedAsEnchantment
import com.wingedsheep.sdk.scripting.conditions.SourceIsModified
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs
import com.wingedsheep.sdk.scripting.conditions.CastChoiceMade
import com.wingedsheep.sdk.scripting.conditions.CastChoiceIs
import com.wingedsheep.engine.state.components.battlefield.CastForImpendingComponent
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.conditions.WasCast
import com.wingedsheep.sdk.scripting.conditions.SourceInZone
import com.wingedsheep.sdk.scripting.conditions.YouSacrificedPermanentThisWay
import com.wingedsheep.sdk.scripting.conditions.AnotherPermanentWithSameNameAsTarget
import com.wingedsheep.sdk.scripting.conditions.TargetMarkedDamageExceedsToughness
import com.wingedsheep.sdk.scripting.conditions.TargetIsPlayer
import com.wingedsheep.sdk.scripting.conditions.TargetIsCreatureCard
import com.wingedsheep.sdk.scripting.conditions.TargetIsSpellOnStack
import com.wingedsheep.sdk.scripting.conditions.TargetIsTapped
import com.wingedsheep.sdk.scripting.conditions.TargetIsSource
import com.wingedsheep.sdk.scripting.conditions.TargetSharesMostCommonColor
import com.wingedsheep.sdk.scripting.conditions.ColorIsMostCommon
import com.wingedsheep.engine.mechanics.ManaValues
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.sdk.scripting.conditions.TriggeringEntityEnteredOrWasCastFrom
import com.wingedsheep.sdk.scripting.conditions.TriggeringEntityWasExploitedBySource
import com.wingedsheep.sdk.scripting.conditions.TriggeringEntityHadCounters
import com.wingedsheep.sdk.scripting.conditions.TriggeringEntityHadMinusOneMinusOneCounter
import com.wingedsheep.sdk.scripting.conditions.TriggeringEntityWasHistoric
import com.wingedsheep.sdk.scripting.conditions.TriggeringEntityWasCast
import com.wingedsheep.sdk.scripting.conditions.TriggeringEntityWasNotPutByThisSource
import com.wingedsheep.sdk.scripting.conditions.TriggeringSpellHasSingleTarget
import com.wingedsheep.sdk.scripting.conditions.CollectionContainsMatch
import com.wingedsheep.sdk.scripting.conditions.CollectionSharesCardType
import com.wingedsheep.sdk.scripting.conditions.IsFirstSpellPaidWithTreasureManaCastThisTurn
import com.wingedsheep.sdk.scripting.conditions.ManaSpentToCastIncludes
import com.wingedsheep.sdk.scripting.conditions.NoManaSpentToCast
import com.wingedsheep.sdk.scripting.conditions.AnyEnteredOrWasCastFrom
import com.wingedsheep.sdk.scripting.conditions.NoManaSpentToCastEntered
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.conditions.BlightWasPaid
import com.wingedsheep.sdk.scripting.conditions.SneakCostWasPaid
import com.wingedsheep.sdk.scripting.conditions.WebSlungCostWasPaid
import com.wingedsheep.sdk.scripting.conditions.MayhemCostWasPaid
import com.wingedsheep.sdk.scripting.conditions.Escaped
import com.wingedsheep.sdk.scripting.conditions.WaterbendWasPaid
import com.wingedsheep.sdk.scripting.conditions.SourceIsRingBearer
import com.wingedsheep.sdk.scripting.conditions.YouChoseOtherCreatureAsRingBearer
import com.wingedsheep.sdk.scripting.conditions.PlayerAttackedWithCreaturesThisTurn
import com.wingedsheep.sdk.scripting.conditions.PermanentLeftBattlefieldThisTurn
import com.wingedsheep.sdk.scripting.conditions.PermanentTypeEnteredBattlefieldThisTurn
import com.wingedsheep.sdk.scripting.conditions.PermanentPutIntoZoneFromBattlefieldThisTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerCastSpellsThisTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerCommittedCrimeThisTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerHasCitysBlessing
import com.wingedsheep.sdk.scripting.conditions.PlayerHasDesignation
import com.wingedsheep.sdk.scripting.conditions.PlayerHasEnduringStory
import com.wingedsheep.sdk.scripting.conditions.PlayerHasMost
import com.wingedsheep.sdk.scripting.conditions.PlayerIs
import com.wingedsheep.sdk.scripting.conditions.RingHasTemptedPlayerAtLeast
import com.wingedsheep.sdk.scripting.conditions.CreatureDiedThisTurnCondition
import com.wingedsheep.sdk.scripting.conditions.ControlledCreatureDiedThisTurnCondition
import com.wingedsheep.sdk.scripting.conditions.CreatureDiedThisTurnMatching
import com.wingedsheep.engine.state.components.player.CreatureDeathsThisTurnComponent
import com.wingedsheep.sdk.scripting.conditions.SourcePlottedOnPriorTurn
import com.wingedsheep.sdk.scripting.conditions.SourceForetoldOnPriorTurn
import com.wingedsheep.sdk.scripting.conditions.YouDiscardedThisCardThisTurn
import com.wingedsheep.engine.handlers.triggers.CreatureDiedThisTurnConditionEvaluator
import com.wingedsheep.engine.state.components.identity.PlottedComponent
import com.wingedsheep.engine.state.components.identity.ForetoldComponent
import com.wingedsheep.sdk.scripting.conditions.YouWereAttackedThisStep
import com.wingedsheep.sdk.scripting.conditions.VoidCondition
import com.wingedsheep.engine.mechanics.citysblessing.CitysBlessingService
import com.wingedsheep.engine.mechanics.enduringstory.EnduringStoryService
import com.wingedsheep.engine.state.components.player.TheRingComponent

/**
 * How far along a count-shaped condition is: [current] things counted against the [required] many
 * it wants, related by [operator] ("three or more sources dealt damage" is `GTE 3`, "no cards in
 * hand" is `LTE 0`).
 *
 * Produced by [ConditionEvaluator.countProgress] for the client's progress badges. [met] is the
 * same comparison the condition itself performs, so "0/3" is grey and "3/3" is green for the same
 * reason the trigger does or doesn't go on the stack.
 */
data class CountProgress(
    val current: Int,
    val required: Int,
    val operator: ComparisonOperator
) {
    val met: Boolean get() = compareAmounts(current, operator, required)
}

/** The one place [ComparisonOperator] is turned into an actual comparison. */
internal fun compareAmounts(left: Int, operator: ComparisonOperator, right: Int): Boolean =
    when (operator) {
        ComparisonOperator.LT -> left < right
        ComparisonOperator.LTE -> left <= right
        ComparisonOperator.EQ -> left == right
        ComparisonOperator.NEQ -> left != right
        ComparisonOperator.GT -> left > right
        ComparisonOperator.GTE -> left >= right
    }

/**
 * The cast-choice slots a spell still on the stack answers from the alternative cost it was cast
 * for (`SpellOnStackComponent.alternativeCost`) — its own resolving rider reads them before any
 * permanent carries the stamped bag. A copy inherits the original's alternative cost (CR 707.10).
 */
private val ALTERNATIVE_COST_SLOTS: Map<ChoiceSlot, AlternativeCostType> = mapOf(
    ChoiceSlot.SELF_ALTERNATIVE_COST_PAID to AlternativeCostType.SELF_ALTERNATIVE,
    ChoiceSlot.SURGE_CAST to AlternativeCostType.SURGE,
    ChoiceSlot.PROWL_CAST to AlternativeCostType.PROWL,
    ChoiceSlot.SELF_ZONE_COST_PAID to AlternativeCostType.SELF_ZONE,
)

/**
 * Evaluates conditions from the SDK against the game state.
 *
 * [defaultProjection] is forwarded to this evaluator's [DynamicAmountEvaluator] for battlefield
 * reads when a caller doesn't thread a projection. Resolution-time callers leave the default
 * (the canonical lazy [GameState.projectedState]). A mid-projection caller — the
 * [com.wingedsheep.engine.mechanics.layers.EffectApplicator] evaluating a source condition while
 * the projection is still being computed — must swap in a non-reentrant projection, otherwise an
 * aggregate `Compare` (e.g. "while you control N+ creatures") re-enters the lazy `projectedState`
 * initializer and recurses until the stack overflows.
 */
class ConditionEvaluator(
    /** The predicate evaluator this one is built over — see [PredicateEvaluator.conditions]. */
    val predicates: PredicateEvaluator,
    defaultProjection: (GameState) -> ProjectedState = { it.projectedState }
) {

    /** The dynamic-amount evaluator over this condition evaluator. */
    val amounts = DynamicAmountEvaluator(this, defaultProjection)

    /**
     * Evaluate a condition at resolution time, when a full [EffectContext] is available.
     * Uses [projected] when supplied, otherwise the state's cached projection.
     * Thin wrapper over the dual-mode [evaluate] below.
     */
    fun evaluate(
        state: GameState,
        condition: Condition,
        context: EffectContext,
        projected: ProjectedState? = null,
    ): Boolean = evaluate(state, condition, Resolution(context, projected))

    /**
     * The count-shaped reading of [condition] — how many things it counts right now against how
     * many it needs — or `null` when the condition isn't count-shaped ("it's your turn", "this
     * permanent is attacking", a composite; a caller that wants the parts of a composite splits it
     * itself).
     *
     * This is display vocabulary: it feeds the client's "2/4" progress badge, so a player can see
     * how close an intervening-if — a Case's "to solve" line above all — is to being satisfied. It
     * deliberately reuses the same counting code the boolean [evaluate] runs on, so a badge can
     * never claim progress the trigger itself disagrees with.
     */
    fun countProgress(
        state: GameState,
        condition: Condition,
        context: EffectContext
    ): CountProgress? {
        val ctx = Resolution(context)
        return when (condition) {
            is Compare -> CountProgress(
                current = amounts.evaluate(state, condition.left, context),
                required = amounts.evaluate(state, condition.right, context),
                operator = condition.operator
            )

            is PlayerCastSpellsThisTurn -> CountProgress(
                current = countCastSpellsThisTurnCtx(state, condition, ctx, cap = Int.MAX_VALUE),
                required = condition.atLeast,
                operator = ComparisonOperator.GTE
            )

            is PlayerAttackedWithCreaturesThisTurn -> CountProgress(
                current = countAttackedWithCreaturesCtx(state, condition, ctx, cap = Int.MAX_VALUE),
                required = condition.atLeast,
                operator = ComparisonOperator.GTE
            )

            // "There are no suspected Skeletons you control" reads as a count against zero rather
            // than a bare unmet flag, which is what makes Case of the Stashed Skeleton's progress
            // legible: 1/0 while one is still suspected, 0/0 once it isn't.
            is Exists -> CountProgress(
                current = countExistsCtx(state, condition, ctx, cap = Int.MAX_VALUE),
                required = if (condition.negate) 0 else 1,
                operator = if (condition.negate) ComparisonOperator.LTE else ComparisonOperator.GTE
            )

            // Not a count, so there is nothing to show. A new condition that counts toward a
            // threshold belongs above, reusing the counting code its boolean branch runs.
            is APlayerControlsMostOfSubtype,
            is AllConditions,
            is AnotherPermanentWithSameNameAsTarget,
            is AnyCondition,
            is AnyEnteredOrWasCastFrom,
            is AnyPlayerDealtCombatDamageThisTurnAtLeast,
            BlightWasPaid,
            is CastChoiceIs,
            is CastChoiceMade,
            is CollectionContainsMatch,
            is CollectionSharesCardType,
            is ColorIsMostCommon,
            ControlledCreatureDiedThisTurnCondition,
            is ControllerTurnsTakenAtMost,
            CreatureDiedThisTurnCondition,
            is CreatureDiedThisTurnMatching,
            is EntityMatches,
            is ExiledAsCostHadSubtype,
            IsDay,
            is com.wingedsheep.sdk.scripting.conditions.BeforeFirstCombatStepThisTurn,
            com.wingedsheep.sdk.scripting.conditions.AfterCombatThisTurn,
            IsFirstCombatPhaseOfTurn,
            IsExtraTurn,
            IsFirstEndStepOfTurn,
            IsFirstUpkeepStepOfTurn,
            IsFirstSpellPaidWithTreasureManaCastThisTurn,
            is IsInPhase,
            is IsInStep,
            IsNight,
            IsNotYourTurn,
            IsOpponentsTurn,
            is com.wingedsheep.sdk.scripting.conditions.CouldCastSorcery,
            is IsPlayersTurn,
            IsYourTurn,
            is ManaSpentToCastIncludes,
            MayhemCostWasPaid,
            Escaped,
            NoManaSpentToCast,
            NoManaSpentToCastEntered,
            is NotCondition,
            is NumberMatches,
            OpponentSpellOnStack,
            is PermanentEnteredFaceDownThisTurn,
            is PermanentLeftBattlefieldThisTurn,
            is PermanentTypeEnteredBattlefieldThisTurn,
            is PermanentPutIntoZoneFromBattlefieldThisTurn,
            is com.wingedsheep.sdk.scripting.conditions.PermanentDestroyedThisTurn,
            is com.wingedsheep.sdk.scripting.conditions.SpellCounteredThisTurn,
            is PlayerActivatedExhaustAbilitiesThisTurn,
            is PlayerAttackedPlayer,
            is com.wingedsheep.sdk.scripting.conditions.PlayerCanGainLife,
            is PlayerCommittedCrimeThisTurn,
            is PlayerDrewCardsThisTurn,
            is PlayerHasCitysBlessing,
            is PlayerHasDesignation,
            is PlayerHasEnduringStory,
            is PlayerHasMost,
            is PlayerPlayedLandThisTurn,
            is PlayerTurnedPermanentFaceUpThisTurn,
            is PutCounterKindOnCreatureThisTurn,
            is CounterPutOnPermanentYouControlledThisTurn,
            is com.wingedsheep.sdk.scripting.conditions.CounterRemovedFromPermanentYouControlledThisTurn,
            is com.wingedsheep.sdk.scripting.conditions.PermanentWithCounterPutIntoGraveyardThisTurn,
            is RingHasTemptedPlayerAtLeast,
            SneakCostWasPaid,
            SourceCastForImpending,
            is SourceChosenModeIs,
            SourceForetoldOnPriorTurn,
            is SourceInZone,
            is SourceIsBlockingOrBlockedBySubtype,
            SourceIsModified,
            is com.wingedsheep.sdk.scripting.conditions.SourceDealtDamageToPlayer,
            is com.wingedsheep.sdk.scripting.conditions.SourceAttackedPlayer,
            SourceIsRingBearer,
            SourcePlottedOnPriorTurn,
            SourceReturnedAsEnchantment,
            is TargetIsCreatureCard,
            is TargetIsPlayer,
            is TargetIsSource,
            is TargetIsSpellOnStack,
            is TargetIsTapped,
            is TargetMarkedDamageExceedsToughness,
            is TargetSharesMostCommonColor,
            is ThisAbilityActivatedThisTurnAtLeast,
            is TriggeringEntityEnteredOrWasCastFrom,
            TriggeringEntityWasExploitedBySource,
            TriggeringEntityHadCounters,
            TriggeringEntityHadMinusOneMinusOneCounter,
            is TriggeringEntityWas,
            is TriggeringEntityWasCast,
            TriggeringEntityWasHistoric,
            TriggeringEntityWasNotPutByThisSource,
            is PlayerIs,
            TriggeringSpellCastWithoutPayingMana,
            TriggeringSpellHasSingleTarget,
            com.wingedsheep.sdk.scripting.conditions.TriggeringCardPlayedWithSourcePermission,
            is TriggeringSpellManaSpentAtLeast,
            VoidCondition,
            is WasCast,
            WasKicked,
            WaterbendWasPaid,
            WebSlungCostWasPaid,
            YouChoseOtherCreatureAsRingBearer,
            is YouControlMostOfChosenType,
            YouDiscardedThisCardThisTurn,
            YouSacrificedPermanentThisWay,
            YouWereAttackedThisStep,
            is com.wingedsheep.sdk.scripting.conditions.TriggeringAttackersAttackedPlayer,
            YouWonTheClash -> null
        }
    }

    /**
     * Evaluate a condition in either resolution or projection mode.
     *
     * Conditions that need resolution-time facts (targets, triggering entity, cast-from
     * zone, kicker state, etc.) return `false` in projection mode — a static-ability gate
     * never sees those facts.
     */
    internal fun evaluate(
        state: GameState,
        condition: Condition,
        ctx: ConditionEvaluationContext
    ): Boolean {
        // Helper: dispatch a resolution-only branch, returning false when running under projection.
        fun ifResolution(fn: (EffectContext) -> Boolean): Boolean =
            (ctx as? Resolution)?.let { fn(it.effectContext) } ?: false

        return when (condition) {
            // ============================================================
            // Dual-mode primitives (work in both resolution and projection)
            // ============================================================
            is Compare -> evaluateCompareCtx(state, condition, ctx)
            is NumberMatches -> evaluateNumberMatchesCtx(state, condition, ctx)
            is Exists -> evaluateExistsCtx(state, condition, ctx)

            // Pure zone-membership lookup, so it reads the same in both modes.
            is SourceInZone -> evaluateSourceInZone(state, condition, ctx)

            // "If you cast it" / "as long as it was cast" (The Tarrasque): a resolving spell knows
            // its cast zone; a permanent carries the cast-origin marker stamped as it resolved, so
            // a static gate reads the same answer under projection.
            is WasCast -> castOriginMatches(
                state, sourceCastOrigin(state, ctx), condition.zone, condition.caster, condition.zoneOwner, ctx
            )

            // CR 805 — "your turn" is the active team's turn for every member of that team.
            is IsYourTurn -> ctx.controllerId?.let { state.isActiveTurnFor(it) } ?: false
            is IsNotYourTurn -> ctx.controllerId?.let { !state.isActiveTurnFor(it) } ?: false
            // CR 307.5 — "any time you could cast a sorcery": a main phase of your (team's) turn with
            // an empty stack. Priority is implied by whoever is asking (the player casting).
            is com.wingedsheep.sdk.scripting.conditions.CouldCastSorcery -> ctx.controllerId?.let {
                state.step.isMainPhase && state.stack.isEmpty() && state.isActiveTurnFor(it)
            } ?: false
            // "An opponent's turn" — the active player is an opponent, so a teammate's turn is not one.
            is IsOpponentsTurn -> ctx.controllerId?.let { cid ->
                state.activePlayerId?.let { state.isOpponentOf(it, cid) }
            } ?: false
            // The Player-parametric turn check (Scytheclaw Raptor via TriggeringPlayer). Resolves the
            // referenced player, then asks whether it's their active turn (CR 805 team-aware).
            is IsPlayersTurn ->
                anyInScope(state, condition.player, ctx) { state.isActiveTurnFor(it) }

            // Existential over all players: does some single player's combat-damage-received running
            // total reach the threshold? Board-derived (reads a per-player accumulator), so it works
            // identically at resolution and under projection. Not the summing TurnTracking path.
            is AnyPlayerDealtCombatDamageThisTurnAtLeast -> state.turnOrder.any { playerId ->
                (state.getEntity(playerId)?.get<CombatDamageReceivedThisTurnComponent>()?.amount ?: 0) >= condition.amount
            }

            // Board-derived (current step + active player), so it works identically at resolution
            // and under projection — used as a ConditionalStaticAbility gate (Zurgo's end step).
            is IsInStep -> {
                val cid = ctx.controllerId
                val notYourTurn = cid == null || !state.isActiveTurnFor(cid)
                if (condition.yoursOnly && notYourTurn) false
                else state.step in condition.steps
            }

            // The turn began as an extra turn (CR 500.7). Board-derived — a turn-scoped game flag —
            // so it reads the same at resolution and under projection.
            is IsExtraTurn -> state.isExtraTurn

            // True while we're in the turn's *natural* end step — i.e. an end step the active player
            // hasn't yet marked as an inserted extra (AddAdditionalEndStepsEffect). Board-derived, so
            // it reads the same at resolution and under projection. The loop guard for Y'shtola Rhul.
            is IsFirstEndStepOfTurn -> {
                state.step == Step.END &&
                    state.activePlayerId?.let {
                        state.getEntity(it)?.has<InAdditionalEndStepComponent>()
                    } != true
            }

            // True in an upkeep step while no upkeep step has ended yet this turn — the natural one, not
            // an extra one added after it (Paradox Haze) or after a later phase (Obeka). Board-derived.
            is IsFirstUpkeepStepOfTurn -> {
                state.step == Step.UPKEEP &&
                    state.activePlayerId?.let {
                        state.getEntity(it)?.has<UpkeepStepEndedThisTurnComponent>()
                    } != true
            }

            // Before the given step of the turn's *first* combat (Master Warcraft's and Rapid Fire's
            // rulings): the step order puts every earlier step of the turn below it, and once any
            // combat phase has ended (CombatPhaseEndedThisTurnComponent) the first combat is past
            // that step — whether that combat was natural or inserted.
            is com.wingedsheep.sdk.scripting.conditions.BeforeFirstCombatStepThisTurn -> {
                state.step.ordinal < condition.step.ordinal && !combatPhaseEndedThisTurn(state)
            }

            // "After combat" (Glyph of Reincarnation): a combat phase has ended this turn and we're
            // not inside one — so a main phase between two combats counts, the end of combat step
            // (still part of combat) doesn't, and a turn whose combat was skipped never gets there.
            is com.wingedsheep.sdk.scripting.conditions.AfterCombatThisTurn -> {
                state.phase != Phase.COMBAT && combatPhaseEndedThisTurn(state)
            }

            // True during the turn's first combat phase — no combat phase has ended yet this turn.
            // An inserted combat phase that comes before the natural one (Grim Reaper's Sprint cast
            // precombat) is the first. Board-derived, so it reads the same at resolution and under
            // projection. The loop guard for the "additional combat phase" riders (Balthier and Fran,
            // Genji Glove, Raph & Leo).
            is IsFirstCombatPhaseOfTurn -> {
                state.phase == Phase.COMBAT && !combatPhaseEndedThisTurn(state)
            }

            // Reads the controller's PlayerTurnsTakenComponent (incremented in
            // TurnManager.startTurn). Returns false when there's no controller
            // (e.g. some projection-time evaluations) — the unless-branch then
            // falls through, which matches "enters tapped" for the default case.
            is ControllerTurnsTakenAtMost -> {
                val controllerId = ctx.controllerId
                val taken = controllerId?.let {
                    state.getEntity(it)?.get<PlayerTurnsTakenComponent>()?.count
                }
                taken != null && taken <= condition.threshold
            }

            is SourcePlottedOnPriorTurn -> {
                val sourceId = ctx.sourceId
                val plotted = sourceId?.let { state.getEntity(it)?.get<PlottedComponent>() }
                plotted != null && plotted.turnPlotted < state.turnNumber
            }

            is SourceForetoldOnPriorTurn -> {
                val sourceId = ctx.sourceId
                val foretold = sourceId?.let { state.getEntity(it)?.get<ForetoldComponent>() }
                foretold != null && foretold.turnForetold < state.turnNumber
            }

            is YouDiscardedThisCardThisTurn -> {
                // The Mayhem gate (CR 702.187b). A discarded card lives only in its owner's
                // graveyard and entity ids are unique, so "recorded in any player's discard list"
                // is equivalent to "this card's owner discarded it this turn".
                val sourceId = ctx.sourceId
                sourceId != null && state.turnOrder.any { pid ->
                    state.getEntity(pid)
                        ?.get<com.wingedsheep.engine.state.components.player.CardsDiscardedThisTurnComponent>()
                        ?.cardIds?.contains(sourceId) == true
                }
            }

            is SourceCastForImpending -> {
                val sourceId = ctx.sourceId
                sourceId != null && state.getEntity(sourceId)?.has<CastForImpendingComponent>() == true
            }

            is SourceReturnedAsEnchantment -> {
                val sourceId = ctx.sourceId
                sourceId != null &&
                    state.getEntity(sourceId)
                        ?.has<com.wingedsheep.engine.state.components.battlefield.EnduringReturnComponent>() == true
            }

            // The unified "an entity matches a filter" primitive. Dispatches on the entity role:
            // Self / enchanted-or-equipped are dual-mode (resolution + projection); a chosen target
            // or the triggering spell are resolution-only.
            is EntityMatches -> evaluateEntityMatches(state, condition, ctx)

            // CR 701.54e: the source is your Ring-bearer — it carries your Ring-bearer designation
            // and you still control it. The control half reads the projected controller so a
            // control-changing effect correctly ends the designation.
            is SourceIsRingBearer -> {
                val sourceId = ctx.sourceId
                val controllerId = ctx.controllerId
                val bearer = sourceId?.let { state.getEntity(it)?.get<RingBearerComponent>() }
                bearer != null && controllerId != null &&
                    bearer.ownerId == controllerId &&
                    ctx.projectedStateFor(state).getController(sourceId) == controllerId
            }

            // CR 701.54a: intervening-if for "Whenever the Ring tempts you" payoffs that only
            // fire when the player chose someone other than the source. True iff the controller
            // currently has a Ring-bearer AND that bearer isn't the source. Reads the same
            // controller/projected-controller pair as SourceIsRingBearer so a designation that's
            // been suspended by a control change correctly fails to count as "a bearer".
            is YouChoseOtherCreatureAsRingBearer -> evaluateYouChoseOtherCreatureAsRingBearer(state, ctx)

            // Aura-controller-aware modified check (CR 700.4) — distinct enough from the
            // generic StatePredicate.IsModified to warrant its own branch.
            is SourceIsModified -> evaluateSourceIsModifiedCtx(state, ctx)

            // The source's per-recipient damage memory, stamped with the turn of its latest damage
            // (of each kind) to each player; stripped on a zone change, so a returned permanent has
            // no history.
            is com.wingedsheep.sdk.scripting.conditions.SourceDealtDamageToPlayer -> {
                val sourceId = ctx.sourceId
                val damage = sourceId?.let { state.getEntity(it) }
                    ?.get<com.wingedsheep.engine.state.components.battlefield.DealtDamageToThisGameComponent>()
                anyInScope(state, condition.player, ctx) { playerId ->
                    if (condition.creatureName != null) {
                        condition.creatureName in state.getEntity(playerId)
                            ?.get<com.wingedsheep.engine.state.components.player.CombatDamageCreatureNamesComponent>()
                            ?.names.orEmpty()
                    } else damage != null && when {
                        condition.thisTurnOnly -> damage.dealtDamageToOnTurn(playerId, state.turnNumber, condition.damageType)
                        condition.damageType == com.wingedsheep.sdk.scripting.events.DamageType.Combat ->
                            playerId in damage.lastCombatDamageTurnByRecipient
                        condition.damageType == com.wingedsheep.sdk.scripting.events.DamageType.NonCombat ->
                            playerId in damage.lastNoncombatDamageTurnByRecipient
                        else -> playerId in damage.recipientIds
                    }
                }
            }

            // The source's per-turn attack record. On the battlefield it must describe the current
            // object (CR 400.7); off it, the record re-attached as the source left is its last
            // known information (CR 608.2h) and is dropped on any further zone change.
            is com.wingedsheep.sdk.scripting.conditions.SourceAttackedPlayer -> {
                val sourceId = ctx.sourceId
                val record = sourceId?.let { state.getEntity(it) }
                    ?.get<com.wingedsheep.engine.state.components.combat.TimesAttackedThisTurnComponent>()
                val attacked = when {
                    condition.lastCombatOf != null -> {
                        val attacker = resolvePlayer(state, checkNotNull(condition.lastCombatOf), ctx)
                        val ref = sourceId?.let(state::objectRef)
                        attacker?.let { state.getEntity(it) }
                            ?.get<com.wingedsheep.engine.state.components.combat.LastCombatAttacksComponent>()
                            ?.directAttacks?.filter { it.first == ref }?.map { it.second }?.toSet().orEmpty()
                    }
                    sourceId == null || record == null -> emptySet()
                    sourceId in state.getBattlefield() ->
                        record.attackedPlayersFor(state.turnNumber, state.objectRef(sourceId))
                    record.turnNumber == state.turnNumber -> record.attackedPlayerIds
                    else -> emptySet()
                }
                anyInScope(state, condition.player, ctx) { it in attacked }
            }

            is SourceIsBlockingOrBlockedBySubtype -> evaluateSourceIsBlockingOrBlockedBySubtypeCtx(state, condition, ctx)

            // Player-relative trackers (resolve [Player] against the current context).
            is PlayerAttackedWithCreaturesThisTurn -> evaluateAttackedWithCreaturesCtx(state, condition, ctx)
            is com.wingedsheep.sdk.scripting.conditions.PlayerAttackedPlayer ->
                evaluateAttackedPlayerThisTurnCtx(state, condition, ctx)
            is PlayerCastSpellsThisTurn -> evaluateCastSpellsThisTurnCtx(state, condition, ctx)
            is com.wingedsheep.sdk.scripting.conditions.PlayerDrewCardsThisTurn -> {
                condition.atLeast <= 0 || anyInScope(state, condition.player, ctx) {
                    val drawn = state.getEntity(it)
                        ?.get<com.wingedsheep.engine.state.components.player.CardsDrawnThisTurnComponent>()
                        ?.count ?: 0
                    drawn >= condition.atLeast
                }
            }
            is com.wingedsheep.sdk.scripting.conditions.PlayerActivatedExhaustAbilitiesThisTurn -> {
                condition.atLeast <= 0 || anyInScope(state, condition.player, ctx) {
                    val activated = state.getEntity(it)
                        ?.get<com.wingedsheep.engine.state.components.player.ExhaustAbilitiesActivatedThisTurnComponent>()
                        ?.count ?: 0
                    activated >= condition.atLeast
                }
            }
            is PlayerCommittedCrimeThisTurn ->
                anyInScope(state, condition.player, ctx) { it in state.playersWhoCommittedCrimeThisTurn }
            is com.wingedsheep.sdk.scripting.conditions.PlayerPlayedLandThisTurn -> evaluatePlayerPlayedLandThisTurn(state, condition, ctx)
            // "you've put one or more <kind> counters on a creature this turn" — turn history off
            // the placing player, never a board scan: the counters, the creature, and even its
            // creature-ness may all be gone by now and the answer is still yes.
            is com.wingedsheep.sdk.scripting.conditions.PutCounterKindOnCreatureThisTurn -> {
                anyInScope(state, condition.player, ctx) {
                    val record = state.getEntity(it)
                        ?.get<com.wingedsheep.engine.state.components.player.PutCounterOnCreatureThisTurnComponent>()
                    record != null && (condition.counterType == null || condition.counterType in record.kinds)
                }
            }
            // "if a <kind> counter was put on a permanent under your control this turn" — turn
            // history off the recipient's controller, recorded at placement; never a board scan.
            is CounterPutOnPermanentYouControlledThisTurn -> {
                anyInScope(state, condition.player, ctx) {
                    val record = state.getEntity(it)
                        ?.get<com.wingedsheep.engine.state.components.player.CountersPutOnYourPermanentsThisTurnComponent>()
                    record != null && (condition.counterType == null || condition.counterType in record.kinds)
                }
            }
            // "if a <kind> counter was removed from a permanent you controlled this turn" — the
            // removal mirror of the branch above, recorded at the settle boundary (CounterHistory).
            is com.wingedsheep.sdk.scripting.conditions.CounterRemovedFromPermanentYouControlledThisTurn -> {
                anyInScope(state, condition.player, ctx) {
                    val record = state.getEntity(it)
                        ?.get<com.wingedsheep.engine.state.components.player.CountersRemovedFromYourPermanentsThisTurnComponent>()
                    record != null && (condition.counterType == null || condition.counterType in record.kinds)
                }
            }
            // "if a permanent with a <kind> counter on it was put into a graveyard this turn" —
            // game-wide, so every player's last-known-controller record is read.
            is com.wingedsheep.sdk.scripting.conditions.PermanentWithCounterPutIntoGraveyardThisTurn ->
                state.turnOrder.any { playerId ->
                    val record = state.getEntity(playerId)
                        ?.get<com.wingedsheep.engine.state.components.player.PermanentsWithCountersPutIntoGraveyardThisTurnComponent>()
                    record != null && (condition.counterType == null || condition.counterType in record.kinds)
                }
            is com.wingedsheep.sdk.scripting.conditions.PermanentEnteredFaceDownThisTurn -> {
                anyInScope(state, condition.player, ctx) {
                    val count = state.getEntity(it)
                        ?.get<com.wingedsheep.engine.state.components.player.PermanentEnteredFaceDownThisTurnComponent>()
                        ?.count ?: 0
                    count > 0
                }
            }
            is com.wingedsheep.sdk.scripting.conditions.PlayerTurnedPermanentFaceUpThisTurn -> {
                anyInScope(state, condition.player, ctx) {
                    val count = state.getEntity(it)
                        ?.get<com.wingedsheep.engine.state.components.player.TurnedPermanentFaceUpThisTurnComponent>()
                        ?.count ?: 0
                    count > 0
                }
            }
            is PlayerHasCitysBlessing -> evaluateHasCitysBlessingCtx(state, condition, ctx)
            // CR 725.3 / 726.3 — one holder at most; "an opponent" is existential over every opponent.
            is PlayerHasDesignation -> {
                val holder = when (condition.designation) {
                    com.wingedsheep.sdk.core.PlayerDesignation.MONARCH ->
                        if (condition.atTurnStart) state.monarchAtTurnStart else state.monarch
                    com.wingedsheep.sdk.core.PlayerDesignation.INITIATIVE ->
                        if (condition.atTurnStart) state.initiativeAtTurnStart else state.initiative
                }
                if (holder == null) false else when (condition.player) {
                    Player.AnOpponent, Player.EachOpponent -> {
                        val controller = ctx.controllerId
                        controller != null && holder in state.getOpponents(controller)
                    }
                    else -> resolvePlayer(state, condition.player, ctx) == holder
                }
            }
            // Resolution only: the check reads the projected state, so projection can't ask it.
            is com.wingedsheep.sdk.scripting.conditions.PlayerCanGainLife -> ifResolution {
                playersInScope(state, condition.player, ctx).any {
                    it in state.activePlayers &&
                        !com.wingedsheep.engine.handlers.effects.DamageUtils
                            .isLifeGainPrevented(state, it, prohibitionsOnly = true)
                }
            }
            is PlayerHasEnduringStory -> evaluateHasEnduringStoryCtx(state, condition, ctx)

            is PlayerIs -> {
                val subject = resolvePlayer(state, condition.subject, ctx)
                when (val expected = condition.player) {
                    is Player.InCollection -> ifResolution { context ->
                        subject != null && subject in context.pipeline.storedCollections[expected.collection].orEmpty()
                    }
                    else -> {
                        val expectedId = resolvePlayer(state, expected, ctx)
                        subject != null && expectedId != null &&
                            if (condition.opponentOf) state.areOpponents(subject, expectedId) else subject == expectedId
                    }
                }
            }

            is PlayerHasMost -> anyInScope(state, condition.player, ctx) { evaluatePlayerHasMostCtx(state, condition, it, ctx) }

            is RingHasTemptedPlayerAtLeast -> {
                anyInScope(state, condition.player, ctx) {
                    (state.getEntity(it)?.get<TheRingComponent>()?.temptCount ?: 0) >= condition.times
                }
            }
            is PermanentTypeEnteredBattlefieldThisTurn ->
                evaluatePermanentTypeEnteredBattlefieldThisTurnCtx(state, condition, ctx)
            is PermanentPutIntoZoneFromBattlefieldThisTurn -> anyInScope(state, condition.player, ctx) { playerId ->
                val player = state.getEntity(playerId)
                val types = if (condition.byController) player
                    ?.get<com.wingedsheep.engine.state.components.player.ControlledCardTypesPutIntoGraveyardThisTurnComponent>()
                    ?.types.orEmpty()
                else when (condition.toZone) {
                    Zone.HAND -> player
                        ?.get<com.wingedsheep.engine.state.components.player.CardTypesReturnedToHandFromBattlefieldThisTurnComponent>()
                        ?.types
                    Zone.GRAVEYARD -> player
                        ?.get<com.wingedsheep.engine.state.components.player.CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent>()
                        ?.types
                    else -> null
                }.orEmpty()
                condition.cardType?.let { it in types } ?: types.isNotEmpty()
            }
            is PermanentLeftBattlefieldThisTurn ->
                evaluatePermanentLeftBattlefieldThisTurnCtx(state, condition, ctx)

            // Global facts (no controller/source needed).
            is VoidCondition ->
                state.nonlandPermanentLeftBattlefieldThisTurn || state.spellWarpedThisTurn

            // Day/night designation (CR 731). Global game state read straight off GameState.dayNight;
            // works identically in resolution and projection. Neither designation (null) satisfies
            // neither condition — the game starts neither day nor night (CR 731.1).
            is com.wingedsheep.sdk.scripting.conditions.IsDay ->
                state.dayNight == com.wingedsheep.sdk.core.DayNight.DAY
            is com.wingedsheep.sdk.scripting.conditions.IsNight ->
                state.dayNight == com.wingedsheep.sdk.core.DayNight.NIGHT

            // Subtype-filtered death tracker — matched against each dying creature's last-known
            // subtypes, recorded under its last-known controller. present=true: some dead creature
            // had the subtype; present=false: some dead creature lacked it ("a non-Zombie died").
            // Player.Each reads every player's records; a single player reads only theirs, so one
            // death must meet both the subtype test and the controller scope.
            is com.wingedsheep.sdk.scripting.conditions.PermanentDestroyedThisTurn ->
                evaluatePermanentDestroyedThisTurnCtx(state, condition, ctx)
            is com.wingedsheep.sdk.scripting.conditions.SpellCounteredThisTurn ->
                evaluateSpellCounteredThisTurnCtx(state, condition, ctx)
            is CreatureDiedThisTurnMatching -> evaluateCreatureDiedThisTurnMatching(state, condition, ctx)

            // Board-derived only — no targets/triggering/kicker — so it works identically in
            // resolution and projection (required for the djinn `ConditionalStaticAbility` gate).
            is ColorIsMostCommon -> {
                val color = condition.color ?: ctx.sourceId?.let { state.getEntity(it)?.chosenColor() }
                val projected = ctx.projectedStateFor(state)
                val counted = if (condition.player == Player.Each && condition.filter == GameObjectFilter.Permanent) {
                    state.getBattlefield()
                } else {
                    val controllers = playersInScope(state, condition.player, ctx)
                    val predicateContext = PredicateContext(controllerId = ctx.controllerId ?: ctx.sourceId ?: return false, sourceId = ctx.sourceId)
                    state.getBattlefield().filter { id ->
                        projected.getController(id) in controllers &&
                            predicates.matches(state, projected, id, condition.filter, predicateContext)
                    }
                }
                val leaders = mostCommonColors(state, projected, counted)
                color != null && color.name in leaders && (condition.includeTies || leaders.size == 1)
            }

            // Composites recurse with the same ctx.
            is AllConditions -> condition.conditions.all { evaluate(state, it, ctx) }
            is AnyCondition -> condition.conditions.any { evaluate(state, it, ctx) }
            is NotCondition -> !evaluate(state, condition.condition, ctx)

            // ============================================================
            // Resolution-only conditions — false under projection.
            // ============================================================
            is APlayerControlsMostOfSubtype -> ifResolution { evaluateAPlayerControlsMostOfSubtype(state, condition) }
            is YouControlMostOfChosenType -> ifResolution { evaluateYouControlMostOfChosenType(state, condition, it) }
            is WasKicked -> ifResolution { evaluateWasKicked(state, it) }
            is SneakCostWasPaid -> ifResolution { evaluateSneakCostWasPaid(state, it) }
            is WebSlungCostWasPaid -> ifResolution { evaluateWebSlungCostWasPaid(state, it) }
            is MayhemCostWasPaid -> ifResolution { evaluateMayhemCostWasPaid(state, it) }
            is BlightWasPaid -> ifResolution { it.wasBlightPaid }
            is WaterbendWasPaid -> ifResolution { evaluateWaterbendWasPaid(state, it) }
            is ManaSpentToCastIncludes -> ifResolution { evaluateManaSpentToCastIncludes(state, condition, it) }
            is NoManaSpentToCast -> ifResolution { evaluateNoManaSpentToCast(state, it) }
            is NoManaSpentToCastEntered -> ifResolution { evaluateNoManaSpentToCastEntered(state, it) }
            is AnyEnteredOrWasCastFrom -> ifResolution { evaluateAnyEnteredOrWasCastFrom(state, condition.zone, it) }
            // Escape (CR 702.138b): dual-mode so an "escapes with [ability]" static (CR 702.138d)
            // reads it in projection as well as an enters trigger at resolution. A resolved
            // permanent carries the durable flag; a spell still on the stack answers from the
            // alternative cost it was cast for.
            Escaped -> {
                val source = ctx.sourceId?.let { state.getEntity(it) }
                source != null && (
                    source.get<CastChoicesComponent>()?.chosen?.containsKey(ChoiceSlot.ESCAPED) == true ||
                        source.get<SpellOnStackComponent>()
                            ?.alternativeCost == AlternativeCostType.ESCAPE
                    )
            }
            is SourceChosenModeIs -> {
                // Dual-mode: the chosen mode is stored in the durable cast-choices bag on the
                // source permanent, readable both at resolution (gating triggered abilities) and
                // during projection (gating mode-dependent continuous static abilities, e.g.
                // Frostcliff/Windcrag Sieges' lord and static modes).
                val source = ctx.sourceId?.let(state::getEntity)
                val chooser = condition.player
                if (chooser == null) source?.chosenModeId() == condition.modeId
                else resolvePlayer(state, chooser, ctx)?.let { source?.playerModes()?.get(it) } == condition.modeId
            }
            is CastChoiceMade -> evaluateCastChoiceMade(state, condition, ctx)
            is CastChoiceIs -> evaluateCastChoiceIs(state, condition, ctx)
            is ExiledAsCostHadSubtype -> ifResolution { evaluateExiledAsCostHadSubtype(state, condition, it) }
            is ThisAbilityActivatedThisTurnAtLeast ->
                ifResolution { evaluateThisAbilityActivatedThisTurnAtLeast(state, condition, it) }
            is YouSacrificedPermanentThisWay -> ifResolution { evaluateYouSacrificedPermanentThisWay(it) }
            is TriggeringEntityWasHistoric -> ifResolution { evaluateTriggeringEntityWasHistoric(state, it) }
            is TriggeringEntityWasCast -> ifResolution { evaluateTriggeringEntityWasCast(state, it, condition, ctx) }
            is com.wingedsheep.sdk.scripting.conditions.TriggeringSpellCastWithoutPayingMana ->
                ifResolution { evaluateTriggeringSpellCastWithoutPayingMana(state, it) }
            is com.wingedsheep.sdk.scripting.conditions.TriggeringSpellManaSpentAtLeast ->
                ifResolution { evaluateTriggeringSpellManaSpentAtLeast(state, condition.amount, it) }
            is TriggeringEntityEnteredOrWasCastFrom ->
                ifResolution { evaluateTriggeringEntityEnteredOrWasCastFrom(state, condition.zone, it) }
            is TriggeringEntityHadMinusOneMinusOneCounter ->
                ifResolution { (it.triggerContext?.minusOneMinusOneCounterCount ?: 0) > 0 }
            is TriggeringEntityWasExploitedBySource -> ifResolution {
                it.sourceId != null && it.sourceId == it.triggerContext?.exploiterId
            }
            is TriggeringEntityHadCounters ->
                ifResolution { (it.triggerContext?.totalCounterCount ?: 0) > 0 }
            // "If it was …" against the departure-time type line the trigger carries (CR 603.10),
            // not the card's graveyard characteristics.
            is TriggeringEntityWas ->
                ifResolution { ctx ->
                    val snapshot = ctx.triggerContext?.lastKnownTypeLineSnapshot() ?: return@ifResolution false
                    predicates.matchesSnapshot(state, snapshot, condition.filter, PredicateContext.fromEffectContext(ctx))
                }
            // CR 701.30d — "if you won" on a "Whenever you clash" trigger. The clash is over by the
            // time the ability resolves, so the outcome travels as trigger context; a null (this
            // trigger was not fired by a clash) reads as "did not win".
            is com.wingedsheep.sdk.scripting.conditions.YouWonTheClash ->
                ifResolution { it.triggerContext?.clashWon == true }
            is TriggeringEntityWasNotPutByThisSource ->
                ifResolution { evaluateTriggeringEntityWasNotPutByThisSource(state, it) }
            is com.wingedsheep.sdk.scripting.conditions.TriggeringCardPlayedWithSourcePermission -> ifResolution { context ->
                context.triggeringEntityId != null && context.sourceId?.let { state.getEntity(it) }
                    ?.get<com.wingedsheep.engine.state.components.battlefield.CastFromTopOfLibraryUsesThisTurnComponent>()
                    ?.lastPlayed == context.triggeringEntityId
            }
            is TriggeringSpellHasSingleTarget -> ifResolution { evaluateTriggeringSpellHasSingleTarget(state, it) }
            is TargetIsPlayer -> ifResolution { evaluateTargetIsPlayer(condition, it) }
            is TargetIsCreatureCard -> ifResolution { evaluateTargetIsCreatureCard(state, condition, it) }
            is TargetIsSpellOnStack -> ifResolution { evaluateTargetIsSpellOnStack(condition, it) }
            is TargetIsTapped -> ifResolution { evaluateTargetIsTapped(state, condition, it) }
            is TargetIsSource -> ifResolution { evaluateTargetIsSource(condition, it) }
            is TargetMarkedDamageExceedsToughness ->
                ifResolution { evaluateTargetMarkedDamageExceedsToughness(state, condition, it) }
            is TargetSharesMostCommonColor -> ifResolution { evaluateTargetSharesMostCommonColor(state, condition, it) }
            is AnotherPermanentWithSameNameAsTarget ->
                ifResolution { evaluateAnotherPermanentWithSameNameAsTarget(state, condition, it) }
            is IsInPhase -> ifResolution { evaluateIsInPhase(state, condition, it) }
            is YouWereAttackedThisStep -> ifResolution { evaluateYouWereAttackedThisStep(state, it) }
            // Whom the trigger's counted attackers were declared attacking, frozen as it fired: a
            // player only when chosen directly (CR 508.1b), and removing an attacker in response
            // changes nothing (Firemane Commando's rulings).
            is com.wingedsheep.sdk.scripting.conditions.TriggeringAttackersAttackedPlayer -> {
                ifResolution { effectContext ->
                    anyInScope(state, condition.player, ctx) {
                        effectContext.triggerContext?.capturedAttackerDefenders?.containsValue(it) == true
                    }
                }
            }
            is IsFirstSpellPaidWithTreasureManaCastThisTurn ->
                ifResolution { evaluateFirstSpellPaidWithTreasureMana(state, it) }
            is OpponentSpellOnStack -> ifResolution { evaluateOpponentSpellOnStack(state, it) }
            is CollectionContainsMatch -> ifResolution { evaluateCollectionContainsMatch(state, condition, it) }
            is CollectionSharesCardType -> ifResolution { evaluateCollectionSharesCardType(state, condition, it) }
            is CreatureDiedThisTurnCondition ->
                ifResolution { CreatureDiedThisTurnConditionEvaluator().evaluate(state, condition, it) }
            is ControlledCreatureDiedThisTurnCondition ->
                ifResolution { CreatureDiedThisTurnConditionEvaluator().evaluateControlled(state, it) }
        }
    }

    // Branches of [evaluate], kept out of its body so it stays below HotSpot's 8000-byte limit for JIT
    // compilation (see MethodSizeTest).

    private fun evaluateYouChoseOtherCreatureAsRingBearer(
        state: GameState,
        ctx: ConditionEvaluationContext,
    ): Boolean {
        val sourceId = ctx.sourceId
        val controllerId = ctx.controllerId
        return if (sourceId == null || controllerId == null) {
            false
        } else {
            val bearerId = state.getBattlefield().firstOrNull { id ->
                val bearer = state.getEntity(id)?.get<RingBearerComponent>() ?: return@firstOrNull false
                bearer.ownerId == controllerId &&
                    ctx.projectedStateFor(state).getController(id) == controllerId
            }
            bearerId != null && bearerId != sourceId
        }
    }

    private fun evaluatePlayerPlayedLandThisTurn(
        state: GameState,
        condition: com.wingedsheep.sdk.scripting.conditions.PlayerPlayedLandThisTurn,
        ctx: ConditionEvaluationContext,
    ): Boolean = anyInScope(state, condition.player, ctx) { playerId ->
        val zones = state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.LandsPlayedThisTurnComponent>()
            ?.fromZones.orEmpty()
        when {
            condition.fromZone != null -> zones.any { it == condition.fromZone }
            condition.fromZoneOtherThan != null -> zones.any { it != condition.fromZoneOtherThan }
            else -> zones.isNotEmpty()
        }
    }

    private fun evaluateCreatureDiedThisTurnMatching(
        state: GameState,
        condition: CreatureDiedThisTurnMatching,
        ctx: ConditionEvaluationContext,
    ): Boolean {
        val deaths = playersInScope(state, condition.player, ctx).flatMap { playerId ->
            state.getEntity(playerId)?.get<CreatureDeathsThisTurnComponent>()?.deaths.orEmpty()
        }
        return if (deaths.isEmpty()) false else {
            val predicateContext = when (ctx) {
                is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
                is Projection -> PredicateContext(controllerId = ctx.controllerId ?: ctx.sourceId, sourceId = ctx.sourceId)
            }
            deaths.any { predicates.matchesSnapshot(state, it, condition.filter, predicateContext) }
        }
    }

    private fun evaluateCastChoiceMade(
        state: GameState,
        condition: CastChoiceMade,
        ctx: ConditionEvaluationContext,
    ): Boolean {
        condition.spell?.let { reference ->
            val context = (ctx as? Resolution)?.effectContext ?: return false
            val id = TargetResolutionUtils.resolveEntity(reference, context, state) ?: return false
            val entity = state.getEntity(id) ?: return false
            val spell = entity.get<SpellOnStackComponent>() ?: return false
            // Printed offspring uses KICKED for its own rider, but it isn't a kicker ability.
            if (condition.slot == ChoiceSlot.KICKED) {
                if (spell.stickerKicks > 0) return true
                return spell.declaredCostSlot == ChoiceSlot.KICKED && entity.get<CardComponent>()?.hasKicker == true
            }
            return spell.declaredCostSlot == condition.slot ||
                condition.slot in spell.additionalCostChoices ||
                ALTERNATIVE_COST_SLOTS[condition.slot]?.let { it == spell.alternativeCost } == true
        }
        // Generic "was this choice made" guard over the durable cast-choices bag; works at
        // both resolution and projection. An optional-additional-cost declaration
        // (kicker/bargain) also answers from the context, so a still-on-the-stack spell's
        // own rider ("If this spell was bargained, …") and a cost gate priced before the
        // spell exists both read true — the bag only exists once it resolves.
        val sourceId = ctx.sourceId
        val declaredThisCast = (ctx as? Resolution)?.effectContext?.declaredCostSlot
        val selfCastChoice = (ctx as? Resolution)?.effectContext
            ?.let(::selfCastCostChoices)?.get(condition.slot)
        val branchSnapshot = (ctx as? Resolution)?.effectContext?.triggerContext
            ?.takeIf { it.triggeringEntityId == sourceId }?.selfCastAdditionalCostChoices
        return if (branchSnapshot != null && (condition.slot == ChoiceSlot.ADDITIONAL_COST_BRANCH || condition.slot in branchSnapshot)) {
            condition.slot in branchSnapshot
        } else if (sourceId?.let { state.getEntity(it) }?.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()
            ?.additionalCostChoices?.containsKey(condition.slot) == true) {
            true
        } else if (ALTERNATIVE_COST_SLOTS[condition.slot]?.let { paid ->
                sourceId?.let { state.getEntity(it) }?.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()
                    ?.alternativeCost == paid
            } == true) {
            // A spell still on the stack (its own resolving rider) answers from the
            // alternative cost it was cast for; a copy inherited it (CR 707.10).
            true
        } else if (selfCastChoice != null) {
            selfCastChoice
        } else if (declaredThisCast == condition.slot) {
            true
        } else if (condition.slot == ChoiceSlot.MADNESS_CAST && sourceId != null &&
            com.wingedsheep.engine.mechanics.MadnessGrants.castPaysMadnessCost(state, sourceId)) {
            // Still being cast: X, the target count and a division are announced before
            // the spell's choice rail exists (CR 601.2b–d) — Avacyn's Judgment's madness
            // total and target cap are read here.
            true
        } else {
            sourceId != null &&
                state.getEntity(sourceId)?.get<CastChoicesComponent>()
                    ?.chosen?.containsKey(condition.slot) == true
        }
    }

    private fun evaluateCastChoiceIs(
        state: GameState,
        condition: CastChoiceIs,
        ctx: ConditionEvaluationContext,
    ): Boolean {
        val sourceId = ctx.sourceId
        val snapshot = (ctx as? Resolution)?.effectContext?.triggerContext
            ?.takeIf { it.triggeringEntityId == sourceId }?.selfCastAdditionalCostChoices
        return if (snapshot != null && (condition.slot == ChoiceSlot.ADDITIONAL_COST_BRANCH || condition.slot in snapshot)) {
            snapshot[condition.slot]?.toString() == condition.value
        } else {
            sourceId != null && castChoiceMatches(state.getEntity(sourceId), condition.slot, condition.value)
        }
    }

    // ================================================================================
    // Dual-mode evaluators (resolve via [ConditionEvaluationContext]).
    // ================================================================================

    private fun syntheticEffectContext(state: GameState, ctx: ConditionEvaluationContext): EffectContext? {
        val controllerId = ctx.controllerId ?: return null
        return EffectContext(
            sourceId = ctx.sourceId,
            controllerId = controllerId,
        )
    }

    private fun evaluateCompareCtx(
        state: GameState,
        condition: Compare,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val effectCtx = when (ctx) {
            is Resolution -> ctx.effectContext
            is Projection -> syntheticEffectContext(state, ctx) ?: return false
        }
        val projected = (ctx as? Resolution)?.projected
        val left = amounts.evaluate(state, condition.left, effectCtx, projected)
        val right = amounts.evaluate(state, condition.right, effectCtx, projected)
        return compareAmounts(left, condition.operator, right)
    }

    /**
     * Evaluates [NumberMatches] in both resolution and projection: resolves the amount via the
     * same effect-context plumbing as [evaluateCompareCtx], then applies the unary numeric
     * predicate. The arithmetic lives here (not on the SDK type) so [NumberProperty] stays pure
     * data, mirroring how [ComparisonOperator]'s comparison logic lives in [evaluateCompareCtx].
     */
    private fun evaluateNumberMatchesCtx(
        state: GameState,
        condition: NumberMatches,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val effectCtx = when (ctx) {
            is Resolution -> ctx.effectContext
            is Projection -> syntheticEffectContext(state, ctx) ?: return false
        }
        val value = amounts.evaluate(state, condition.amount, effectCtx, (ctx as? Resolution)?.projected)
        return when (val property = condition.property) {
            NumberProperty.Prime -> isPrime(value)
            NumberProperty.Even -> value % 2 == 0
            NumberProperty.Odd -> value % 2 != 0
            is NumberProperty.MultipleOf -> property.divisor != 0 && value % property.divisor == 0
        }
    }

    private fun combatPhaseEndedThisTurn(state: GameState): Boolean =
        state.activePlayerId?.let { state.getEntity(it)?.has<CombatPhaseEndedThisTurnComponent>() } == true

    /** Standard primality test: 0 and 1 are not prime; 2 is the only even prime (CR-agnostic). */
    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        if (n < 4) return true
        if (n % 2 == 0) return false
        var d = 3
        while (d.toLong() * d <= n) {
            if (n % d == 0) return false
            d += 2
        }
        return true
    }

    /**
     * The unified `EntityMatches(entity, filter)` evaluator. Resolves [EntityMatches.entity] and
     * matches it against [EntityMatches.filter], routing to the matching strategy each entity role
     * requires:
     * - [EffectTarget.Self]: live predicate match against the source; dual-mode (resolution +
     *   static-ability projection).
     * - [EffectTarget.EnchantedPermanent] / [EffectTarget.EnchantedCreature] /
     *   [EffectTarget.EquippedCreature]: live match against the source's attachment; dual-mode.
     * - [EffectTarget.ContextTarget] / [EffectTarget.BoundVariable]: resolution-only; resolve the
     *   chosen target (by position / by name) to a game object (false for a player target) and
     *   match live.
     * - [EffectTarget.TriggeringEntity]: match a permanent live or as it last existed, or a
     *   triggering spell by its cast characteristics.
     * - [EffectTarget.SacrificedAsCost]: resolution-only; match the snapshot taken as the permanent was
     *   sacrificed.
     *
     * Other entity roles are unsupported: the `CardLinter` rejects them at card load
     * (`UnsupportedEntityMatchesRole` — its supported-role set must extend in lockstep with this
     * dispatch), and the explicit `false` branch here is the defense-in-depth backstop, not a
     * contract.
     */
    private fun evaluateEntityMatches(
        state: GameState,
        condition: EntityMatches,
        ctx: ConditionEvaluationContext
    ): Boolean = when (val entity = condition.entity) {
        is EffectTarget.Self ->
            evaluateSourceFilterMatch(state, condition.filter, ctx)
        is EffectTarget.EnchantedPermanent,
        is EffectTarget.EnchantedCreature,
        is EffectTarget.EquippedCreature ->
            evaluateAttachmentFilterMatch(state, condition.filter, ctx)
        is EffectTarget.ContextTarget ->
            (ctx as? Resolution)?.let {
                evaluateTargetFilterMatch(
                    state, condition.filter, it.effectContext.positionalTarget(entity.index), it.effectContext
                )
            } ?: false
        // A named target handle ("if that creature is legendary") — the same match, keyed by name.
        is EffectTarget.BoundVariable ->
            (ctx as? Resolution)?.let {
                evaluateTargetFilterMatch(
                    state, condition.filter, it.effectContext.pipeline.namedTargets[entity.name], it.effectContext
                )
            } ?: false
        is EffectTarget.TriggeringEntity ->
            (ctx as? Resolution)?.let {
                val triggeringId = it.effectContext.triggeringEntityId
                // The ability keeps the departing object's characteristics through a blink.
                // While it remains on the battlefield, later changes still matter (CR 608.2h).
                val departed = triggeringId?.let { id ->
                    it.effectContext.lastKnownRead(EffectTarget.TriggeringEntity, id, state)?.takeIf { snapshot ->
                        // A card in a different zone can still carry an earlier battlefield visit.
                        snapshot === it.effectContext.triggerContext?.triggeringLastKnownSnapshot ||
                            snapshot.objectRef == it.effectContext.objectReferences.triggering
                    }
                }
                // Where the card is now is not one of those characteristics: "if it's in the graveyard" and
                // "if it's on the battlefield" stay unknown here and fall through to the live reads below.
                val frozenMatch = departed?.let { snapshot ->
                    predicates.matchesSnapshotOrNull(
                        state, snapshot, condition.filter, PredicateContext.fromEffectContext(it.effectContext)
                    )
                }
                if (frozenMatch != null) {
                    frozenMatch
                } else if (triggeringId != null && state.getBattlefield().contains(triggeringId)) {
                    // The triggering object is a battlefield permanent (e.g. a delayed trigger
                    // watching "that Equipment"). Match against projected state so state predicates
                    // (attachment) and the controller predicate ("a creature you control") resolve;
                    // "you" is the ability's controller carried in the effect context.
                    predicates.matches(
                        state,
                        state.projectedState,
                        triggeringId,
                        condition.filter,
                        PredicateContext.fromEffectContext(it.effectContext)
                    )
                } else if (triggeringId != null &&
                    state.getEntity(triggeringId)?.has<LastKnownPermanentComponent>() == true
                ) {
                    // The triggering object is a permanent that has *left* the battlefield — the
                    // dies/leaves-trigger case. "It" still means the permanent as it last existed
                    // (CR 608.2h), so run the real predicate evaluator: the LKI-aware predicates
                    // (e.g. IsAttacking, which reads the battlefield-exit snapshot) resolve there,
                    // whereas the static-card-characteristics path below can't see them at all and
                    // would vacuously match. Garna, Bloodfist of Keld's "if it was attacking".
                    predicates.matches(
                        state,
                        state.projectedState,
                        triggeringId,
                        condition.filter,
                        PredicateContext.fromEffectContext(it.effectContext)
                    )
                } else {
                    // Stack / non-battlefield triggering object (the spell-cast case): match the
                    // spell's static card characteristics.
                    evaluateTriggeringSpellFilterMatch(state, condition.filter, it.effectContext)
                }
            } ?: false
        is EffectTarget.DiscardedAsCost ->
            (ctx as? Resolution)?.let {
                evaluateDiscardedCardFilterMatch(state, condition.filter, entity.index, it.effectContext)
            } ?: false
        // The permanent is gone, and may have been a token: only what it was as it was sacrificed
        // answers (CR 608.2h). Predicates that record can't answer never get here — the CardLinter
        // rejects them (`predicatesAnsweredByLastKnownInformation`).
        is EffectTarget.SacrificedAsCost ->
            (ctx as? Resolution)?.let {
                val sacrificed = it.effectContext.sacrificedPermanents.getOrNull(entity.index)
                sacrificed != null && predicates.matchesSnapshot(
                    state, sacrificed, condition.filter,
                    PredicateContext.fromEffectContext(it.effectContext),
                    zone = com.wingedsheep.sdk.core.Zone.BATTLEFIELD
                )
            } ?: false
        is EffectTarget.RevealedAsCost ->
            (ctx as? Resolution)?.let {
                val cardId = it.effectContext.revealedAsCostSnapshots.getOrNull(entity.index)?.entityId
                cardId != null && predicates.matches(
                    state, state.projectedState, cardId, condition.filter,
                    PredicateContext.fromEffectContext(it.effectContext),
                )
            } ?: false
        is EffectTarget.LibraryTop -> {
            val controllerId = ctx.controllerId
            val context = when (ctx) {
                is Resolution -> ctx.effectContext
                is Projection -> controllerId?.let { EffectContext(controllerId = it, sourceId = ctx.sourceId) }
            }
            context?.let {
                val projected = ctx.projectedStateFor(state)
                val cardId = com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
                    .resolveLibraryTop(entity.player, it, state, projected)
                cardId != null && predicates.matches(
                    state, projected, cardId, condition.filter, PredicateContext.fromEffectContext(it)
                )
            } ?: false
        }
        // An engine-pinned object (cipher's encoded card: "if it's still in exile, copy it") — read
        // like a target: projected characteristics on the battlefield, printed ones elsewhere.
        is EffectTarget.SpecificEntity -> {
            val context = when (ctx) {
                is Resolution -> ctx.effectContext
                is Projection -> ctx.controllerId?.let { EffectContext(controllerId = it, sourceId = ctx.sourceId) }
            }
            context != null && predicates.matches(
                state, ctx.projectedStateFor(state), entity.entityId, condition.filter,
                PredicateContext.fromEffectContext(context)
            )
        }
        is EffectTarget.LinkedExiledCard ->
            evaluateLinkedExiledCardFilterMatch(state, condition.filter, entity.index, ctx)
        // The object a ForEach loop is visiting ("…if it's a creature, …"), read like a target:
        // projected characteristics while it is on the battlefield, printed ones elsewhere.
        EffectTarget.IterationEntity ->
            (ctx as? Resolution)?.let {
                val iterationId = com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
                    .resolveEntity(EffectTarget.IterationEntity, it.effectContext, state)
                iterationId != null && predicates.matches(
                    state, state.projectedState, iterationId, condition.filter,
                    PredicateContext.fromEffectContext(it.effectContext)
                )
            } ?: false
        // What dealt the damage ("if damage from a red source is prevented this way"): live while it
        // is still where it dealt the damage from, and as it last existed once it isn't (CR 608.2h).
        EffectTarget.DamageSource ->
            (ctx as? Resolution)?.let {
                val sourceId = it.effectContext.triggerContext?.damageSourceId ?: return@let false
                val snapshot = it.effectContext.triggerContext.damageSourceSnapshot
                val context = PredicateContext.fromEffectContext(it.effectContext)
                val live = !it.effectContext.objectReferences.isDamageSourceLost(state) &&
                    (sourceId in state.getBattlefield() || sourceId in state.stack)
                if (snapshot != null && !live) predicates.matchesSnapshot(
                    state, snapshot, condition.filter, context, zone = com.wingedsheep.sdk.core.Zone.BATTLEFIELD
                ) else predicates.matches(state, state.projectedState, sourceId, condition.filter, context)
            } ?: false
        // The permanent an ability came from, or the defender an attacker is attacking.
        // Both are live references at the time a trigger restriction is checked.
        is EffectTarget.AttackedBy, is EffectTarget.SourceOfAbility ->
            (ctx as? Resolution)?.let {
                val sourceId = com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
                    .resolveEntity(entity, it.effectContext, state)
                sourceId != null && predicates.matches(
                    state, state.projectedState, sourceId, condition.filter,
                    PredicateContext.fromEffectContext(it.effectContext)
                )
            } ?: false
        // Unsupported roles; the CardLinter rejects them at load. Listed rather than folded into
        // an `else` so that a new EffectTarget has to be placed on one side or the other.
        EffectTarget.AffectedEntity,
        EffectTarget.AmassedArmy,
        EffectTarget.AttachedToTriggeringPermanent,
        EffectTarget.ChosenCreature,
        EffectTarget.TokenCreator,
        EffectTarget.Controller,
        EffectTarget.ControllerOfDamageSource,
        is EffectTarget.LastDamageSourceController,
        EffectTarget.DamageRecipient,
        is EffectTarget.ControllerOfPipelineTarget,
        EffectTarget.ControllerOfTriggeringEntity,
        EffectTarget.EachDamagedBySourceThisGame,
        EffectTarget.GrantingSource,
        is EffectTarget.GroupRef,
        is EffectTarget.PipelineTarget,
        is EffectTarget.PlayerRef,
        is EffectTarget.RingBearer,
        is EffectTarget.TappedAsCost,
        is EffectTarget.ExiledAsCost,
        is EffectTarget.PutIntoGraveyardAsCost,
        EffectTarget.TargetController,
        EffectTarget.TargetingSource -> false
    }

    /**
     * Match the [index]-th card exiled with the source ([EffectTarget.LinkedExiledCard]) against
     * [filter]. **Dual-mode**: the pile hangs off the source permanent, so this answers identically
     * at resolution and during static-ability projection — which is what lets a
     * `ConditionalStaticAbility` be gated on the imprinted card (Duplicant's "as long as a card
     * exiled with this creature is a creature card").
     *
     * The card is in exile, so it has no projection entry and `matches` falls through to its
     * printed `CardComponent` characteristics — the right read for "is a creature card". Returns
     * false when the pile is empty at that index (imprint declined, or the card has left exile),
     * via [LinkedExileLookup]'s still-in-exile guard.
     */
    private fun evaluateLinkedExiledCardFilterMatch(
        state: GameState,
        filter: GameObjectFilter,
        index: Int,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val sourceId = ctx.sourceId ?: return false
        val exiledId = LinkedExileLookup.exiledCard(state, sourceId, index) ?: return false
        val predicateContext = when (ctx) {
            is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
            is Projection -> ctx.controllerId?.let { PredicateContext(controllerId = it, sourceId = sourceId) }
                ?: PredicateContext(controllerId = sourceId, sourceId = sourceId)
        }
        return predicates.matches(
            state, ctx.projectedStateFor(state), exiledId, filter, predicateContext
        )
    }

    /**
     * Match the card discarded to pay this spell's additional discard cost (or an activated ability's
     * discard cost)
     * ([EffectTarget.DiscardedAsCost]) against [filter]. The discarded card is in its owner's
     * graveyard by resolution (CR 608.2), so this reads its graveyard characteristics — exactly
     * the right "land vs nonland" answer for Grab the Prize. Resolution-only; returns false when
     * no card was discarded at that index (e.g. the spell carried no discard cost).
     */
    private fun evaluateDiscardedCardFilterMatch(
        state: GameState,
        filter: GameObjectFilter,
        index: Int,
        context: EffectContext
    ): Boolean {
        val cardId = context.discardedAsCostCards.getOrNull(index) ?: return false
        val predicateContext = PredicateContext.fromEffectContext(context)
        return predicates.matches(state, state.projectedState, cardId, filter, predicateContext)
    }

    private fun evaluateSourceFilterMatch(
        state: GameState,
        filter: GameObjectFilter,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val sourceId = ctx.sourceId ?: return false
        val projected = ctx.projectedStateFor(state)
        val predicateContext = when (ctx) {
            is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
            is Projection -> ctx.controllerId?.let { PredicateContext(controllerId = it, sourceId = sourceId) }
                ?: PredicateContext(controllerId = sourceId, sourceId = sourceId)
        }
        // Once the permanent has left, "it" is that permanent as it last existed (CR 608.2h): a Totem
        // killed by the damage was still a creature. An ability that functions only off the
        // battlefield reads its source where it is, and so does anything the snapshot can't answer —
        // which includes "on the battlefield", asked about where the source is now.
        if (ctx is Resolution) {
            val effectContext = ctx.effectContext
            val departed = effectContext.lastKnownSourceSnapshot?.takeIf {
                it.entityId == sourceId &&
                    (effectContext.sourceReferenceLost || sourceId !in state.getBattlefield()) &&
                    effectContext.resolvingTriggeredAbility?.activeZones?.let { zones -> Zone.BATTLEFIELD in zones } != false
            }
            departed?.let { predicates.matchesSnapshotOrNull(state, it, filter, predicateContext) }?.let { return it }
        }
        return predicates.matches(state, projected, sourceId, filter, predicateContext)
    }

    private fun evaluateExistsCtx(
        state: GameState,
        condition: Exists,
        ctx: ConditionEvaluationContext
    ): Boolean {
        // "Only if defending player controls …" on an ability whose source isn't attacking: with several
        // defending players the ability's controller chooses which one is meant (CR 802.2a), so the
        // condition holds if it holds for any of them — asked per player, since "controls no …" isn't
        // "nobody controls …".
        if (condition.player is Player.DefendingPlayer && boundDefendingPlayer(state, ctx) == null) {
            return com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state)
                .ifEmpty { listOf(null) }
                .any { defender ->
                    (countExistsCtx(state, condition, ctx, cap = 1, unboundDefender = defender) > 0) != condition.negate
                }
        }
        val found = countExistsCtx(state, condition, ctx, cap = 1) > 0
        return if (condition.negate) !found else found
    }

    /** The defending player bound by the context (an attack check, a trigger) or by the attacking source. */
    private fun boundDefendingPlayer(state: GameState, ctx: ConditionEvaluationContext): EntityId? {
        val projected = when (ctx) {
            is Resolution -> ctx.projected
            is Projection -> ctx.projectedStateFor(state)
        }
        return (ctx as? Resolution)?.effectContext
            ?.let { TargetResolutionUtils.resolveDefendingPlayer(it, state, projected) }
            ?: TargetResolutionUtils.defendingPlayerOfTriggerOrSource(state, null, ctx.sourceId, projected)
    }

    /**
     * How many objects match [condition]'s zone + filter, stopping once [cap] of them are found.
     * The boolean evaluation above is `count > 0` (negated for "there are no…"); the progress
     * badge ([countProgress]) is the same count uncapped, which is what makes a "you control no
     * suspected Skeletons" gate readable as "1/0" rather than a bare unmet flag.
     */
    private fun countExistsCtx(
        state: GameState,
        condition: Exists,
        ctx: ConditionEvaluationContext,
        cap: Int,
        unboundDefender: EntityId? = null
    ): Int {
        if (cap <= 0) return 0
        val controllerId = ctx.controllerId
        val projected = ctx.projectedStateFor(state)
        val predicateContext = when (ctx) {
            is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
            is Projection -> controllerId?.let {
                // Pass `sourceId` through so source-reading predicates (e.g.
                // `sharingChosenColorWithSource`) can find the source's
                // `CastChoicesComponent` during static-ability gating.
                PredicateContext(controllerId = it, sourceId = ctx.sourceId)
            } ?: return 0
        }

        val playerIds: List<EntityId> = when (condition.player) {
            is Player.You -> controllerId?.let { listOf(it) } ?: emptyList()
            is Player.EachOpponent -> controllerId?.let { state.getOpponents(it) } ?: emptyList()
            is Player.EachOtherPlayer -> controllerId?.let { state.getOtherPlayers(it) } ?: emptyList()
            is Player.EachTeammate -> controllerId?.let { state.getTeammates(it) } ?: emptyList()
            is Player.EachDefendingPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders
                .allDefendingPlayersInApnapOrder(state)
            is Player.EachAttackedPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders
                .attackedPlayersInApnapOrder(state)
            is Player.Each -> state.activePlayers
            is Player.Any -> state.activePlayers
            is Player.Candidate -> listOfNotNull((ctx as? Resolution)?.effectContext?.candidatePlayerId)
            is Player.ChosenOpponent -> listOfNotNull(
                ctx.sourceId?.let { state.getEntity(it)?.chosenOpponent() }
            )
            is Player.ChosenPlayer -> listOfNotNull(ctx.sourceId?.let { state.getEntity(it)?.chosenPlayer() })
            // Defender-relative conditions (CantAttackUnless "defending player controls…"):
            // the defender is bound into the EffectContext by the attack legality check, or
            // read from the source's attack assignment once combat is underway. For a nonattacker
            // [evaluateExistsCtx] asks about each defending player in turn.
            is Player.DefendingPlayer -> listOfNotNull(boundDefendingPlayer(state, ctx) ?: unboundDefender)
            // Everything else — "target player", "that player" (ContextPlayer), a bound or
            // triggering player — goes through the shared resolver at resolution time. Falling
            // back to the controller here made "until that player's hand is empty" read *your*
            // hand (Struggle for Sanity). A static's projection-time gate has no effect context,
            // so it keeps the controller reading.
            else -> when (ctx) {
                is Resolution -> TargetResolutionUtils.resolvePlayerTargets(
                    EffectTarget.PlayerRef(condition.player),
                    state,
                    ctx.effectContext
                )
                is Projection -> controllerId?.let { listOf(it) } ?: emptyList()
            }
        }

        var matches = 0
        for (playerId in playerIds) {
            var entities = if (condition.zone == Zone.BATTLEFIELD) {
                state.getBattlefield().filter { entityId -> projected.getController(entityId) == playerId }
            } else {
                state.getZone(ZoneKey(playerId, condition.zone))
            }
            if (condition.excludeSelf) {
                entities = entities.filter { it != ctx.sourceId }
            }
            for (entityId in entities) {
                if (condition.filter.matchesEverything ||
                    predicates.matches(state, projected, entityId, condition.filter, predicateContext)
                ) {
                    matches++
                    if (matches >= cap) return matches
                }
            }
        }
        return matches
    }

    /**
     * [PlayerHasMost]: measures the amount once per player still in the game, rebinding the
     * context's controller to that player (the [DynamicAmount.GreatestAmongPlayers] rebinding), and
     * compares the named player's value against every other player's — `>=` each of them for "the
     * most or tied for the most", `>` each of them for "more than each other player".
     */
    private fun evaluatePlayerHasMostCtx(
        state: GameState,
        condition: PlayerHasMost,
        playerId: EntityId,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val effectCtx = when (ctx) {
            is Resolution -> ctx.effectContext
            is Projection -> syntheticEffectContext(state, ctx) ?: return false
        }
        val projected = ctx.projectedStateFor(state)
        fun measure(id: EntityId) = amounts.evaluate(state, condition.amount, effectCtx.copy(controllerId = id), projected)
        val mine = measure(playerId)
        return state.activePlayers.all { other ->
            other == playerId || measure(other).let { if (condition.includeTies) it <= mine else it < mine }
        }
    }

    private fun evaluateSourceIsModifiedCtx(state: GameState, ctx: ConditionEvaluationContext): Boolean {
        val sourceId = ctx.sourceId ?: return false
        // Last-known information (CR 608.2h): once the source has left the battlefield, an
        // intervening-if rechecked on resolution (CR 603.4) reads it as it last existed — Ian the
        // Reckless's "if it's modified" (ruling 2024-03-08). The ability's own departure snapshot
        // comes first, so a source that blinked back as a new object isn't read live.
        if (ctx is Resolution) {
            ctx.effectContext.lastKnownSourceSnapshot?.takeIf { it.entityId == sourceId }
                ?.let { return it.wasModified }
        }
        val entity = state.getEntity(sourceId) ?: return false
        entity.get<LastKnownPermanentComponent>()?.snapshot?.let { return it.wasModified }
        val controllerId = ctx.controllerId

        val counters = entity.get<com.wingedsheep.engine.state.components.battlefield.CountersComponent>()
        if (counters != null && counters.counters.values.any { it > 0 }) return true

        for (permanentId in state.getBattlefield()) {
            if (permanentId == sourceId) continue
            val container = state.getEntity(permanentId) ?: continue
            val attachedTo = container.get<AttachedToComponent>()?.targetId ?: continue
            if (attachedTo != sourceId) continue
            val card = container.get<CardComponent>() ?: continue

            if (card.typeLine.hasSubtype(Subtype.EQUIPMENT)) return true

            if (card.typeLine.hasSubtype(Subtype.AURA)) {
                val auraController = when (ctx) {
                    is Resolution -> container.get<ControllerComponent>()?.playerId
                    is Projection -> ctx.projectedValues[permanentId]?.controllerId
                        ?: container.get<ControllerComponent>()?.playerId
                }
                if (auraController == controllerId) return true
            }
        }
        return false
    }

    /**
     * "as long as it's blocking or blocked by a creature of one of [subtypes]".
     *
     * Resolves "it" through the source: an Equipment/Aura points at its attached creature (so the
     * static is gated for the equipped creature); a creature source uses itself. Then checks both
     * combat directions on that creature — the attackers it is blocking ([BlockingComponent]) and
     * the creatures blocking it ([BlockedComponent]) — and matches any partner whose projected
     * subtypes include one of [subtypes]. Subtypes use projected state so type-changing effects on
     * the partner are respected.
     */
    private fun evaluateSourceIsBlockingOrBlockedBySubtypeCtx(
        state: GameState,
        condition: SourceIsBlockingOrBlockedBySubtype,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val sourceId = ctx.sourceId ?: return false
        val attached = state.getEntity(sourceId)?.get<AttachedToComponent>()?.targetId
        val creatureId = attached ?: when (ctx) {
            is Resolution -> sourceId  // granted-ability / creature-source scope
            is Projection -> sourceId
        }
        val creature = state.getEntity(creatureId) ?: return false

        val partners = buildSet {
            creature.get<BlockingComponent>()?.blockedAttackerIds?.let { addAll(it) }
            creature.get<BlockedComponent>()?.blockerIds?.let { addAll(it) }
        }
        if (partners.isEmpty()) return false

        val projected = ctx.projectedStateFor(state)
        return partners.any { partnerId ->
            condition.subtypes.any { projected.hasSubtype(partnerId, it) }
        }
    }

    private fun evaluateAttachmentFilterMatch(
        state: GameState,
        filter: GameObjectFilter,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val sourceId = ctx.sourceId ?: return false
        val source = state.getEntity(sourceId)
        val attached = source?.get<AttachedToComponent>()?.targetId
        val permanentId = attached ?: when (ctx) {
            // An Aura/Equipment that left the battlefield before its ability resolved is read as it
            // last existed: its host is the creature it was attached to when it left — the same
            // last-known host [EffectTarget.EquippedCreature] resolves to for the effect itself
            // (Blade of the Bloodchief ruling). Otherwise fall back to the source (granted-ability scope).
            is Resolution -> source?.get<LastKnownPermanentComponent>()?.snapshot?.attachedTo ?: sourceId
            is Projection -> return false
        }
        val projected = ctx.projectedStateFor(state)
        val predicateContext = when (ctx) {
            is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
            is Projection -> {
                // "You" (for any controller predicate in [filter]) is the Aura's controller.
                // Fall back to the source's projected controller rather than miscasting the
                // source entity id as a player id; if even that is unknown, we can't evaluate.
                val controller = ctx.controllerId ?: projected.getController(sourceId) ?: return false
                PredicateContext(controllerId = controller, sourceId = sourceId)
            }
        }
        return predicates.matches(state, projected, permanentId, filter, predicateContext)
    }

    /**
     * Resolve a [Player] reference against the current evaluation context.
     *
     * - [Player.You]: controller-of-source (resolution: effectContext.controllerId;
     *   projection: source's projected controller).
     * - [Player.AnOpponent]: a non-targeted opponent of the controller. Returns the first opponent
     *   in turn order — sufficient for per-player tracker reads where each player has
     *   its own bucket.
     * - [Player.TriggeringPlayer]: only resolvable in resolution mode — the bound triggering
     *   player, else the triggering entity when that entity is a player.
     * - [Player.ActivePlayer]: the active player, in both modes.
     * - [Player.DefendingPlayer]: the bound defender or the source's attack assignment.
     * - [Player.Any] ("any player") has no single answer and returns `null`.
     * - Every other single-player reference resolves at resolution exactly as an effect's does
     *   ([TargetResolutionUtils.resolvePlayerRef]); under projection it returns `null`.
     */
    private fun resolvePlayer(state: GameState, player: Player, ctx: ConditionEvaluationContext): EntityId? {
        return when (player) {
            is Player.You -> ctx.controllerId
                ?: ctx.sourceId?.let {
                    ctx.projectedStateFor(state).getController(it) ?: state.getEntity(it)?.get<ControllerComponent>()?.playerId
                }
            is Player.AnOpponent -> {
                val c = ctx.controllerId ?: return null
                state.getOpponents(c).firstOrNull()
            }
            // A trigger that binds its player as the triggering *entity* ("deals combat damage to a
            // player" — that player) is read the way effects read it (TargetResolutionUtils), but
            // only when that entity is a player.
            is Player.TriggeringPlayer -> (ctx as? Resolution)?.effectContext?.let { ec ->
                ec.triggeringPlayerId ?: ec.triggeringEntityId?.takeIf { it in state.turnOrder }
            }
            is Player.ActivePlayer -> state.activePlayerId
            is Player.Any -> null
            is Player.DefendingPlayer -> boundDefendingPlayer(state, ctx)
            is Player.Candidate -> (ctx as? Resolution)?.effectContext?.candidatePlayerId
            // A conditional stat bonus is read during projection after control changes.
            is Player.ControllerOfAffectedEntity -> (ctx as? Resolution)?.effectContext?.affectedEntityId
                ?.let { ctx.projectedStateFor(state).getController(it) }
            is Player.ChosenOpponent -> if (ctx is Resolution) ctx.effectContext.chosenOpponent(state)
                else ctx.sourceId?.let { sourceId -> state.getEntity(sourceId)?.chosenOpponent() }
            is Player.ChosenPlayer -> ctx.sourceId?.let { state.getEntity(it)?.chosenPlayer() }
            // The player the source Curse is attached to — "any number of target players other than
            // that player" (Curse of Surveillance) restricts its targets against it.
            is Player.EnchantedPlayer -> TargetResolutionUtils.enchantedPlayer(
                ctx.sourceId, state, (ctx as? Resolution)?.effectContext?.lastKnownSourceSnapshot
            )
            // Everything else resolves at resolution exactly as an effect's player reference does
            // (targets, bound variables, "its controller"); there is no single answer under projection.
            else -> (ctx as? Resolution)?.let {
                TargetResolutionUtils.resolvePlayerRef(player, it.effectContext, state, it.projected)
            }
        }
    }

    /**
     * "If a [filter] permanent under [player]'s control was destroyed this turn by a spell or
     * ability [destroyedBy] controlled" — one destruction record must satisfy the filter and both
     * player scopes at once.
     */
    private fun evaluatePermanentDestroyedThisTurnCtx(
        state: GameState,
        condition: com.wingedsheep.sdk.scripting.conditions.PermanentDestroyedThisTurn,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val owners = playersInScope(state, condition.player, ctx)
        val records = owners.flatMap { playerId ->
            state.getEntity(playerId)
                ?.get<com.wingedsheep.engine.state.components.player.PermanentsDestroyedThisTurnComponent>()
                ?.destructions.orEmpty()
        }
        if (records.isEmpty()) return false
        val destroyers = playersInScope(state, condition.destroyedBy, ctx).toSet()
        val predicateContext = when (ctx) {
            is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
            is Projection -> PredicateContext(controllerId = ctx.controllerId ?: ctx.sourceId, sourceId = ctx.sourceId)
        }
        return records.any { record ->
            record.destroyedBy in destroyers &&
                predicates.matchesSnapshot(state, record.permanent, condition.filter, predicateContext)
        }
    }

    /**
     * "If a [filter] spell [player] cast this turn was countered by a spell or ability
     * [counteredBy] controlled" — one counter record must satisfy the filter and both player
     * scopes at once.
     */
    private fun evaluateSpellCounteredThisTurnCtx(
        state: GameState,
        condition: com.wingedsheep.sdk.scripting.conditions.SpellCounteredThisTurn,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val records = playersInScope(state, condition.player, ctx).flatMap { playerId ->
            state.getEntity(playerId)
                ?.get<com.wingedsheep.engine.state.components.player.SpellsCounteredThisTurnComponent>()
                ?.counters.orEmpty()
        }
        if (records.isEmpty()) return false
        val counterers = playersInScope(state, condition.counteredBy, ctx).toSet()
        val predicateContext = when (ctx) {
            is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
            is Projection -> PredicateContext(controllerId = ctx.controllerId ?: ctx.sourceId, sourceId = ctx.sourceId)
        }
        return records.any { record ->
            record.counteredBy in counterers &&
                predicates.matchesSnapshot(state, record.spell, condition.filter, predicateContext)
        }
    }

    /**
     * The players a per-player turn-history scope names, relative to the source's controller:
     * every player for [Player.Each] / [Player.Any], the controller's opponents for
     * [Player.EachOpponent] / [Player.AnOpponent] ("an opponent" is existential over a record),
     * else the single player [resolvePlayer] names.
     */
    private fun playersInScope(state: GameState, player: Player, ctx: ConditionEvaluationContext): List<EntityId> =
        when (player) {
            is Player.Each, is Player.Any -> state.turnOrder
            is Player.EachOpponent, is Player.AnOpponent ->
                resolvePlayer(state, Player.You, ctx)?.let { state.getOpponents(it) }.orEmpty()
            is Player.EachOtherPlayer ->
                resolvePlayer(state, Player.You, ctx)?.let { state.getOtherPlayers(it) }.orEmpty()
            is Player.EachTeammate ->
                resolvePlayer(state, Player.You, ctx)?.let { state.getTeammates(it) }.orEmpty()
            else -> listOfNotNull(resolvePlayer(state, player, ctx))
        }

    /**
     * Whether [holds] for a player that [player] names. A plural reference is existential: "if an
     * opponent …", "if a permanent any player controlled left the battlefield".
     */
    private fun anyInScope(
        state: GameState, player: Player, ctx: ConditionEvaluationContext, holds: (EntityId) -> Boolean
    ): Boolean =
        if (player == Player.You) resolvePlayer(state, player, ctx)?.let(holds) ?: false
        else playersInScope(state, player, ctx).any(holds)

    private fun evaluateAttackedWithCreaturesCtx(
        state: GameState,
        condition: PlayerAttackedWithCreaturesThisTurn,
        ctx: ConditionEvaluationContext
    ): Boolean =
        condition.atLeast <= 0 ||
            countAttackedWithCreaturesCtx(state, condition, ctx, cap = condition.atLeast) >= condition.atLeast

    /**
     * How many creatures matching [condition] have attacked this turn, stopping once [cap] of them
     * are found. The boolean evaluation above is this count against `atLeast`; the progress badge
     * ([countProgress]) is the same count uncapped, so the two can't disagree.
     */
    private fun countAttackedWithCreaturesCtx(
        state: GameState,
        condition: PlayerAttackedWithCreaturesThisTurn,
        ctx: ConditionEvaluationContext,
        cap: Int
    ): Int {
        if (cap <= 0) return 0
        // "An opponent attacked with two or more creatures" is about one of them, not all together.
        if (condition.player == Player.AnOpponent) return playersInScope(state, condition.player, ctx)
            .maxOfOrNull { countAttackersDeclaredBy(state, listOf(it), condition, ctx, cap) } ?: 0
        // Player.Each / Player.Any make this the *player-agnostic* count — "three or more creatures
        // attacked this turn" (Case of the Gateway Express) rather than "you attacked with three or
        // more". Every other scope resolves to the single player it names, so Player.You behaves
        // exactly as before.
        val playerIds = when (condition.player) {
            is Player.EachDefendingPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders
                .allDefendingPlayersInApnapOrder(state)
            is Player.EachAttackedPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders
                .attackedPlayersInApnapOrder(state)
            is Player.Each, is Player.Any -> state.activePlayers
            is Player.EachOpponent -> {
                val controller = resolvePlayer(state, Player.You, ctx) ?: return 0
                state.getOpponents(controller)
            }
            is Player.EachOtherPlayer -> {
                val controller = resolvePlayer(state, Player.You, ctx) ?: return 0
                state.getOtherPlayers(controller)
            }
            is Player.EachTeammate -> {
                val controller = resolvePlayer(state, Player.You, ctx) ?: return 0
                state.getTeammates(controller)
            }
            else -> listOfNotNull(resolvePlayer(state, condition.player, ctx))
        }
        return countAttackersDeclaredBy(state, playerIds, condition, ctx, cap)
    }

    private fun countAttackersDeclaredBy(
        state: GameState,
        playerIds: List<EntityId>,
        condition: PlayerAttackedWithCreaturesThisTurn,
        ctx: ConditionEvaluationContext,
        cap: Int
    ): Int {
        if (playerIds.isEmpty()) return 0
        val records = playerIds.mapNotNull { state.getEntity(it)?.get<PlayerAttackersThisTurnComponent>() }
        if (records.all { it.attackerIds.isEmpty() }) return 0
        val predicateContext = when (ctx) {
            is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
            // The filter's own "you control" clauses are relative to the ability's controller,
            // not to whichever player's attack record is being scanned.
            is Projection -> PredicateContext(
                controllerId = resolvePlayer(state, Player.You, ctx) ?: playerIds.first()
            )
        }
        // "Attacked with a Rogue" reads each creature as it was declared (its snapshot), so the
        // answer survives the creature dying, its token ceasing to exist, or the effect that made
        // it a Rogue ending. Attackers are recorded per declaring player, so a creature counts once
        // even if two scopes both name it — or if it matched in more than one combat. A card that
        // left and came back between two attacks was two creatures (CR 400.7).
        val matched = mutableSetOf<Pair<EntityId, com.wingedsheep.engine.state.ObjectRef?>>()
        for (record in records) {
            for (snapshot in record.declaredAs) {
                val attacker = snapshot.entityId to snapshot.objectRef
                if (attacker in matched) continue
                if (predicates.matchesSnapshot(state, snapshot, condition.filter, predicateContext, zone = com.wingedsheep.sdk.core.Zone.BATTLEFIELD)) {
                    matched += attacker
                    if (matched.size >= cap) return matched.size
                }
            }
        }
        // A record written before declarations carried snapshots (an older serialized game) has
        // only ids; fall back to the live projected read for those.
        val legacy = records.flatMapTo(mutableSetOf()) { record ->
            record.attackerIds - record.declaredAs.mapTo(mutableSetOf()) { it.entityId }
        } - matched.mapTo(mutableSetOf()) { it.first }
        if (legacy.isNotEmpty()) {
            val projected = ctx.projectedStateFor(state)
            for (id in legacy) {
                if (predicates.matches(state, projected, id, condition.filter, predicateContext)) {
                    matched += id to null
                    if (matched.size >= cap) return matched.size
                }
            }
        }
        return matched.size
    }

    private fun evaluateAttackedPlayerThisTurnCtx(
        state: GameState,
        condition: com.wingedsheep.sdk.scripting.conditions.PlayerAttackedPlayer,
        ctx: ConditionEvaluationContext
    ): Boolean {
        fun attacked(attackerId: EntityId, defenderId: EntityId): Boolean {
            val player = state.getEntity(attackerId) ?: return false
            val filter = condition.attackerFilter
            if (filter != null) {
                val attacks = if (condition.lastOwnTurn) {
                    player.get<com.wingedsheep.engine.state.components.combat.PlayerAttackersLastTurnComponent>()
                        ?.attackersByDefender
                } else {
                    player.get<com.wingedsheep.engine.state.components.combat.PlayerAttackedPlayersThisTurnComponent>()
                        ?.attackersByDefender
                }
                val predicateContext = when (ctx) {
                    is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
                    is Projection -> PredicateContext(controllerId = resolvePlayer(state, Player.You, ctx) ?: attackerId)
                }
                return attacks?.get(defenderId).orEmpty().any {
                    predicates.matchesSnapshot(state, it, filter, predicateContext, zone = com.wingedsheep.sdk.core.Zone.BATTLEFIELD)
                }
            }
            val defenders = if (condition.lastOwnTurn) {
                player.get<com.wingedsheep.engine.state.components.combat.PlayerAttackersLastTurnComponent>()
                    ?.defendingPlayerIds
            } else {
                player.get<com.wingedsheep.engine.state.components.combat.PlayerAttackedPlayersThisTurnComponent>()
                    ?.defendingPlayerIds
            }
            return defenderId in defenders.orEmpty() || condition.orTheirPlaneswalker && defenderId in
                player.get<com.wingedsheep.engine.state.components.combat.PlayerAttackedPlayersThisTurnComponent>()
                    ?.attackedPlaneswalkerControllers.orEmpty()
        }
        return anyInScope(state, condition.attacker, ctx) { attacker ->
            anyInScope(state, condition.defender, ctx) { defender -> attacked(attacker, defender) }
        }
    }

    private fun evaluateCastSpellsThisTurnCtx(
        state: GameState,
        condition: PlayerCastSpellsThisTurn,
        ctx: ConditionEvaluationContext
    ): Boolean =
        condition.atLeast <= 0 ||
            countCastSpellsThisTurnCtx(state, condition, ctx, cap = condition.atLeast) >= condition.atLeast

    /**
     * How many spells matching [condition] the player has cast this turn, stopping once [cap] of
     * them are found. Counterpart of [countAttackedWithCreaturesCtx]: the boolean evaluation is
     * this count against `atLeast`, the progress badge is the same count uncapped. A plural player
     * ("an opponent cast two or more spells") counts for whichever of them cast the most.
     */
    private fun countCastSpellsThisTurnCtx(
        state: GameState,
        condition: PlayerCastSpellsThisTurn,
        ctx: ConditionEvaluationContext,
        cap: Int
    ): Int =
        if (cap <= 0) 0
        else playersInScope(state, condition.player, ctx).maxOfOrNull { countCastSpellsBy(state, condition, it, ctx, cap) } ?: 0

    private fun countCastSpellsBy(
        state: GameState,
        condition: PlayerCastSpellsThisTurn,
        playerId: EntityId,
        ctx: ConditionEvaluationContext,
        cap: Int
    ): Int {
        val records = state.spellsCastThisTurnByPlayer[playerId] ?: return 0
        val evaluator = predicates
        // Cast-history filters can reference a name captured earlier in this same resolution
        // (`GameObjectFilter.namedFromVariable`), so the record matcher needs the pipeline's
        // chosen values. Only a Resolution context has a pipeline; a static/projection evaluation
        // passes null and those predicates match nothing, as before.
        val predicateContext = (ctx as? Resolution)
            ?.let { PredicateContext.fromEffectContext(it.effectContext) }
        var matches = 0
        for (record in records) {
            // The zone qualifier is checked independently of the filter: a face-down (morph) spell
            // cast from hand still counts as "cast a spell from your hand" even though matchesFilter
            // bails on face-down characteristics (CR 708.2).
            if (condition.fromZone != null && record.castFromZone != condition.fromZone) continue
            // "…from anywhere other than your hand" (Spider-Man 2099): exclude that one zone.
            if (condition.fromZoneOtherThan != null && record.castFromZone == condition.fromZoneOtherThan) continue
            if (condition.filter != GameObjectFilter.Any &&
                !evaluator.matchesFilter(record, condition.filter, predicateContext, state)
            ) continue
            matches++
            if (matches >= cap) return matches
        }
        return matches
    }

    private fun evaluateHasCitysBlessingCtx(
        state: GameState,
        condition: PlayerHasCitysBlessing,
        ctx: ConditionEvaluationContext
    ): Boolean = anyInScope(state, condition.player, ctx) { playerId ->
        // Not a bare component read: CR 702.131b's ascend is continuous, so a player who has just
        // crossed ten permanents mid-resolution already has the blessing, before the state-based
        // action writes the marker. The ctx projection (not state.projectedState) is what keeps the
        // projection-mode caller — Tendershoot Dryad's city's-blessing static gate — from
        // re-entering the lazy projection initializer. See CitysBlessingService.
        CitysBlessingService.has(state, playerId, ctx.projectedStateFor(state))
    }

    private fun evaluateHasEnduringStoryCtx(
        state: GameState,
        condition: PlayerHasEnduringStory,
        ctx: ConditionEvaluationContext
    ): Boolean = anyInScope(state, condition.player, ctx) { playerId ->
        // Same shape and same two reasons as the city's blessing read above: CR 702.195a's storied is
        // continuous, so a player who has just crossed three qualifying permanents mid-resolution
        // already has the enduring story before the state-based action writes the marker; and the ctx
        // projection (not state.projectedState) is what keeps the projection-mode callers — every
        // storied card's "as long as you have an enduring story" static gate — from re-entering the
        // lazy projection initializer. See EnduringStoryService.
        EnduringStoryService.has(state, playerId, ctx.projectedStateFor(state))
    }

    private fun evaluatePermanentTypeEnteredBattlefieldThisTurnCtx(
        state: GameState,
        condition: PermanentTypeEnteredBattlefieldThisTurn,
        ctx: ConditionEvaluationContext
    ): Boolean = anyInScope(state, condition.player, ctx) { playerId ->
        val log = state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent>()
        log != null && log.countOfType(condition.cardType) > 0
    }

    private fun evaluatePermanentLeftBattlefieldThisTurnCtx(
        state: GameState,
        condition: PermanentLeftBattlefieldThisTurn,
        ctx: ConditionEvaluationContext
    ): Boolean = anyInScope(state, condition.player, ctx) { playerId ->
        val count = state.getEntity(playerId)
            ?.get<com.wingedsheep.engine.state.components.player.PermanentLeftBattlefieldThisTurnComponent>()
            ?.count ?: 0
        count > 0
    }

    /**
     * The resolving ability's snapshot of its source as it left the battlefield, when it has left
     * since the ability triggered or was activated (CR 608.2h); null while the source is still the
     * same object, and under projection.
     */
    private fun ConditionEvaluationContext.departedSourceSnapshot() =
        (this as? ConditionEvaluationContext.Resolution)?.effectContext?.lastKnownSourceSnapshot
            ?.takeIf { it.entityId == sourceId }

    /** How an object was cast: where from (null when not recorded), by whom, and whose card it is. */
    private data class CastOrigin(
        val zone: Zone?,
        val castBy: EntityId?,
        val ownerId: EntityId?,
        val castUsing: Keyword? = null
    )

    /** How the source was cast, or null if it wasn't. */
    private fun sourceCastOrigin(state: GameState, ctx: ConditionEvaluationContext): CastOrigin? {
        val effectContext = (ctx as? ConditionEvaluationContext.Resolution)?.effectContext
        val departed = ctx.departedSourceSnapshot()
        // A resolving spell carries its own cast facts; a copy has no cast zone (CR 707.10).
        effectContext?.castFromZone?.let { zone ->
            val ownerId = departed?.ownerId
                ?: ctx.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.ownerId }
            return CastOrigin(zone, effectContext.spellCastBy, ownerId)
        }
        return permanentCastOrigin(state, ctx.sourceId, departed)
    }

    /**
     * How a permanent was cast, or null if it wasn't: read off the markers stamped as its spell
     * resolved. Reanimated, token and "put onto the battlefield" permanents have none. The markers are
     * stripped when it changes zones (CR 400.7), so once it has left the answer comes from [departed]:
     * a Retriever Phoenix that died with its trigger on the stack still learns (CR 603.4, 608.2h).
     */
    private fun permanentCastOrigin(
        state: GameState,
        entityId: EntityId?,
        departed: com.wingedsheep.engine.state.components.stack.EntitySnapshot?
    ): CastOrigin? {
        if (departed != null) {
            return if (departed.wasCast) CastOrigin(departed.castFromZone, departed.castBy, departed.ownerId, departed.castUsing) else null
        }
        val entity = entityId?.let(state::getEntity) ?: return null
        val marker = entity.get<WasCastComponent>() ?: return null
        return CastOrigin(castFromZoneOf(entity), marker.castBy, entity.get<CardComponent>()?.ownerId, marker.castUsing)
    }

    /** Whether [origin] fits the axes [WasCast] and [TriggeringEntityWasCast] share; null is "wasn't cast". */
    private fun castOriginMatches(
        state: GameState,
        origin: CastOrigin?,
        zone: Zone?,
        caster: Player?,
        zoneOwner: Player?,
        ctx: ConditionEvaluationContext
    ): Boolean {
        if (origin == null) return false
        if (zone != null && origin.zone != zone) return false
        if (caster != null && (origin.castBy == null || origin.castBy != resolvePlayer(state, caster, ctx))) return false
        // A card in a hand, graveyard or library is in its owner's.
        return zoneOwner == null || (origin.ownerId != null && origin.ownerId == resolvePlayer(state, zoneOwner, ctx))
    }

    /**
     * Where the source object sits *now* (CR 113.6b's zone test, and the resolution-time half of an
     * eminence ability's intervening-"if" per CR 603.4).
     *
     * Scans the zone map by zone *type* rather than reaching for per-zone accessors, because the
     * shared zones (battlefield, stack, exile) and the per-player ones (command zone, graveyard,
     * hand) are keyed differently and the condition is parameterized over both.
     *
     * Identity counts, not just the card: a source that changed zones since its ability was put on
     * the stack is a new object (CR 400.7), so finding its card in one of the zones again — blinked
     * back onto the battlefield, or an Edgar Markov that went from the battlefield to the command
     * zone — answers no. Moves this same resolution made are followed ([EffectContext]'s object
     * references), so an ability that returns its own source still finds it. A phased-out source is
     * treated as though it doesn't exist (CR 702.26b), so it isn't on the battlefield.
     */
    private fun evaluateSourceInZone(
        state: GameState,
        condition: SourceInZone,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val sourceId = ctx.sourceId ?: return false
        if ((ctx as? Resolution)?.effectContext?.sourceReferenceLost == true) return false
        if (Zone.STACK in condition.zones && sourceId in state.stack) return true
        if (state.getEntity(sourceId)?.has<com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent>() == true) return false
        val filter = condition.directlyAbove
            ?: return state.zones.any { (key, ids) -> key.zoneType in condition.zones && sourceId in ids }
        // GameState.addToZone appends, so newer cards are at higher indices.
        for ((key, cards) in state.zones) {
            if (key.zoneType != Zone.GRAVEYARD) continue
            val index = cards.indexOf(sourceId)
            if (index < 0) continue
            val above = cards.getOrNull(index + 1) ?: return false
            val context = when (ctx) {
                is Resolution -> PredicateContext.fromEffectContext(ctx.effectContext)
                is Projection -> PredicateContext(controllerId = ctx.controllerId ?: sourceId)
            }
            return predicates.matches(state, ctx.projectedStateFor(state), above, filter, context)
        }
        return false
    }

    /**
     * "if it wasn't cast or no mana was spent to cast it." The engine stamps a
     * [CastRecordComponent] on a resolving permanent only when the total mana spent to
     * cast it was greater than zero (see StackResolver.resolvePermanentSpell). So the
     * source has no cast record — or a record summing to zero — exactly when no mana was
     * spent: a free / {0} cast, or a permanent put onto the battlefield without being cast.
     * Mana paid for additional costs or cost increases on an otherwise-free cast does land
     * in the record, so such a permanent correctly fails this condition.
     */
    private fun evaluateNoManaSpentToCast(state: GameState, context: EffectContext): Boolean {
        val sourceId = context.sourceId ?: return false
        return noManaSpentToCast(state, sourceId)
    }

    /** True iff no mana at all was spent to cast [entityId] (absent record or zero total). */
    private fun noManaSpentToCast(state: GameState, entityId: EntityId): Boolean {
        val record = state.getEntity(entityId)?.get<CastRecordComponent>() ?: return true
        return record.whiteSpent + record.blueSpent + record.blackSpent +
            record.redSpent + record.greenSpent + record.colorlessSpent == 0
    }

    /**
     * Satoru-shaped batch gate: every permanent captured by the batch-enters trigger (exposed at
     * resolution under [PipelineState.TRIGGER_CAPTURED_COLLECTION]) had no mana spent to cast it.
     * An empty capture is vacuously true.
     */
    private fun evaluateNoManaSpentToCastEntered(state: GameState, context: EffectContext): Boolean {
        val captured = context.pipeline.storedCollections[PipelineState.TRIGGER_CAPTURED_COLLECTION].orEmpty()
        return captured.all { noManaSpentToCast(state, it) }
    }

    /**
     * "If one or more of them entered from [zone] or was cast from [zone]" — an *any* over the
     * batch-enters capture; the batch counterpart of
     * [evaluateTriggeringEntityEnteredOrWasCastFrom], reading the same provenance markers.
     * An empty capture is false: nothing entered from [zone].
     */
    private fun evaluateAnyEnteredOrWasCastFrom(state: GameState, zone: Zone, context: EffectContext): Boolean {
        val captured = context.pipeline.storedCollections[PipelineState.TRIGGER_CAPTURED_COLLECTION].orEmpty()
        return captured.any { entityId ->
            val entity = state.getEntity(entityId) ?: return@any false
            enteredOrWasCastFrom(entity, zone)
        }
    }

    /** Whether [entity] carries the entered-from or cast-from provenance marker for [zone]. */
    private fun enteredOrWasCastFrom(entity: com.wingedsheep.engine.state.ComponentContainer, zone: Zone): Boolean =
        castFromZoneOf(entity) == zone ||
            entity.get<com.wingedsheep.engine.state.components.battlefield.EnteredFromZoneComponent>()?.zone == zone

    /**
     * Triggering-entity counterpart of [evaluateNoManaSpentToCast] for a spell still on the stack
     * (Boromir, Warden of the Tower). The intervening-if runs before the spell resolves, so the
     * post-resolution `CastRecordComponent` isn't stamped yet — read the cast-time mana-spent totals
     * recorded on the [SpellOnStackComponent] instead. False (mana was spent) when the spell isn't
     * found / not a spell on the stack.
     */
    private fun evaluateTriggeringSpellCastWithoutPayingMana(state: GameState, context: EffectContext): Boolean {
        val entityId = context.triggeringEntityId ?: return false
        val spell = state.getEntity(entityId)
            ?.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>() ?: return false
        return spell.manaSpentWhite + spell.manaSpentBlue + spell.manaSpentBlack +
            spell.manaSpentRed + spell.manaSpentGreen + spell.manaSpentColorless == 0
    }

    /**
     * Threshold counterpart of [evaluateTriggeringSpellCastWithoutPayingMana]: true when the
     * total mana spent on the triggering spell (summed across colors + colorless on the
     * [SpellOnStackComponent]) is at least [amount]. False when the triggering entity isn't a
     * spell on the stack.
     */
    private fun evaluateTriggeringSpellManaSpentAtLeast(
        state: GameState,
        amount: Int,
        context: EffectContext
    ): Boolean {
        val entityId = context.triggeringEntityId ?: return false
        val spell = state.getEntity(entityId)
            ?.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>() ?: return false
        val total = spell.manaSpentWhite + spell.manaSpentBlue + spell.manaSpentBlack +
            spell.manaSpentRed + spell.manaSpentGreen + spell.manaSpentColorless
        return total >= amount
    }

    private fun selfCastCostChoices(context: EffectContext): Map<ChoiceSlot, Boolean>? =
        context.triggerContext?.takeIf { it.triggeringEntityId == context.sourceId }?.selfCastCostChoices

    private fun evaluateWasKicked(state: GameState, context: EffectContext): Boolean {
        selfCastCostChoices(context)?.let { return it[ChoiceSlot.KICKED] == true }
        // Kicker specifically (ChoiceSlot.KICKED) — a spell that declared a *different*
        // optional additional cost on the same rail (bargain) is not kicked.
        val kicked = context.declaredCostSlot == ChoiceSlot.KICKED
        // Check the durable cast-choices bag on the permanent first (for triggered abilities)
        val sourceId = context.sourceId ?: return kicked
        if (state.getEntity(sourceId)?.wasKickedChoice() == true) return true
        // Fall back to context (for spell resolution, e.g. kicker additional effects)
        return kicked
    }

    private fun evaluateSneakCostWasPaid(state: GameState, context: EffectContext): Boolean {
        // Durable bag on the resolved permanent first (ETB / ongoing triggered & activated reads).
        val sourceId = context.sourceId ?: return context.wasSneaked
        val flagged = state.getEntity(sourceId)
            ?.get<CastChoicesComponent>()
            ?.chosen
            ?.containsKey(ChoiceSlot.SNEAK) == true
        if (flagged) return true
        // Fall back to the resolution context (a non-permanent spell's own resolving effect,
        // e.g. The Last Ronin's Technique reading "if this spell's sneak cost was paid").
        return context.wasSneaked
    }

    private fun evaluateWebSlungCostWasPaid(state: GameState, context: EffectContext): Boolean {
        // Durable bag on the resolved permanent first (ETB / ongoing reads, e.g. Spiders-Man's
        // "if they were cast using web-slinging" enters trigger).
        val sourceId = context.sourceId ?: return context.wasWebSlung
        val flagged = state.getEntity(sourceId)
            ?.get<CastChoicesComponent>()
            ?.chosen
            ?.containsKey(ChoiceSlot.WEB_SLUNG) == true
        if (flagged) return true
        // Fall back to the resolution context for a non-permanent spell's own resolving effect.
        return context.wasWebSlung
    }

    private fun evaluateMayhemCostWasPaid(state: GameState, context: EffectContext): Boolean {
        // Durable bag on the resolved permanent first (ETB / ongoing reads); fall back to the
        // resolution context for a non-permanent spell's own resolving effect (Sandman's Quicksand).
        val sourceId = context.sourceId ?: return context.wasMayhem
        val flagged = state.getEntity(sourceId)
            ?.get<CastChoicesComponent>()
            ?.chosen
            ?.containsKey(ChoiceSlot.MAYHEM_CAST) == true
        if (flagged) return true
        return context.wasMayhem
    }

    private fun evaluateWaterbendWasPaid(state: GameState, context: EffectContext): Boolean {
        // Durable bag on the resolved permanent first (e.g. a creature cast with optional
        // waterbend whose ongoing ability reads the flag); fall back to the resolution context for
        // a non-permanent spell's own resolving effect (Ruinous Waterbending, Spirit Water Revival).
        val sourceId = context.sourceId ?: return context.wasWaterbendPaid
        val flagged = state.getEntity(sourceId)
            ?.get<CastChoicesComponent>()
            ?.chosen
            ?.containsKey(ChoiceSlot.WATERBEND_PAID) == true
        if (flagged) return true
        return context.wasWaterbendPaid
    }

    /** Compare the value locked into [slot] on [entity]'s cast-choices bag to [value] as text. */
    private fun castChoiceMatches(
        entity: com.wingedsheep.engine.state.ComponentContainer?,
        slot: ChoiceSlot,
        value: String
    ): Boolean {
        entity?.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()
            ?.additionalCostChoices?.get(slot)?.let { return it.toString() == value }
        val cv = entity?.get<CastChoicesComponent>()?.chosen?.get(slot) ?: return false
        val actual = when (cv) {
            is ChoiceValue.ColorChoice -> cv.color.name
            is ChoiceValue.ColorsChoice -> cv.colors.joinToString(",") { it.name }
            is ChoiceValue.TextChoice -> cv.text
            is ChoiceValue.NumberChoice -> cv.amount.toString()
            is ChoiceValue.EntityChoice -> cv.entityId.toString()
            is ChoiceValue.EntitiesChoice -> cv.entityIds.size.toString()
            is ChoiceValue.ModesByPlayer -> return false // Use SourceChosenModeIs to specify a player.
            ChoiceValue.Flag -> "true"
        }
        return actual.equals(value, ignoreCase = true)
    }

    private fun evaluateManaSpentToCastIncludes(
        state: GameState,
        condition: ManaSpentToCastIncludes,
        context: EffectContext
    ): Boolean {
        val sourceId = context.sourceId ?: return false
        // Read through ManaSpentReader rather than CastRecordComponent directly: that snapshot is
        // only stamped when a *permanent* spell resolves onto the battlefield, so reading it alone
        // made the condition permanently false for an instant or sorcery whose own resolution asks
        // the question ("If {U} was spent to cast this spell", the Ravnica hybrid-rider cycle) —
        // there the source is still a spell on the stack and its payment lives in
        // SpellOnStackComponent. The reader covers both zones.
        val snapshot = context.triggerContext
            ?.takeIf { it.triggeringEntityId == sourceId }?.selfCastManaSpent
        val spent = snapshot?.let {
            intArrayOf(it.whiteSpent, it.blueSpent, it.blackSpent, it.redSpent, it.greenSpent)
        } ?: ManaSpentReader.coloredBuckets(state, sourceId)
        val colorless = snapshot?.colorlessSpent ?: ManaSpentReader.colorlessSpent(state, sourceId)
        return spent[0] >= condition.requiredWhite &&
            spent[1] >= condition.requiredBlue &&
            spent[2] >= condition.requiredBlack &&
            spent[3] >= condition.requiredRed &&
            spent[4] >= condition.requiredGreen &&
            colorless >= condition.requiredColorless
    }

    private fun evaluateIsInPhase(state: GameState, condition: IsInPhase, context: EffectContext): Boolean {
        if (condition.yoursOnly && !state.isActiveTurnFor(context.controllerId)) return false
        return state.phase in condition.phases
    }

    /**
     * Soul Exchange's "if the exiled creature was a Thrull". The additional cost is fully paid
     * before the spell resolves (CR 601.2h), so by resolution the exiled object is either a card
     * sitting in exile or — when the cost exiled a *permanent* — possibly gone entirely, a token
     * having ceased to exist. Prefer the cost-time snapshot when one was captured, because it is
     * both the only reading that survives a token and the one Rule 113.7a asks for: what the
     * permanent last was on the battlefield, continuous effects included. Fall back to the card's
     * printed subtypes for exile costs paid from a non-battlefield zone, where the card is still
     * there to read and its printed line is the right answer.
     */
    private fun evaluateExiledAsCostHadSubtype(
        state: GameState,
        condition: ExiledAsCostHadSubtype,
        context: EffectContext
    ): Boolean {
        val snapshots = context.exiledAsCostSnapshots.associateBy { it.entityId }
        return context.exiledAsCostCards.any { exiledId ->
            val snapshot = snapshots[exiledId]
            if (snapshot != null) {
                snapshot.subtypes.any { it.equals(condition.subtype, ignoreCase = true) }
            } else {
                state.getEntity(exiledId)
                    ?.get<CardComponent>()
                    ?.typeLine?.subtypes
                    ?.any { it.value.equals(condition.subtype, ignoreCase = true) } == true
            }
        }
    }

    /**
     * Farrelite Priest's "if this ability has been activated four or more times this turn". The
     * tally lives on the source permanent, keyed by ability id, and the handler increments it
     * before the effect runs — so the fourth activation reads four. A modern stack object carries
     * its concrete id whether or not it tracks activations; an untracked ability still reads false
     * because its source has no tally for that id. Contexts with no concrete activated ability id
     * also read false.
     */
    private fun evaluateThisAbilityActivatedThisTurnAtLeast(
        state: GameState,
        condition: ThisAbilityActivatedThisTurnAtLeast,
        context: EffectContext
    ): Boolean {
        val abilityId = context.activatedAbilityId ?: return false
        val sourceId = context.sourceId ?: return false
        val tracker = state.getEntity(sourceId)
            ?.get<AbilityActivatedThisTurnComponent>()
            ?: return false
        return tracker.activationCount(abilityId) >= condition.count
    }

    private fun evaluateYouSacrificedPermanentThisWay(context: EffectContext): Boolean {
        return context.sacrificedPermanents.any { snapshot ->
            snapshot.controllerId == context.controllerId
        }
    }

    private fun evaluateYouWereAttackedThisStep(state: GameState, context: EffectContext): Boolean {
        return state.entities.any { (_, container) ->
            val attacking = container.get<AttackingComponent>()
            attacking != null && attacking.defenderId == context.controllerId
        }
    }

    private fun evaluateOpponentSpellOnStack(state: GameState, context: EffectContext): Boolean {
        val opponents = state.getOpponents(context.controllerId)
        return state.stack.any { entityId ->
            val container = state.getEntity(entityId) ?: return@any false
            container.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()?.casterId in opponents
        }
    }

    private fun evaluateAPlayerControlsMostOfSubtype(
        state: GameState,
        condition: APlayerControlsMostOfSubtype
    ): Boolean {
        val projected = state.projectedState
        val counts = state.turnOrder.associateWith { playerId ->
            projected.getBattlefieldControlledBy(playerId).count { entityId ->
                projected.hasSubtype(entityId, condition.subtype.value)
            }
        }
        val maxCount = counts.values.maxOrNull() ?: return false
        if (maxCount == 0) return false
        val playersWithMax = counts.count { it.value == maxCount }
        return playersWithMax == 1
    }

    private fun evaluateYouControlMostOfChosenType(
        state: GameState,
        condition: YouControlMostOfChosenType,
        context: EffectContext
    ): Boolean {
        val chosenType = context.pipeline.chosenValues[condition.chosenValueKey] ?: return false
        val projected = state.projectedState
        val controllerId = context.controllerId

        val counts = state.turnOrder.associateWith { playerId ->
            state.getBattlefield().count { entityId ->
                val controller = projected.getController(entityId)
                controller == playerId && projected.hasSubtype(entityId, chosenType) &&
                    projected.isCreature(entityId)
            }
        }

        val controllerCount = counts[controllerId] ?: 0
        if (controllerCount == 0) return false

        return counts.filter { it.key != controllerId }.all { controllerCount > it.value }
    }

    private fun evaluateTriggeringEntityWasHistoric(state: GameState, context: EffectContext): Boolean {
        val entityId = context.triggeringEntityId ?: return false
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return false
        return card.typeLine.isHistoric
    }

    /** "if it was cast" / "if you cast it from your hand" about the triggering (entering) permanent. */
    private fun evaluateTriggeringEntityWasCast(
        state: GameState,
        context: EffectContext,
        condition: TriggeringEntityWasCast,
        ctx: ConditionEvaluationContext
    ): Boolean {
        val entityId = context.triggeringEntityId ?: return false
        val origin = permanentCastOrigin(state, entityId, departedTriggeringSnapshot(context, entityId))
        if (condition.castUsing != null && condition.castUsing != origin?.castUsing) return false
        return castOriginMatches(state, origin, condition.zone, condition.caster, condition.zoneOwner, ctx)
    }

    /** The triggering permanent as it last existed, when it has left since the ability triggered (CR 608.2h). */
    private fun departedTriggeringSnapshot(context: EffectContext, entityId: EntityId) =
        context.triggerContext?.triggeringLastKnownSnapshot?.takeIf { it.entityId == entityId }
            ?: context.lastKnownSourceSnapshot?.takeIf { it.entityId == entityId }

    private fun evaluateTriggeringEntityEnteredOrWasCastFrom(
        state: GameState,
        zone: Zone,
        context: EffectContext
    ): Boolean {
        val entityId = context.triggeringEntityId ?: return false
        // The triggering permanent may have left since the ability triggered (Fblthp shuffled
        // away in response to its own enters trigger): the zone change stripped its provenance
        // markers, so read the last-known record frozen for it (CR 608.2h).
        departedTriggeringSnapshot(context, entityId)?.let {
            return it.castFromZone == zone || it.enteredFromZone == zone
        }
        val entity = state.getEntity(entityId) ?: return false
        return enteredOrWasCastFrom(entity, zone)
    }

    private fun evaluateTriggeringEntityWasNotPutByThisSource(
        state: GameState,
        context: EffectContext
    ): Boolean {
        val triggeringId = context.triggeringEntityId ?: return true
        val sourceId = context.sourceId ?: return true
        val marker = state.getEntity(triggeringId)?.get<EnteredViaAbilityComponent>()
        return marker?.sourceId != sourceId
    }

    private fun evaluateTriggeringSpellHasSingleTarget(
        state: GameState,
        context: EffectContext
    ): Boolean {
        val entityId = context.triggeringEntityId ?: return false
        val targets = state.getEntity(entityId)
            ?.get<com.wingedsheep.engine.state.components.stack.TargetsComponent>()
            ?.targets
            ?: return false
        return targets.size == 1
    }

    private fun evaluateTargetFilterMatch(
        state: GameState,
        filter: GameObjectFilter,
        target: com.wingedsheep.engine.state.components.stack.ChosenTarget?,
        context: EffectContext
    ): Boolean {
        if (target == null) return false
        val entityId = when (target) {
            is com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent -> target.entityId
            is com.wingedsheep.engine.state.components.stack.ChosenTarget.Player -> return false
            is com.wingedsheep.engine.state.components.stack.ChosenTarget.Spell -> target.spellEntityId
            is com.wingedsheep.engine.state.components.stack.ChosenTarget.Card -> target.cardId
        }
        val predicateContext = PredicateContext.fromEffectContext(context)
        val projected = state.projectedState
        return predicates.matches(state, projected, entityId, filter, predicateContext)
    }

    /**
     * Evaluate "if a player is dealt damage this way" — true when the context target at the given
     * index is a player target. Used by Sonic Shrieker to gate its discard follow-up on the
     * damaged "any target" having been a player. Permanent/spell/card targets return false.
     */
    private fun evaluateTargetIsPlayer(
        condition: TargetIsPlayer,
        context: EffectContext
    ): Boolean {
        val target = context.positionalTarget(condition.targetIndex) ?: return false
        return target is com.wingedsheep.engine.state.components.stack.ChosenTarget.Player
    }

    /**
     * Evaluate "if excess damage was dealt this way" — true when the target creature's
     * marked damage strictly exceeds its (projected) toughness. Chained after a `DealDamage`
     * step in a composite, so the marked-damage component reflects damage just dealt by
     * the preceding step (Composite doesn't interleave SBA or fire other triggers between
     * its sub-effects, so for the canonical pipeline no other source contributes marked
     * damage in scope).
     *
     * The non-creature and not-on-battlefield branches return false defensively — under
     * `target(TargetFilter.Creature)` + a `then` sequence they can't fire, but they keep this condition safe
     * if a future caller wraps it in a longer chain that crosses SBA or re-targets.
     */
    /**
     * "If the target is tapped": resolve the context target to a battlefield permanent and read its
     * [TappedComponent]. Non-permanent targets and permanents no longer on the battlefield return
     * false. Used by Shackle Slinger to branch between stunning a tapped target and tapping an
     * untapped one.
     */
    /**
     * "If [the target] is a creature card": resolve the chosen target and test its *underlying
     * card's* printed type, not projected state. This is the correct test for a face-down permanent
     * — while face down it projects as a typeless 2/2 Creature regardless of what it really is, so
     * "creature card" must read the hidden card itself (CR 708.2). Non-permanent / player targets
     * return false.
     */
    private fun evaluateTargetIsCreatureCard(
        state: GameState,
        condition: TargetIsCreatureCard,
        context: EffectContext
    ): Boolean {
        val target = context.positionalTarget(condition.index) ?: return false
        // Works whether the target is a battlefield permanent (face-down reveal) or a card in another
        // zone — a graveyard card exiled by Agatha's Soul Cauldron is a ChosenTarget.Card. Both expose
        // the underlying entity, whose CardComponent still carries the printed type after it moves.
        val entityId = when (target) {
            is com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent -> target.entityId
            is com.wingedsheep.engine.state.components.stack.ChosenTarget.Card -> target.cardId
            else -> return false
        }
        return state.getEntity(entityId)?.get<CardComponent>()?.typeLine?.isCreature == true
    }

    private fun evaluateTargetIsSpellOnStack(
        condition: TargetIsSpellOnStack,
        context: EffectContext
    ): Boolean =
        context.positionalTarget(condition.index) is
            com.wingedsheep.engine.state.components.stack.ChosenTarget.Spell

    private fun evaluateTargetIsTapped(
        state: GameState,
        condition: TargetIsTapped,
        context: EffectContext
    ): Boolean {
        val target = context.positionalTarget(condition.targetIndex) ?: return false
        val entityId = (target as? com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent)
            ?.entityId ?: return false
        if (entityId !in state.getBattlefield()) return false
        return state.getEntity(entityId)?.has<TappedComponent>() == true
    }

    /**
     * "If the target is this permanent (the source)": resolve the context target and compare its
     * entity id to the ability's source. Non-permanent targets and a missing source return false.
     * Wrapped in `Not` by Arid Archway to express "another" (a returned land that isn't itself).
     */
    private fun evaluateTargetIsSource(
        condition: TargetIsSource,
        context: EffectContext
    ): Boolean {
        val sourceId = context.sourceId ?: return false
        val target = context.positionalTarget(condition.targetIndex) ?: return false
        val entityId = (target as? com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent)
            ?.entityId ?: return false
        return entityId == sourceId
    }

    private fun evaluateTargetMarkedDamageExceedsToughness(
        state: GameState,
        condition: TargetMarkedDamageExceedsToughness,
        context: EffectContext
    ): Boolean {
        val target = context.positionalTarget(condition.targetIndex) ?: return false
        val entityId = (target as? com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent)
            ?.entityId ?: return false
        if (entityId !in state.getBattlefield()) return false
        val projected = state.projectedState
        if (!projected.isCreature(entityId)) return false
        val marked = state.getEntity(entityId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.DamageComponent>()
            ?.amount ?: 0
        // Past lethal: toughness, or power under a lethal-damage-by-power rule (Zilortha).
        return marked > projected.lethalDamageThreshold(entityId)
    }

    /**
     * CR-style "most common color among all permanents": tally each of the five colors across
     * every battlefield permanent (multicolored permanents count once per color), find the
     * highest tally, and check whether the targeted permanent shares any color tied for that
     * highest tally. Uses projected colors so color-changing continuous effects are respected.
     */
    private fun evaluateTargetSharesMostCommonColor(
        state: GameState,
        condition: TargetSharesMostCommonColor,
        context: EffectContext
    ): Boolean {
        val target = context.positionalTarget(condition.targetIndex) ?: return false
        val entityId = (target as? com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent)
            ?.entityId ?: return false
        val projected = state.projectedState
        return projected.getColors(entityId).any { it in mostCommonColors(state, projected) }
    }

    /**
     * "If another permanent with the same name as the target is on the battlefield": resolve the
     * target permanent, read its card name, and return true when at least one *other* battlefield
     * permanent shares that exact name. The target itself is excluded so a single copy never
     * satisfies its own check.
     *
     * A face-down permanent has no name (CR 708.2), so it neither matches anything (as the target)
     * nor counts as a same-named permanent (as a candidate) — face-down entities are skipped on
     * both sides even though they retain a hidden [CardComponent.name].
     */
    private fun evaluateAnotherPermanentWithSameNameAsTarget(
        state: GameState,
        condition: AnotherPermanentWithSameNameAsTarget,
        context: EffectContext
    ): Boolean {
        val target = context.positionalTarget(condition.targetIndex) ?: return false
        val entityId = (target as? com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent)
            ?.entityId ?: return false
        val targetEntity = state.getEntity(entityId) ?: return false
        val projected = state.projectedState
        val targetName = com.wingedsheep.engine.mechanics.ObjectNames.of(targetEntity, projected.getName(entityId))
            ?: return false
        return state.getBattlefield().any { otherId ->
            if (otherId == entityId) return@any false
            val other = state.getEntity(otherId) ?: return@any false
            com.wingedsheep.engine.mechanics.ObjectNames.share(
                com.wingedsheep.engine.mechanics.ObjectNames.of(other, projected.getName(otherId)), targetName
            )
        }
    }

    /**
     * The set of colors tied for most common among all battlefield permanents. Colors are the
     * projected-state color strings (`Color.name`); a multicolored permanent contributes to each
     * of its colors. Empty when no permanent has a color.
     */
    private fun mostCommonColors(
        state: GameState,
        projected: ProjectedState,
        permanents: Iterable<EntityId> = state.getBattlefield()
    ): Set<String> {
        val colorCounts = mutableMapOf<String, Int>()
        for (permanentId in permanents) {
            for (color in projected.getColors(permanentId)) {
                colorCounts[color] = (colorCounts[color] ?: 0) + 1
            }
        }
        val maxCount = colorCounts.values.maxOrNull() ?: return emptySet()
        if (maxCount == 0) return emptySet()
        return colorCounts.filterValues { it == maxCount }.keys
    }

    private fun evaluateTriggeringSpellFilterMatch(
        state: GameState,
        filter: GameObjectFilter,
        context: EffectContext
    ): Boolean {
        // Match the triggering spell by its static card characteristics so the check stays correct
        // even after the spell has left the stack. Composes with PlayerCastSpellsThisTurn (via
        // Conditions.YouCastFirstSpellOfTypeThisTurn) to express "first X spell this turn" — this
        // guard is what stops a non-matching cast from satisfying that count-based payoff.
        val ref = context.objectReferences.triggering
        val departed = ref?.let(state::departedSpell)
        val triggeringId = context.triggeringEntityId ?: ref?.takeIf { departed != null }?.entityId ?: return false
        val spell = departed ?: state.spellOrLastKnown(triggeringId)
        val entity = spell ?: state.getEntity(triggeringId) ?: return false
        val card = entity.get<CardComponent>() ?: return false
        val triggeringRecord = CastSpellRecord(
            manaCost = card.manaCost,
            typeLine = card.typeLine,
            // On the stack an {X} counts as its chosen X (CR 202.3e), matching the SpellCastEvent.
            manaValue = spell?.let(ManaValues::ofStackSpell) ?: ManaValues.of(state, triggeringId, card),
            colors = if (departed != null) card.colors else state.projectedState.colorSetOf(triggeringId),
            isFaceDown = entity.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>(),
            name = com.wingedsheep.engine.mechanics.ObjectNames.of(entity)
        )
        return predicates.matchesFilter(triggeringRecord, filter, PredicateContext.fromEffectContext(context), state, spell)
    }

    private fun evaluateFirstSpellPaidWithTreasureMana(
        state: GameState,
        context: EffectContext
    ): Boolean {
        val records = state.spellsCastThisTurnByPlayer[context.controllerId] ?: return false
        return records.count { com.wingedsheep.sdk.core.Subtype.TREASURE in it.spentManaSubtypes } == 1 &&
            records.lastOrNull()?.spentManaSubtypes?.contains(com.wingedsheep.sdk.core.Subtype.TREASURE) == true
    }

    private fun evaluateCollectionContainsMatch(
        state: GameState,
        condition: CollectionContainsMatch,
        context: EffectContext
    ): Boolean {
        val collection = context.pipeline.storedCollections[condition.collection] ?: return false
        if (collection.isEmpty()) return false
        if (condition.filter == GameObjectFilter.Any) return true
        val predicateContext = PredicateContext.fromEffectContext(context)
        val unknown = context.pipeline.storedCollections[
            com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.UNDEFINED + ":" + condition.collection
        ].orEmpty().toSet()
        return collection.any { entityId ->
            val filter = if (entityId in unknown) com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations
                .filterForUndefinedCharacteristics(condition.filter) ?: return@any false else condition.filter
            predicates.matches(state, state.projectedState, entityId, filter, predicateContext)
        }
    }

    /**
     * CR 205.2a — two cards "share a card type" when their printed card-type sets intersect.
     * True iff some card type appears on at least two distinct cards in the collection. Reads the
     * cards' printed [com.wingedsheep.sdk.core.CardType]s (the cards are off the battlefield — in
     * the graveyard after a mill — so base characteristics are the right source).
     */
    private fun evaluateCollectionSharesCardType(
        state: GameState,
        condition: CollectionSharesCardType,
        context: EffectContext
    ): Boolean {
        val collection = context.pipeline.storedCollections[condition.collection] ?: return false
        val unknown = context.pipeline.storedCollections[
            com.wingedsheep.engine.handlers.effects.EffectDiscardDestinations.UNDEFINED + ":" + condition.collection
        ].orEmpty().toSet()
        if (condition.all) {
            // "All of those cards share a card type": one card type common to every card.
            val typeSets = collection.filter { it !in unknown }.map { entityId ->
                state.getEntity(entityId)?.get<CardComponent>()?.typeLine?.cardTypes.orEmpty()
            }
            if (typeSets.isEmpty()) return false
            return typeSets.reduce { acc, types -> acc intersect types }.isNotEmpty()
        }
        if (collection.size < 2) return false
        val seenTypes = mutableSetOf<com.wingedsheep.sdk.core.CardType>()
        for (entityId in collection) {
            if (entityId in unknown) continue
            val cardTypes = state.getEntity(entityId)?.get<CardComponent>()?.typeLine?.cardTypes ?: continue
            if (cardTypes.any { it in seenTypes }) return true
            seenTypes += cardTypes
        }
        return false
    }
}
