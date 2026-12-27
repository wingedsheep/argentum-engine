package com.wingedsheep.engine.replacement

import com.wingedsheep.engine.mechanics.sba.player.GameLoss
import com.wingedsheep.engine.handlers.CapturedObjectBinding
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.event.TriggerContext
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.effects.EnteringAttackChoice
import com.wingedsheep.engine.handlers.effects.TurnedFaceUpChoice
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ExileCounteredSpellInstead
import com.wingedsheep.sdk.scripting.effects.Effect
import kotlinx.serialization.Serializable

/**
 * The owed rest of one application of a replacement effect whose printed text goes on to *do*
 * something — [com.wingedsheep.sdk.scripting.PreventDamage.onPrevented] ("You gain life equal to
 * the damage prevented this way"), [com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter.andThen]
 * ("then give each player a rad counter for each +1/+1 counter removed this way"),
 * [com.wingedsheep.sdk.scripting.ReplaceDamageWith.replacementEffect] ("sacrifice that many permanents instead") and
 * [ExileCounteredSpellInstead.then] ("and you may play that
 * card without paying its mana cost").
 *
 * @property hostId the permanent whose ability applied — the effect's source
 * @property controllerId that permanent's controller when it applied — "you"
 * @property subjectId what the replacement acted on: the permanent or player the damage would have
 *   been dealt to ("that creature"), or the card exiled instead of countered ("that card")
 * @property amount how much damage this application prevented; 0 where nothing is counted
 * @property damageSourceId the source of the damage a prevention rider prevented ("the source" /
 *   "that source" in its rest), read by [com.wingedsheep.sdk.scripting.targets.EffectTarget.ControllerOfDamageSource]
 *   and [com.wingedsheep.sdk.scripting.targets.EffectTarget.DamageSource]; null elsewhere
 * @property damageSourceControllerId that source's controller when the damage was prevented — its
 *   last-known controller if it has since left (CR 608.2h)
 * @property countersRemoved how many counters this application removed
 *   ([com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter.andThen]); 0 elsewhere
 * @property replacesLifeReduction this rider is a [com.wingedsheep.sdk.scripting.ReplaceLifeReductionToZero]
 *   application whose [subjectId] is the player whose life total was protected; while it is pending,
 *   further reductions of that total are part of the same replaced event
 * @property replacesGameLoss this rider is a [com.wingedsheep.sdk.scripting.ReplaceGameLossWith]
 *   application whose [subjectId] is the player who would have lost; while it is pending, further
 *   reasons that player (or, where players lose as a team, a teammate) would lose in the same
 *   state-based-action pass are part of the same replaced event
 * @property sourceDeclined the rest runs without its source: the source is about to leave the
 *   battlefield through a simultaneous state-based action and its controller chose that over the
 *   rest moving it ([com.wingedsheep.engine.mechanics.sba.player.GameLossSourceChoiceCheck]), so
 *   "this creature" in the rest names an object that is gone (CR 400.7) and does nothing
 * @property effect the rest of the replacement as a card effect; `null` exactly when the rest is
 *   engine-side ([chooseEnteringAttackTarget], [turnedFaceUpChoice])
 * @property chooseEnteringAttackTarget the rest is CR 508.4's choice of what [subjectId], a creature
 *   that just entered tapped and attacking through a global replacement, is attacking
 *   ([com.wingedsheep.engine.handlers.effects.EnteringAttackChoice]); asked of [controllerId]
 * @property targets what the spell or ability that created the replacement targeted, for a rest
 *   that names them ("deal that much damage to target creature" — Channel Harm); empty elsewhere
 * @property namedTargets the same targets by the name the card bound them to (`target(...)`)
 * @property boundObjects the battlefield objects among [targets] and [namedTargets] with the identity they had when
 *   the replacement was created: one that has since become a new object names nothing (CR 400.7)
 * @property turnedFaceUpChoice the rest is the choice [subjectId] makes as it's turned face up
 *   ([com.wingedsheep.engine.handlers.effects.TurnedFaceUpChoice]); asked of [controllerId]
 * @property asEnters the rest is [hostId]'s own "as this enters" effect
 *   ([com.wingedsheep.sdk.scripting.OnEnterRun]), part of its entry: it runs rooted at the entered
 *   permanent, and nothing that entered in the same event is there for it yet
 *   ([com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements.onEnterRunContext])
 */
