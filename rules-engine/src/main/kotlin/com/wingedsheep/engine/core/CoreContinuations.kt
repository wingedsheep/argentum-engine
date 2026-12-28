package com.wingedsheep.engine.core

import com.wingedsheep.engine.event.PendingTrigger
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import kotlinx.serialization.Serializable

/**
 * Resume placing a triggered ability on the stack after targets have been selected.
 *
 * When a triggered ability requires targets (like Fire Imp's "deal 1 damage to any target"),
 * we cannot put it directly on the stack. Instead, we pause to ask the player for targets,
 * storing this continuation to remember which ability we're processing.
 *
 * @property sourceId The permanent that has the triggered ability
 * @property sourceName Name of the source card for display
 * @property controllerId The player who controls the triggered ability
 * @property effect The effect to execute when the ability resolves
 * @property description Human-readable description of the ability
 */
@Serializable
data class TriggeredAbilityContinuation(
    val sourceId: EntityId,
    val sourceName: String,
    val sourceBattlefieldTimestamp: Long? = null,
    /** The departed source's last-known snapshot, carried from
     *  [com.wingedsheep.engine.event.PendingTrigger.lastKnownSourceSnapshot] across this pause. */
    val lastKnownSourceSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment =
        com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val controllerId: EntityId,
    val effect: Effect,
    val description: String,
    /** Definition-scoped identity of the triggered ability (see
     *  [com.wingedsheep.sdk.scripting.AbilityIdentity]); preserved across target selection so the
     *  stack object built on resume carries it. Null for sources with no card definition. */
    val abilityIdentity: com.wingedsheep.sdk.scripting.AbilityIdentity? = null,
    /** Everything the trigger event said about why this ability fired — damage amount, last-known
     *  power, scry count, clash outcome, captured batch, the trigger's own X, … — carried whole across
     *  target selection so the stack object built on resume sees exactly what an untargeted trigger
     *  would (see [com.wingedsheep.engine.event.TriggerContext]). */
    val triggerContext: com.wingedsheep.engine.event.TriggerContext? = null,
    val elseEffect: Effect? = null,
    val targetRequirements: List<TargetRequirement> = emptyList(),
    /** Non-null while dependent targets are being chosen, one requirement at a time — the targets
     *  chosen so far, one list per requirement slot (a trailing "up to five" slot holds several). */
    val sequentialTargets: List<List<EntityId>>? = null,
    /** Pipeline state carried from a `ReflexiveTriggerEffect`'s action half, preserved across target
     *  selection so the stack object built on resume carries it (CR 603.12). Null otherwise. */
    val carriedPipeline: com.wingedsheep.engine.handlers.PipelineState? = null,
    /** The ability's intervening-"if" (CR 603.4), preserved across target selection so the stack
     *  object built on resume can re-check it as it resolves. See
     *  [com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent.interveningIf]. */
    val interveningIf: com.wingedsheep.sdk.scripting.conditions.Condition? = null,
    /** The ability is a backup ability — see
     *  [com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent.isBackup]. */
    val isBackup: Boolean = false,
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    /** What the stack object must also carry; see the fields of the same name on
     *  [com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent]. */
    val sagaChapterInfo: com.wingedsheep.engine.event.SagaChapterInfo? = null,
    val granterId: EntityId? = null,
    val sourceFaceChanges: Int? = null
) : AnswerContinuation {
    /** The stack object the ability becomes once its targets are chosen, doing [effect]. */
    fun onStack(effect: Effect = this.effect) = com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent(
        resolvingTriggeredAbility = resolvingTriggeredAbility,
        // While this object is on the stack its condition must not queue it again (CR 603.8).
        stateTriggerAbilityId = resolvingTriggeredAbility?.takeIf {
            it.trigger == com.wingedsheep.sdk.scripting.EventPattern.StateConditionMetEvent
        }?.id,
        sourceId = sourceId,
        sourceName = sourceName,
        sourceBattlefieldTimestamp = sourceBattlefieldTimestamp,
        lastKnownSourceSnapshot = lastKnownSourceSnapshot,
        objectReferences = objectReferences,
        controllerId = controllerId,
        effect = effect,
        description = description,
        abilityIdentity = abilityIdentity,
        // The whole record survives the target-selection pause — including a batch trigger's
        // captured objects, so a payoff that says "from among them" still finds them
        // (CR 603.2c; Kaya, Spirits' Justice is a batch trigger that also targets).
        triggerContext = triggerContext,
        xValue = triggerContext?.xValue,
        carriedPipeline = carriedPipeline,
        interveningIf = interveningIf,
        isBackup = isBackup,
        sagaChapterInfo = sagaChapterInfo,
        granterId = granterId,
        sourceFaceChanges = sourceFaceChanges
    )
}

