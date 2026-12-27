package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.AdditionalTokenRider
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.TokenCreationReplacementContinuation
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.EntryControllerRedirects
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.ActiveReplacement
import com.wingedsheep.engine.replacement.ActiveReplacements
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.TokenReplacementOfferedThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.copiableDoubleFacedComponent
import com.wingedsheep.engine.handlers.effects.copy.CopyExceptionApplier
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalTokenScale
import com.wingedsheep.sdk.scripting.CreateAdditionalToken
import com.wingedsheep.sdk.scripting.MultiplyTokenCreation
import com.wingedsheep.sdk.scripting.EventPattern as SdkGameEvent
import com.wingedsheep.sdk.scripting.ReplaceTokenCreationWithCopy
import com.wingedsheep.sdk.scripting.ReplaceTokenCreationWithToken
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.references.Player

/** What [TokenCreationReplacementHelper.findTokenSubstitution] found for a token-creation event. */
sealed interface TokenSubstitutionLookup

/**
 * A [ReplaceTokenCreationWithToken] that applies to a token-creation event: the replacement in
 * force ([applied], kept so a chained re-check can skip it — CR 614.5) and the [token] it creates
 * instead.
 */
data class TokenSubstitution(val applied: ActiveReplacement, val token: Effect) : TokenSubstitutionLookup

/**
 * A [ReplaceTokenCreationWithToken] that applies but [asks its controller][ReplaceTokenCreationWithToken.asksForChoice]
 * which substitute to use (or, when optional, whether to use one) and hasn't been answered for
 * this event yet. The answer is recorded in the effect context's chosen values under [key]; the
 * creating effect then runs again from the top and reads it.
 */
data class TokenSubstitutionChoice(
    val applied: ActiveReplacement,
    val effect: ReplaceTokenCreationWithToken,
    val key: String
) : TokenSubstitutionLookup

/** What [TokenCreationReplacementHelper.redirectController] decided for a token-creation event. */
sealed interface TokenControllerRedirect {
    /** The player the tokens are created under — the would-be controller when nothing redirects. */
    data class Resolved(val controllerId: EntityId) : TokenControllerRedirect

    /** A player has to pick which redirect applies first; [result] is the paused effect. */
    data class Ask(val result: EffectResult) : TokenControllerRedirect
}

/**
 * The parts of a token-creating instruction that aren't the tokens' characteristics — "tapped",
 * "attacking", "exile/sacrifice them at the beginning of the next end step". A token substitution
 * replaces the characteristics only; these still apply to the substitutes (the rulings on
 * Draconic Visitor, Fisher's Talent and Jinnie Fay, Jetmir's Second).
 */
data class TokenRiders(
    val tapped: Boolean = false,
    val attacking: Boolean = false,
    val attackDefender: com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender =
        com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender.JOIN_SOURCE,
    /** "Attacking that player" — see [CreateTokenEffect.attackedPlayer]. */
    val attackedPlayer: com.wingedsheep.sdk.scripting.targets.EffectTarget? = null,
    val exileAtStep: com.wingedsheep.sdk.core.Step? = null,
    val sacrificeAtStep: com.wingedsheep.sdk.core.Step? = null,
    /** "Tokens created with this creature" provenance (Tetravus). */
    val stampCreator: Boolean = false,
    /** "Create a token with a +1/+1 counter on it." */
    val initialCounters: Map<com.wingedsheep.sdk.core.CounterType, Int> = emptyMap()
) {
    companion object {
        fun of(effect: CreateTokenEffect) = TokenRiders(
            effect.tapped, effect.attacking, effect.attackDefender, effect.attackedPlayer, effect.exileAtStep,
            effect.sacrificeAtStep, effect.stampCreator, effect.initialCounters
        )
    }
}

/**
 * Checks for token creation replacement effects (e.g., Mirrormind Crown)
 * before tokens are created. If a replacement applies, returns a paused
 * EffectResult with a yes/no decision; otherwise returns null.
 */

object TokenCreationReplacementHelper {

    /**
     * "Whose tokens" test: whether the player the tokens are being created under is the one the
     * event's [Player] names, relative to the replacement's own controller — `You` matches when
     * that's the replacement's controller, `EachOpponent` when it's an opponent of theirs, `Any`
     * always. No token entity exists yet, so this is read off the player alone. Shared by the count
     * and additional-token read paths so a printed ability and a durational grant are dispatched
     * identically.
     */
    private fun controllerMatches(
        player: Player,
        state: GameState,
        sourceControllerId: EntityId,
        tokenControllerId: EntityId,
        predicateEvaluator: PredicateEvaluator
    ): Boolean = predicateEvaluator.matchesPlayer(
        state, state.projectedState, player, tokenControllerId, PredicateContext(controllerId = sourceControllerId)
    )

    /**
     * The [MultiplyTokenCreation]s ("twice that many of those tokens are created instead" — Anointed
     * Procession; "three times that many" creature tokens — Ojer Taq) that apply to tokens with
     * [kind]'s characteristics created under [tokenControllerId]. Printed abilities and durational
     * grants (Kaya, Geist Hunter) both count, and one of each stacks ([ActiveReplacements]).
     *
     * [board] is the board the creation event happens to ([TokenEntryGroups.boardBefore]): a
     * replacement created by the event itself doesn't change its count (CR 614.4).
     */
    fun multipliersOf(
        board: GameState,
        tokenControllerId: EntityId,
        kind: CardComponent,
        predicateEvaluator: PredicateEvaluator,
    ): List<ActiveReplacement> {
        val inForce = ActiveReplacements.all(board) { it is MultiplyTokenCreation }.filter {
            val event = it.effect.appliesTo as? SdkGameEvent.TokenCreationEvent
            event != null && controllerMatches(event.controller, board, it.controllerId, tokenControllerId, predicateEvaluator)
        }
        if (inForce.all { it.tokenFilter() == null }) return inForce
        val (probeId, probeState) = withProspective(board, kind, tokenControllerId)
        return inForce.filter {
            val filter = it.tokenFilter()
            filter == null || predicateEvaluator.matches(
                probeState, board.projectedState, probeId, filter,
                PredicateContext(controllerId = tokenControllerId, sourceId = it.sourceId)
            )
        }
    }