@Serializable
data class PendingReplacementRider(
    val effect: Effect?,
    val hostId: EntityId,
    val controllerId: EntityId,
    val subjectId: EntityId,
    val amount: Int = 0,
    /** The damage that reached a damage rider's replacement — before a prevention prevented any, or all of it for an "instead" ([com.wingedsheep.sdk.scripting.ReplaceDamageWith]) (null = [amount]). */
    val wouldBeAmount: Int? = null,
    val damageSourceId: EntityId? = null,
    val damageSourceControllerId: EntityId? = null,
    /** The damage source as it last existed, when it had already left as the damage was dealt. */
    val damageSourceSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    val countersRemoved: Int = 0,
    val replacesLifeReduction: Boolean = false,
    val replacesGameLoss: Boolean = false,
    /** Competing replacements frozen when the loss happened. Empty after one is selected. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val lossOptions: List<ActiveReplacement> = emptyList(),
    val sourceDeclined: Boolean = false,
    val sourceChoiceMade: Boolean = false,
    val replacementChain: Set<ReplacementEffectIdentity>? = null,
    val chooseEnteringAttackTarget: Boolean = false,
    val targets: List<ChosenTarget> = emptyList(),
    val namedTargets: Map<String, ChosenTarget> = emptyMap(),
    val boundObjects: List<CapturedObjectBinding> = emptyList(),
    val turnedFaceUpChoice: com.wingedsheep.sdk.scripting.ReplacementEffect? = null,
    /** A turned-face-up copy choice's [com.wingedsheep.engine.core.TurnFaceUpEvent], held until it's answered ([TurnedFaceUpChoice.park]). */
    val heldTurnUp: com.wingedsheep.engine.core.TurnFaceUpEvent? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val asEnters: Boolean = false,
    /** The attachment making a choice as it moves. Keep its identity across decision pauses. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val asAttachedSource: ObjectRef? = null,
    /** The rest is an event no spell or ability caused ([EffectContext.causedByRules]). */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val causedByRules: Boolean = false,
) {
    init {
        require(listOf(effect != null, chooseEnteringAttackTarget, turnedFaceUpChoice != null).count { it } == 1) {
            "A replacement rider carries exactly one of a card effect, the entering-attack choice or a turned-face-up choice"
        }
    }
}

/**
 * Runs the replacement results queued on [GameState.pendingReplacementRiders].
 *
 * The rest of a replacement effect is part of that same replacement: it doesn't use the stack, and
 * nobody gets priority between the replaced event and the rest. The engine's damage arithmetic and
 * its counter routine can't run an effect, so they queue one here instead. It runs at the end of
 * the effect that caused the event ([com.wingedsheep.engine.handlers.effects.EffectExecutorRegistry.execute])
 * — before the next instruction of the resolving spell or ability — or at the settle boundary
 * ([com.wingedsheep.engine.core.Settler]) for combat damage, which isn't an effect. Both come before
 * state-based actions and trigger detection, so a 2/2 that Vigor keeps from 3 damage survives with
 * its counters, and a Hostility token's entry is seen by enter triggers.
 */
object ReplacementRiders {

