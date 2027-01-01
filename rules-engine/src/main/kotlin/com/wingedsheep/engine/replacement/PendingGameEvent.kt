package com.wingedsheep.engine.replacement

import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.event.admits
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.references.Player
import kotlinx.serialization.Serializable

/**
 * Describes a game event that *would* happen, before it occurs.
 *
 * These are constructed by effect executors before performing their action,
 * then passed to [ReplacementEffectProcessor] which checks all active
 * replacement effects against this event. The processor returns an outcome
 * that either modifies the event, replaces it with a different effect, or
 * consumes it entirely.
 *
 * This is deliberately distinct from [com.wingedsheep.engine.core.GameEvent]
 * (which records what *did* happen) — pending events describe hypothetical
 * future events that may never occur if replacement effects consume them.
 *
 * Each domain (draw, damage, life, token creation, zone change, etc.)
 * defines its own subtype and implements the polymorphic methods that
 * the domain-agnostic [ReplacementEffectProcessor] calls:
 * - [matches] — check if an [EventPattern] describes this event
 * - [applyReplacement] — apply a [ReplacementEffect] to produce an outcome
 * - [createOptionalPrompt] — build a yes/no prompt + continuation for
 *   optional replacement effects (most domains return null = mandatory-only)
 */
@Serializable
sealed interface PendingGameEvent {

    /**
     * The player most affected by this event — used to determine who chooses
     * between multiple competing replacement effects (CR 616.1).
     */
    val affectedPlayerId: EntityId

    /**
     * The object this event is *about* beyond its affected player, which a replacement's effect
     * reaches as `EffectTarget.TriggeringEntity` — "the cycled card" of a draw a cycling ability
     * causes (`EventPattern.DrawEvent.cyclingOf`). Null for events with no such object.
     */
    val referencedEntityId: EntityId? get() = null

    /**
     * Check whether the given [pattern] describes this event.
     *
     * @param pattern The [EventPattern] from a replacement effect's `appliesTo`
     * @param sourceControllerId The controller of the permanent granting the replacement
     * @param state Current game state (for condition evaluation)
     * @param context Optional execution context (for condition evaluation)
     * @return true if this event matches the pattern
     */
    fun matches(
        pattern: EventPattern,
        sourceControllerId: EntityId,
        state: GameState,
        context: EffectContext?
    ): Boolean

    /**
     * Apply a [ReplacementEffect] to this event and produce a [ReplacementOutcome].
     *
     * @param effect The replacement effect to apply
     * @param state Current game state
     * @return The outcome (Modified, Replaced, or Consumed)
     */
    fun applyReplacement(effect: ReplacementEffect, state: GameState): ReplacementOutcome

    /**
     * Build a yes/no prompt and continuation for an optional replacement effect.
     *
     * Most event domains return null (no optional replacement support), causing the
     * processor to treat the effect as mandatory via [applyReplacement].
     *
     * @param gathered The matched replacement effect
     * @param state Current game state
     * @param context Execution context
     * @return An [OptionalPromptResult] with the decision and continuation, or null
     */
    fun createOptionalPrompt(
        gathered: GatheredReplacement,
        state: GameState,
        context: EffectContext?
    ): OptionalPromptResult? = null

    /**
     * Return a continuation frame for any remaining work after a replacement
     * effect has been applied to this event, or null if none is needed.
     *
     * For [DrawPending] with remaining draws, or in the draw step, this returns a
     * [DrawReplacementRemainingDrawsContinuation] so the draw loop can
     * continue after an optional or competing replacement resolves
     * (CR 614.11a — complete the replacement, then resume the sequence).
     * Most event domains return null (no remainder concept).
     */
    fun remainderContinuation(state: GameState): AutomaticContinuation? = null