    /**
     * How many tokens with [kind]'s characteristics are created instead of [baseCount]: every one of
     * [multipliersOf] them applies, except those in [alreadyApplied] — each gets one opportunity to
     * affect an event and the events that replace it (CR 614.5), so tokens created *instead* are
     * multiplied only by the ones that didn't apply to what they replace (CR 616.2).
     *
     * Multiplying each instruction of a "for each …" loop multiplies the whole event.
     */
    fun applyCountReplacements(
        board: GameState,
        tokenControllerId: EntityId,
        baseCount: Int,
        kind: CardComponent,
        predicateEvaluator: PredicateEvaluator,
        alreadyApplied: Set<ActiveReplacement> = emptySet(),
    ): Int = if (baseCount <= 0) baseCount
    else multiply(baseCount, multipliersOf(board, tokenControllerId, kind, predicateEvaluator).filter { it !in alreadyApplied })

    /**
     * Saturating: a stack of doublers multiplies geometrically, which would overflow to a negative
     * count. The structural cap on tokens created comes later (GameLimits.cappedTokenCount).
     */
    fun multiply(count: Int, multipliers: List<ActiveReplacement>): Int = multipliers.fold(count) { total, active ->
        com.wingedsheep.engine.core.GameLimits.mulClamped(total, (active.effect as MultiplyTokenCreation).factor)
    }

    private fun ActiveReplacement.tokenFilter() = (effect.appliesTo as? SdkGameEvent.TokenCreationEvent)?.tokenFilter

    /**
     * [state] with an entity that isn't on the battlefield holding the characteristics a token would
     * be created with, for a filter to be matched against before the token exists.
     */
    private fun withProspective(state: GameState, kind: CardComponent, controllerId: EntityId): Pair<EntityId, GameState> {
        val (probeId, withProbe) = state.newEntity()
        return probeId to withProbe.withEntity(
            probeId, ComponentContainer.of(kind.copy(ownerId = controllerId), TokenComponent, ControllerComponent(controllerId))
        )
    }

    /**
     * The [CreateAdditionalToken]s in force on [board], the game before a creation event (CR 614.4),
     * each with the players whose creations it applies to. Whose tokens they modify and the extra
     * gates (CR 614) are settled here: a gate is evaluated with the *creating* player as the
     * controller — the player the event happens to, matching `ReplacementEffect.restrictions` — and
     * with the rider's own permanent as the source, so a source-relative gate resolves. That is what
     * puts Case of the Pilfered Proof's Clue rider behind its solved designation (CR 702.169b).
     */
    fun additionalTokenRiders(board: GameState, predicateEvaluator: PredicateEvaluator): List<AdditionalTokenRider> =
        ActiveReplacements.all(board) { it is CreateAdditionalToken }.mapNotNull { active ->
            val effect = active.effect as CreateAdditionalToken
            val event = effect.appliesTo as? SdkGameEvent.TokenCreationEvent ?: return@mapNotNull null
            val creators = board.turnOrder.filterTo(LinkedHashSet()) { creator ->
                controllerMatches(event.controller, board, active.controllerId, creator, predicateEvaluator) &&
                    effect.restrictions.all {
                        predicateEvaluator.conditions.evaluate(board, it, EffectContext(active.sourceId, creator))
                    }
            }
            if (creators.isEmpty()) null else AdditionalTokenRider(active.sourceId, effect, creators)
        }