    /**
     * Execute and clear every queued rider, oldest first. A rider that asks a question leaves the
     * rest queued for the next drain and returns the paused result.
     */
    fun drain(
        state: GameState,
        execute: (GameState, Effect, EffectContext) -> EffectResult
    ): EffectResult {
        // A replaced loss stays queued while its player chooses how, and anyone may concede in the
        // meantime (CR 104.3a). The answer resumes the queue.
        if (state.pendingDecision != null) return EffectResult.success(state)
        var current = state
        val events = mutableListOf<GameEvent>()
        while (current.pendingReplacementRiders.isNotEmpty()) {
            val rider = current.pendingReplacementRiders.first()
            // Explicit loss effects drain directly, without a state-based action pass.
            if (rider.lossOptions.isNotEmpty()) {
                return EffectResult.from(GameLoss.ask(current, rider, events))
            }
            val remaining = current.pendingReplacementRiders.drop(1)
            current = current.copy(pendingReplacementRiders = emptyList())
            if (remaining.isNotEmpty()) current = current.pushContinuation(
                com.wingedsheep.engine.core.ReplacementRidersContinuation(remaining))
            val previousChain = current.activeReplacementChain
            val turnedFaceUpChoice = rider.turnedFaceUpChoice
            val result = if (rider.chooseEnteringAttackTarget) {
                EnteringAttackChoice.ask(current, rider.subjectId, rider.controllerId)
            } else if (turnedFaceUpChoice != null) {
                TurnedFaceUpChoice.ask(current, rider.subjectId, rider.controllerId, turnedFaceUpChoice, rider.heldTurnUp)
            } else execute(current.copy(activeReplacementChain = rider.replacementChain ?: previousChain),
                checkNotNull(rider.effect), contextFor(current, rider))
            events += result.events
            current = result.state
            if (result.outcome is Outcome.Paused) return EffectResult.propagatePause(current, events)
            current = current.copy(activeReplacementChain = previousChain)
            if (remaining.isNotEmpty()) {
                check(current.peekContinuation() is com.wingedsheep.engine.core.ReplacementRidersContinuation)
                current = current.popContinuation().second.copy(
                    pendingReplacementRiders = current.pendingReplacementRiders + remaining)
            }
            // A failed "as this enters" clause doesn't undo the entry: the permanent is on the
            // battlefield, and the instruction that put it there did as much as it could (CR 609.3).
            if (result.outcome !is Outcome.Done && !rider.asEnters) return result.copy(state = current, events = events)
        }
        return EffectResult.success(current, events)
    }

    private fun contextFor(state: GameState, rider: PendingReplacementRider): EffectContext {
        if (rider.asEnters) return com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
            .onEnterRunContext(state, rider.hostId, rider.controllerId)
        val subjectIsPlayer = rider.subjectId in state.turnOrder
        val aligned = liveTargets(state, rider)
        return EffectContext(
            sourceId = rider.hostId,
            // Named now, because a rider that asks a question resumes with its references captured:
            // one left unnamed would then read as lost, and "return it" would move nothing.
            objectReferences = (rider.asAttachedSource ?: state.objectRef(rider.hostId)).let { source ->
                ObjectReferenceEnvironment(
                    captured = rider.asAttachedSource != null,
                    origin = source,
                    source = source,
                    triggering = state.objectRef(rider.subjectId),
                )
            },
            controllerId = rider.controllerId,
            sourceReferenceLost = rider.sourceDeclined,
            triggeringEntityId = rider.subjectId.takeUnless { subjectIsPlayer },
            triggeringPlayerId = rider.subjectId.takeIf { subjectIsPlayer },
            triggerContext = TriggerContext(
                triggeringEntityId = rider.subjectId,
                damageAmount = rider.amount,
                wouldBeDamageAmount = rider.wouldBeAmount,
                damageSourceId = rider.damageSourceId,
                damageSourceControllerId = rider.damageSourceControllerId,
                damageSourceSnapshot = rider.damageSourceSnapshot,
                counterCount = rider.countersRemoved.takeIf { it > 0 }
            ),
            pipeline = PipelineState(
                storedCollections = mapOf(ExileCounteredSpellInstead.EXILED_CARD to listOf(rider.subjectId)),
                namedTargets = rider.namedTargets.mapNotNull { (name, target) -> live(state, rider, target)?.let { name to it } }.toMap(),
            ),
            programOrigin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.startedBy(ReplacementRiders::class),
            withinReplacedEvent = true,
            causedByRules = rider.causedByRules,
            targets = aligned.filterNotNull(),
            alignedTargets = aligned,
        )
    }

    /**
     * [PendingReplacementRider.targets] in their printed positions (and, by [live], its named ones), with a battlefield target that
     * has become a new object since the replacement was created left empty (CR 400.7): "target
     * creature" then names nothing, so the rest does nothing to it.
     */
    private fun liveTargets(state: GameState, rider: PendingReplacementRider): List<ChosenTarget?> =
        rider.targets.map { live(state, rider, it) }

    private fun live(state: GameState, rider: PendingReplacementRider, target: ChosenTarget): ChosenTarget? {
        val id = (target as? ChosenTarget.Permanent)?.entityId
        val binding = id?.let { i -> rider.boundObjects.firstOrNull { it.entityId == i } }
        // Only battlefield targets are bound, and every battlefield object has an identity, so a
        // binding without one names an object that was already gone: nothing to name.
        return if (binding != null && (binding.objectRef == null || !state.isCurrentObject(binding.objectRef))) null else target
    }
}