    /**
     * Return a continuation frame that **performs this event** once every
     * replacement has been applied to it, or null if the caller performs it
     * itself.
     *
     * Only reached on the paused path: when applying a replacement needed a
     * player decision, the call site that would have performed the event has
     * already returned, so the (modified) event has to be carried forward on
     * the continuation stack instead. A [ReplacementOutcome.Modified] leaves
     * the event still to happen — unlike `Replaced`/`Consumed`, where the
     * replacement *is* what happens — so without this the modified event is
     * silently dropped.
     *
     * Called on the **modified** event, so implementations read their own
     * post-replacement fields.
     */
    fun performContinuation(state: GameState): AutomaticContinuation? = null

    /**
     * A life gain is one event, regardless of the number of life points. [causeControllerId] is the
     * controller of the spell or ability causing it, null when none does (lifelink on combat damage, a cost).
     */
    @Serializable
    data class LifeGainPending(
        val playerId: EntityId,
        val amount: Int,
        val causeControllerId: EntityId? = null
    ) : PendingGameEvent {
        override val affectedPlayerId: EntityId get() = playerId

        override fun matches(pattern: EventPattern, sourceControllerId: EntityId,
            state: GameState, context: EffectContext?): Boolean {
            val gain = pattern as? EventPattern.LifeGainEvent ?: return false
            if (amount <= 0) return false
            if (!gain.cause.admits(playerId, causeControllerId)) return false
            if (gain.firstTimeEachTurn && state.getEntity(playerId)?.has<
                com.wingedsheep.engine.state.components.player.LifeGainedThisTurnComponent>() == true) return false
            return when (gain.player) {
                Player.EnchantedPlayer -> context?.sourceId?.let {
                    state.getEntity(it)?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId
                } == playerId
                Player.You -> playerId == sourceControllerId
                Player.Each, Player.Any, Player.ActivePlayerFirst, Player.EachStartingWithYou,
                Player.EachStartingWithNextOpponent -> true
                Player.EachOpponent, Player.AnOpponent, Player.TargetOpponent -> state.isOpponentOf(playerId, sourceControllerId)
                else -> context?.copy(controllerId = sourceControllerId)?.resolvePlayerTargets(
                    com.wingedsheep.sdk.scripting.targets.EffectTarget.PlayerRef(gain.player), state)?.contains(playerId) == true
            }
        }

        override fun applyReplacement(effect: ReplacementEffect, state: GameState): ReplacementOutcome =
            when (effect) {
                is ModifyLifeGain -> ReplacementOutcome.Modified(copy(
                    amount = GameLimits.scaleClamped(amount, effect.multiplier, effect.modifier).coerceAtLeast(0)))
                is ReplaceLifeGainWith -> ReplacementOutcome.Replaced(
                    com.wingedsheep.sdk.dsl.Effects.StoreNumber(ReplaceLifeGainWith.AMOUNT,
                        com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed(amount)) then effect.replacementEffect)
                is PreventLifeGain -> ReplacementOutcome.Consumed
                else -> error("Unsupported life-gain replacement: ${effect::class.simpleName}")
            }

        override fun performContinuation(state: GameState): AutomaticContinuation =
            PerformLifeGainContinuation(playerId, amount, causeControllerId)
    }