    /**
     * Apply [CreateAdditionalToken] replacement effects to the tokens one player created in one
     * event. Models Worldwalker Helm ("instead create those tokens plus an additional Map
     * token"), Chatterfang ("those tokens plus that many 1/1 green Squirrel creature tokens") and
     * Academy Manufactor ("instead create one of each").
     *
     * Called by [TokenCreationEvent] once every token of the event exists. Every one of [riders]
     * ([additionalTokenRiders]) for this player whose `tokenFilter` (if any) matches at least one
     * token of the batch adds its tokens: once per event, or once per matching token under
     * [AdditionalTokenScale.PER_MATCHING_TOKEN].
     *
     * Each replacement modifies the event once (CR 614.5), and the next one applies to the
     * event as modified — so the batch grows source by source. The entries one source carries are
     * a single ability: they all judge the batch as it stood before that source applied, so
     * Academy Manufactor's six entries never feed each other, while a second Manufactor sees the
     * first one's Clues, Foods and Treasures (the ruling: two Manufactors make three of each). No
     * source re-judges its own additions, so nothing loops.
     *
     * CR 616.1 lets the affected player order the replacements; we apply them in the order that
     * yields the most tokens — fixed-count riders before "that many" riders; unfiltered fixed-count
     * riders before filtered ones (Peregrin Took's Food can earn Worldwalker Helm's Map), and filtered
     * "that many" riders before unfiltered ones — so Chatterfang counts Quina's Frog and Manufactor's
     * whole set.
     *
     * The same order puts a "twice that many" or "three times that many creature tokens" that names
     * the added tokens after the rider: one more and then twice as many is (1 + 1) × 2. Those
     * multipliers have already multiplied the tokens created, so what they do to the added ones is
     * multiplied in here — for a "that many" rider only per matching token they didn't apply to, as
     * the others are counted multiplied. One that names just the original tokens comes before it.
     *
     * [board] is the game before the creation event ([TokenEntryGroups.boardBefore]), which decides
     * how the additional tokens enter.
     *
     * @return the updated state plus the created additional-token events (empty if none applied).
     */
    fun applyAdditionalTokenReplacements(
        state: GameState,
        tokenControllerId: EntityId,
        createdTokenIds: List<EntityId>,
        originalTapped: Boolean,
        riders: List<AdditionalTokenRider>,
        cardRegistry: CardRegistry,
        staticAbilityHandler: StaticAbilityHandler?,
        predicateEvaluator: PredicateEvaluator,
        board: GameState,
    ): Pair<GameState, List<com.wingedsheep.engine.core.GameEvent>> {
        val bySource = riders.filter { tokenControllerId in it.creators }.groupBy { it.sourceId }.values.sortedWith(
            compareBy(
                { group -> group.perMatching() },
                // An unfiltered fixed-count rider always fires, so it goes first and can only enable
                // filtered ones; an unfiltered "that many" rider counts everything, so it goes last.
                { group -> group.unfiltered() == group.perMatching() }
            )
        )

        var newState = state
        val events = mutableListOf<com.wingedsheep.engine.core.GameEvent>()
        val batch = createdTokenIds.toMutableList()

        for (group in bySource) {
            // The batch as this source sees it — its own additions don't feed its other entries.
            val judged = batch.toList()
            val judgedState = newState
            for (rider in group) {
                val effect = rider.effect
                // The tokens of the batch that match the event's token filter (e.g. "artifact
                // tokens", "a Clue"). A null filter means "any token". Matched against the tokens
                // as they now stand on the battlefield.
                val filter = effect.tokenFilter()
                val matching = if (filter == null) {
                    judged
                } else {
                    judged.filter { tokenId ->
                        predicateEvaluator.matches(
                            judgedState, judgedState.projectedState, tokenId, filter,
                            PredicateContext(controllerId = tokenControllerId)
                        )
                    }
                }
                if (matching.isEmpty()) continue

                val cardDef = cardRegistry.getCard(effect.additionalTokenType) ?: continue
                val tapped = effect.inheritTapped && originalTapped

                val tokenComponent = CardComponent(
                    cardDefinitionId = effect.additionalTokenType,
                    name = effect.additionalTokenType,
                    manaCost = cardDef.manaCost,
                    typeLine = cardDef.typeLine,
                    oracleText = cardDef.oracleText,
                    baseStats = cardDef.creatureStats,
                    baseKeywords = cardDef.keywords,
                    // The definition's mana cost is the token's (CR 202.1b — none unless defined);
                    // a colored token without one has its color in its color indicator (CR 204),
                    // stored as colorIdentityOverride.
                    colors = cardDef.colorIdentityOverride ?: cardDef.colors,
                    ownerId = tokenControllerId,
                    imageUri = cardDef.metadata.imageUri
                )
                val multipliers = multipliersOf(board, tokenControllerId, tokenComponent, predicateEvaluator)
                val addCount = when (effect.scale) {
                    AdditionalTokenScale.PER_EVENT -> multiply(effect.additionalTokenCount, multipliers)
                    AdditionalTokenScale.PER_MATCHING_TOKEN -> matching.fold(0) { total, counted ->
                        // A multiplier that applied to the counted token already multiplied the count.
                        val others = multipliers.filterNot { multiplier ->
                            val named = multiplier.tokenFilter()
                            named == null || predicateEvaluator.matches(
                                judgedState, judgedState.projectedState, counted, named,
                                PredicateContext(controllerId = tokenControllerId, sourceId = multiplier.sourceId)
                            )
                        }
                        com.wingedsheep.engine.core.GameLimits
                            .addClamped(total, multiply(effect.additionalTokenCount, others))
                    }
                }
                repeat(
                    com.wingedsheep.engine.core.GameLimits.cappedTokenCount(addCount, "additional tokens")
                ) {
                    val (tokenId, stateWithId) = newState.newEntity()
                    newState = stateWithId

                    var tokenContainer = ComponentContainer.of(
                        tokenComponent,
                        TokenComponent,
                        ControllerComponent(tokenControllerId),
                        SummoningSicknessComponent,
                        EnteredThisTurnComponent
                    )
                    if (tapped) tokenContainer = tokenContainer.with(TappedComponent)
                    if (staticAbilityHandler != null) {
                        tokenContainer = staticAbilityHandler.addContinuousEffectComponent(tokenContainer, cardDef)
                        tokenContainer = staticAbilityHandler.addReplacementEffectComponent(tokenContainer, cardDef)
                    }

                    newState = newState.withEntity(tokenId, tokenContainer)
                    newState = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.applyBeforeEntry(newState, tokenId, cardRegistry, predicateEvaluator, board)
                    // A battlefield-entry replacement sends it elsewhere instead (Hallowed Moonlight).
                    val diverted = TokenEntryRedirect.divert(newState, tokenId, board, predicateEvaluator, cardRegistry)
                    if (diverted != null) {
                        newState = diverted.state
                        events.add(diverted.event)
                        // Still part of the would-be creation the next rider judges (CR 701.7b).
                        batch += tokenId
                        return@repeat
                    }
                    newState = com.wingedsheep.engine.handlers.effects.BattlefieldEntry
                        .place(newState, tokenControllerId, tokenId)
                    // Honor global "[filter] enter tapped" replacements on the added token too.
                    newState = com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
                        .applyCreatedTokenEntryTap(
                            newState, tokenId, tokenControllerId, beforeEntry = board, definedTapped = tapped,
                            predicateEvaluator = predicateEvaluator
                        )

                    events.add(
                        ZoneChangeEvent(
                            entityId = tokenId,
                            entityName = effect.additionalTokenType,
                            fromZone = null,
                            toZone = Zone.BATTLEFIELD,
                            ownerId = tokenControllerId,
                            oldObject = null,
                            newObject = newState.objectRef(tokenId)
                        )
                    )
                    batch += tokenId
                }
            }
        }

        return newState to events
    }

