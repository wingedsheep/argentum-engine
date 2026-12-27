package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.mechanics.targeting.TargetValidator
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.engine.core.LifeChangeReason
import com.wingedsheep.engine.state.components.stack.captureCardSnapshots
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.handlers.continuations.stateWithOutputsHandedOn
import com.wingedsheep.engine.event.StateTriggerPoller
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.actions.land.PlayLandHandler
import com.wingedsheep.engine.handlers.actions.spell.CastSpellHandler
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.effects.chain.ChainExecutors
import com.wingedsheep.engine.handlers.effects.combat.CombatExecutors
import com.wingedsheep.engine.handlers.effects.bend.BendExecutors
import com.wingedsheep.engine.handlers.effects.composite.CompositeExecutors
import com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter
import com.wingedsheep.engine.handlers.effects.damage.DamageExecutors
import com.wingedsheep.engine.handlers.effects.drawing.DrawingExecutors
import com.wingedsheep.engine.handlers.effects.information.InformationExecutors
import com.wingedsheep.engine.handlers.effects.library.LibraryExecutors
import com.wingedsheep.engine.handlers.effects.life.LifeExecutors
import com.wingedsheep.engine.handlers.effects.mana.ManaExecutors
import com.wingedsheep.engine.handlers.effects.linkedexile.LinkedExileExecutors
import com.wingedsheep.engine.handlers.effects.permanent.PermanentExecutors
import com.wingedsheep.engine.handlers.effects.player.PlayerExecutors
import com.wingedsheep.engine.handlers.effects.regeneration.RegenerationExecutors
import com.wingedsheep.engine.handlers.effects.stack.StackExecutors
import com.wingedsheep.engine.handlers.effects.token.TokenExecutors
import com.wingedsheep.engine.handlers.effects.zones.ZonesExecutors
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.mechanics.stack.SpellCounterer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.Effect
import kotlin.reflect.KClass

/**
 * Registry that maps effect types to their executors.
 *
 * This implements the Strategy pattern, allowing each effect type to have
 * its own dedicated executor class while providing a unified dispatch mechanism.
 *
 * The registry uses a map-based dispatch system with modular sub-registries
 * for each category of effects, reducing merge conflicts and enabling
 * dynamic executor registration.
 */