    /**
     * Draw event: a player is about to draw cards from their library.
     */
    @Serializable
    data class DrawPending(
        val playerId: EntityId,
        val count: Int,
        val remainingDraws: Int = 0,
        val isDrawStep: Boolean = false,
        val drawnCardsSoFar: List<EntityId> = emptyList(),
        /** The card whose cycling ability caused this draw (CR 702.29a), or null for any other draw. */
        val cycledCardId: EntityId? = null
    ) : PendingGameEvent {
        override val affectedPlayerId: EntityId get() = playerId
        override val referencedEntityId: EntityId? get() = cycledCardId

        /** Total draws remaining including this one (derived from remainingDraws + 1). */
        val drawsLeft: Int get() = remainingDraws + 1

        override fun matches(
            pattern: EventPattern,
            sourceControllerId: EntityId,
            state: GameState,
            context: EffectContext?
        ): Boolean {
            val drawEvent = pattern as? EventPattern.DrawEvent ?: return false
            if (drawEvent.firstOutsideNormalDraw) {
                val prior = state.getEntity(playerId)
                    ?.get<com.wingedsheep.engine.state.components.player.CardsDrawnThisTurnComponent>()
                if ((prior?.outsideNormalDrawCount ?: 0) > 0 || state.nextDrawIsFirstInOwnDrawStep(playerId)) return false
            }
            if (drawEvent.firstInDrawStep != DrawStepFirstCard.INCLUDED) {
                val isFirst = state.nextDrawIsFirstInOwnDrawStep(playerId)
                val wanted = drawEvent.firstInDrawStep == DrawStepFirstCard.ONLY
                if (isFirst != wanted) return false
            }
            // The cycled card's own filter is checked by the processor, which owns the predicate
            // evaluator; here only the cause: a cycling-scoped pattern never matches another draw.
            if (drawEvent.cyclingOf != null && cycledCardId == null) return false
            return matchesPlayerFilter(drawEvent.player, playerId, sourceControllerId, state)
        }

        /**
         * [ModifyDrawAmount] is deliberately absent: it only ever applies to the
         * announcement (CR 121.2a), and its `appliesTo` is typed as
         * [EventPattern.DrawCardsEvent] so it can never match this per-card event.
         * Adjusting a draw *count* here would not terminate — the draw loop would
         * re-check an unchanged game state and re-match the same effect forever.
         */
        override fun applyReplacement(effect: ReplacementEffect, state: GameState): ReplacementOutcome {
            return when (effect) {
                is PreventDraw -> ReplacementOutcome.Consumed
                is ReplaceDrawWith -> ReplacementOutcome.Replaced(effect.replacementEffect)
                else -> error("Unsupported replacement effect type '${effect::class.simpleName}' for ${this::class.simpleName}")
            }
        }

        override fun remainderContinuation(state: GameState): AutomaticContinuation? {
            // In the draw step an empty remainder too: it hands the drawing player priority.
            if (remainingDraws > 0 || isDrawStep) {
                return DrawReplacementRemainingDrawsContinuation(
                    drawingPlayerId = playerId,
                    remainingDraws = remainingDraws,
                    isDrawStep = isDrawStep,
                    // Part of an instruction that was announced before the per-card
                    // loop started — re-announcing would apply ModifyDrawAmount twice.
                    announcementApplied = true,
                    cycledCardId = cycledCardId
                )
            }
            return null
        }

        override fun createOptionalPrompt(
                gathered: GatheredReplacement,
            state: GameState,
            context: EffectContext?
        ): OptionalPromptResult? {
            val replaceEffect = gathered.effect as? ReplaceDrawWith ?: return null
            val sourceEntityId = gathered.sourceEntityId(state)
            val sourceEntity = sourceEntityId?.let { state.getEntity(it) }
            val card = sourceEntity?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
            val cardName = card?.name ?: "Unknown"
            val linkedExile = sourceEntity
                ?.get<com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent>()
            val pileCount = linkedExile?.exiledIds?.size

            val prompt = gathered.optionalPrompt ?: buildString {
                // The effect's own text, not gathered.description — the latter is already
                // prefixed with the card name, which this line supplies.
                append("Use $cardName? ${replaceEffect.description}")
                if (pileCount != null) {
                    append(" ($pileCount cards remaining)")
                }
            }

            val question = { decisionId: String -> YesNoDecision(
                id = decisionId,
                playerId = affectedPlayerId,
                prompt = prompt,
                context = DecisionContext(
                    sourceId = sourceEntityId,
                    sourceName = cardName,
                    phase = DecisionPhase.RESOLUTION
                )
            ) }

            val continuation = StaticDrawReplacementContinuation(
                drawingPlayerId = playerId,
                sourceId = sourceEntityId ?: EntityId(""),
                objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(captured = true,
                    origin = sourceEntityId?.let(state::objectRef), source = sourceEntityId?.let(state::objectRef),
                    resolutionKey = "replacement:${gathered.identity}:" +
                        "${sourceEntityId?.let(state::objectRef)?.generation}"),
                sourceName = cardName,
                replacementEffect = replaceEffect.replacementEffect,
                drawCount = drawsLeft,
                isDrawStep = isDrawStep,
                drawnCardsSoFar = drawnCardsSoFar,
                declinedIdentity = gathered.identity,
                alreadyApplied = state.activeReplacementChain ?: emptySet(),
                cycledCardId = cycledCardId
            )

            return OptionalPromptResult(
                question = question,
                continuation = continuation
            )
        }
    }

