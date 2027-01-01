package com.wingedsheep.engine.event

import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility

/**
 * A triggered ability that is waiting to go on the stack.
 */
@kotlinx.serialization.Serializable
data class PendingTrigger(
    val ability: TriggeredAbility,
    val sourceId: EntityId,
    val sourceName: String,
    /** Source battlefield visit captured at detection, before target or ordering decisions. */
    val sourceBattlefieldTimestamp: Long? = null,
    /**
     * The source as it last existed on the battlefield, when it left after this ability triggered
     * but before the ability is put on the stack (state-based actions run first, CR 704.3 / 603.3).
     * Set at detection by [DamageTriggerDetector] for a damage source or damaged permanent the same batch took off the
     * battlefield — the combat damage step applies its state-based actions before triggers are
     * detected, so a Permeating Mass dealt lethal damage in that combat is already gone — and by
     * [com.wingedsheep.engine.handlers.effects.ZoneTransitionService] when the visit named by
     * [sourceBattlefieldTimestamp] ends while this trigger waits in the queue. Carried onto
     * [com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent.lastKnownSourceSnapshot]
     * so the resolving ability reads its source's last-known information (CR 608.2h), including a
     * token source that has since ceased to exist. Null while the source remains the same object.
     */
    val lastKnownSourceSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment =
        com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    val controllerId: EntityId,
    /**
     * The permanent whose `GrantTriggeredAbility` static granted this triggered ability, when it is
     * a granted ability (e.g. an Equipment granting an attack trigger to the equipped creature).
     * Carried onto the stack so the resolving effect can reference the granter (CR 201.5a) via
     * [com.wingedsheep.engine.handlers.EffectContext.granterId] — e.g. Dire Blunderbuss's "sacrifice
     * an artifact other than Dire Blunderbuss". Null for the source's own printed abilities.
     */
    val granterId: EntityId? = null,
    val triggerContext: TriggerContext,
    /**
     * When set, this pending trigger came from a one-shot event-based delayed triggered
     * ability ([DelayedTriggeredAbility.fireOnce]); the delayed trigger with this id is
     * removed from game state the moment this trigger fires (goes on the stack), so a later
     * matching event the same turn won't fire it again.
     */
    val consumesDelayedTriggerId: String? = null,
    /**
     * Set on Saga chapter abilities so that, when this ability resolves, the engine can emit a
     * [com.wingedsheep.engine.core.SagaChapterResolvedEvent] (the cue for "whenever the final
     * chapter ability of a Saga you control resolves" — Tom Bombadil).
     */
    val sagaChapterInfo: SagaChapterInfo? = null,
    /**
     * Pipeline state carried from a `ReflexiveTriggerEffect`'s action half into this synthetic
     * reflexive ability, threaded onto [com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent]
     * when this pending trigger is placed on the stack. Null for ordinary triggered abilities.
     */
    val carriedPipeline: com.wingedsheep.engine.handlers.PipelineState? = null,
    /**
     * Which opponent answers this trigger's target decision, when a requirement carries
     * [com.wingedsheep.sdk.scripting.targets.TargetChooser.Opponent] ("target creature card of an
     * opponent's choice" — Mausoleum Turnkey).
     *
     * Pinned by `TriggerProcessor` once the deciding opponent is known — immediately in a
     * two-player game, and after the controller picks one in multiplayer — and read back by
     * `resolveTargetChooser`. It has to live on the trigger rather than be recomputed, because the
     * multiplayer pick is a decision of its own and the resumer re-enters target selection with
     * nothing else to carry the answer.
     *
     * Null on every other trigger, which is every trigger without an opponent chooser.
     */
    val opponentTargetChooserId: EntityId? = null,
    /**
     * The half of a `Triggers.or(...)` ([com.wingedsheep.sdk.scripting.EventPattern.AnyOf]) this trigger
     * fired through, set at detection, where the event is known: "when this enters or dies" triggered
     * by the death. Null when the ability watches a single event, which is then what fired. Read it
     * through [firedPattern] and [firedBinding].
     */
    val firedAtom: TriggerAtom? = null,
    /**
     * The objects whose move caused this *batched* graveyard or leaves-the-battlefield trigger ("one or
     * more creatures you control die", "one or more cards are put into your graveyard"), stamped at
     * detection. A batch trigger keeps no per-object triggering entity, so this is how a
     * [com.wingedsheep.sdk.scripting.SuppressZoneChangeTriggers] dying lock (Hushbringer) and the
     * "triggers an additional time" abilities ([CausedTriggerDoublers]) tell what caused it. Null on
     * every other trigger.
     */
    val batchCauseIds: List<EntityId>? = null,
    /** Frozen before stack-placement rewrites such as unwrapping a consent gate. */
    val rulesText: TriggeredAbility = ability,
    /** Provisional declaration taps; removed if their attack-tax payment is cancelled. */
    val attackDeclarationId: String? = null
) {
    /** The event this trigger fired on: the ability's own, or the half of a `Triggers.or(...)` that matched. */
    val firedPattern: EventPattern get() = firedAtom?.pattern ?: ability.trigger

    /** Whose event [firedPattern] watches. */
    val firedBinding: TriggerBinding get() = firedAtom?.binding ?: ability.binding
}

/** One event a triggered ability watches, with whose event it is. */
@kotlinx.serialization.Serializable
data class TriggerAtom(val pattern: EventPattern, val binding: TriggerBinding)

/**
 * Identifies a Saga chapter ability and which chapter it is, carried from trigger detection
 * through stack resolution so a [com.wingedsheep.engine.core.SagaChapterResolvedEvent] can be
 * emitted on resolution.
 */
@kotlinx.serialization.Serializable
data class SagaChapterInfo(
    val chapterNumber: Int,
    val finalChapterNumber: Int
) {
    val isFinalChapter: Boolean get() = chapterNumber >= finalChapterNumber
}

/**
 * Whether a permanent entering the battlefield caused [this] trigger: its pattern is enters-shaped,
 * or it is a disjunction that fired through its enters atom. Torpor Orb's suppression and the
 * Strict Proctor cause stamp both read this, so "caused by entering" means one thing.
 */
internal fun PendingTrigger.isEntryCaused(): Boolean = isEntersBattlefieldTrigger(firedPattern)