/**
 * Resume placing a triggered ability on the stack after the player distributes damage.
 *
 * When a triggered ability uses DividedDamageEffect and has multiple targets,
 * we first ask for targets (via TriggeredAbilityContinuation), then pause again
 * to ask how to divide the damage among those targets. Once the distribution is
 * chosen, the ability goes on the stack with the distribution locked in.
 *
 * @property sourceId The permanent that has the triggered ability
 * @property sourceName Name of the source card for display
 * @property controllerId The player who controls the triggered ability
 * @property effect The effect to execute when the ability resolves
 * @property description Human-readable description of the ability
 * @property selectedTargets The targets already chosen in the previous step
 * @property targetRequirements The target requirements for the ability
 * @property totalDamage The total damage to distribute
 */
@Serializable
data class TriggerDamageDistributionContinuation(
    val sourceId: EntityId,
    val sourceName: String,
    val sourceBattlefieldTimestamp: Long? = null,
    /** The departed source's last-known snapshot, carried from
     *  [com.wingedsheep.engine.event.PendingTrigger.lastKnownSourceSnapshot] across this pause. */
    val lastKnownSourceSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment =
        com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val controllerId: EntityId,
    val effect: Effect,
    val description: String,
    /** Definition-scoped identity of the triggered ability (see
     *  [com.wingedsheep.sdk.scripting.AbilityIdentity]); preserved across damage distribution so
     *  the stack object built on resume carries it. Null for sources with no card definition. */
    val abilityIdentity: com.wingedsheep.sdk.scripting.AbilityIdentity? = null,
    /** The trigger's whole [com.wingedsheep.engine.event.TriggerContext], carried on through this
     *  second pause so it reaches the stack object alongside the distribution. */
    val triggerContext: com.wingedsheep.engine.event.TriggerContext? = null,
    val selectedTargets: List<ChosenTarget>,
    val targetRequirements: List<TargetRequirement>,
    val totalDamage: Int,
    /** The ability's intervening-"if" (CR 603.4), preserved across the distribution decision so the
     *  stack object built on resume can re-check it as it resolves. */
    val interveningIf: com.wingedsheep.sdk.scripting.conditions.Condition? = null,
    val isBackup: Boolean = false,
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    val carriedPipeline: com.wingedsheep.engine.handlers.PipelineState? = null,
    /** What the stack object must also carry; see the fields of the same name on
     *  [com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent]. */
    val sagaChapterInfo: com.wingedsheep.engine.event.SagaChapterInfo? = null,
    val granterId: EntityId? = null,
    val sourceFaceChanges: Int? = null
) : AnswerContinuation

/**
 * Resume spell resolution after target or mode selection.
 *
 * @property spellId The spell entity on the stack
 * @property casterId The player who cast the spell
 */
@Serializable
data class ResolveSpellContinuation(
    val spellId: EntityId,
    val casterId: EntityId
) : AnswerContinuation

/**
 * Pre-pushed by [com.wingedsheep.engine.handlers.effects.composite.GatedEffectExecutor] for a
 * [com.wingedsheep.sdk.scripting.effects.Gate.DoAction] gate, before executing the gated action.
 * Auto-resumes once the action's own continuation stack has fully resolved; evaluates
 * [successCriterion] against the snapshot to decide whether to dispatch [then] or [otherwise].
 *
 * This is the *action-drain* counterpart to [GatedEffectContinuation] (which resumes on a yes/no
 * decision): a [Gate.DoAction] has no decision to answer, so the auto-resumer picks it up when the
 * action's own continuations have drained.
 *
 * @property then Effect to run iff the action accomplished its work (the gate's `then`).
 * @property otherwise Effect to run iff the action did nothing (the gate's `otherwise`).
 * @property snapshot Pre-execution data the criterion needs to compute the delta
 *           (e.g., destination zone size before the action ran).
 */
