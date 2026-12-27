package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.handlers.effects.damage.DealDamageExecutor
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.ForEachContinuation
import com.wingedsheep.engine.core.ForEachItem
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.sourceChosenColors
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.token.BoardBeforeTokens
import com.wingedsheep.engine.handlers.effects.token.TokenCreationEvent
import com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.effects.GiveControlToTargetPlayerEffect
import kotlin.reflect.KClass
import com.wingedsheep.engine.core.Outcome

/**
 * The single executor behind [ForEachEffect]: enumerate the iteration space once
 * (snapshot semantics — entities destroyed or added mid-iteration don't change the
 * list), then run the body once per item with the per-space context binding.
 *
 * Pause safety is uniform across all spaces: before each iteration with work left
 * after it, a [ForEachContinuation] carrying the remaining items is pre-pushed. If the
 * body pauses for a decision, that frame sits beneath the body's own frames and the
 * resumer continues the loop via [processItems]; if the body completes synchronously,
 * the frame is popped again. (Pre-unification, only the target/player loops did this —
 * a pausing body inside a group/collection/color loop silently dropped the remaining
 * iterations.)
 *
 * Per-space context binding (see [IterationSpace] for the contract):
 * - Targets: the current target becomes the context's only target (`ContextTarget(0)`),
 *   storedCollections wiped.
 * - Players: `controllerId` rebound to the current player
 *   relative to them, storedCollections wiped except the space's `readsCollections`.
 * - TargetsOf / Collection / Group: the current entity bound, with its identity, as the context's
 *   iteration object — what `EffectTarget.IterationEntity` names (`Self` stays the source);
 *   outer collections preserved.
 * - ColorsOf: `chosenColor` set — the same channel `ChooseColorThen` feeds.
 * - CounterKindsAmong / CounterKindsOn: `chosenCounterType` set; outer collections preserved.
 */