    /**
     * The player tokens with [prospective]'s characteristics are actually created under, after
     * [com.wingedsheep.sdk.scripting.RedirectEntryController]s ("each token that would be created
     * under an opponent's control is created under your control instead" — Crafty Cutpurse; "if a
     * creature would enter under an opponent's control, it enters under your control instead" —
     * Gather Specimens). A token's creation is its entry. Every token-creating executor calls this
     * where it resolves the player it creates for, *before* any other token replacement, so
     * doublers, additional tokens, substitutions and attached-copy offers all judge the event under
     * the new controller (the Cutpurse ruling: it applies before anything that modifies how the
     * token enters).
     *
     * Which redirects apply is [EntryControllerRedirects]' call; the redirect's filter is matched
     * against a throwaway probe of the would-be token. When several apply, the would-be controller
     * chooses one (CR 616.1); the new would-be controller then chooses among the rest, each
     * applying at most once (CR 614.5) — so in two-player both players' redirects bring the tokens
     * back to their original controller. A choice is only asked when the answer can change the
     * final controller (every order is explored up front); otherwise the first applicable redirect
     * applies silently. The answer is a `ChooseOptionDecision` resumed by
     * [com.wingedsheep.engine.core.TokenSubstitutionChoiceContinuation], which re-runs [rootEffect]
     * from the top with the answer recorded — nothing has been created yet. [pauseState] is the
     * state that question pauses on (a caller that already drew randomness passes the state before).
     */
    fun redirectController(
        state: GameState,
        wouldBeControllerId: EntityId,
        prospective: CardComponent,
        context: EffectContext,
        rootEffect: Effect,
        predicateEvaluator: PredicateEvaluator,
        pauseState: GameState = state,
    ): TokenControllerRedirect {
        val board = TokenEntryGroups.boardBefore(state, context)
        val candidates = EntryControllerRedirects.candidates(board)
        if (candidates.isEmpty()) return TokenControllerRedirect.Resolved(wouldBeControllerId)

        val probe by lazy(LazyThreadSafetyMode.NONE) {
            EntryControllerRedirects.tokenEntrant(board, prospective, wouldBeControllerId)
        }
        val entrant = { probe }
        var current = wouldBeControllerId
        var remaining = candidates
        var step = 0
        while (remaining.isNotEmpty()) {
            val applicable = remaining.filter {
                EntryControllerRedirects.applies(board, it, current, entrant, predicateEvaluator)
            }
            if (applicable.isEmpty()) break
            val pick = if (applicable.size == 1 ||
                EntryControllerRedirects.reachableControllers(board, current, remaining, entrant, predicateEvaluator).size == 1
            ) {
                applicable.first()
            } else {
                val key = "$REDIRECT_CHOICE_PREFIX${wouldBeControllerId.value}:${prospective.cardDefinitionId}:$step"
                context.pipeline.chosenValues[key]?.toIntOrNull()?.let(applicable::getOrNull)
                    ?: return TokenControllerRedirect.Ask(
                        askForRedirect(pauseState, current, applicable, key, rootEffect, context)
                    )
            }
            current = pick.controllerId
            remaining = remaining - pick
            step++
        }
        return TokenControllerRedirect.Resolved(current)
    }

    private fun askForRedirect(
        state: GameState,
        chooserId: EntityId,
        applicable: List<ActiveReplacement>,
        key: String,
        rootEffect: Effect,
        context: EffectContext
    ): EffectResult {
        fun playerName(id: EntityId) =
            state.getEntity(id)?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name ?: "that player"
        val options = applicable.map { active ->
            val sourceName = state.getEntity(active.sourceId)?.get<CardComponent>()?.name ?: "Redirect"
            "$sourceName: create the tokens under ${playerName(active.controllerId)}'s control"
        }
        val decision = { decisionId: String ->
            com.wingedsheep.engine.core.ChooseOptionDecision(
                id = decisionId,
                playerId = chooserId,
                prompt = "Choose which effect puts the tokens under another player's control",
                context = DecisionContext(
                    sourceId = context.sourceId,
                    sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
                    phase = DecisionPhase.RESOLUTION
                ),
                options = options,
                optionCardIds = applicable.withIndex()
                    .associate { (index, active) -> index to listOf(active.sourceId) }
            )
        }
        val continuation = com.wingedsheep.engine.core.TokenSubstitutionChoiceContinuation(
            originalEffect = rootEffect,
            effectContext = context,
            choiceKey = key,
            substituteCount = applicable.size
        )
        return EffectResult.from(state.suspendForDecision(decision, continuation, emptyList()))
    }

    private const val REDIRECT_CHOICE_PREFIX = "__tokenControllerRedirect:"