class EffectExecutorRegistry(
    private val zones: ZoneTransitionService,
    private val decisionHandler: DecisionHandler = DecisionHandler(),
    private val cardRegistry: com.wingedsheep.engine.registry.CardRegistry,
    private val tokenArtRegistry: com.wingedsheep.engine.registry.TokenArtRegistry? = null,
    replacementProcessor: com.wingedsheep.engine.replacement.ReplacementEffectProcessor,
    spellCounterer: SpellCounterer,
    /**
     * The engine's cast and land-play pipelines, for the "cast / play it without paying its mana
     * cost" executors, and its cost-payment service, for "pay or suffer". Providers, because those
     * are built from the whole engine graph — this registry included — so
     * [com.wingedsheep.engine.core.EngineServices] builds them last.
     */
    castSpellHandler: () -> CastSpellHandler,
    playLandHandler: () -> PlayLandHandler,
    costPaymentService: () -> com.wingedsheep.engine.mechanics.cost.CostPaymentService,
    private val targetFinder: TargetFinder,
    private val targetValidator: TargetValidator,
    legalActionEnumerator: () -> com.wingedsheep.engine.legalactions.LegalActionEnumerator,
    activateAbilityHandler: () -> com.wingedsheep.engine.handlers.actions.ability.ActivateAbilityHandler,
) {
    private val predicateEvaluator = zones.predicateEvaluator
    private val executors = mutableMapOf<KClass<out Effect>, EffectExecutor<*>>()
    private val amountEvaluator: DynamicAmountEvaluator = predicateEvaluator.amounts

    /** Polls state triggers (CR 603.8): between a program's instructions here, and at the settle boundary. */
    val stateTriggerPoller = StateTriggerPoller(cardRegistry, predicateEvaluator.conditions)

    /** The one interpreter every effect program runs and resumes through. */
    val programs = EffectProgramInterpreter(::execute, stateTriggerPoller,
        com.wingedsheep.engine.handlers.effects.composite.MoveInstructions(zones))

    init {
        // Every module that runs sub-effects receives [recurse] at construction; the reference is
        // only invoked once an effect executes, by which point the registry is fully built.
        registerModule(LifeExecutors(zones, amountEvaluator, cardRegistry, replacementProcessor, ::recurse))
        registerModule(DamageExecutors(zones, amountEvaluator, decisionHandler))
        registerModule(PermanentExecutors(::recurse, zones, decisionHandler, amountEvaluator, cardRegistry))
        registerModule(ManaExecutors(amountEvaluator, cardRegistry, legalActionEnumerator, activateAbilityHandler, ::execute))
        registerModule(TokenExecutors(zones, ::recurse, amountEvaluator, StaticAbilityHandler(cardRegistry), cardRegistry, tokenArtRegistry, targetFinder = targetFinder))
        registerModule(
            LibraryExecutors(::recurse, zones, cardRegistry, castSpellHandler, playLandHandler, targetFinder, legalActionEnumerator)
        )
        registerModule(StackExecutors(zones, amountEvaluator, cardRegistry, spellCounterer, targetFinder, ::execute))
        registerModule(InformationExecutors(cardRegistry))
        registerModule(CombatExecutors(amountEvaluator, cardRegistry))
        registerModule(ZonesExecutors(::recurse, zones, cardRegistry, targetFinder = targetFinder))
        registerModule(LinkedExileExecutors(zones, ::recurse))
        registerModule(RegenerationExecutors())
        registerModule(BendExecutors())
        registerModule(CompositeExecutors(::recurse, zones, cardRegistry, targetFinder, decisionHandler, amountEvaluator = amountEvaluator, targetValidator = targetValidator, programs = programs))
        registerModule(
            DrawingExecutors(
                ::recurse,
                zones,
                amountEvaluator,
                decisionHandler,
                cardRegistry = cardRegistry,
                replacementProcessor = replacementProcessor,
                targetFinder = targetFinder
            )
        )
        registerModule(PlayerExecutors(::recurse, zones, decisionHandler, cardRegistry, costPaymentService))
        registerModule(ChainExecutors(::recurse, targetFinder = targetFinder, predicateEvaluator = predicateEvaluator, manaSolver = com.wingedsheep.engine.mechanics.mana.ManaSolver(cardRegistry, predicateEvaluator = predicateEvaluator)))
    }

    /**
     * Recursion entry point handed to composite/iteration executors. Deepens the resolution depth
     * carried on the (immutable) [EffectContext] so the [execute] guard sees nesting/iteration
     * grow. Using the context — not a mutable field on this shared registry — keeps the count
     * correct under the AI's parallel state evaluation.
     */
    private fun recurse(state: GameState, effect: Effect, context: EffectContext): EffectResult =
        execute(state, effect, context.copy(resolutionDepth = context.resolutionDepth + 1))

    /**
     * Register all executors from a module.
     */
    fun registerModule(module: ExecutorModule) {
        module.executors().forEach { executor ->
            executors[executor.effectType] = executor
        }
    }

    /**
     * Register a single executor.
     * Useful for dynamic registration at runtime.
     */
    fun <T : Effect> register(executor: EffectExecutor<T>) {
        executors[executor.effectType] = executor
    }

    /**
     * Execute an effect using the appropriate executor.
     *
     * @param state The current game state
     * @param effect The effect to execute
     * @param context The execution context
     * @return The execution result with new state and events
     */
    @Suppress("UNCHECKED_CAST")
    fun execute(state: GameState, effect: Effect, context: EffectContext): EffectResult {
        // Resolution-depth backstop: a self-perpetuating effect loop (e.g. a RepeatWhileEffect whose
        // condition never goes false) recurses through [recurse], deepening resolutionDepth each
        // time. Bail before the JVM call stack does. Returning an error fizzles this branch of the
        // resolution rather than crashing the game — the correct outcome for a degenerate loop.
        if (context.resolutionDepth > com.wingedsheep.engine.core.GameLimits.MAX_RESOLUTION_DEPTH) {
            System.err.println(
                "EffectExecutorRegistry: resolution depth exceeded " +
                    "${com.wingedsheep.engine.core.GameLimits.MAX_RESOLUTION_DEPTH} executing " +
                    "${effect::class.simpleName} — aborting this effect branch (likely an unbounded " +
                    "effect loop)."
            )
            return EffectResult.error(
                state,
                "Effect resolution depth exceeded; aborting to avoid stack overflow"
            )
        }
        val executor = executors[effect::class] as? EffectExecutor<Effect>
            ?: error(
                "No executor registered for effect type ${effect::class.simpleName}. " +
                    "Register one in the matching *Executors module " +
                    "(EffectExecutorCoverageTest guards this at build time)."
            )
        // A leaf runs labelled with its own step, so a program it starts or queues names it
        // (a composite keeps the caller's label as its program's origin). One copy for both.
        val instructionContext = context.withCurrentObjectReferences(state,
            com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.originFor(effect, context))
        val executed = executor.execute(state, effect, instructionContext)
            .withLifeGainSource(state, instructionContext)
            .withDepartureController(context.effectControllerId ?: context.controllerId)
        // An entrant this put onto the battlefield owes its controller an entry-copy order
        // (CR 616.1): ask, then replay this instruction with the answer.
        com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.askIfUnasked(
            state, executed.state) { com.wingedsheep.engine.core.EffectReplay(effect, context) }?.let { return EffectResult.from(it) }
        val result = if (effect is com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect ||
            effect is com.wingedsheep.sdk.scripting.effects.FilterCollectionEffect) {
            executed.copy(updatedCollections = EffectDiscardDestinations.propagateUnknown(
                executed.updatedCollections, instructionContext.pipeline.storedCollections,
                when (effect) {
                    is com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect -> effect.from
                    is com.wingedsheep.sdk.scripting.effects.FilterCollectionEffect -> effect.from
                }))
        } else executed
        val references = instructionContext.objectReferences.authorize(result.events)
        val afterMoves = if (result.events.any { it is ZoneChangeEvent }) {
            com.wingedsheep.engine.mechanics.GraveyardText.refresh(result.state, cardRegistry)
        } else result.state
        val finished = result.copy(state = com.wingedsheep.engine.handlers.continuations.propagateObjectReferences(afterMoves, references))
        val recorded = finished.copy(
            state = com.wingedsheep.engine.core.ControlHistory.record(finished.state, finished.events),
            events = com.wingedsheep.engine.event.ConditionalSelfGrants.freeze(
                finished.events, finished.state, cardRegistry, predicateEvaluator.conditions),
        )
        val completed = runReplacementRiders(recorded, context).let { done ->
            // An instruction is one event for "the next time …" replacement grants: one it spent
            // has done its job once the instruction is over (see ActiveReplacements.purgeSpent).
            if (done.outcome is Outcome.Done) done.copy(state = com.wingedsheep.engine.replacement.ActiveReplacements.purgeSpent(done.state))
            else done
        }
        return if (context.deferGraveyardOrdering) completed
            else com.wingedsheep.engine.mechanics.GraveyardOrdering.finish(completed, context.sourceId)
    }

    /**
     * A prevention effect that prevented damage during [result] may owe a result of its own
     * (Purity's life gain, Vigor's counters). Run it now, before the next instruction of the
     * resolving spell or ability — see [com.wingedsheep.engine.replacement.ReplacementRiders].
     */
    private fun runReplacementRiders(result: EffectResult, context: EffectContext): EffectResult {
        if (result.state.pendingReplacementRiders.isEmpty() || result.outcome !is Outcome.Done) return result
        val drained = com.wingedsheep.engine.replacement.ReplacementRiders.drain(result.state) { s, e, c ->
            execute(s, e, c.copy(resolutionDepth = context.resolutionDepth + 1))
        }
        // A rider that asks a question pauses an instruction that is otherwise over, and a pause
        // drops a result's outputs: leave them ("the cards put onto the battlefield this way") in
        // the frame that was on top before the riders ran, for the instructions after this one.
        val settled = if (drained.outcome !is Outcome.Paused) drained.state else {
            val beneath = result.stateWithOutputsHandedOn().continuationStack
            drained.state.copy(continuationStack = beneath + drained.state.continuationStack.drop(beneath.size))
        }
        return result.copy(state = settled, events = result.events + drained.events, outcome = drained.outcome)
    }

    /**
     * Returns the effect types that have a registered executor.
     * Used by the executor-coverage hygiene test to verify every concrete [Effect]
     * subtype is either executable or declared as a non-executable marker.
     */
    fun registeredEffectTypes(): Set<KClass<out Effect>> = executors.keys.toSet()
}

/** Capture a resolving spell before it leaves the stack. Its controller need not be the player gaining life. */
private fun EffectResult.withLifeGainSource(state: GameState, context: EffectContext): EffectResult {
    val source = context.sourceId ?: return this
    fun GameEvent.unattributedGain() = this is LifeChangedEvent && reason == LifeChangeReason.LIFE_GAIN &&
        causingSpell == null && causeControllerId == context.causeControllerId
    if (events.none { it.unattributedGain() } || context.triggerContext != null || context.activatedAbility != null ||
        !state.isSpellOnStack(source)) return this
    val snapshot = captureCardSnapshots(state, listOf(source)).single()
    return copy(events = events.map {
        if (it is LifeChangedEvent && it.unattributedGain()) it.copy(causingSpell = snapshot) else it
    })
}