class ForEachExecutor(
    private val effectExecutor: (GameState, Effect, EffectContext) -> EffectResult,
    private val predicateEvaluator: PredicateEvaluator,
    /** For the group look-back freeze in [execute]; the continuation resumer needs none. */
    private val cardRegistry: com.wingedsheep.engine.registry.CardRegistry? = null,
    private val damageExecutor: DealDamageExecutor? = null
) : EffectExecutor<ForEachEffect> {

    override val effectType: KClass<ForEachEffect> = ForEachEffect::class

    override fun execute(
        state: GameState,
        effect: ForEachEffect,
        context: EffectContext
    ): EffectResult {
        if (damageExecutor != null && simultaneousDamageOf(effect) != null) {
            val loop = prepareDamageLoop(state, effect, context)
            return damageExecutor.executeSimultaneously(loop.state, listOf(loop.step), loop.replayEffect, context)
        }

        val items = enumerateItems(state, effect.space, context)
        if (items.isEmpty()) {
            val empty = effect.collectCollections.values.associateWith { emptyList<EntityId>() }
            return EffectResult(state = state, updatedCollections = empty)
        }

        // A single transfer instruction over a collection or group makes every choice on the
        // original board. Another transfer may change a later permanent's controller.
        val transfer = effect.body as? GiveControlToTargetPlayerEffect
        if ((effect.space is IterationSpace.Collection || effect.space is IterationSpace.Group) &&
            transfer?.permanent == EffectTarget.IterationEntity) {
            val transfers = items.mapNotNull { item ->
                val bound = bindIterationContext(state, context, item)
                val recipient = bound.resolvePlayerTarget(transfer.newController, state) ?: return@mapNotNull null
                bound to transfer.copy(newController = EffectTarget.SpecificEntity(recipient))
            }
            var changed = state
            val events = mutableListOf<GameEvent>()
            for ((bound, instruction) in transfers) {
                val result = effectExecutor(changed, instruction, bound)
                changed = result.state
                events += result.events
            }
            return EffectResult.success(changed, events)
        }

        // Group with noRegenerate: mark every matched entity before any iteration
        // applies, so the first iteration's destruction can't be regenerated either.
        val space = effect.space
        val markedState = markCantBeRegenerated(state, space, items, context)

        // A group loop is one simultaneous event: freeze each member's look-back grants
        // before the first iteration moves anything, for its leaves-the-battlefield look-back
        // (CR 603.10a). Carried on the outer context, so it survives a mid-loop pause.
        val lookBackContext = if (space is IterationSpace.Group && cardRegistry != null) {
            val frozen = com.wingedsheep.engine.event.LookBackGrants.frozen(
                state, items.mapNotNull { (it as? ForEachItem.OfEntity)?.entityId },
                cardRegistry, predicateEvaluator.conditions
            )
            if (frozen.isEmpty()) context else context.copy(lookBackGrants = context.lookBackGrants + frozen)
        } else context

        val move = effect.body as? com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
        // An atomic move over a group or all chosen targets is one instruction. A
        // per-target composite still executes its instructions in sequence and must
        // finalize each move before the next instruction reads the graveyard.
        val simultaneousMove = move?.destination == Zone.GRAVEYARD && when (space) {
            is IterationSpace.Group, is IterationSpace.TargetsOf -> move.target == EffectTarget.IterationEntity
            IterationSpace.Targets -> move.target == EffectTarget.ContextTarget(0)
            else -> false
        }
        // Start a fresh aggregate on entry only. A paused loop resumes in processItems
        // with earlier players' picks intact.
        val outputs = effect.collectCollections.values
        val pipeline = lookBackContext.pipeline
        val fresh = if (outputs.any { it in pipeline.storedCollections }) {
            lookBackContext.copy(pipeline = pipeline.copy(storedCollections = pipeline.storedCollections - outputs))
        } else lookBackContext
        // The same pre-event board decides every replacement, even if an earlier
        // iteration already removed a source or a control-changing Aura.
        val loopContext = if (simultaneousMove) fresh.copy(
            deferGraveyardOrdering = true,
            beforeDepartures = if (items.size > 1) BoardBeforeTokens.of(markedState) else null
        ) else fresh
        // "For each creature, create a token …" is one instruction: every token it makes enters
        // at once and sees the others enter (CR 603.6a), so the iterations are one creation event.
        // Carried on the outer context, so it survives a mid-loop pause.
        if (cardRegistry != null && TokenEntryGroups.createsTokens(effect.body)) {
            return TokenCreationEvent(cardRegistry, StaticAbilityHandler(cardRegistry), predicateEvaluator)
                .run(markedState, effect.body, loopContext) { opened, scoped -> processItems(opened, effect, items, scoped) }
        }
        return processItems(markedState, effect, items, loopContext)
    }

    /** A damage loop ready to be dealt: its step, the state it is dealt from, and what a pause replays. */
    internal class DamageLoop(val state: GameState, val step: DealDamageExecutor.Step, val replayEffect: ForEachEffect)

    /**
     * Atomic damage is one instruction across all recipients, so a loop over it ([simultaneousDamageOf])
     * isn't iterated: every member is bound against the same state and dealt its damage at once. A
     * composite body remains a per-item sequence; it can contain intervening choices or
     * state-changing effects.
     */
    internal fun prepareDamageLoop(state: GameState, effect: ForEachEffect, context: EffectContext): DamageLoop {
        val damage = requireNotNull(simultaneousDamageOf(effect)) { "Not a damage loop: ${effect.description}" }
        val items = enumerateItems(state, effect.space, context)
        val space = effect.space
        val prepared = markCantBeRegenerated(state, space, items, context)
        // Preparation is already in the paused state. Replaying the damage instruction
        // must not install another copy of each no-regeneration floating effect.
        val replayEffect = if (space is IterationSpace.Group && space.noRegenerate) {
            effect.copy(space = space.copy(noRegenerate = false))
        } else effect
        val bound = items.map { bindIterationContext(prepared, context, it) }
        val nested = nestedDamageLoopOf(effect)
        val contexts = if (nested == null) bound else bound.flatMap { sourceContext ->
            val named = nested.named.fold(sourceContext) { current, step ->
                val stored = effectExecutor(prepared, step, current).updatedCollections
                current.copy(pipeline = current.pipeline.copy(
                    storedCollections = current.pipeline.storedCollections + stored
                ))
            }
            enumerateItems(prepared, nested.loop.space, named).map { bindIterationContext(prepared, named, it) }
        }
        return DamageLoop(
            prepared,
            DealDamageExecutor.Step(damage, contexts, aggregateExcess = true),
            replayEffect
        )
    }

    private fun markCantBeRegenerated(
        state: GameState, space: IterationSpace, items: List<ForEachItem>, context: EffectContext
    ): GameState =
        if (space !is IterationSpace.Group || !space.noRegenerate) state
        else items.filterIsInstance<ForEachItem.OfEntity>()
            .fold(state) { marked, item -> addCantBeRegenerated(marked, item.entityId, context) }

    /**
     * Run the body for each item, pre-pushing a [ForEachContinuation] with the items
     * still to go. Called from [execute] and from the continuation resumer.
     */
    fun processItems(
        state: GameState,
        effect: ForEachEffect,
        items: List<ForEachItem>,
        outerContext: EffectContext
    ): EffectResult {
        if (items.isEmpty()) {
            val collected = effect.collectCollections.values.associateWith { aggregate ->
                outerContext.pipeline.storedCollections[aggregate].orEmpty()
            }
            return EffectResult(state = state, updatedCollections = collected)
        }

        var currentState = state
        var currentOuterContext = outerContext
        val allEvents = mutableListOf<GameEvent>()

        for ((index, item) in items.withIndex()) {
            val remainingItems = items.drop(index + 1)

            val iterationContext = bindIterationContext(currentState, currentOuterContext, item)

            val needsContinuation = remainingItems.isNotEmpty() || effect.collectCollections.isNotEmpty()
            val stateForExecution = if (needsContinuation) {
                currentState.pushContinuation(
                    ForEachContinuation(
                        remainingItems = remainingItems,
                        effect = effect,
                        effectContext = currentOuterContext
                    )
                )
            } else {
                currentState
            }

            val result = effectExecutor(stateForExecution, effect.body, iterationContext)

            if (result.outcome is Outcome.Paused) {
                // The body needs a decision; our ForEachContinuation is beneath its
                // frames and resumes the remaining items once the body completes.
                return EffectResult.propagatePause(
                    result.state,
                    allEvents + result.events
                )
            }

            // Pop the pre-pushed continuation (it wasn't needed). A failed body
            // (per CR 608.2 partial resolution) still continues with the next item.
            currentState = if (needsContinuation) {
                val (_, stateWithoutCont) = result.state.popContinuation()
                stateWithoutCont
            } else {
                result.state
            }
            allEvents.addAll(result.events)

            if (effect.collectCollections.isNotEmpty()) {
                currentOuterContext = appendCollectedCollections(
                    currentOuterContext,
                    effect,
                    result.updatedCollections
                )
            }
        }

        val collected = effect.collectCollections.values.associateWith { aggregate ->
            currentOuterContext.pipeline.storedCollections[aggregate].orEmpty()
        }
        return EffectResult(currentState, allEvents, updatedCollections = collected)
    }

    private fun appendCollectedCollections(
        context: EffectContext,
        effect: ForEachEffect,
        outputs: Map<String, List<EntityId>>
    ): EffectContext {
        if (outputs.isEmpty()) return context
        var collections = context.pipeline.storedCollections
        for ((localName, aggregateName) in effect.collectCollections) {
            val iterationOutput = outputs[localName].orEmpty()
            if (iterationOutput.isNotEmpty()) {
                collections = collections + (
                    aggregateName to collections[aggregateName].orEmpty() + iterationOutput
                )
            }
        }
        return context.copy(pipeline = context.pipeline.copy(storedCollections = collections))
    }

    /** Snapshot the iteration space into concrete items. */
    private fun enumerateItems(
        state: GameState,
        space: IterationSpace,
        context: EffectContext
    ): List<ForEachItem> = when (space) {
        is IterationSpace.Targets ->
            context.targets.map { ForEachItem.OfTarget(it) }

        // One declaration's targets, in slot order: the named-target map holds only still-legal
        // targets (it is built from the 608.2b-aligned list), so an illegal one is never visited.
        is IterationSpace.TargetsOf -> {
            val named = context.pipeline.namedTargets
            val single = named[space.group]
            if (single != null) listOf(ForEachItem.OfEntity(single.toEntityId()))
            else {
                val prefix = "${space.group}["
                named.entries
                    .mapNotNull { (key, target) ->
                        key.takeIf { it.startsWith(prefix) && it.endsWith("]") }
                            ?.substring(prefix.length, key.length - 1)?.toIntOrNull()?.let { it to target }
                    }
                    .sortedBy { it.first }
                    .map { ForEachItem.OfEntity(it.second.toEntityId()) }
            }
        }

        is IterationSpace.Players ->
            space.readsCollections.toSet().let { kept ->
                val seats = resolvePlayers(space.players, state, context)
                val ordered = if (space.direction == null ||
                    (space.direction == SeatDirection.LEFT) != state.turnOrderReversed) seats
                    else seats.take(1) + seats.drop(1).asReversed()
                ordered.map { ForEachItem.OfPlayer(it, keptCollections = kept) }
            }

        is IterationSpace.Collection -> {
            val players = space.pairedPlayers?.let { context.pipeline.storedCollections[it] }
            context.pipeline.storedCollections[space.collection].orEmpty().mapIndexed { index, entity ->
                ForEachItem.OfEntity(entity, players?.getOrNull(index))
            }
        }

        is IterationSpace.Group ->
            BattlefieldFilterUtils.resolveGroup(state, space.filter, context, predicateEvaluator).map { ForEachItem.OfEntity(it) }

        is IterationSpace.ColorsOf -> {
            val sourceId = TargetResolutionUtils.resolveEntity(space.source, context, state)
            if (sourceId == null) {
                emptyList()
            } else {
                val colorNames = readSourceColors(state, sourceId)
                // Canonical WUBRG order for deterministic event sequencing.
                Color.entries.filter { it.name in colorNames }.map { ForEachItem.OfColor(it) }
            }
        }

        // The recorded choice, or — once the source has left — its last-known one (CR 113.7a).
        is IterationSpace.ChosenColorsOf ->
            TargetResolutionUtils.resolveEntity(space.source, context, state)
                ?.let { sourceChosenColors(state, it, context.lastKnownSourceSnapshot) }.orEmpty()
                .map { ForEachItem.OfColor(it) }

        is IterationSpace.KeywordCounterKinds -> {
            val cards = context.pipeline.storedCollections[space.cards].orEmpty()
            val printed = mutableSetOf<String>()
            for (id in cards) {
                val entity = state.getEntity(id) ?: continue
                if (state.projectedState.hasLostAbilitiesInGraveyard(id)) continue
                val card = entity.get<com.wingedsheep.engine.state.components.identity.CardComponent>() ?: continue
                val projected = state.projectedState.getProjectedValues(id)
                if (projected != null) {
                    printed.addAll(projected.keywords)
                } else {
                    card.baseKeywords.mapTo(printed) { it.name }
                    com.wingedsheep.engine.mechanics.layers.PrintedKeywordQualities.hexproofFroms(entity, printed)
                }
            }
            space.keywords.distinct().flatMap { keyword ->
                printed.filter { it == keyword.name || (keyword.name == "HEXPROOF" && it.startsWith("HEXPROOF_FROM_")) }
                    .sorted().map { ForEachItem.OfCounterKind(com.wingedsheep.sdk.core.CounterType(it)) }
            }
        }

        is IterationSpace.CounterKindsAmong ->
            BattlefieldFilterUtils.resolveGroup(state, space.filter, context, predicateEvaluator)
                .flatMap { id ->
                    state.getEntity(id)?.get<CountersComponent>()?.counters
                        ?.filterValues { it > 0 }?.keys.orEmpty()
                }
                .distinct()
                // Canonical id order for deterministic event sequencing.
                .sortedBy { it.name }
                .map { ForEachItem.OfCounterKind(it) }

        is IterationSpace.CounterKindsOn ->
            TargetResolutionUtils.resolveEntity(space.entity, context, state)
                ?.let { state.getEntity(it)?.get<CountersComponent>()?.counters }
                ?.filterValues { it > 0 }?.keys.orEmpty()
                // Canonical id order for deterministic event sequencing.
                .sortedBy { it.name }
                .map { ForEachItem.OfCounterKind(it) }
    }

    /**
     * Bind the per-iteration execution context for the space's contract. The item kind
     * always matches the space by construction ([enumerateItems]).
     */
    private fun bindIterationContext(
        state: GameState,
        outerContext: EffectContext,
        item: ForEachItem
    ): EffectContext = when (item) {
        is ForEachItem.OfTarget -> outerContext.copy(
            targets = listOf(item.target),
            alignedTargets = listOf(item.target),
            pipeline = outerContext.pipeline.copy(storedCollections = emptyMap())
        )

        // Rebind the controller to the iterated player so You / Chooser.Controller /
        // Chooser.Opponent inside the loop resolve relative to *this* player (e.g.
        // Bend or Break: an opponent of each separating player chooses that player's
        // pile), not the original caster.
        is ForEachItem.OfPlayer -> outerContext.copy(
            controllerId = item.playerId,
            xValue = item.paidX ?: outerContext.xValue,
            // Capture the activating player once (the outer controller before any rebinding) and
            // carry it through nested player loops, so sub-effects that need the original effect
            // controller (e.g. an activating-player-relative duration) can read it.
            effectControllerId = outerContext.effectControllerId ?: outerContext.controllerId,
            pipeline = outerContext.pipeline.copy(
                storedCollections = when (val kept = item.keptCollections) {
                    null -> outerContext.pipeline.storedCollections
                    else -> outerContext.pipeline.storedCollections.filterKeys { it in kept }
                },
                storedNumbers = outerContext.pipeline.storedNumbers + item.boundNumbers
            )
        )

        is ForEachItem.OfEntity -> {
            // One the first of the tokens devoured is still what the loop visits (CR 608.2h).
            val ref = TokenEntryGroups.boardBefore(state, outerContext).objectRef(item.entityId)
            val bound = outerContext.copy(
                objectReferences = outerContext.objectReferences.copy(iteration =
                    com.wingedsheep.engine.handlers.CapturedObjectBinding(item.entityId, ref)),
                iterationReferenceLost = false,
            )
            if (item.pairedPlayer == null) bound else bound.copy(
                triggeringEntityId = item.entityId,
                triggeringPlayerId = item.pairedPlayer,
                triggeringReferenceLost = false,
                triggerContext = com.wingedsheep.engine.event.TriggerContext(
                    triggeringEntityId = item.entityId, triggeringPlayerId = item.pairedPlayer
                ),
                objectReferences = bound.objectReferences.copy(triggering = ref)
            )
        }

        is ForEachItem.OfColor -> outerContext.copy(chosenColor = item.color)

        is ForEachItem.OfCounterKind -> outerContext.copy(chosenCounterType = item.counterType)
    }

    private fun resolvePlayers(player: Player, state: GameState, context: EffectContext): List<EntityId> {
        return when (player) {
            Player.EachDefendingPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders.allDefendingPlayersInApnapOrder(state)
            Player.EachAttackedPlayer -> com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackedPlayersInApnapOrder(state)
            Player.Each -> state.activePlayers
            Player.ActivePlayerFirst -> state.apnapOrder
            Player.EachStartingWithYou -> state.turnOrderStartingWith(context.controllerId)
            Player.EachStartingWithNextOpponent -> state.turnOrderStartingWithNextOpponent(context.controllerId)
            Player.You -> listOf(context.controllerId)
            Player.EachOpponent -> {
                val opponents = state.getOpponents(context.controllerId)
                state.apnapOrder.filter { it in opponents }
            }
            Player.EachOtherPlayer -> state.apnapOrder.filterNot { it == context.controllerId }
            Player.EachTeammate -> state.getTeammates(context.controllerId)
            // Distinct owners of the cards still in the source's linked-exile pile. Resolve to
            // exactly those owners (empty when the pile is empty) — never the activePlayers
            // fallback below, so "the exiled card's owner does X" does nothing when nothing was
            // exiled (Unidentified Hovership ruling, DSK 37).
            Player.OwnersOfLinkedExile -> TargetResolutionUtils.linkedExileOwners(state, context)
            Player.TargetOpponent, Player.TargetPlayer -> listOfNotNull(
                TargetResolutionUtils.resolvePlayerRef(player, context, state)
            )
            // "those players" — iterate every player among the chosen targets. Needs its own arm:
            // the `else` below routes through the single-player resolver, which deliberately
            // returns null for plural references, so a ForEach over them would silently do nothing.
            // "those players" — the players a `StorePlayer` step recorded earlier in this
            // resolution (tempting offer's accepters, Plaguecrafter's "each player who can't"),
            // in APNAP order and skipping anyone who has left the game. A missing collection is
            // nobody, not everybody.
            is Player.InCollection -> TargetResolutionUtils.playersInCollection(state, context, player.collection)
            Player.TargetedByLinkedAbility -> com.wingedsheep.engine.state.LinkedTargetPlayers.of(state, context)
            Player.EachTargetedPlayer -> context.targets
                .filterIsInstance<com.wingedsheep.engine.state.components.stack.ChosenTarget.Player>()
                .map { it.playerId }
                .distinct()
            // Single-player references (e.g. ControllerOf a targeted permanent — Unwanted
            // Remake's "its controller manifests dread") resolve to exactly that player. An
            // unresolved reference means there is nobody to iterate, not "every player": that
            // distinction is load-bearing for optional-target abilities whose "its controller"
            // rider must do nothing when no target was chosen.
            else -> listOfNotNull(TargetResolutionUtils.resolvePlayerRef(player, context, state))
        }
    }

    /**
     * Colors of the entity for [IterationSpace.ColorsOf]: projection is authoritative
     * on the battlefield (Devoid / Layer-5 changes honored, including an authoritative
     * empty set); off battlefield, printed colors as last-known information.
     */
    private fun readSourceColors(state: GameState, entityId: EntityId): Set<String> {
        if (state.getEntity(entityId)?.get<CardComponent>() == null) return emptySet()
        // A spell cast face down is colorless (CR 708.2), and its colors would give the card away.
        if (entityId !in state.getBattlefield() &&
            state.spellOrLastKnown(entityId)?.get<SpellOnStackComponent>()?.castFaceDown == true
        ) return emptySet()
        return state.projectedState.colorsOf(entityId)
    }

    private fun addCantBeRegenerated(
        state: GameState,
        entityId: EntityId,
        context: EffectContext
    ): GameState {
        return state.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = SerializableModification.CantBeRegenerated,
            affectedEntities = setOf(entityId),
            duration = Duration.EndOfTurn,
            context = context
        )
    }
}