    /**
     * Find a [ReplaceTokenCreationWithToken] ("if one or more artifact tokens would be created under
     * your control, that many 5/5 red Dragon creature tokens with flying are created instead" —
     * Draconic Visitor) that applies to tokens with [prospectiveCard]'s characteristics being
     * created under [tokenControllerId], and return the substitute token spec.
     *
     * The tokens don't exist yet, so the event's `tokenFilter` is evaluated against a scratch
     * entity carrying the would-be token's [CardComponent] (plus [TokenComponent] and its
     * controller) in a throwaway copy of [state]. The probe isn't on the battlefield, so the
     * predicate evaluator reads its base characteristics — exactly the characteristics the token
     * would be created with.
     *
     * Printed and granted replacements are both consulted ([ActiveReplacements]). The first match
     * wins. The substitute tokens are themselves checked again (CR 616.2: a replacement can become
     * applicable to the event another replacement modified) — Fisher's Talent turns a Fish into a
     * Shark, and its level-3 ability then turns that Shark into an Octopus — but every substitution
     * in [alreadyApplied] is skipped, because a replacement gets only one opportunity to affect an
     * event and the events that replace it (CR 614.5). That is what keeps a substitute that matches
     * its own filter (a second Draconic Visitor's Dragons) from looping.
     *
     * [state] is the board the creation event happens to ([TokenEntryGroups.boardBefore]).
     *
     * @return the matching substitution, or null when nothing (not already applied) applies.
     */
    fun findTokenSubstitution(
        state: GameState,
        tokenControllerId: EntityId,
        prospectiveCard: CardComponent,
        predicateEvaluator: PredicateEvaluator,
        conditionEvaluator: ConditionEvaluator = predicateEvaluator.conditions,
        alreadyApplied: Set<ActiveReplacement> = emptySet(),
        choices: Map<String, String> = emptyMap()
    ): TokenSubstitutionLookup? {
        val candidates = ActiveReplacements.all(state) { it is ReplaceTokenCreationWithToken }.filter { it !in alreadyApplied }
        if (candidates.isEmpty()) return null

        val (probeId, probeState) = withProspective(state, prospectiveCard, tokenControllerId)

        for (active in candidates) {
            val effect = active.effect as ReplaceTokenCreationWithToken
            val event = effect.appliesTo as? SdkGameEvent.TokenCreationEvent ?: continue
            if (!controllerMatches(event.controller, state, active.controllerId, tokenControllerId, predicateEvaluator = predicateEvaluator)) continue
            val filter = event.tokenFilter
            if (filter != null && !predicateEvaluator.matches(
                    probeState, state.projectedState, probeId, filter,
                    PredicateContext(controllerId = tokenControllerId, sourceId = active.sourceId)
                )
            ) continue
            if (effect.restrictions.isNotEmpty()) {
                val restrictionContext = EffectContext(sourceId = active.sourceId, controllerId = tokenControllerId)
                if (!effect.restrictions.all { conditionEvaluator.evaluate(state, it, restrictionContext) }) continue
            }
            if (!effect.asksForChoice) {
                val token = effect.tokens.single()
                return TokenSubstitution(active, token)
            }
            val key = substitutionChoiceKey(state, active, tokenControllerId)
            val answer = choices[key] ?: return TokenSubstitutionChoice(active, effect, key)
            val token = answer.toIntOrNull()?.let { effect.tokens.getOrNull(it) }
                ?: continue // declined: this replacement doesn't apply to the event
            return TokenSubstitution(active, token)
        }
        return null
    }

    /**
     * Names one [ReplaceTokenCreationWithToken]'s answer for one token controller's creation event
     * in the effect context's chosen values. Built from the source and the replacement's position
     * among that source's replacements, so it survives a paused game being serialized (an effect's
     * hash would not).
     */
    private fun substitutionChoiceKey(state: GameState, active: ActiveReplacement, tokenControllerId: EntityId): String {
        val position = ActiveReplacements.all(state)
            .filter { it.sourceId == active.sourceId && it.granted == active.granted }
            .indexOf(active)
        return "$SUBSTITUTION_CHOICE_PREFIX${active.sourceId.value}:${if (active.granted) "g" else "p"}$position:${tokenControllerId.value}"
    }

    private const val SUBSTITUTION_CHOICE_PREFIX = "__tokenSubstitution:"

    /** Records an accepted attached-copy offer across a token-substitution question's re-run. */
    internal const val CHOSEN_MODEL = "__chosenCopyModel"
    private const val ATTACHED_COPY_ACCEPTED = "__attachedCopyAccepted"

    /** The answer recorded for a declined optional substitution. */
    const val SUBSTITUTION_DECLINED = "declined"