    /**
     * Draw announcement event: a draw instruction says a player will draw N cards.
     *
     * Created **once** per draw instruction (spell, ability, or draw-step),
     * **before** the per-card [DrawLoop] fires. This allows `ModifyDrawAmount`
     * replacement effects using [EventPattern.DrawCardsEvent] (e.g. "if you
     * would draw two or more cards") to adjust the total before any individual
     * card is drawn (CR 121.2a).
     *
     * This event **only** matches [EventPattern.DrawCardsEvent].
     */
    @Serializable
    data class DrawAmountPending(
        val playerId: EntityId,
        val totalCount: Int,
        val isDrawStep: Boolean = false,
        /** The card whose cycling ability announced this draw, carried to the per-card draws. */
        val cycledCardId: EntityId? = null
    ) : PendingGameEvent {
        override val affectedPlayerId: EntityId get() = playerId
        override val referencedEntityId: EntityId? get() = cycledCardId

        override fun matches(
            pattern: EventPattern,
            sourceControllerId: EntityId,
            state: GameState,
            context: EffectContext?
        ): Boolean {
            return pattern is EventPattern.DrawCardsEvent &&
                totalCount >= pattern.amount &&
                matchesPlayerFilter(pattern.player, playerId, sourceControllerId, state)
        }

        override fun applyReplacement(effect: ReplacementEffect, state: GameState): ReplacementOutcome {
            return when (effect) {
                is ModifyDrawAmount -> ReplacementOutcome.Modified(
                    copy(
                        totalCount = (totalCount * effect.multiplier + effect.modifier).coerceAtLeast(0)
                    )
                )
                is PreventDraw -> ReplacementOutcome.Consumed
                is ReplaceDrawWith -> ReplacementOutcome.Replaced(effect.replacementEffect)
                else -> error("Unsupported replacement effect type '${effect::class.simpleName}' for ${this::class.simpleName}")
            }
        }

        /**
         * The announcement itself performs no draws — the per-card loop does. When a
         * competing-replacement choice paused the announcement, the executor that would
         * have run that loop has already returned, so the modified instruction is carried
         * forward as a draw of [totalCount] with the announcement marked as done.
         */
        override fun performContinuation(state: GameState): AutomaticContinuation? {
            if (totalCount <= 0) return null
            return DrawReplacementRemainingDrawsContinuation(
                drawingPlayerId = playerId,
                remainingDraws = totalCount,
                isDrawStep = isDrawStep,
                announcementApplied = true,
                cycledCardId = cycledCardId
            )
        }
    }
}

/**
 * Result of [PendingGameEvent.createOptionalPrompt].
 *
 * @property question The unallocated yes/no question to present to the player
 * @property continuation The continuation frame to resume after the player answers
 */
data class OptionalPromptResult(
    val question: (String) -> PendingDecision,
    val continuation: AnswerContinuation
)

private fun matchesPlayerFilter(
    player: Player,
    affectedPlayerId: EntityId,
    sourceControllerId: EntityId,
    state: GameState
): Boolean {
    return when (player) {
        Player.EachDefendingPlayer -> affectedPlayerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state)
        Player.EachAttackedPlayer -> affectedPlayerId in com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackedPlayersInApnapOrder(state)
        Player.Each, Player.Any -> true
        Player.You -> affectedPlayerId == sourceControllerId
        Player.EachOpponent, Player.AnOpponent -> affectedPlayerId in state.getOpponents(sourceControllerId)
        Player.EachOtherPlayer -> affectedPlayerId != sourceControllerId
        Player.EachTeammate -> affectedPlayerId in state.getTeammates(sourceControllerId)
        else -> error("Unsupported player filter '$player' in matchesPlayerFilter")
    }
}