@Serializable
data class GatedActionContinuation(
    val then: Effect,
    val otherwise: Effect?,
    val successCriterion: SuccessCriterion,
    val snapshot: GatedActionSnapshot,
    val effectContext: EffectContext
) : AutomaticContinuation

/**
 * Probe data captured before [GatedActionContinuation]'s action ran.
 *
 * For pipeline-shaped actions ending in a `MoveCollectionEffect`, [destinationZoneOwner]
 * + [destinationZoneType] identify a zone whose pre-action size is stored in
 * [destinationZonePreSize]; the criterion evaluates "did the zone grow."
 *
 * Atomic action probes (life paid, sacrifice count, damage dealt) will add their own
 * fields here as they're implemented — this snapshot is intentionally extensible
 * rather than a sealed union of probe modes, since one action may need multiple
 * probes simultaneously.
 */
@Serializable
data class GatedActionSnapshot(
    val destinationZoneOwner: EntityId? = null,
    val destinationZoneType: Zone? = null,
    val destinationZonePreSize: Int = 0
)

/**
 * Resume after player makes a yes/no choice (may abilities).
 *
 * @property playerId The player who made the choice
 * @property sourceId The spell/ability with the may clause
 * @property sourceName Name of the source
 * @property effectIfYes The effect to execute if player chose yes
 * @property effectIfNo The effect to execute if player chose no (usually null/no-op)
 */
@Serializable
data class MayAbilityContinuation(
    val playerId: EntityId,
    val sourceName: String?,
    val effectIfYes: Effect?,
    val effectIfNo: Effect?,
    val effectContext: EffectContext
) : AnswerContinuation

/**
 * One replacement that would perform its effect *instead of* a keyword action — a
 * [com.wingedsheep.sdk.scripting.ReplaceKeywordAction] found by
 * [com.wingedsheep.engine.handlers.effects.KeywordActionReplacements.collectInstead].
 *
 * @property sourceId The card that printed it (on the battlefield, or in a graveyard).
 * @property controllerId Its controller — the graveyard's owner for a graveyard card.
 * @property optional "You may instead": [controllerId] answers yes or no.
 */
@Serializable
data class KeywordActionInsteadOffer(
    val sourceId: EntityId,
    val controllerId: EntityId,
    val sourceName: String,
    val replacementEffect: Effect,
    val optional: Boolean
)

/**
 * Resume a keyword action after its first optional [offers] entry was put to the player
 * (CR 614.1a — "if you would learn, you may instead …"). Yes runs that offer's replacement effect,
 * rooted at its own source, and the action never happens. No moves on to the remaining offers, then
 * to [reissue] — the action again with its replacements marked applied — in [actionContext].
 *
 * @property actionContext The context the keyword action was performed in (the learning player's).
 */
@Serializable
data class KeywordActionInsteadContinuation(
    val action: com.wingedsheep.engine.handlers.effects.ReplaceableKeywordAction,
    val offers: List<KeywordActionInsteadOffer>,
    val reissue: Effect,
    val actionContext: EffectContext
) : AnswerContinuation

/**
 * Resume a [com.wingedsheep.sdk.scripting.effects.GatedEffect] after its gate has been
 * resolved by a yes/no decision.
 *
 * The unified frame for the decision-driven gate kinds ([Gate.MayDecide], [Gate.MayPay]):
 * the executor pauses with a [YesNoDecision], and this continuation carries everything the
 * resumer needs to dispatch the right branch in the canonical order — run [then] on success
 * (for [Gate.MayPay], paying [Gate.MayPay.cost] first), or [otherwise] on a decline.
 *
 * [effectContext] carries the locked `targets` so a targeted [then] (e.g. "you may pay {2};
 * if you do, destroy target creature") resolves against the trigger-time target rather than
 * re-choosing one — see the engine load-bearing rule on propagating targets.
 *
 * @property gate The gate that was offered (determines how a "yes" is consumed).
 * @property then Effect to run iff the gate succeeds.
 * @property otherwise Effect to run iff the gate fails / is declined.
 */
@Serializable
data class GatedEffectContinuation(
    val gate: Gate,
    val then: Effect,
    val otherwise: Effect?,
    val effectContext: EffectContext
) : AnswerContinuation