    /**
     * Pause [originalEffect] to ask the controller of [choice]'s replacement which substitute
     * tokens to create instead of [tokenCount] tokens (and, when it's optional, whether to). On the
     * answer, [originalEffect] runs again from the top with the answer in its context — nothing has
     * been created yet, so the re-run sees the same event and applies the chosen substitute.
     */
    fun askForSubstitution(
        state: GameState,
        choice: TokenSubstitutionChoice,
        originalEffect: Effect,
        context: EffectContext,
        tokenCount: Int
    ): EffectResult {
        val sourceName = state.getEntity(choice.applied.sourceId)?.get<CardComponent>()?.name ?: "Replacement"
        val substitutes = choice.effect.tokens
        val options = substitutes.map { token ->
            "Create $tokenCount ${ReplaceTokenCreationWithToken.tokenNounPhrase(token).let {
                if (tokenCount == 1) it.removeSuffix("s") else it
            }}"
        } + if (choice.effect.optional) listOf("Create the original tokens") else emptyList()
        val decision = { decisionId: String ->
            com.wingedsheep.engine.core.ChooseOptionDecision(
                id = decisionId,
                playerId = choice.applied.controllerId,
                prompt = if (choice.effect.optional) "Use $sourceName to replace the tokens?"
                else "$sourceName: choose the tokens to create instead",
                context = DecisionContext(
                    sourceId = choice.applied.sourceId,
                    sourceName = sourceName,
                    phase = DecisionPhase.RESOLUTION
                ),
                options = options
            )
        }
        val continuation = com.wingedsheep.engine.core.TokenSubstitutionChoiceContinuation(
            originalEffect = originalEffect,
            effectContext = context,
            choiceKey = choice.key,
            substituteCount = substitutes.size
        )
        return EffectResult.from(state.suspendForDecision(decision, continuation, emptyList()))
    }

    /**
     * The token-substitution gate for the token paths that don't build [CreateTokenEffect] tokens
     * themselves — token copies of the source, of a chosen permanent or of the equipped creature,
     * Aura tokens such as Roles, and tokens minted from a bare card definition. "If one or more
     * tokens would be created under your control, that many … are created instead" (Holo-Engineer)
     * replaces *every* token-creation event, whatever the instruction that creates them.
     *
     * Looks up a [ReplaceTokenCreationWithToken] that applies to [count] tokens with [prospective]'s
     * characteristics under [tokenControllerId]. When one applies, creates the substitutes through
     * the one creature-token path ([CreateTokenExecutor.createSubstituteTokens]) — or pauses to ask
     * its controller ([askForSubstitution]), after which [rootEffect] runs again from the top with
     * the answer in [context] — and returns that result. Returns null when nothing applies, so the
     * caller creates its own tokens. [pauseState] is the state that question pauses on — the
     * re-run starts from it (a caller that already drew randomness passes the state before the draw).
     */
    fun substituteIfReplaced(
        state: GameState,
        prospective: CardComponent,
        tokenControllerId: EntityId,
        count: Int,
        context: EffectContext,
        rootEffect: Effect,
        predicateEvaluator: PredicateEvaluator,
        staticAbilityHandler: StaticAbilityHandler?,
        cardRegistry: CardRegistry?,
        riders: TokenRiders = TokenRiders(),
        pauseState: GameState = state,
        alreadyApplied: Set<ActiveReplacement> = emptySet(),
    ): EffectResult? {
        if (count <= 0) return null
        if (ATTACHED_COPY_ACCEPTED !in context.pipeline.chosenValues && !TokenCreationBatch.active(context)) {
            val multiplied = multipliersOf(
                TokenEntryGroups.boardBefore(state, context), tokenControllerId, prospective, predicateEvaluator
            ).toSet()
            checkReplacement(pauseState, rootEffect, context, count, tokenControllerId, multiplied, cardRegistry,
                staticAbilityHandler, predicateEvaluator)?.let { return it }
        }
        val lookup = findTokenSubstitution(
            TokenEntryGroups.boardBefore(state, context), tokenControllerId, prospective,
            predicateEvaluator = predicateEvaluator,
            alreadyApplied = alreadyApplied,
            choices = context.pipeline.chosenValues,
        ) ?: return null
        val tokenCount = com.wingedsheep.engine.core.GameLimits.cappedTokenCount(count, "substituted tokens")
        return when (lookup) {
            // The substitutes replace the accepted attached copies; they mustn't become them again.
            is TokenSubstitution ->
                CreateTokenExecutor(predicateEvaluator.conditions.amounts, staticAbilityHandler, cardRegistry)
                    .createSubstituteTokens(
                        state, lookup, prospective,
                        context.copy(pipeline = context.pipeline.copy(
                            chosenValues = context.pipeline.chosenValues - ATTACHED_COPY_ACCEPTED
                        )),
                        tokenCount, tokenControllerId, riders, rootEffect, alreadyApplied
                    )
            is TokenSubstitutionChoice -> askForSubstitution(pauseState, lookup, rootEffect, context, tokenCount)
        }
    }

    /**
     * Check if any permanent controlled by the token creator has a
     * ReplaceTokenCreationWithCopy replacement effect that applies
     * (e.g., Mirrormind Crown, Moonlit Meditation).
     *
     * @param tokenCount how many tokens would be created, after the [multipliersOf] them
     * @param multiplied those multipliers; the copies are multiplied by any others that apply to them
     * @return A paused EffectResult if a replacement decision is needed, or null
     */
    fun checkReplacement(
        state: GameState,
        effect: Effect,
        context: EffectContext,
        tokenCount: Int,
        tokenControllerId: EntityId,
        multiplied: Set<ActiveReplacement>,
        cardRegistry: CardRegistry? = null,
        staticAbilityHandler: StaticAbilityHandler? = null,
        predicateEvaluator: PredicateEvaluator
    ): EffectResult? {
        if (tokenCount <= 0) return null

        val controllerId = tokenControllerId

        // Re-run after a token-substitution question about copies an accepted offer was making:
        // the offer was already taken (and marked used), so make those copies again.
        context.pipeline.chosenValues[ATTACHED_COPY_ACCEPTED]?.let { attachedId ->
            return createAttachedPermanentCopies(
                state, EntityId(attachedId), controllerId, tokenCount, multiplied, cardRegistry, staticAbilityHandler,
                predicateEvaluator = predicateEvaluator, rootEffect = effect, context = context
            )
        }

        val board = TokenEntryGroups.boardBefore(state, context)
        for (entityId in board.getBattlefield()) {
            val container = board.getEntity(entityId) ?: continue
            if (board.projectedState.getController(entityId) != controllerId) continue

            val replacementComponent = board.activeReplacementSource(entityId) ?: continue

            for (re in replacementComponent.replacementEffects) {
                if (re !is ReplaceTokenCreationWithCopy) continue

                // Check once-per-turn
                if (re.oncePerTurn && container.has<TokenReplacementOfferedThisTurnComponent>()) continue

                val source = EffectContext(entityId, controllerId)
                if (re.restrictions.any { !predicateEvaluator.conditions.evaluate(board, it, source) }) continue

                val chooseCopy = re.chooseCopy
                if (chooseCopy != null) {
                    val projected = board.projectedState
                    val filterContext = PredicateContext(controllerId = controllerId, sourceId = entityId)
                    val options = board.getBattlefield().filter {
                        predicateEvaluator.matches(board, projected, it, chooseCopy, filterContext)
                    }
                    if (options.isEmpty()) continue
                    val name = container.get<CardComponent>()?.name ?: "Replacement"
                    val decision = { id: String -> com.wingedsheep.engine.core.SelectCardsDecision(
                        id = id, playerId = controllerId,
                        prompt = "Choose a permanent to copy instead of creating the original tokens" +
                            if (re.optional) ", or choose none" else "",
                        context = DecisionContext(sourceId = entityId, sourceName = name, phase = DecisionPhase.RESOLUTION),
                        options = options, minSelections = if (re.optional) 0 else 1, maxSelections = 1,
                        useTargetingUI = true,
                    ) }
                    val continuation = TokenCreationReplacementContinuation(
                        entityId, null, effect, tokenCount, context, controllerId, multiplied,
                    )
                    val offered = TokenEntryGroups.updateBefore(state, context, entityId) { it.with(TokenReplacementOfferedThisTurnComponent) }
                    return EffectResult.from(offered.suspendForDecision(decision, continuation, emptyList()))
                }

                // Check the source is attached to something (Aura/Equipment that fell off
                // or never attached can't fire). Attachment-type validation is enforced at
                // cast/attach time by auraTarget / equipmentTarget — no re-check here.
                val attachedTo = container.get<AttachedToComponent>() ?: continue
                val attachedContainer = board.getEntity(attachedTo.targetId) ?: continue
                val attachedCard = attachedContainer.copiableCardComponent() ?: continue

                val cardName = container.get<CardComponent>()?.name ?: "Source"

                // Mark as offered this turn (prevents re-offering on decline)
                var newState = TokenEntryGroups.updateBefore(state, context, entityId) { it.with(TokenReplacementOfferedThisTurnComponent) }

                if (re.optional) {
                    val copyName = attachedCard.name.ifBlank { "the face-down creature" }
                    val copies = applyCountReplacements(
                        board, controllerId, tokenCount, attachedCard, predicateEvaluator, alreadyApplied = multiplied
                    )
                    val prompt = "Use $cardName? Create ${if (copies == 1) "a token that's a copy" else "$copies tokens that are copies"} of $copyName instead?"

                    val decision = { decisionId: String -> YesNoDecision(
                        id = decisionId,
                        playerId = controllerId,
                        prompt = prompt,
                        context = DecisionContext(
                            sourceId = entityId,
                            sourceName = cardName,
                            phase = DecisionPhase.RESOLUTION
                        )
                    ) }

                    val continuation = TokenCreationReplacementContinuation(
                        sourceId = entityId,
                        attachedPermanentId = attachedTo.targetId,
                        originalEffect = effect,
                        tokenCount = tokenCount,
                        effectContext = context,
                        tokenControllerId = controllerId,
                        multiplied = multiplied
                    )

                    return EffectResult.from(newState.suspendForDecision(decision, continuation, emptyList()))
                } else {
                    // Mandatory replacement — create copies directly
                    return createAttachedPermanentCopies(
                        newState, attachedTo.targetId, controllerId, tokenCount,
                        multiplied, cardRegistry, staticAbilityHandler,
                        predicateEvaluator = predicateEvaluator, rootEffect = effect, context = context
                    )
                }
            }
        }
        return null
    }

    /**
     * Create token copies of the attached permanent (equipped creature, enchanted permanent, etc.)
     * instead of [replacedCount] tokens, a count that [multiplied] have already been applied to —
     * null, from a question saved before they were recorded, when every multiplier in force had been.
     *
     * Per the printed rulings (Mirrormind Crown, Moonlit Meditation), the tokens copy
     * exactly what was printed on the attached permanent. That includes printed
     * "enters with N counters" replacement effects (e.g., Burdened Stoneback's "this
     * creature enters with two -1/-1 counters"), applied via
     * [EntersWithReplacements.applyOnEntry]. Summoning sickness is added
     * only when the copy is itself a creature (CR 302.6).
     */
    fun createAttachedPermanentCopies(
        state: GameState,
        attachedPermanentId: EntityId,
        controllerId: EntityId,
        replacedCount: Int,
        multiplied: Set<ActiveReplacement>?,
        cardRegistry: CardRegistry? = null,
        staticAbilityHandler: StaticAbilityHandler? = null,
        predicateEvaluator: PredicateEvaluator,
        rootEffect: Effect,
        context: EffectContext,
    ): EffectResult {
        val attachedContainer = TokenEntryGroups.boardBefore(state, context).getEntity(attachedPermanentId)
            ?: return EffectResult.success(state)

        val attachedCard = attachedContainer.copiableCardComponent()
            ?: return EffectResult.success(state)
        val alreadyApplied = multiplied
            ?: ActiveReplacements.all(TokenEntryGroups.boardBefore(state, context)) { it is MultiplyTokenCreation }.toSet()
        val count = applyCountReplacements(
            TokenEntryGroups.boardBefore(state, context), controllerId, replacedCount, attachedCard,
            predicateEvaluator, alreadyApplied
        )

        // The copies are still tokens being created: a token substitution (Holo-Engineer) gets a
        // look at them (CR 616.2). A question re-runs [rootEffect] with the accepted offer remembered.
        val remembered = context.copy(pipeline = context.pipeline.copy(
            chosenValues = context.pipeline.chosenValues + (ATTACHED_COPY_ACCEPTED to attachedPermanentId.value)
        ))
        substituteIfReplaced(
            state, attachedCard.copy(ownerId = controllerId, isDoubleFaced = false), controllerId, count,
            remembered, rootEffect, predicateEvaluator, staticAbilityHandler, cardRegistry, alreadyApplied = alreadyApplied,
        )?.let { return it }

        // A chosen model can be any matching permanent, including a token with copiable abilities.
        // Delegate entry to the ordinary copy executor, without reapplying the count replacements.
        if (context.pipeline.chosenValues.containsKey(CHOSEN_MODEL)) {
            val slot = "__copyModel"
            val target = com.wingedsheep.sdk.scripting.targets.EffectTarget.PipelineTarget(slot)
            val copy = com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect(target)
            val instruction = when (rootEffect) {
                is CreateTokenEffect -> copy.copy(
                    tapped = rootEffect.tapped, attacking = rootEffect.attacking,
                    attackDefender = rootEffect.attackDefender, attackedPlayer = rootEffect.attackedPlayer,
                    sacrificeAtStep = rootEffect.sacrificeAtStep, exileAtStep = rootEffect.exileAtStep,
                    stampCreator = rootEffect.stampCreator,
                    initialCounters = rootEffect.initialCounters.mapValues {
                        com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed(it.value)
                    },
                )
                is com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect -> copy.copy(tapped = rootEffect.tapped)
                is com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect -> copy.copy(
                    tapped = rootEffect.tapped, attacking = rootEffect.attacking,
                    attackDefender = rootEffect.attackDefender, attackedPlayer = rootEffect.attackedPlayer,
                    sacrificeAtStep = rootEffect.sacrificeAtStep, exileAtStep = rootEffect.exileAtStep,
                    initialCounters = rootEffect.initialCounters,
                )
                is com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfSourceEffect ->
                    copy.copy(exileAtStep = rootEffect.exileAtStep)
                else -> copy
            }
            val bound = context.copy(pipeline = context.pipeline.copy(
                storedCollections = context.pipeline.storedCollections + (slot to listOf(attachedPermanentId))
            ))
            return CreateTokenCopyOfTargetExecutor(
                predicateEvaluator.amounts, staticAbilityHandler, cardRegistry,
                com.wingedsheep.engine.handlers.TargetFinder(predicateEvaluator)
            ).createTokens(state, instruction, bound, controllerId, count, auraHostId = null)
        }

        val board = TokenEntryGroups.boardBefore(state, context)
        var newState = state
        val events = mutableListOf<com.wingedsheep.engine.core.GameEvent>()

        // Same structural cap as CreateTokenExecutor: copies are full entities too.
        val cappedCount = com.wingedsheep.engine.core.GameLimits.cappedTokenCount(count, "token copies")

        repeat(cappedCount) {
            val (tokenId, stateWithId) = newState.newEntity()
            newState = stateWithId
            val tokenCard = attachedCard.copy(ownerId = controllerId, isDoubleFaced = false)

            val components = mutableListOf<Component>(
                tokenCard,
                TokenComponent,
                ControllerComponent(controllerId),
                EnteredThisTurnComponent
            )
            // Summoning sickness only applies to creatures (CR 302.6). An artifact or
            // enchantment token copy doesn't get it; a creature (or artifact-creature)
            // copy does.
            if (tokenCard.typeLine.isCreature) {
                components.add(SummoningSicknessComponent)
            }

            attachedContainer.copiableDoubleFacedComponent {
                it.copy(ownerId = controllerId, isDoubleFaced = false)
            }?.let { components.add(it) }

            var container = ComponentContainer.of(*components.toTypedArray())
            container = CopyExceptionApplier.withKeywordComponents(container, attachedContainer, CopyExceptions.None, cardRegistry)
            if (staticAbilityHandler != null) {
                container = staticAbilityHandler.addContinuousEffectComponent(container)
                container = staticAbilityHandler.addReplacementEffectComponent(container)
            }
            newState = newState.withEntity(tokenId, container)
            if (cardRegistry != null) newState = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.applyBeforeEntry(newState, tokenId, cardRegistry, predicateEvaluator, board)
            // A battlefield-entry replacement sends it elsewhere instead (Hallowed Moonlight).
            val diverted = TokenEntryRedirect.divert(newState, tokenId, board, predicateEvaluator, cardRegistry)
            if (diverted != null) {
                newState = diverted.state
                events.add(diverted.event)
                return@repeat
            }
            newState = com.wingedsheep.engine.handlers.effects.BattlefieldEntry
                .place(newState, controllerId, tokenId)
            // Honor global "[filter] enter tapped" replacements on the copy too.
            newState = com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
                .applyCreatedTokenEntryTap(newState, tokenId, controllerId, beforeEntry = board, predicateEvaluator = predicateEvaluator)

            // Apply the attached permanent's printed enters-with-counters replacement
            // effects (and any global ones from other permanents).
            if (cardRegistry != null) {
                val (afterCounters, counterEvents) = EntersWithReplacements.applyOnEntry(
                    newState, tokenId, controllerId, cardRegistry,
                    predicateEvaluator = predicateEvaluator, replacementSourceState = board
                )
                newState = afterCounters
                events.addAll(counterEvents)

                // CR 306.5b: an Aura can enchant a planeswalker, so a copy of the attached
                // permanent may be one — it enters with the copied printed loyalty (a copiable
                // value, CR 707.2) or state-based actions (CR 704.5i) bin it on arrival.
                val (afterLoyalty, loyaltyEvents) = com.wingedsheep.engine.handlers.effects
                    .ZoneMovementUtils.applyIntrinsicEntryCountersIfNeeded(
                        newState, tokenId, controllerId, cardRegistry,
                        predicateEvaluator = predicateEvaluator, replacementSourceState = board
                    )
                newState = afterLoyalty
                events.addAll(loyaltyEvents)
            }

            events.add(
                ZoneChangeEvent(
                    entityId = tokenId,
                    entityName = tokenCard.name,
                    fromZone = null,
                    toZone = Zone.BATTLEFIELD,
                    ownerId = controllerId,
                    oldObject = null,
                    newObject = newState.objectRef(tokenId)
                )
            )
        }

        return EffectResult.success(newState, events)
    }

    private fun CreateAdditionalToken.tokenFilter() = (appliesTo as? SdkGameEvent.TokenCreationEvent)?.tokenFilter

    private fun List<AdditionalTokenRider>.perMatching() =
        any { it.effect.scale == AdditionalTokenScale.PER_MATCHING_TOKEN }

    private fun List<AdditionalTokenRider>.unfiltered() = all { it.effect.tokenFilter() == null }
}
