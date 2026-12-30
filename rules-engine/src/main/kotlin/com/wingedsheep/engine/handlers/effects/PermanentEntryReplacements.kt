package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.state.components.identity.entryReplacements
import com.wingedsheep.engine.core.playerChoice
import com.wingedsheep.engine.core.playerPairs
import com.wingedsheep.engine.mechanics.stack.colorChoicePrompt
import com.wingedsheep.engine.core.CopyExilePair
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.AnswerContinuation
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.colorChoiceValue
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.CloneEntersOnBattlefieldContinuation
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.EntryModeChoices
import com.wingedsheep.engine.core.EntersWithChoiceOnBattlefieldContinuation
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.HandLookedAtEvent
import com.wingedsheep.engine.core.HandRevealedEvent
import com.wingedsheep.engine.core.OptionMetadata
import com.wingedsheep.engine.core.PendingDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.CardNameSource
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Applies a permanent's own "as-enters" replacements — [EntersWithChoice] (CR 614.12 — choose a
 * color / creature type / mode / … as the permanent enters), [EntersAsCopy], and the generic
 * [OnEnterRun] — to an entity that has *already* been placed on the battlefield
 * **directly**, i.e. not cast as a spell that resolves off the stack.
 *
 * **Each caller uses a different subset — this is a toolbox, not one entry point.** Which of the
 * two helper families is wired where today:
 *
 *  - [com.wingedsheep.engine.handlers.actions.land.PlayLandHandler] — a land played directly.
 *    Both: [pauseForEntersWithChoice] / [entersAsCopyCandidates], and [OnEnterRun] inline
 *    (sharing this object's [onEnterRunEffectFor] lookup).
 *  - [com.wingedsheep.engine.handlers.effects.token.TokenFromDefinition] — a token minted from a
 *    card definition (e.g. the Momir Basic avatar's random-creature token).
 *    [pauseForEntersWithChoice] and [devourSacrificeCandidates].
 *  - [com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups] — every token an instruction
 *    creates, minted or a copy. [OnEnterRun], queued and run like an effect-moved permanent's below.
 *  - [com.wingedsheep.engine.handlers.effects.zones.MoveToZoneEffectExecutor] — a card put onto
 *    the battlefield by an effect (reanimation, a blink or earthbend return from exile).
 *    [EntersWithChoice] through [EffectEntryChoices], which asks *before* the move (so it shares
 *    only [entersChoicePrompt] / [decodeEntersChoice]).
 *    [com.wingedsheep.engine.handlers.effects.library.MoveCollectionExecutor] asks the same way.
 *  - [com.wingedsheep.engine.handlers.effects.ZoneTransitionService] — every permanent an effect
 *    moves onto the battlefield, alone or in a batch, Auras included. [OnEnterRun], queued by
 *    [EntryRiderReplacements.queueOnEnterRun] and run in [onEnterRunContext] once the whole batch
 *    has entered.
 *  - [com.wingedsheep.engine.mechanics.stack.StackResolver] — a permanent *cast as a spell*, run
 *    just after `enterPermanentOnBattlefield`. [runOnEnterRunEffect] only. Added for Nameless
 *    Race; until then [OnEnterRun] was silently inert on every cast permanent, which went
 *    unnoticed because its only two users were lands (played, not cast).
 *  - [com.wingedsheep.engine.handlers.continuations.ModalAndCloneContinuationResumer]'s
 *    `resumeEntersWithChoiceSpell` — the same cast-as-a-spell entry, finished on the *other* side
 *    of an [EntersWithChoice] pause. [runOnEnterRunEffect] only, and it has to be repeated there
 *    because that resumer calls `enterPermanentOnBattlefield` itself: a card carrying both
 *    replacements (Grifter's Blade) otherwise made its choice and then lost the effect that reads
 *    it. `enterPermanentOnBattlefield` can't own the call — it returns a `(GameState, events)`
 *    pair, and this replacement may pause.
 *
 * The spell-resolution path keeps its own pre-battlefield variant
 * ([com.wingedsheep.engine.mechanics.stack.StackResolver.pauseForEntersWithChoice]) because there
 * the entity is still a `SpellOnStackComponent` on the stack, not yet a permanent.
 *
 * The choice pauses for a player decision. [EntersWithChoiceOnBattlefieldContinuation]'s resumer
 * records the chosen value into the entity's `CastChoicesComponent`, chains to any remaining
 * choice, and then emits the entry's [ZoneChangeEvent] (using the continuation's `fromZone`).
 * **The entry event is therefore emitted by the resumer, never by the caller.** The settle
 * boundary detects triggers over every event a paused result carries, so a caller must NOT
 * include the entry battlefield [ZoneChangeEvent] in [carryEvents], or the ETB triggers fire
 * twice.
 */
object PermanentEntryReplacements {

    /**
     * Models the "look at an opponent's hand" clause of an [EntersWithChoice] with
     * [EntersWithChoice.lookAtOpponentHand] set (Sorcerous Spyglass). Reveals [opponentId]'s
     * hand to [viewerId] for the rest of the game (via [RevealedToComponent], the same durable
     * reveal used by "look at target player's hand") and emits a [HandLookedAtEvent] so the client
     * shows those cards to the viewer while they make the choice. The reveal is purely
     * informational — it never restricts the name that may be chosen. Returns the (possibly
     * unchanged) state paired with any event to carry.
     *
     * The viewer picked [opponentId] ([entersChoiceChooser]); null means there was nothing to pick.
     */
    fun revealOpponentHandForEntersChoice(
        state: GameState,
        viewerId: EntityId,
        opponentId: EntityId?,
    ): Pair<GameState, List<GameEvent>> {
        val lookedAt = opponentId ?: state.getOpponents(viewerId).firstOrNull() ?: return state to emptyList()
        val handCards = state.getHand(lookedAt)
        val observers = setOf(state.actorFor(viewerId)) - viewerId
        val newState = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils.markRevealed(
            state, handCards, observers + viewerId)
        return newState to listOf(HandLookedAtEvent(viewerId, lookedAt, handCards, observers))
    }

    /**
     * The names a [ChoiceType.CARD_NAME] choice offers [controllerId], per its
     * [EntersWithChoice.cardNamePool] and [EntersWithChoice.cardNameSource]: every registered name
     * in the pool, or — for [CardNameSource.OPPONENTS_REVEALED_HANDS] — only the pool names among the
     * cards in [controllerId]'s opponents' hands (Alhammarret, High Arbiter's "the name of a nonland
     * card revealed this way"). The single place every entry path (spell resolution, land drop,
     * leyline opening, token/effect entry, clone re-ask) reads its option list from. Unsorted.
     */
    fun cardNameOptions(
        state: GameState,
        registry: CardRegistry,
        controllerId: EntityId,
        choice: EntersWithChoice,
    ): List<String> {
        val pool = registry.cardNamesIn(choice.cardNamePool)
        return when (choice.cardNameSource) {
            CardNameSource.ANY_CARD -> pool.toList()
            CardNameSource.OPPONENTS_REVEALED_HANDS -> state.getOpponents(controllerId)
                .flatMap { state.getHand(it) }
                .flatMap { com.wingedsheep.engine.mechanics.ObjectNames.each(state.getEntity(it)?.get<CardComponent>()?.name) }
                .filter { it in pool }
                .distinct()
        }
    }

    /**
     * The hand reveal a [ChoiceType.CARD_NAME] choice makes before it is asked: the private "look at
     * an opponent's hand" of [EntersWithChoice.lookAtOpponentHand] ([revealOpponentHandForEntersChoice]),
     * or — for [CardNameSource.OPPONENTS_REVEALED_HANDS] — each opponent of [controllerId] revealing
     * their hand to every player (the same durable public reveal as `RevealHandEffect`, one
     * [HandRevealedEvent] per non-empty hand). Returns the state unchanged with no events otherwise.
     */
    fun revealForCardNameChoice(
        state: GameState,
        controllerId: EntityId,
        choice: EntersWithChoice,
        recordedOpponent: EntityId?,
    ): Pair<GameState, List<GameEvent>> = when {
        choice.lookAtOpponentHand -> revealOpponentHandForEntersChoice(state, controllerId, recordedOpponent)
        choice.cardNameSource == CardNameSource.OPPONENTS_REVEALED_HANDS -> {
            var newState = state
            val events = mutableListOf<GameEvent>()
            for (opponentId in state.getOpponents(controllerId)) {
                val hand = state.getHand(opponentId)
                if (hand.isEmpty()) continue
                newState = com.wingedsheep.engine.handlers.effects.library.LibraryRevealUtils
                    .markRevealed(newState, hand, state.turnOrder)
                events += HandRevealedEvent(opponentId, hand)
            }
            newState to events
        }
        else -> state to emptyList()
    }

    /**
     * A [CardNameSource.OPPONENTS_REVEALED_HANDS] choice that revealed cards but none of them in the
     * pool still pauses — the reveal is part of the replacement, so the chooser sees the hands — and
     * asks only for this acknowledgement. Its continuation carries no names, so the answer records
     * nothing ([isDeclinedEntersChoice]).
     */
    const val NOTHING_TO_NAME_OPTION = "Continue"

    /** The prompt of the [NOTHING_TO_NAME_OPTION] acknowledgement — "No nonland card was revealed". */
    fun nothingToNamePrompt(pool: CardNamePool): String =
        "No ${pool.nounPhrase.removePrefix("a ").removePrefix("an ").removeSuffix(" name")} was revealed"

    /** True when [choice] revealed hands but left nothing to name, so it asks only to acknowledge. */
    fun revealedNothingToName(state: GameState, controllerId: EntityId, choice: EntersWithChoice): Boolean =
        choice.cardNameSource == CardNameSource.OPPONENTS_REVEALED_HANDS &&
            state.getOpponents(controllerId).any { state.getHand(it).isNotEmpty() }

    /**
     * The single [OnEnterRun] a card definition contributes, or `null` if it has none.
     *
     * **First one wins.** Both entry paths consult only the first, so a card that needs two
     * "as ~ enters" clauses must fold them into one composite inside a single replacement — see
     * `MultiversalPassage`, whose choose-a-type and pay-2-life clauses share one wrapper for
     * exactly this reason. That rule is single-sourced here so
     * [com.wingedsheep.engine.handlers.actions.land.PlayLandHandler] and [runOnEnterRunEffect]
     * cannot drift apart on it.
     */
    /**
     * The permanents [controllerId] may sacrifice for a Devour as-enters replacement (CR 702.82) —
     * every battlefield permanent they *currently* control matching [devour]'s sacrifice filter,
     * minus the entering object itself.
     *
     * Control is read off the projected state so an opponent's Act of Treason on one of your lands
     * removes it from the pool (CR 701.21a: you can only sacrifice permanents you control). The
     * filter match is likewise projected, per the project's battlefield-filter rule.
     *
     * Shared by the two entry paths that can meet a devour permanent: a spell resolving off the
     * stack ([com.wingedsheep.engine.mechanics.stack.StackResolver], where [enteringId] is the
     * spell entity) and a token minted from a bare definition
     * ([com.wingedsheep.engine.handlers.effects.token.TokenFromDefinition], where the token does
     * not exist yet and [enteringId] is null).
     */
    fun devourSacrificeCandidates(
        state: GameState,
        controllerId: EntityId,
        devour: EntersWithDevour,
        enteringId: EntityId?,
        predicateEvaluator: PredicateEvaluator
    ): List<EntityId> {
        val predicateContext = PredicateContext(controllerId = controllerId, sourceId = enteringId)
        return state.getBattlefield().filter { entityId ->
            if (entityId == enteringId) return@filter false
            if (state.projectedState.getController(entityId) != controllerId) return@filter false
            predicateEvaluator.matches(
                state, state.projectedState, entityId, devour.sacrificeFilter, predicateContext
            )
        }
    }

    /**
     * Sacrifice the permanents a player chose for a Devour as-enters replacement (CR 702.82,
     * CR 701.21 — each goes to its owner's graveyard), emitting the sacrifice event and every
     * zone-change event the moves produce.
     *
     * Shared by every devour entry path — a permanent cast as a spell, a token minted from a bare
     * definition, and a token created with devour inline — so they cannot drift apart on what a
     * devour sacrifice emits.
     */
    fun sacrificeForDevour(
        state: GameState,
        zones: com.wingedsheep.engine.handlers.effects.ZoneTransitionService,
        controllerId: EntityId,
        sacrificed: List<EntityId>,
    ): DevourSacrifice {
        if (sacrificed.isEmpty()) return DevourSacrifice(state, emptyList(), emptyList())
        // What it devoured, as each last existed on the battlefield (CR 608.2h) — so "if it devoured
        // a Goblin" reads the creature types the sacrificed permanents had, not their graveyard cards.
        val devoured = com.wingedsheep.engine.state.components.stack
            .captureEntitySnapshots(sacrificed, state)
        val events = mutableListOf<GameEvent>()
        val names = sacrificed.map { id ->
            state.getEntity(id)?.get<CardComponent>()?.name ?: "Unknown"
        }
        events.add(com.wingedsheep.engine.core.PermanentsSacrificedEvent(controllerId, sacrificed, names))
        var newState = com.wingedsheep.engine.handlers.effects.ZoneTransitionService
            .trackPermanentSacrifice(state, sacrificed, controllerId)
        val result = zones.moveToZoneBatch(newState, sacrificed, Zone.GRAVEYARD)
        newState = result.state
        events.addAll(result.events)
        return DevourSacrifice(newState, events, devoured)
    }

    /** The result of a devour sacrifice: the state after it, its events, and what was devoured. */
    data class DevourSacrifice(
        val state: GameState,
        val events: List<GameEvent>,
        val devoured: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot>,
    )

    /** [cardDef]'s "as this enters, …", in the words of [entrantId] entering as it. */
    fun onEnterRunEffectFor(cardDef: CardDefinition?, state: GameState, entrantId: EntityId): OnEnterRun? {
        val replacements = cardDef.entryReplacements(state, entrantId)
        val onEnter = replacements.filterIsInstance<OnEnterRun>()
            .firstOrNull { it.appliesTo is com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent }
        // A modifier of an as-enters roll can require player input. Run this instruction
        // in the same resumable entry context as any other as-enters choice.
        val rolled = replacements.filterIsInstance<EntersWithDynamicCounters>()
            .filter { !it.otherOnly && it.rollSides != null }
        if (rolled.isEmpty()) return onEnter
        return OnEnterRun(Effects.Pipeline {
            for (entry in rolled) {
                val total = rollDiceResult(entry.count, requireNotNull(entry.rollSides))
                run(Effects.AddDynamicCounters(entry.counterType, total.amount, EffectTarget.Self))
            }
            if (onEnter != null) run(onEnter.effect)
        })
    }

    /**
     * Run a permanent's own [OnEnterRun] — the generic "as ~ enters, run [effect]"
     * self-replacement — on an entity that has *already* been placed on the battlefield.
     *
     * [com.wingedsheep.engine.handlers.actions.land.PlayLandHandler] runs this inline for a land
     * being played; this is the counterpart for a permanent cast as a spell. A permanent an effect
     * moves onto the battlefield runs it from the rider queue instead
     * ([EntryRiderReplacements.queueOnEnterRun]).
     *
     * The effect runs with a fresh [EffectContext] rooted at the entering permanent, so
     * `EffectTarget.Self` resolves to it rather than to whatever moved it. It may pause for player
     * input like any other effect; the caller forwards the pause (with the entry events it has
     * already collected) and the normal continuation machinery finishes the rest.
     *
     * @return the [EffectResult] of running the replacement, or `null` if the permanent has no
     *   [OnEnterRun] — the caller then completes entry normally.
     */
    fun runOnEnterRunEffect(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        cardRegistry: CardRegistry,
        effectExecutor: (GameState, Effect, EffectContext) -> EffectResult,
        /**
         * The X chosen for the spell that is entering, when there was one. An as-enters clause on
         * an {X} permanent reads it (Frankenstein's Monster: "exile X creature cards"), and without
         * it `DynamicAmount.XValue` silently evaluates to 0 — the clause then does nothing at all
         * rather than failing. Null on the paths where nothing was cast (a land played, a permanent
         * put onto the battlefield by an effect).
         */
        xValue: Int? = null,
        /** The origin of whatever put the permanent onto the battlefield; the entry run's parent. */
        parentOrigin: com.wingedsheep.engine.core.ProgramOrigin? = null,
    ): EffectResult? {
        val cardDefinitionId = state.getEntity(entityId)?.get<CardComponent>()?.cardDefinitionId ?: return null
        val onEnter = onEnterRunEffectFor(cardRegistry.getCard(cardDefinitionId), state, entityId) ?: return null
        // A permanent with no abilities on the battlefield (Humility) has no such clause (CR 614.12).
        if (state.projectedState.hasLostAllAbilities(entityId)) return null
        return effectExecutor(state, onEnter.effect, onEnterRunContext(state, entityId, controllerId, xValue, parentOrigin))
    }

    /**
     * The fresh [EffectContext] an [OnEnterRun] runs in, rooted at the permanent that just entered
     * and blind to whatever entered with it ([EffectContext.simultaneousEntrants]): Ixidron returning
     * alongside other creatures leaves those face up, and Shimatsu can't sacrifice them.
     */
    fun onEnterRunContext(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        xValue: Int? = null,
        parentOrigin: com.wingedsheep.engine.core.ProgramOrigin? = null,
    ): EffectContext {
        val enteredRef = state.objectRef(entityId)
        return EffectContext(
            sourceId = entityId,
            controllerId = controllerId,
            objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(
                captured = true, origin = enteredRef, source = enteredRef,
                resolutionKey = "entry:$entityId:${enteredRef?.generation}"
            ),
            withinReplacedEvent = true,
            simultaneousEntrants = enteredTogether(state, entityId) - entityId,
            xValue = xValue,
            // A permanent's entry is a step of its own, not the resolving object's effect.
            programOrigin = com.wingedsheep.engine.core.ProgramOrigin.BuiltBy(
                com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter.stepName(OnEnterRun::class), parentOrigin),
        )
    }

    /** [entityId] and every permanent still on the battlefield that entered in the same event. */
    fun enteredTogether(state: GameState, entityId: EntityId): Set<EntityId> {
        fun groupOf(id: EntityId) = state.getEntity(id)
            ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()?.simultaneousEntryGroup
        val group = groupOf(entityId) ?: return setOf(entityId)
        return state.getBattlefield().filterTo(mutableSetOf(entityId)) { groupOf(it) == group }
    }

    /**
     * Whether an [EntersAsCopy]'s [EntersAsCopy.condition] (Protean Raider's raid) holds as
     * [entityId] would enter: evaluated with the entrant as the source and [controllerId] as "you".
     * A failed condition means no copy choice at all — the permanent enters as its printed self.
     */
    fun entersAsCopyConditionHolds(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        effect: EntersAsCopy,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        val condition = effect.condition ?: return true
        return predicateEvaluator.conditions.evaluate(
            state, condition, EffectContext(sourceId = entityId, controllerId = controllerId)
        )
    }

    /**
     * [effect] with its [EntersAsCopy.conditionalExceptions] settled as [entityId] would enter:
     * each clause whose condition holds (the entrant as the source, [controllerId] as "you") is
     * layered over [EntersAsCopy.exceptions], and the clause list is emptied — so every resumer
     * downstream reads one plain [EntersAsCopy.exceptions]. "Except if Vizier of Many Faces was
     * embalmed, the token has no mana cost, it's white, and it's a Zombie …" (CR 707.9b).
     */
    fun withConditionalExceptions(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        effect: EntersAsCopy,
        predicateEvaluator: PredicateEvaluator
    ): EntersAsCopy {
        if (effect.conditionalExceptions.isEmpty()) return effect
        val context = EffectContext(sourceId = entityId, controllerId = controllerId)
        val folded = effect.conditionalExceptions
            .filter { predicateEvaluator.conditions.evaluate(state, it.condition, context) }
            .fold(effect.exceptions) { base, clause -> clause.exceptions.over(base) }
        return effect.copy(exceptions = folded, conditionalExceptions = emptyList())
    }

    /**
     * Copy candidates for an [EntersAsCopy] on a permanent already on the battlefield: land/permanent
     * cards in graveyards ([Zone.GRAVEYARD]) or permanents on the battlefield matching
     * [EntersAsCopy.copyFilter], excluding [entityId] itself. Exposed so callers (e.g.
     * `PlayLandHandler`) can guard resource consumption before committing to a pause.
     */
    fun entersAsCopyCandidates(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        effect: EntersAsCopy,
        predicateEvaluator: PredicateEvaluator
    ): List<EntityId> {
        if (!entersAsCopyConditionHolds(state, entityId, controllerId, effect, predicateEvaluator)) return emptyList()
        val pool = if (effect.copyFromZone == Zone.GRAVEYARD) {
            state.turnOrder.flatMap { state.getGraveyard(it) }
        } else {
            state.getBattlefield()
        }
        return pool.filter { candidateId ->
            candidateId != entityId &&
                predicateEvaluator.matches(
                    state, state.projectedState, candidateId, effect.copyFilter,
                    PredicateContext(controllerId = controllerId)
                )
        }
    }

    /**
     * Build the paused [ExecutionResult] for a permanent's [EntersAsCopy] replacement (CR 707.2) on
     * a permanent already placed on the battlefield **directly** — a land played (Echoing Deeps /
     * Vesuva / Thespian's Stage) or a token/put-onto-battlefield permanent. The spell-resolution
     * path keeps its own pre-battlefield variant
     * ([com.wingedsheep.engine.mechanics.stack.StackResolver.resolvePermanentSpell]) because there
     * the entity is still on the stack.
     *
     * Gathers copy candidates — land/permanent cards in graveyards ([Zone.GRAVEYARD]) or permanents
     * on the battlefield — matching [EntersAsCopy.copyFilter], excluding the entering permanent
     * itself, then pauses for a [SelectCardsDecision] (min 0 when [EntersAsCopy.optional], so "may"
     * declines are expressible). [CloneEntersOnBattlefieldContinuation]'s resumer applies the copy,
     * taps if [EntersAsCopy.tappedIfCopied], and fires the entry's ETB triggers.
     *
     * @return a paused [ExecutionResult], or `null` if there are no candidates to copy — the caller
     *   then completes entry normally (the permanent stays its printed self).
     */
    fun pauseForEntersAsCopy(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        cardComponent: CardComponent,
        effect: EntersAsCopy,
        fromZone: Zone?,
        carryEvents: List<GameEvent> = emptyList(),
        entryOldObject: com.wingedsheep.engine.state.ObjectRef? = null,
        entryNewObject: com.wingedsheep.engine.state.ObjectRef? = state.objectRef(entityId),
        predicateEvaluator: PredicateEvaluator
    ): ExecutionResult? {
        val effect = withConditionalExceptions(state, entityId, controllerId, effect, predicateEvaluator)
        val copyFromGraveyard = effect.copyFromZone == Zone.GRAVEYARD
        val candidates = entersAsCopyCandidates(state, entityId, controllerId, effect, predicateEvaluator = predicateEvaluator)
        if (candidates.size < (if (effect.additionalExileCounters != null) 2 else 1)) return null

        val filterDesc = effect.copyFilter.description
        val whereDesc = if (copyFromGraveyard) "$filterDesc card in a graveyard" else filterDesc
        val question = { decisionId: String -> SelectCardsDecision(
            id = decisionId,
            playerId = controllerId,
            prompt = if (effect.additionalExileCounters != null) CopyExilePair.prompt(effect)
                else if (effect.optional) "You may choose a $whereDesc to copy" else "Choose a $whereDesc to copy",
            context = DecisionContext(
                sourceId = entityId,
                sourceName = cardComponent.name,
                phase = DecisionPhase.RESOLUTION
            ),
            options = candidates,
            minSelections = if (effect.optional) 0 else 1,
            maxSelections = 1,
            // Battlefield copies click permanents in-place; graveyard copies use the modal
            // card-list overlay (graveyards aren't on the battlefield).
            useTargetingUI = !copyFromGraveyard
        ) }
        val continuation = CloneEntersOnBattlefieldContinuation(
            entityId = entityId,
            controllerId = controllerId,
            fromZone = fromZone,
            additionalSubtypes = effect.additionalSubtypes,
            additionalColors = effect.additionalColors,
            additionalKeywords = effect.additionalKeywords,
            grantedUntilEndOfTurn = effect.grantedUntilEndOfTurn,
            exceptions = effect.exceptions,
            nameOverride = effect.nameOverride,
            powerOverride = effect.powerOverride,
            toughnessOverride = effect.toughnessOverride,
            exileCopiedCard = effect.exileCopiedCard,
            whenCopied = effect.whenCopied,
            tappedIfCopied = effect.tappedIfCopied,
            entersWithCounters = effect.entersWithCounters,
            duration = effect.duration,
            entryOldObject = entryOldObject,
            entryNewObject = entryNewObject,
        )
        return state.suspendForDecision(question, {
            continuation.copy(exilePair = CopyExilePair.start(effect, it))
        }, carryEvents)
    }

    /**
     * Build the paused [ExecutionResult] for a permanent's first/next [EntersWithChoice].
     *
     * @param entityId the permanent already on the battlefield.
     * @param controllerId its controller.
     * @param cardComponent its card component (for the prompt name).
     * @param choice the choice to present.
     * @param fromZone the zone the permanent came from, used to synthesize the entry
     *   [ZoneChangeEvent] in the resumer; `null` for a freshly-minted token (no prior zone).
     * @param carryEvents events already produced by the caller to forward with the pause (e.g.
     *   counters added). Must NOT include the entry battlefield [ZoneChangeEvent] (see class docs).
     * @param entryGroup the token-creation event it enters in, whose other tokens it can't choose
     *   (CR 614.12a).
     * @return a paused [ExecutionResult], or `null` if the choice cannot be presented (e.g.
     *   `CREATURE_ON_BATTLEFIELD` with no other creatures, an empty `MODE`/`OPPONENT` set) — the
     *   caller then completes entry normally.
     */
    fun pauseForEntersWithChoice(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        cardComponent: CardComponent,
        choice: EntersWithChoice,
        fromZone: Zone?,
        carryEvents: List<GameEvent> = emptyList(),
        cardNameOptions: List<String> = emptyList(),
        syntheticRiot: Boolean = false,
        syntheticRiotRemaining: Int = 0,
        entryOldObject: com.wingedsheep.engine.state.ObjectRef? = null,
        entryNewObject: com.wingedsheep.engine.state.ObjectRef? = state.objectRef(entityId),
        copyOfOriginalName: String? = null,
        simultaneousEntryGroup: String? = null,
        entryGroup: String? = simultaneousEntryGroup,
    ): ExecutionResult? {
        val prompt = entersChoicePrompt(
            state, entityId, controllerId, cardComponent, choice, fromZone,
            cardNameOptions, syntheticRiot, syntheticRiotRemaining,
            choosable = com.wingedsheep.engine.handlers.effects.token.TokenEntryGroups.withoutEntrants(state, entryGroup, except = entityId),
        ) ?: return null
        // The entry's object identities are captured on the answer, not read when it resumes:
        // by then the permanent has finished entering and the old object is gone.
        return prompt.state.suspendForDecision(
            prompt.question,
            prompt.answer.copy(
                entryOldObject = entryOldObject, entryNewObject = entryNewObject,
                copyOfOriginalName = copyOfOriginalName,
                simultaneousEntryGroup = simultaneousEntryGroup,
            ),
            carryEvents + prompt.events,
        )
    }

    /** Preserve the existing single-object representation when exactly one permanent was chosen. */
    internal fun permanentChoice(state: GameState, selected: List<EntityId>): ChoiceValue =
        if (selected.size == 1) {
            ChoiceValue.EntityChoice(selected.single(), state.objectRef(selected.single())?.generation)
        } else {
            ChoiceValue.EntitiesChoice(selected.associateWith { state.objectRef(it)?.generation ?: 0L })
        }

    /**
     * Read the player's answer to an [entersChoicePrompt] question into the [ChoiceSlot] it fills
     * and the value to record there, or `null` when the response doesn't fit the question. A chosen
     * creature is stamped with its current object generation from [state], so readers can tell the
     * chosen object from a later one the same card becomes (CR 400.7).
     */
    fun decodeEntersChoice(
        state: GameState,
        question: EntersWithChoiceOnBattlefieldContinuation,
        response: DecisionResponse,
    ): Pair<ChoiceSlot, ChoiceValue>? {
        fun <T> option(options: List<T>): T? = (response as? OptionChosenResponse)?.let { options.getOrNull(it.optionIndex) }
        return when (question.choiceType) {
            ChoiceType.COLOR -> (response as? ColorChosenResponse)
                ?.let { ChoiceSlot.COLOR to colorChoiceValue(it.color, it.colors) }
            ChoiceType.CREATURE_TYPE -> option(question.creatureTypes)
                ?.let { ChoiceSlot.CREATURE_TYPE to ChoiceValue.TextChoice(it) }
            ChoiceType.PLANESWALKER_TYPE -> option(question.planeswalkerTypes)
                ?.let { ChoiceSlot.PLANESWALKER_TYPE to ChoiceValue.TextChoice(it) }
            ChoiceType.CREATURE_ON_BATTLEFIELD -> (response as? CardsSelectedResponse)?.selectedCards
                ?.takeIf { it.isNotEmpty() }?.let { ChoiceSlot.CREATURE to permanentChoice(state, it) }
            ChoiceType.MODE -> option(question.modeOptionIds)
                ?.let { ChoiceSlot.MODE to (question.playerModes?.finish(it) ?: ChoiceValue.TextChoice(it)) }
            ChoiceType.BASIC_LAND_TYPE, ChoiceType.LAND_TYPE -> option(question.landTypes)
                ?.let { ChoiceSlot.LAND_TYPE to ChoiceValue.TextChoice(it) }
            ChoiceType.OPPONENT -> option(question.playerIds)
                ?.let { ChoiceSlot.OPPONENT to ChoiceValue.EntityChoice(it) }
            ChoiceType.PLAYER -> if (question.playerPairs.isEmpty()) {
                option(question.playerIds)?.let { ChoiceSlot.PLAYER to ChoiceValue.EntityChoice(it) }
            } else {
                option(question.playerPairs)?.let { ChoiceSlot.PLAYER to it.playerChoice() }
            }
            ChoiceType.CARD_NAME, ChoiceType.SECOND_CARD_NAME -> option(question.cardNames)
                ?.let { question.choiceType.cardNameSlot to ChoiceValue.TextChoice(it) }
            ChoiceType.NUMBER -> (response as? NumberChosenResponse)
                ?.let { ChoiceSlot.CHOSEN_NUMBER to ChoiceValue.NumberChoice(it.number) }
        }
    }

    /**
     * True when [response] declines an optional [ChoiceType.CREATURE_ON_BATTLEFIELD] choice — an
     * empty pick, which the decision only allows for "you may choose" ([EntersWithChoice.mayChooseNothing])
     * — or acknowledges a revealed-hands [ChoiceType.CARD_NAME] choice that had nothing to name
     * ([NOTHING_TO_NAME_OPTION]). The permanent then enters with nothing recorded.
     */
    fun isDeclinedEntersChoice(question: EntersWithChoiceOnBattlefieldContinuation, response: DecisionResponse): Boolean =
        when (question.choiceType) {
            ChoiceType.CREATURE_ON_BATTLEFIELD -> (response as? CardsSelectedResponse)?.selectedCards?.isEmpty() == true
            // A revealed-hands name choice with nothing to name only asked to acknowledge.
            ChoiceType.CARD_NAME, ChoiceType.SECOND_CARD_NAME -> question.cardNames.isEmpty() && (response as? OptionChosenResponse)?.optionIndex == 0
            else -> false
        }

    /**
     * An [EntersWithChoice] question, not yet asked: the decision to present, and the answer frame
     * that knows how to read the response ([decodeEntersChoice]). [state] and [events] carry the
     * reveal a [EntersWithChoice.lookAtOpponentHand] choice makes before it is asked.
     */
    class EntersChoicePrompt(
        val question: (String) -> PendingDecision,
        val answer: EntersWithChoiceOnBattlefieldContinuation,
        val state: GameState,
        val events: List<GameEvent> = emptyList(),
    )

    /** Registry-free: a [EntersWithChoice.permanentFilter] reads the board, never a printed script. */
    private val permanentChoiceEvaluator = PredicateEvaluator(cardRegistry = null)

    /**
     * The permanents a [ChoiceType.CREATURE_ON_BATTLEFIELD] choice may pick for [entityId] entering
     * under [controllerId]: its [EntersWithChoice.permanentFilter] (by default "another creature you
     * control") over the battlefield, from the controller's point of view, never the entering object
     * itself. Shared by the spell-resolution and on-battlefield prompts so both offer the same pool.
     */
    fun chosenPermanentCandidates(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        choice: EntersWithChoice,
    ): List<EntityId> {
        val projected = state.projectedState
        val filter = choice.permanentFilter
        return state.getBattlefield().filter { eid ->
            if (eid == entityId) return@filter false
            if (filter == null) {
                projected.getController(eid) == controllerId && projected.isCreature(eid)
            } else {
                permanentChoiceEvaluator.matches(
                    state, projected, eid, filter,
                    PredicateContext(controllerId = controllerId, sourceId = entityId)
                )
            }
        }
    }

    /** The prompt for a [ChoiceType.CREATURE_ON_BATTLEFIELD] choice, shared by both entry paths. */
    fun chosenPermanentPrompt(cardComponent: CardComponent, choice: EntersWithChoice): String {
        // A choice with a rider says what the pick is for (Deadpool: "… — exchange the text boxes
        // of this creature and the chosen creature").
        if (choice.anyNumber) return "Choose any number of ${choice.permanentFilter?.description ?: "permanents"}"
        val purpose = choice.then?.description?.replaceFirstChar { it.lowercase() }?.let { " — $it" } ?: ""
        return choosePermanentPhrase(cardComponent, choice) + purpose
    }

    private fun choosePermanentPhrase(cardComponent: CardComponent, choice: EntersWithChoice): String {
        val filter = choice.permanentFilter
        if (filter != null) {
            return (if (choice.mayChooseNothing) "You may choose " else "Choose ") +
                "${filter.indefiniteArticle} ${filter.singularPermanentDescription}"
        }
        // "Another" only reads right when the entering permanent is itself a creature (Dauntless
        // Bodyguard). The pool excludes the entering object either way, so an Equipment or
        // enchantment making this choice (Grifter's Blade) just says "a creature you control".
        return if (cardComponent.isCreature) "Choose another creature you control" else "Choose a creature you control"
    }

    /**
     * Who makes [choice] for a permanent entering under [controllerId]: the controller, or for an
     * [Player.AnOpponent] chooser ("an opponent of your choice", Tribute — CR 702.104a) the opponent
     * the controller picked, recorded under [ChoiceSlot.OPPONENT] ([recordedOpponent]). With a single
     * opponent there is nothing to pick. `null` means the controller must pick first, among
     * [GameState.getOpponents] — the [opponentOfYourChoiceQuestion] both entry paths ask. The
     * controller also picks whose hand to see before a [EntersWithChoice.lookAtOpponentHand] choice
     * of their own.
     */
    fun entersChoiceChooser(
        state: GameState,
        controllerId: EntityId,
        choice: EntersWithChoice,
        recordedOpponent: EntityId?,
    ): EntityId? {
        val opponentChooses = choice.chooser == Player.AnOpponent
        if (!opponentChooses && !choice.lookAtOpponentHand) return controllerId
        val opponents = state.getOpponents(controllerId)
        if (opponents.isEmpty()) return controllerId
        val opponent = recordedOpponent?.takeIf { it in opponents } ?: opponents.singleOrNull() ?: return null
        return if (opponentChooses) opponent else controllerId
    }

    /**
     * The controller's "choose an opponent" question that precedes [choice] in a
     * game with more than one opponent ([entersChoiceChooser] returned `null`). Its answer is read
     * like a [ChoiceType.OPPONENT] choice, into [ChoiceSlot.OPPONENT].
     */
    fun opponentOfYourChoiceQuestion(
        state: GameState,
        decisionId: String,
        controllerId: EntityId,
        opponentIds: List<EntityId>,
        choice: EntersWithChoice,
        context: DecisionContext,
    ): ChooseOptionDecision = ChooseOptionDecision(
        id = decisionId,
        playerId = controllerId,
        prompt = if (choice.chooser == Player.AnOpponent) {
            "Choose an opponent to make the choice for ${context.sourceName ?: "this permanent"}"
        } else "Choose an opponent whose hand to look at",
        context = context,
        options = playerNames(state, opponentIds),
    )

    private fun playerNames(state: GameState, playerIds: List<EntityId>): List<String> =
        playerIds.map { pid -> state.getEntity(pid)?.get<PlayerComponent>()?.name ?: "Player ${pid.value}" }

    /**
     * Build the question for one [EntersWithChoice] of [entityId] — shared by the post-entry pause
     * above and the pre-entry preparation of an effect-driven entry
     * ([com.wingedsheep.engine.handlers.effects.EffectEntryChoices]).
     *
     * @param recordedOpponent the opponent already picked to make an [Player.AnOpponent] choice
     *   (see [entersChoiceChooser]); read off the permanent by default, supplied by an effect-driven
     *   entry whose answers ride its context until it arrives.
     * @param choosable the board a [ChoiceType.CREATURE_ON_BATTLEFIELD] choice picks from.
     * @return `null` if the choice cannot be presented (see [pauseForEntersWithChoice]).
     */
    fun entersChoicePrompt(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        cardComponent: CardComponent,
        choice: EntersWithChoice,
        fromZone: Zone?,
        cardNameOptions: List<String> = emptyList(),
        syntheticRiot: Boolean = false,
        syntheticRiotRemaining: Int = 0,
        recordedOpponent: EntityId? = state.getEntity(entityId)?.chosenOpponent(),
        choosable: GameState = state,
    ): EntersChoicePrompt? {
        // Drawn on entry, not asked (see EntersWithReplacements.applyFromDefinition).
        if (choice.atRandom) return null
        val name = cardComponent.name
        val chooserId = entersChoiceChooser(state, controllerId, choice, recordedOpponent) ?: run {
            // "An opponent of your choice" with several opponents: the controller picks one first.
            val opponentIds = state.getOpponents(controllerId)
            val context = DecisionContext(sourceId = entityId, sourceName = name, phase = DecisionPhase.RESOLUTION)
            return EntersChoicePrompt(
                { id -> opponentOfYourChoiceQuestion(state, id, controllerId, opponentIds, choice, context) },
                EntersWithChoiceOnBattlefieldContinuation(
                    entityId = entityId,
                    controllerId = controllerId,
                    choiceType = ChoiceType.OPPONENT,
                    playerIds = opponentIds,
                    forChoice = choice.choiceType,
                    fromZone = fromZone,
                ),
                state,
            )
        }

        fun context() = DecisionContext(
            sourceId = entityId,
            sourceName = name,
            phase = DecisionPhase.RESOLUTION
        )

        fun pause(
            question: (String) -> PendingDecision,
            continuation: EntersWithChoiceOnBattlefieldContinuation,
        ) = EntersChoicePrompt(question, continuation, state)

        return when (choice.choiceType) {
            ChoiceType.COLOR -> {
                pause(
                    { id -> ChooseColorDecision(
                        id, chooserId, colorChoicePrompt(choice), context(),
                        availableColors = choice.choosableColors,
                        maxColors = choice.colorCount,
                        minColors = choice.colorCount
                    ) },
                    EntersWithChoiceOnBattlefieldContinuation(
                        entityId = entityId,
                        controllerId = controllerId,
                        choiceType = ChoiceType.COLOR,
                        fromZone = fromZone
                    )
                )
            }

            ChoiceType.CREATURE_TYPE -> {
                val options = choice.allowedCreatureTypes ?: Subtype.ALL_CREATURE_TYPES
                pause(
                    { id -> ChooseOptionDecision(
                        id = id,
                        playerId = chooserId,
                        prompt = "Choose a creature type",
                        context = context(),
                        options = options,
                        defaultSearch = ""
                    ) },
                    EntersWithChoiceOnBattlefieldContinuation(
                        entityId = entityId,
                        controllerId = controllerId,
                        choiceType = ChoiceType.CREATURE_TYPE,
                        creatureTypes = options,
                        fromZone = fromZone
                    )
                )
            }

            ChoiceType.PLANESWALKER_TYPE -> {
                val options = Subtype.ALL_PLANESWALKER_TYPES
                pause(
                    { id -> ChooseOptionDecision(
                        id = id,
                        playerId = chooserId,
                        prompt = "Choose a planeswalker type",
                        context = context(),
                        options = options,
                        defaultSearch = ""
                    ) },
                    EntersWithChoiceOnBattlefieldContinuation(
                        entityId = entityId,
                        controllerId = controllerId,
                        choiceType = ChoiceType.PLANESWALKER_TYPE,
                        planeswalkerTypes = options,
                        fromZone = fromZone
                    )
                )
            }

            ChoiceType.CREATURE_ON_BATTLEFIELD -> {
                val creatures = chosenPermanentCandidates(choosable, entityId, controllerId, choice)
                if (creatures.isEmpty()) return null
                pause(
                    { id -> SelectCardsDecision(
                        id = id,
                        playerId = controllerId,
                        prompt = chosenPermanentPrompt(cardComponent, choice),
                        context = context(),
                        options = creatures,
                        minSelections = if (choice.mayChooseNothing) 0 else 1,
                        maxSelections = if (choice.anyNumber) creatures.size else 1,
                        useTargetingUI = true
                    ) },
                    EntersWithChoiceOnBattlefieldContinuation(
                        entityId = entityId,
                        controllerId = controllerId,
                        choiceType = ChoiceType.CREATURE_ON_BATTLEFIELD,
                        fromZone = fromZone
                    )
                )
            }

            ChoiceType.MODE -> {
                if (choice.modeOptions.isEmpty()) return null
                val playerModes = EntryModeChoices.start(state, choice, context())
                pause(
                    { id -> playerModes?.question(state, id) ?: ChooseOptionDecision(
                        id = id,
                        playerId = chooserId,
                        prompt = "Choose for $name",
                        context = context(),
                        options = choice.modeOptions.map { it.label },
                        optionMetadata = choice.modeOptions.map {
                            OptionMetadata(id = it.id, description = it.description, iconKey = it.iconKey)
                        }
                    ) },
                    EntersWithChoiceOnBattlefieldContinuation(
                        entityId = entityId,
                        controllerId = controllerId,
                        choiceType = ChoiceType.MODE,
                        playerModes = playerModes,
                        modeOptionIds = choice.modeOptions.map { it.id },
                        fromZone = fromZone,
                        syntheticRiot = syntheticRiot,
                        syntheticRiotRemaining = syntheticRiotRemaining
                    )
                )
            }

            ChoiceType.BASIC_LAND_TYPE, ChoiceType.LAND_TYPE -> {
                val basic = choice.choiceType == ChoiceType.BASIC_LAND_TYPE
                val options = if (basic) Subtype.ALL_BASIC_LAND_TYPES.toList() else Subtype.ALL_LAND_TYPES.sorted()
                pause(
                    { id -> ChooseOptionDecision(
                        id = id,
                        playerId = chooserId,
                        prompt = if (basic) "Choose a basic land type" else "Choose a land type",
                        context = context(),
                        options = options,
                        defaultSearch = ""
                    ) },
                    EntersWithChoiceOnBattlefieldContinuation(
                        entityId = entityId,
                        controllerId = controllerId,
                        choiceType = choice.choiceType,
                        landTypes = options,
                        fromZone = fromZone
                    )
                )
            }

            ChoiceType.OPPONENT -> {
                val opponentIds = state.getOtherPlayers(chooserId)
                if (opponentIds.isEmpty()) return null
                val opponentNames = playerNames(state, opponentIds)
                pause(
                    { id -> ChooseOptionDecision(
                        id = id,
                        playerId = chooserId,
                        prompt = "Choose an opponent",
                        context = context(),
                        options = opponentNames
                    ) },
                    EntersWithChoiceOnBattlefieldContinuation(
                        entityId = entityId,
                        controllerId = controllerId,
                        choiceType = ChoiceType.OPPONENT,
                        playerIds = opponentIds,
                        fromZone = fromZone
                    )
                )
            }

            ChoiceType.PLAYER -> {
                val playerIds = state.activePlayers
                val pairs = if (choice.playerPair) playerPairs(playerIds) else emptyList()
                pause(
                    { id -> ChooseOptionDecision(
                        id = id,
                        playerId = chooserId,
                        prompt = if (choice.playerPair) "Choose two players" else "Choose a player",
                        context = context(),
                        options = if (pairs.isEmpty()) playerNames(state, playerIds)
                            else pairs.map { playerNames(state, it).joinToString(" and ") }
                    ) },
                    EntersWithChoiceOnBattlefieldContinuation(
                        entityId = entityId,
                        controllerId = controllerId,
                        choiceType = ChoiceType.PLAYER,
                        playerPairs = pairs,
                        playerIds = playerIds,
                        fromZone = fromZone
                    )
                )
            }

            ChoiceType.CARD_NAME, ChoiceType.SECOND_CARD_NAME -> {
                // The option list (land names, or every card name for a CardNamePool.ANY choice) is
                // supplied by the caller, which has the registry in scope. If empty, there is nothing
                // to name — complete entry normally.
                val options = cardNameOptions.sorted()
                val nothingToName = options.isEmpty() && revealedNothingToName(state, controllerId, choice)
                if (options.isEmpty() && !nothingToName) return null
                // "Look at an opponent's hand, then …" / "each opponent reveals their hand": reveal
                // before presenting the choice, so the chooser sees the cards while naming one.
                val (baseState, lookEvents) = revealForCardNameChoice(state, controllerId, choice, recordedOpponent)
                val prompt = if (nothingToName) nothingToNamePrompt(choice.cardNamePool) else choice.cardNamePool.prompt
                val question = { decisionId: String -> ChooseOptionDecision(
                    id = decisionId,
                    playerId = chooserId,
                    prompt = prompt,
                    context = context(),
                    options = if (nothingToName) listOf(NOTHING_TO_NAME_OPTION) else options
                ) }
                val continuation = EntersWithChoiceOnBattlefieldContinuation(
                    entityId = entityId,
                    controllerId = controllerId,
                    choiceType = choice.choiceType,
                    cardNames = options,
                    fromZone = fromZone
                )
                EntersChoicePrompt(question, continuation, baseState, lookEvents)
            }

            ChoiceType.NUMBER -> {
                // "As this enters, choose a number between [min] and [max]" for a permanent already
                // on the battlefield (token / blink). Stored under [ChoiceSlot.CHOSEN_NUMBER].
                pause(
                    { id -> ChooseNumberDecision(
                        id = id,
                        playerId = chooserId,
                        prompt = "Choose a number between ${choice.minValue} and ${choice.maxValue}",
                        context = context(),
                        minValue = choice.minValue,
                        maxValue = choice.maxValue
                    ) },
                    EntersWithChoiceOnBattlefieldContinuation(
                        entityId = entityId,
                        controllerId = controllerId,
                        choiceType = ChoiceType.NUMBER,
                        fromZone = fromZone
                    )
                )
            }
        }
    }
}