/**
 * Resume after the player picks a card (or declines) for [MayRevealCardFromHandEffect].
 *
 * @property revealerId The player who was asked to reveal
 * @property sourceId The source of the reveal effect (e.g. the entering shadowland)
 * @property sourceName Name of the source for prompts/events
 * @property otherwise Effect to run when the player declines or submits an empty selection
 * @property effectContext Effect context propagated to [otherwise] so `EffectTarget.Self`,
 *                          chosen targets, controller, etc. resolve correctly
 */
@Serializable
data class MayRevealCardFromHandContinuation(
    val revealerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val otherwise: Effect?,
    val effectContext: EffectContext,
) : AnswerContinuation

/**
 * Resume after the player chooses to behold (or declines) for
 * [com.wingedsheep.sdk.scripting.effects.BeholdEffect].
 *
 * @property beholderId The player who was asked to behold
 * @property sourceName Name of the source for prompts/events
 * @property handOptionIds The subset of the decision options that live in the beholder's hand
 *                          (revealed when chosen); battlefield options are merely chosen.
 * @property ifBeheld Effect to run when the player successfully beholds
 * @property effectContext Effect context propagated to [ifBeheld] / [otherwise]
 * @property otherwise Effect to run when the player declines to behold
 */
@Serializable
data class BeholdContinuation(
    val beholderId: EntityId,
    val sourceName: String?,
    val handOptionIds: Set<EntityId>,
    val ifBeheld: Effect?,
    val effectContext: EffectContext,
    val otherwise: Effect? = null,
) : AnswerContinuation

/** An already suspended pre-resolution consent question from a saved game. New triggers
 * announce targets first and use GatedEffectContinuation for resolution consent. */
@Serializable
data class MayTriggerContinuation(
    val trigger: PendingTrigger,
    val targetRequirement: TargetRequirement
) : AnswerContinuation

/**
 * Resume a triggered ability after its controller picks *which* opponent chooses its
 * "… of an opponent's choice" target (Mausoleum Turnkey: "return target creature card of an
 * opponent's choice from your graveyard to your hand").
 *
 * The multiplayer-only half of the flow: with a single opponent `TriggerProcessor` pins the decider
 * outright and never raises this frame, exactly as `ActivateAbilityHandler` does for the activated
 * twin ([OpponentTargetChooserContinuation]). The resumer pins the chosen opponent onto
 * the trigger and re-enters target selection, so the target decision itself is raised by the one
 * ordinary code path.
 *
 * @property trigger The pending trigger, still unpinned.
 * @property targetRequirement The trigger's primary target requirement, as `processTargetedTrigger`
 *   takes it.
 * @property opponentIds The opponents offered, in the order their names were listed — the response
 *   is an index into this list.
 */
@Serializable
data class TriggerOpponentChooserContinuation(
    val trigger: PendingTrigger,
    val targetRequirement: TargetRequirement,
    val opponentIds: List<EntityId>
) : AnswerContinuation

/**
 * One snapshotted iteration item of a [com.wingedsheep.sdk.scripting.effects.ForEachEffect].
 * The variant corresponds to (but is deliberately decoupled from) the effect's
 * [com.wingedsheep.sdk.scripting.effects.IterationSpace]: targets iterate [OfTarget],
 * players iterate [OfPlayer], collections/groups iterate [OfEntity], colors iterate
 * [OfColor], counter kinds iterate [OfCounterKind]. Serializable so a [ForEachContinuation] can carry the remaining items
 * across a mid-iteration pause.
 */
@Serializable
sealed interface ForEachItem {
    @Serializable
    data class OfTarget(val target: ChosenTarget) : ForEachItem

    /**
     * [boundNumbers] and [keptCollections] carry a pass's per-player binding across a pause:
     * a captured-controller pass (`ForEachCapturedControllerEffect`) binds its count variable and
     * keeps every outer collection (`null`); the plain player space keeps only the collections its
     * `IterationSpace.Players.readsCollections` names (none by default).
     */
    @Serializable
    data class OfPlayer(
        val playerId: EntityId,
        val boundNumbers: Map<String, Int> = emptyMap(),
        val keptCollections: Set<String>? = emptySet(),
        val paidX: Int? = null
    ) : ForEachItem

    @Serializable
    data class OfEntity(val entityId: EntityId, val pairedPlayer: EntityId? = null) : ForEachItem

    @Serializable
    data class OfColor(val color: com.wingedsheep.sdk.core.Color) : ForEachItem

    @Serializable
    data class OfCounterKind(val counterType: com.wingedsheep.sdk.core.CounterType) : ForEachItem
}

/**
 * Continuation for [com.wingedsheep.sdk.scripting.effects.ForEachEffect] — one frame for
 * every iteration space (targets, players, collection, group, colors).
 *
 * Pre-pushed before each iteration's body executes; when the body pauses for a decision,
 * this frame remains beneath the body's own frames so the remaining iterations resume
 * after the decision resolves. The full effect is carried so the resumer can re-bind the
 * per-iteration context for the effect's space.
 *
 * @property remainingItems The snapshotted items still to process
 * @property effect The ForEach effect being iterated (space + body)
 * @property effectContext The outer execution context (re-bound per iteration)
 */
@Serializable
data class ForEachContinuation(
    val remainingItems: List<ForEachItem>,
    val effect: com.wingedsheep.sdk.scripting.effects.ForEachEffect,
    val effectContext: EffectContext
) : AutomaticContinuation

/**
 * Continuation for RepeatWhileEffect.
 *
 * Stores the full body effect and repeat condition so the loop can re-execute.
 * For PlayerChooses conditions, the decider is resolved once and stored as
 * resolvedDeciderId to avoid re-resolving EffectTarget on subsequent iterations.
 *
 * Two phases:
 * - AFTER_BODY: Pre-pushed before body executes. Found in checkForMoreContinuations
 *   after the body (or its sub-effects) complete. Transitions to asking the condition.
 * - AFTER_DECISION: Waiting for the player's yes/no answer (PlayerChooses only).
 *
 * @property body The effect to execute each iteration
 * @property repeatCondition The serialized repeat condition
 * @property resolvedDeciderId For PlayerChooses — the resolved player entity ID
 * @property sourceId The spell/ability that caused this effect
 * @property sourceName Name of the source for display
 * @property controllerId The controller of the effect
 * @property xValue The X value (if applicable)
 * @property targets The chosen targets (for effect context)
 * @property phase Current phase of the repeat loop
 * @property bodyCollections Pipeline collections produced by *this pass's* body, captured when the
 *   body paused for a decision. The AFTER_BODY resumer feeds these to the repeat condition as
 *   bodyOutputs — mirroring the synchronous path, where the body's own outputs (e.g. `putting`,
 *   the land put this pass) are what a WhileCondition evaluates. Kept separate from [effectContext]
 *   on purpose: [effectContext] must stay the pristine pre-loop context so the *next* iteration
 *   re-gathers fresh (a stale collection leaking forward would mask the next pass and the loop
 *   would never terminate — see RepeatWhileExecutor.executeIteration).
 * @property bodyNumbers [bodyCollections]' twin for pipeline numbers stored this pass — a die
 *   result a `PlayerChooses.onlyIf` reads must survive the body pausing just as a collection does.
 * @property collectCollections The effect's body-collection → aggregate map
 *   ([com.wingedsheep.sdk.scripting.effects.RepeatWhileEffect.collectCollections]).
 * @property accumulatedCollections The aggregates folded from every *completed* pass before this
 *   one. It rides the frame rather than [effectContext], which stays the pre-loop context; each
 *   pass's body is run with the aggregates laid over it, so it can read what earlier passes
 *   collected. Published to the frame beneath once the loop stops.
 */
@Serializable
data class RepeatWhileContinuation(
    val body: Effect,
    val repeatCondition: com.wingedsheep.sdk.scripting.effects.RepeatCondition,
    val resolvedDeciderId: EntityId? = null,
    val sourceName: String?,
    val effectContext: EffectContext,
    val bodyCollections: Map<String, List<EntityId>> = emptyMap(),
    val bodyNumbers: Map<String, Int> = emptyMap(),
    val collectCollections: Map<String, String> = emptyMap(),
    val accumulatedCollections: Map<String, List<EntityId>> = emptyMap()
) : AutomaticContinuation

/** The loop's player-choice phase; the body tail itself is automatic work. */
@Serializable
data class RepeatWhileDecisionContinuation(
    val loop: RepeatWhileContinuation,
) : AnswerContinuation

/**
 * Resume after the flipper answers "flip another coin?" during a
 * [com.wingedsheep.sdk.scripting.effects.FlipCoinsUntilLossEffect] (Fiery Gambit).
 *
 * [winsSoFar] is the whole reason this frame exists. The tally cannot ride the pipeline between
 * flips: pipeline `storedNumbers` only reach a consumer on the result that publishes them, so a
 * per-flip tally would be dropped at each pause and the card would pay out differently depending on
 * whether a prompt was raised — the "pipeline numbers lost across pause" shape. Carrying it in the
 * frame, and publishing once when the run ends, is the same idiom as
 * [PayManaCostRepeatedlyContinuation]'s count.
 *
 * @property flipperId The player flipping — resolved once, so the run stays with them.
 * @property storeWinsAs Pipeline variable the final tally is published under.
 * @property winsSoFar Flips won *before* the next flip; the answer "stop" publishes exactly this.
 * @property sourceId The spell or ability doing the flipping, for the coin-flip events' source.
 */
@Serializable
data class FlipCoinsUntilLossContinuation(
    val flipperId: EntityId,
    val storeWinsAs: String,
    val winsSoFar: Int,
    val sourceId: EntityId?,
    val maxFlips: Int? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
) : AnswerContinuation

/**
 * Resume a coin flip after the flipper says which of the coins to keep — the pause a
 * [com.wingedsheep.sdk.scripting.FlipAdditionalCoins] replacement (Krark's Thumb) introduces into
 * every coin-flip executor.
 *
 * One frame serves all four flip effects because the *only* thing the pause interrupts is producing
 * the results; what each effect does with them afterwards is decided from [effect] on resume. That
 * is why [effect] and [effectContext] are carried whole rather than the four executors each getting
 * a frame of their own: the sub-effect a [com.wingedsheep.sdk.scripting.effects.FlipCoinEffect]
 * runs on a win needs the original context's targets, and re-deriving them field by field is how
 * continuations lose them.
 *
 * A batch can owe several answers (one per coin whose replacement came up mixed), so resuming may
 * push this same frame again — [pending] carries how far the batch got.
 *
 * @property effect The flip effect that was executing; decides what happens once the coins settle.
 * @property effectContext The context that effect was running under, restored verbatim on resume.
 * @property pending The batch part-way through being resolved (see
 *   [com.wingedsheep.engine.handlers.effects.CoinFlipService.PendingCoinFlipChoice]).
 * @property winsSoFar Only meaningful for
 *   [com.wingedsheep.sdk.scripting.effects.FlipCoinsUntilLossEffect]: flips won before this one, so
 *   the run's tally survives the extra pause exactly as it survives the "flip again?" one.
 */
@Serializable
data class CoinFlipChoiceContinuation(
    val effect: Effect,
    val effectContext: EffectContext,
    val pending: com.wingedsheep.engine.handlers.effects.CoinFlipService.PendingCoinFlipChoice,
    val winsSoFar: Int = 0
) : AnswerContinuation

/**
 * Pre-pushed before executing a `ReflexiveTriggerEffect`'s action half. Auto-resumed after the
 * action completes to emit a [com.wingedsheep.engine.core.ReflexiveAbilityTriggeredEvent] — CR
 * 603.12's "when you do" reflexive triggered ability is a genuinely separate stack object, not
 * something resolved inline, so this continuation's only job is to notice the action finished and
 * fire the event that [com.wingedsheep.engine.event.TriggerDetector] turns into a real
 * [com.wingedsheep.engine.event.PendingTrigger].
 *
 * Flow: executor pre-pushes this → executes action → on success, pops and emits inline; on pause,
 * the auto-resumer emits after the action's own decision resolves.
 *
 * @property reflexiveEffect The effect the reflexive triggered ability will run once it resolves
 * @property reflexiveTargetRequirements Target requirements for the reflexive triggered ability
 * @property effectContext The execution context from the parent ability (source/controller/pipeline)
 */
@Serializable
data class ReflexiveTriggerTargetContinuation(
    val reflexiveEffect: Effect,
    val reflexiveTargetRequirements: List<TargetRequirement>,
    val effectContext: EffectContext,
    /** Optional human-readable description override, carried through to the emitted
     *  [com.wingedsheep.engine.core.ReflexiveAbilityTriggeredEvent]. */
    val descriptionOverride: String? = null,
    /** Previous number of sacrifices when the action must sacrifice at least one. */
    val requireNewSacrifice: Int? = null
) : AutomaticContinuation


/** The spell is on the stack, but its cast event waits for its last additional cost. */
@Serializable
data class AnnounceStickerKickedSpell(val cast: SpellCastEvent, val times: Int) : AutomaticContinuation
