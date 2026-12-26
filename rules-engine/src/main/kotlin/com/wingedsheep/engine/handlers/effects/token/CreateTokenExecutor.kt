package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
import com.wingedsheep.engine.handlers.effects.EntersWithReplacements
import com.wingedsheep.engine.handlers.effects.PermanentEntryReplacements
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.event.GrantedActivatedAbility
import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.event.GrantedTriggeredAbility
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.registry.TokenArtRegistry
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Executor for CreateTokenEffect.
 * "Create a 1/1 white Soldier creature token" or "Create X 1/1 green Insect creature tokens"
 *
 * Supports both fixed and dynamic counts via [DynamicAmountEvaluator].
 */
class CreateTokenExecutor(
    private val amountEvaluator: DynamicAmountEvaluator,
    private val staticAbilityHandler: StaticAbilityHandler? = null,
    private val cardRegistry: CardRegistry? = null,
    private val tokenArtRegistry: TokenArtRegistry? = null
) : EffectExecutor<CreateTokenEffect> {

    override val effectType: KClass<CreateTokenEffect> = CreateTokenEffect::class

    /** Moves a devour token's sacrifices to the graveyard (CR 702.82) — built only when one devours. */
    private val devourZones by lazy {
        com.wingedsheep.engine.handlers.effects.ZoneTransitionService(
            requireNotNull(cardRegistry) { "Devour on a created token needs the card registry" },
            amountEvaluator.predicates
        )
    }

    override fun execute(
        state: GameState,
        effect: CreateTokenEffect,
        context: EffectContext
    ): EffectResult {
        if (effect.dynamicInitialCounters.isNotEmpty()) {
            val counters = effect.initialCounters.toMutableMap()
            for ((kind, amount) in effect.dynamicInitialCounters) {
                counters[kind] = (counters[kind] ?: 0) + amountEvaluator.evaluate(TokenEntryGroups.boardBefore(state, context), amount, context)
            }
            return execute(state, effect.copy(initialCounters = counters, dynamicInitialCounters = emptyMap()), context)
        }
        val baseCount = amountEvaluator.evaluate(TokenEntryGroups.boardBefore(state, context), effect.count, context)
        if (baseCount <= 0) return EffectResult.success(state)

        // Resolve who receives the token — defaults to the spell/ability controller. A
        // multi-player reference ("each opponent creates ...") fans out: every resolved
        // player creates their own token(s). A named controller that resolves to nobody — "its
        // controller" after an "up to one target" chose none (Cavalier of Dawn) — creates
        // nothing: the effect names no player, so it never falls back to the source's controller.
        val tokenControllerIds = effect.controller
            ?.let { context.resolvePlayerTargets(it, state) }
            ?: listOf(context.controllerId)
        if (tokenControllerIds.isEmpty()) return EffectResult.success(state)

        var currentState = state
        val allEvents = mutableListOf<com.wingedsheep.engine.core.GameEvent>()
        // A player whose tokens already exist is skipped when the effect runs again after a later
        // player's replacement question (see TokenCreationReplacementHelper.askForSubstitution);
        // the tokens they got still count as created by this effect.
        val alreadyCreatedFor = context.pipeline.chosenValues[FAN_OUT_DONE_KEY]
            ?.split(',')?.filter { it.isNotEmpty() }?.toSet().orEmpty()
        val allCreatedTokens = context.pipeline.chosenValues[FAN_OUT_CREATED_KEY]
            ?.split(',')?.filter { it.isNotEmpty() }?.map(::EntityId)?.toMutableList() ?: mutableListOf()
        // CR 508.4 defender answers belong to the first player still owed tokens; once that
        // player's tokens exist, the next player starts without any.
        var defenderAnswers = context.entryAttackDefenders
        // Devour answers (CR 702.82) likewise belong to the first player still owed tokens.
        var devourAnswers = context.entryDevourPicks
        for (tokenControllerId in tokenControllerIds) {
            if (tokenControllerId.value in alreadyCreatedFor) continue
            val done = tokenControllerIds.takeWhile { it != tokenControllerId }.joinToString(",") { it.value }
            val playerContext = if (done.isEmpty()) context else context.copy(
                entryAttackDefenders = defenderAnswers,
                entryDevourPicks = devourAnswers,
                pipeline = context.pipeline.copy(
                    chosenValues = context.pipeline.chosenValues + mapOf(
                        FAN_OUT_DONE_KEY to done,
                        FAN_OUT_CREATED_KEY to allCreatedTokens.joinToString(",") { it.value }
                    )
                )
            )
            // Every player's tokens are created at once: mark this player's as entered in the event, so
            // the next player's are judged without them (TokenEntryGroups.boardBefore).
            val result = createTokensFor(currentState, effect, playerContext, baseCount, tokenControllerId, rootEffect = effect)
                .let { made ->
                    if (tokenControllerIds.size == 1 || cardRegistry == null || made.error != null) made
                    else TokenEntryGroups.finishEntries(made, TokenEntryGroups.group(context), cardRegistry, amountEvaluator.predicates)
                }
            if (result.error != null) return result
            // A question raised before this player's tokens exist (a CR 508.4 defender, a token
            // substitution): the earlier players' tokens are already on the battlefield, so their
            // events go out now; the re-run skips those players.
            if (result.outcome !is com.wingedsheep.engine.core.Outcome.Done) return result.copy(events = allEvents + result.events)
            currentState = result.state
            allEvents.addAll(result.events)
            allCreatedTokens.addAll(result.updatedCollections[CREATED_TOKENS].orEmpty())
            defenderAnswers = emptyList()
            devourAnswers = emptyList()
        }
        return EffectResult(
            state = currentState,
            events = allEvents,
            updatedCollections = mapOf(CREATED_TOKENS to allCreatedTokens)
        )
    }

    /**
     * Create [count] tokens of [substitute] under [tokenControllerId]'s control *in place of* tokens
     * a [com.wingedsheep.sdk.scripting.ReplaceTokenCreationWithToken] replaced ("that many 5/5 red
     * Dragon creature tokens with flying are created instead" — Draconic Visitor). Shared by every
     * token-creation executor that reads the substitution, so the substitute tokens are built by
     * the one creature-token path.
     *
     * [count] is already final — a doubler scaled the replaced event before the substitution — so
     * no count replacement runs again. The substitute tokens *are* checked for a further
     * substitution (CR 616.2 — Fisher's Talent's Fish → Shark → Octopus), skipping every
     * substitution already applied to this event (CR 614.5), so the chain can't loop. The
     * substitute's own `count` and `controller` are ignored — "that many", under the player the
     * replaced tokens were for — and its riders are the replaced instruction's [riders] (tapped,
     * attacking, exile/sacrifice at a step), which still apply to the substitutes.
     *
     * @param alreadyApplied substitutions applied to this event before [substitution].
     * @param rootEffect the effect being resolved, run again if a further substitution asks a question.
     */
    internal fun createSubstituteTokens(
        state: GameState,
        substitution: TokenSubstitution,
        context: EffectContext,
        count: Int,
        tokenControllerId: EntityId,
        riders: TokenRiders,
        rootEffect: com.wingedsheep.sdk.scripting.effects.Effect,
        alreadyApplied: Set<com.wingedsheep.engine.replacement.ActiveReplacement> = emptySet(),
        delayedTriggerControllerId: EntityId = tokenControllerId
    ): EffectResult {
        if (count <= 0) return EffectResult.success(state)
        val template = substitution.token
        if (template is com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect) {
            val registry = cardRegistry ?: return EffectResult.error(state, "Predefined tokens require the card registry")
            return CreatePredefinedTokenExecutor(registry, staticAbilityHandler, amountEvaluator, tokenArtRegistry).execute(
                state, template.copy(count = count, dynamicCount = null, controller = null, tapped = riders.tapped),
                context, rootEffect, tokenControllerId, alreadyApplied + substitution.applied
            )
        }
        val normalized = (template as CreateTokenEffect).copy(
            count = com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed(count),
            controller = null,
            tapped = riders.tapped,
            attacking = riders.attacking,
            attackDefender = riders.attackDefender,
            attackedPlayer = riders.attackedPlayer,
            exileAtStep = riders.exileAtStep,
            sacrificeAtStep = riders.sacrificeAtStep,
            stampCreator = riders.stampCreator,
            initialCounters = riders.initialCounters
        )
        return createTokensFor(
            state, normalized, context, count, tokenControllerId, rootEffect,
            appliedSubstitutions = alreadyApplied + substitution.applied,
            delayedTriggerControllerId = delayedTriggerControllerId
        )
    }

    /**
     * Create [baseCount] tokens (pre-replacement) under [tokenControllerId]'s control.
     *
     * @param appliedSubstitutions the [com.wingedsheep.sdk.scripting.ReplaceTokenCreationWithToken]s
     *   already applied to this event — non-empty when these tokens are themselves a substitute;
     *   see [createSubstituteTokens].
     * @param rootEffect the effect being resolved — [effect] itself unless these are substitutes.
     */
    private fun createTokensFor(
        state: GameState,
        effect: CreateTokenEffect,
        context: EffectContext,
        baseCount: Int,
        wouldBeControllerId: EntityId,
        rootEffect: com.wingedsheep.sdk.scripting.effects.Effect,
        appliedSubstitutions: Set<com.wingedsheep.engine.replacement.ActiveReplacement> = emptySet(),
        delayedTriggerControllerId: EntityId = wouldBeControllerId
    ): EffectResult {
        val substituted = appliedSubstitutions.isNotEmpty()
        // Inside a redirected batch the groups already run under the new controller; the batch
        // remembers who it was for, and that player keeps the delayed triggers.
        val delayedController =
            (if (TokenCreationBatch.active(context)) TokenCreationBatch.wouldBeController(context) else null)
                ?: delayedTriggerControllerId
        // How many, what replaces them, what they are and how they enter is judged by the board
        // before the event: in a "for each …" loop, without the tokens it already made.
        val board = TokenEntryGroups.boardBefore(state, context)
        val identity = identity(board, effect, context)
        // "Created under your control instead" (Crafty Cutpurse, Gather Specimens) comes before
        // every other token replacement, so the doublers and substitutions below judge the event
        // under the new controller. Substitutes belong to an event already redirected, and a batch
        // redirected each of its token kinds before its groups run.
        val tokenControllerId = if (substituted || TokenCreationBatch.active(context)) wouldBeControllerId
        else when (val redirect = TokenCreationReplacementHelper.redirectController(
            state, wouldBeControllerId, identity.prospective(effect, wouldBeControllerId),
            context, rootEffect, amountEvaluator.predicates
        )) {
            is TokenControllerRedirect.Resolved -> redirect.controllerId
            is TokenControllerRedirect.Ask -> return redirect.result
        }
        // Apply token-count replacements (Doubling Season / Exalted Sunborn,
        // and per-N modifiers) before downstream replacements get a look.
        val requestedCount = if (substituted || TokenCreationBatch.active(context)) baseCount else TokenCreationReplacementHelper.applyCountReplacements(
            board, tokenControllerId, baseCount,
            predicateEvaluator = amountEvaluator.predicates
        )
        if (requestedCount <= 0) return EffectResult.success(state)

        // Structural cap: each token is a full ECS entity, so an unbounded doubler stack would
        // allocate entities until the JVM OOMs. Clamp before the allocation loop — a board this
        // large is already a decided game. See GameLimits.MAX_TOKENS_PER_EFFECT.
        val count = com.wingedsheep.engine.core.GameLimits.cappedTokenCount(requestedCount, "tokens")

        // Check for token creation replacement effects (e.g., Mirrormind Crown)
        val replacementResult = if (TokenCreationBatch.active(context)) null else TokenCreationReplacementHelper.checkReplacement(
            state, effect, context, count, tokenControllerId, cardRegistry, staticAbilityHandler,
            predicateEvaluator = amountEvaluator.predicates
        )
        if (replacementResult != null) return replacementResult

        val effectiveColors = identity.colors
        val effectiveCreatureTypes = identity.creatureTypes
        val tokenName = identity.name
        val tokenPower = identity.power
        val tokenToughness = identity.toughness
        val tokenTypeLine = identity.typeLine
        val tokenCardDefinitionId = identity.cardDefinitionId

        // "If one or more artifact tokens would be created under your control, that many 5/5 red
        // Dragon creature tokens with flying are created instead" (Draconic Visitor): swap the whole
        // batch for the substitute before any of it is created. A substitute is checked again, minus the
        // substitutions already applied (Fisher's Talent: Fish → Shark → Octopus).
        val prospective = identity.prospective(effect, tokenControllerId)
        TokenCreationReplacementHelper.findTokenSubstitution(
            board, tokenControllerId, prospective,
            predicateEvaluator = amountEvaluator.predicates,
            alreadyApplied = appliedSubstitutions,
            choices = context.pipeline.chosenValues,
        )?.let { lookup ->
            return when (lookup) {
                is TokenSubstitution -> createSubstituteTokens(
                    state, lookup, context, count, tokenControllerId, TokenRiders.of(effect), rootEffect, appliedSubstitutions,
                    delayedController
                )
                is TokenSubstitutionChoice ->
                    TokenCreationReplacementHelper.askForSubstitution(state, lookup, rootEffect, context, count)
            }
        }

        // Art: an explicit per-card override wins, then the art printed by the set the creating
        // card came from (so a reprint mints its own set's token), then the engine-wide generic
        // art for the creature type. A token always ends up with *some* image — TokenArtCoverageTest
        // holds that line across the whole card corpus.
        //
        // A set that printed one token with several illustrations contributes a row per art, so
        // this is a list: the batch is dealt out of it in order and wraps, which is why Release the
        // Dogs' four Dogs show Jumpstart's four Dog arts. Indexing by position in the batch keeps
        // it deterministic, so a replay re-simulates the same board.
        val sourceCard = context.sourceId
            ?.let { state.getEntity(it) }
            ?.get<CardComponent>()
        val resolvedImageUris = effect.imageUri?.let(::listOf)
            ?: tokenArtRegistry?.resolveAll(
                sourceCardDefinitionId = sourceCard?.cardDefinitionId,
                tokenName = tokenName.removeSuffix(" Token"),
                power = tokenPower,
                toughness = tokenToughness,
                colors = effectiveColors,
                sourcePrintingSetCode = sourceCard?.printingSetCode,
            )?.takeIf { it.isNotEmpty() }
            ?: listOf(TokenArt.forCreatureTypes(effectiveCreatureTypes))

        // CR 508.4: "its controller chooses ... as it enters" — every token's defender is settled
        // before the first one is created, one question per token. Null when an answer is owed.
        // A named player ("attacking that player [or a planeswalker they control]") resolves once;
        // one who left the game or isn't an opponent of the token controller is attacked by nothing.
        val namesDefendingPlayer = effect.attacking && effect.attackedPlayer != null
        val namedDefendingPlayer = if (namesDefendingPlayer) {
            com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
                .resolvePlayerTarget(effect.attackedPlayer!!, context, state)
                ?.takeIf { it in state.getOpponents(tokenControllerId) }
        } else null
        val chosenDefenders = if (effect.attacking &&
            effect.attackDefender == com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender.CONTROLLER_CHOOSES
        ) {
            if (namesDefendingPlayer && namedDefendingPlayer == null) List(count) { null }
            else EnteringAttackDefenderChooser.defenders(state, context, tokenControllerId, count, namedDefendingPlayer)
                ?: return EnteringAttackDefenderChooser.pause(
                    state, rootEffect, context, tokenControllerId, count, tokenName, namedDefendingPlayer
                )
        } else null

        // Devour (CR 702.82): what each token sacrifices as it enters, asked one token at a time
        // before any exists — see DevourTokenChooser. Null when the token has no devour.
        val devour = effect.devour
        val devourPicks = if (devour == null) null
            else DevourTokenChooser.devourPicks(state, context, tokenControllerId, count, devour, amountEvaluator.predicates)
                ?: return DevourTokenChooser.pause(
                    state, rootEffect, context, tokenControllerId, count, tokenName, devour, amountEvaluator.predicates
                )
        val tokenKeywords = if (devour != null) effect.keywords + Keyword.DEVOUR else effect.keywords
        val devourEvents = mutableListOf<com.wingedsheep.engine.core.GameEvent>()
        val devourSacrificeEvents = mutableListOf<com.wingedsheep.engine.core.GameEvent>()

        val attackingPlayer = com.wingedsheep.engine.mechanics.combat.CombatDefenders.isAttackingPlayer(state, tokenControllerId)
        val donatedTriggers = donatedTriggeredAbilities(state, effect, context)

        var newState = state
        val createdTokens = mutableListOf<EntityId>()
        val divertedEvents = mutableListOf<ZoneChangeEvent>()

        repeat(count) { indexInBatch ->
            val resolvedImageUri = resolvedImageUris[indexInBatch % resolvedImageUris.size]
            val (tokenId, stateWithId) = newState.newEntity()
            newState = stateWithId
            createdTokens.add(tokenId)

            val tokenComponent = CardComponent(
                cardDefinitionId = tokenCardDefinitionId,
                name = tokenName,
                manaCost = effect.manaCost,
                typeLine = tokenTypeLine,
                baseStats = effect.characteristicStats ?: CreatureStats(tokenPower, tokenToughness),
                baseKeywords = tokenKeywords,
                colors = effectiveColors,
                ownerId = tokenControllerId,
                imageUri = resolvedImageUri,
                copyNumericKeywords = effect.numericKeywords,
                // The abilities a token is created with are part of its copiable values (CR 111.3,
                // CR 707.2), so they ride on the CardComponent: a copy of the token (Clone, a token
                // copy, "becomes a copy") keeps them and losing all abilities strips them. Mana
                // abilities stay runtime grants below — the mana solver indexes those.
                copyStaticAbilities = effect.staticAbilities,
                copyTriggeredAbilities = effect.triggeredAbilities + donatedTriggers,
                copyActivatedAbilities = effect.activatedAbilities.filterNot { it.isManaAbility },
            )

            val components = mutableListOf<Component>(
                tokenComponent,
                TokenComponent,
                ControllerComponent(tokenControllerId),
                SummoningSicknessComponent,
                EnteredThisTurnComponent
            )
            if (effect.tapped) {
                components.add(TappedComponent)
            }
            // Provenance: record the creating permanent so "tokens created with this creature"
            // (StatePredicate.CreatedBySource) can recognize them later (Tetravus).
            if (effect.stampCreator) {
                context.sourceId?.let { creatorId ->
                    components.add(
                        com.wingedsheep.engine.state.components.identity.CreatedByComponent(
                            creatorId,
                            // The object whose ability this is, not a new one it has since become (CR 400.7).
                            context.objectReferences.origin?.takeIf { it.entityId == creatorId }?.generation
                                ?: state.objectRef(creatorId)?.generation
                        )
                    )
                }
            }
            // The defender an attacking token enters attacking: the one its controller chose
            // (CR 508.4), else it joins the attack of the source creature (CR 802.2a: defender
            // per attacking creature), falling back to the sole active opponent outside
            // combat-derived contexts.
            // Only an attacking player's creature can enter attacking: a token redirected to the
            // defending player (Crafty Cutpurse) enters tapped, not attacking.
            val defenderId = if (!effect.attacking || !attackingPlayer) null
                else if (chosenDefenders != null) chosenDefenders[indexInBatch]
                else if (namesDefendingPlayer) namedDefendingPlayer
                else com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
                    .defenderForEnteringAttacker(context, newState, tokenControllerId)
            if (defenderId != null) {
                components.add(AttackingComponent(defenderId, defendingPlayerId = com.wingedsheep.engine.mechanics.combat.CombatDefenders.defendingPlayerOf(newState, defenderId)))
            }
            var container = ComponentContainer.of(*components.toTypedArray())
            // "with toxic 1" — the token's printed numeric keywords ride the same components a
            // card's do, so combat damage and "creatures with toxic" read them.
            container = com.wingedsheep.engine.core.CardEntityFactory
                .applyNumericKeywords(container, effect.numericKeywords)
            if (effect.staticAbilities.isNotEmpty() && staticAbilityHandler != null) {
                container = staticAbilityHandler.addContinuousEffectComponentFromAbilities(
                    container, effect.staticAbilities
                )
            }
            newState = newState.withEntity(tokenId, container)
            if (cardRegistry != null) newState = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.applyBeforeEntry(newState, tokenId, cardRegistry, amountEvaluator.predicates, board)

            // A battlefield-entry replacement sends it elsewhere instead (Hallowed Moonlight).
            TokenEntryRedirect.divert(newState, tokenId, board, amountEvaluator.predicates, cardRegistry)?.let { diverted ->
                newState = diverted.state
                createdTokens.remove(tokenId)
                divertedEvents.add(diverted.event)
                return@repeat
            }
            // Devour (CR 702.82): the token's picks are sacrificed as it enters — not when it is
            // diverted elsewhere, since devour only replaces entering the battlefield. A pick that
            // has left or changed control since the question devours nothing.
            val picked = devourPicks?.getOrNull(indexInBatch).orEmpty()
            val devoured = if (devour == null || picked.isEmpty()) emptyList() else {
                val stillThere = PermanentEntryReplacements.devourSacrificeCandidates(
                    newState, tokenControllerId, devour, enteringId = tokenId, predicateEvaluator = amountEvaluator.predicates
                ).toSet()
                val sacrificed = picked.filter { it in stillThere }
                val sacrifice = PermanentEntryReplacements.sacrificeForDevour(
                    newState, devourZones, tokenControllerId, sacrificed
                )
                newState = sacrifice.state
                devourSacrificeEvents.addAll(sacrifice.events)
                sacrifice.devoured
            }
            // A planeswalker or battle now being attacked is stamped as such (CR 506.4).
            if (defenderId != null) {
                newState = com.wingedsheep.engine.mechanics.combat.AttackedPermanents.markAttacked(newState, defenderId)
            }

            // Add to battlefield
            newState = com.wingedsheep.engine.handlers.effects.BattlefieldEntry
                .place(newState, tokenControllerId, tokenId)

            // Tokens honor global "[filter] enter tapped" replacements from other permanents
            // (Dauntless Dismantler, Authority of the Consuls, …) — BattlefieldEntry.place doesn't
            // set tapped state, so resolve it here now the token carries its controller/type.
            newState = EnterTappedReplacements.applyCreatedTokenEntryTap(
                newState, tokenId, tokenControllerId, beforeEntry = board,
                definedTapped = effect.tapped, attacking = effect.attacking,
                predicateEvaluator = amountEvaluator.predicates
            )
            newState = TokenEntryReplacements.applyInitialCounters(
                newState, tokenId, preCreationState = board, controllerId = tokenControllerId,
                initialCounters = effect.initialCounters, predicateEvaluator = amountEvaluator.predicates
            )
            // Devour's counters: multiplier × what this token sacrificed as it entered, placed
            // through the enters-with path so Hardened Scales and the counter trackers apply.
            if (devour != null && devoured.isNotEmpty()) {
                newState = newState.updateEntity(tokenId) {
                    it.with(com.wingedsheep.engine.state.components.battlefield.DevouredComponent(devoured))
                }
                val (devourState, events) = EntersWithReplacements.placeEntryCounters(
                    newState, tokenId, devour.counterType, devoured.size * devour.multiplier, tokenControllerId, tokenName,
                    predicateEvaluator = amountEvaluator.predicates, replacementSourceState = board
                )
                newState = devourState
                devourEvents.addAll(events)
            }
        }

        // Apply "enters with counters" replacement effects from other battlefield permanents
        // (e.g., Gev, Scaled Scorch granting +1/+1 counters to tokens entering under your control).
        // A token that entered as a copy of a card (a granted entry copy) has that card's own too.
        val counterEvents = devourEvents
        for (tokenId in createdTokens) {
            val enteredAsCopy = newState.getEntity(tokenId)
                ?.has<com.wingedsheep.engine.state.components.identity.CopyOfComponent>() == true
            val (nextState, events) = if (enteredAsCopy && cardRegistry != null) EntersWithReplacements.applyOnEntry(
                newState, tokenId, tokenControllerId, cardRegistry,
                predicateEvaluator = amountEvaluator.predicates, replacementSourceState = board
            ) else EntersWithReplacements.applyGlobal(
                newState, tokenId, tokenControllerId, cardRegistry,
                predicateEvaluator = amountEvaluator.predicates, replacementSourceState = board
            )
            newState = nextState
            counterEvents.addAll(events)
        }

        // If exileAtStep is set, create delayed triggers to exile each created token
        val exileStep = effect.exileAtStep
        if (exileStep != null) {
            val sourceId = context.sourceId ?: context.controllerId
            val sourceName = sourceId.let { id ->
                state.getEntity(id)?.get<CardComponent>()?.name ?: "Unknown"
            }
            for (tokenId in createdTokens) {
                val (delayedTriggerId, stateWithRoutingId) = newState.newRoutingId()
                newState = stateWithRoutingId
                val delayedTrigger = DelayedTriggeredAbility(
                    id = delayedTriggerId,
                    effect = MoveToZoneEffect(EffectTarget.SpecificEntity(tokenId), Zone.EXILE),
                    fireAtStep = exileStep,
                    sourceId = sourceId,
                    objectReferences = context.objectReferences,
                    sourceName = sourceName,
                    // The creating effect's player, even when the token went to someone else.
                    controllerId = delayedController
                )
                newState = newState.addDelayedTrigger(delayedTrigger)
            }
        }

        // If sacrificeAtStep is set, create delayed triggers to sacrifice each created token
        // (the sacrifice sibling of exileAtStep — used by Mobilize N). Sacrifice sends the
        // token to the graveyard, firing dies/leaves and "whenever you sacrifice" triggers.
        val sacrificeStep = effect.sacrificeAtStep
        if (sacrificeStep != null) {
            val sourceId = context.sourceId ?: context.controllerId
            val sourceName = sourceId.let { id ->
                state.getEntity(id)?.get<CardComponent>()?.name ?: "Unknown"
            }
            for (tokenId in createdTokens) {
                val (delayedTriggerId, stateWithRoutingId) = newState.newRoutingId()
                newState = stateWithRoutingId
                val delayedTrigger = DelayedTriggeredAbility(
                    id = delayedTriggerId,
                    effect = SacrificeTargetEffect(EffectTarget.SpecificEntity(tokenId)),
                    fireAtStep = sacrificeStep,
                    sourceId = sourceId,
                    objectReferences = context.objectReferences,
                    sourceName = sourceName,
                    // The creating effect's player, even when the token went to someone else.
                    controllerId = delayedController
                )
                newState = newState.addDelayedTrigger(delayedTrigger)
            }
        }

        // Mana abilities the token is created with (an Eldrazi Scion's "Sacrifice this creature:
        // Add {C}") are granted permanently rather than stamped on the CardComponent with its other
        // abilities: the mana solver, mana-ability enumerator and auto-payer read printed and granted
        // mana abilities only. Tokens have no CardDefinition, so GameState.grantedActivatedAbilities
        // is where those readers find them.
        val manaAbilities = effect.activatedAbilities.filter { it.isManaAbility }
        if (manaAbilities.isNotEmpty()) {
            for (tokenId in createdTokens) {
                for (ability in manaAbilities) {
                    val grant = GrantedActivatedAbility(
                        entityId = tokenId,
                        ability = ability,
                        duration = Duration.Permanent
                    )
                    newState = newState.copy(
                        grantedActivatedAbilities = newState.grantedActivatedAbilities + grant
                    )
                }
            }
        }

        // Static abilities also live on the token entity for the layer system
        // (ContinuousEffectSourceComponent, attached above). But combat-restriction statics like
        // CantAttackUnlessCoAttacker / CantBlockUnlessCoBlocker are read directly by the combat
        // legality managers from the card definition or grantedStaticAbilities — never projected —
        // and a token has no CardDefinition. So grant them per-token here, mirroring the triggered/
        // activated-ability paths above, so those managers can find a token's "can't attack/block
        // alone"-style restrictions (Toby's Beast token).
        if (effect.staticAbilities.isNotEmpty()) {
            for (tokenId in createdTokens) {
                for (ability in effect.staticAbilities) {
                    val grant = GrantedStaticAbility(
                        entityId = tokenId,
                        ability = ability,
                        duration = Duration.Permanent
                    )
                    newState = newState.copy(
                        grantedStaticAbilities = newState.grantedStaticAbilities + grant
                    )
                }
            }
        }

        // Prowess is a keyword ability with an intrinsic triggered ability.
        // Grant it automatically when the token has the PROWESS keyword.
        if (Keyword.PROWESS in effect.keywords) {
            val prowessAbility = TriggeredAbility.create(
                id = AbilityId("prowess"),
                trigger = Triggers.you.casts(GameObjectFilter.Noncreature),
                effect = ModifyStatsEffect(
                    powerModifier = 1,
                    toughnessModifier = 1,
                    target = EffectTarget.Self
                )
            )
            for (tokenId in createdTokens) {
                val grant = GrantedTriggeredAbility(
                    entityId = tokenId,
                    ability = prowessAbility,
                    duration = Duration.Permanent
                )
                newState = newState.copy(
                    grantedTriggeredAbilities = newState.grantedTriggeredAbilities + grant
                )
            }
        }

        val events = createdTokens.map { tokenId ->
            val entity = newState.getEntity(tokenId)!!
            val card = entity.get<CardComponent>()!!
            ZoneChangeEvent(
                entityId = tokenId,
                entityName = card.name,
                fromZone = null,
                toZone = Zone.BATTLEFIELD,
                ownerId = tokenControllerId,
                oldObject = null,
                newObject = newState.objectRef(tokenId)
            )
        }

        // Apply "create those tokens plus an additional X token" replacements (Worldwalker
        // Helm) once for this batch. Only the just-created tokens are matched against the
        // filter, so an added artifact token can't recursively re-trigger.
        val (afterAdditional, additionalEvents) = if (TokenCreationBatch.active(context)) newState to emptyList() else TokenCreationReplacementHelper
            .applyAdditionalTokenReplacements(
                // Tokens a redirect sent elsewhere were still created (Worldwalker Helm still adds).
                newState, tokenControllerId, createdTokens + divertedEvents.map { it.entityId }, effect.tapped,
                cardRegistry, staticAbilityHandler, amountEvaluator.predicates, board
            )
        newState = afterAdditional

        // Publish the freshly-created token entity IDs to the pipeline so sibling effects in a
        // CompositeEffect can address them via EffectTarget.PipelineTarget(CREATED_TOKENS, index).
        // Mirrors CreatePredefinedTokenExecutor — lets a composite grant keywords/counters to the
        // tokens it just made (e.g. Mardu Monument's "create three Warriors; they gain menace and
        // haste until end of turn").
        return EffectResult(
            state = newState,
            events = devourSacrificeEvents + divertedEvents + events + counterEvents + additionalEvents,
            updatedCollections = mapOf(CREATED_TOKENS to createdTokens)
        )
    }

    /** The characteristics a [CreateTokenEffect]'s tokens are created with, resolved once per batch. */
    internal data class TokenIdentity(
        val colors: Set<com.wingedsheep.sdk.core.Color>,
        val creatureTypes: Set<String>,
        val name: String,
        val power: Int,
        val toughness: Int,
        val typeLine: TypeLine,
        val cardDefinitionId: String
    ) {
        /** The would-be token, for the replacements that test a token before it exists. */
        fun prospective(effect: CreateTokenEffect, tokenControllerId: EntityId) = CardComponent(
            cardDefinitionId = cardDefinitionId,
            name = name,
            manaCost = effect.manaCost,
            typeLine = typeLine,
            baseStats = effect.characteristicStats ?: CreatureStats(power, toughness),
            baseKeywords = effect.keywords,
            colors = colors,
            ownerId = tokenControllerId
        )
    }

    internal fun identity(state: GameState, effect: CreateTokenEffect, context: EffectContext): TokenIdentity {
        // Resolve the token's color / creature type from the source's cast-choices bag when the
        // effect sources them from a ChoiceSlot (Riptide Replicator "of the chosen color and type");
        // otherwise use the fixed sets baked into the effect. Both slots live on the one source bag.
        val sourceBag = (effect.colorsFromChoice ?: effect.creatureTypesFromChoice)
            ?.let { context.sourceId }
            ?.let { state.getEntity(it) }
            ?.get<CastChoicesComponent>()
        // Defensive fallbacks for a malformed state (a *FromChoice slot declared but never written):
        // colorless for color, generic "Creature" for type — a token is always created.
        val effectiveColors = effect.colorsFromChoice?.let { slot ->
            (sourceBag?.chosen?.get(slot) as? ChoiceValue.ColorChoice)?.color?.let { setOf(it) } ?: emptySet()
        } ?: effect.colors
        val effectiveCreatureTypes = effect.creatureTypesFromChoice?.let { slot ->
            (sourceBag?.chosen?.get(slot) as? ChoiceValue.TextChoice)?.text?.let { setOf(it) } ?: setOf("Creature")
        } ?: effect.creatureTypes
        val defaultName = "${effectiveCreatureTypes.joinToString(" ")} Token"
        val typeLinePrefix = buildString {
            if (effect.legendary) append("Legendary ")
            if (effect.artifactToken) append("Artifact ")
            if (effect.landToken) append("Land ")
            if (effect.enchantmentToken) append("Enchantment ")
            append("Creature")
        }
        return TokenIdentity(
            colors = effectiveColors,
            creatureTypes = effectiveCreatureTypes,
            name = effect.name ?: defaultName,
            power = effect.dynamicPower?.let { amountEvaluator.evaluate(state, it, context) } ?: effect.power,
            toughness = effect.dynamicToughness?.let { amountEvaluator.evaluate(state, it, context) } ?: effect.toughness,
            typeLine = TypeLine.parse("$typeLinePrefix - ${effectiveCreatureTypes.joinToString(" ")}"),
            cardDefinitionId = "token:${effectiveCreatureTypes.joinToString("-")}"
        )
    }

    /**
     * "… with all triggered abilities of the exiled cards" (The Book of Vile Darkness): every triggered
     * ability the definitions of the cards in [CreateTokenEffect.triggeredAbilitiesOf] declare (keyword-derived triggers aren't read), taken as the token is
     * created. They become the token's copiable values ([CardComponent.copyTriggeredAbilities]), so a
     * gained "when this enters" ability triggers on the token's own entry and a copy of the token keeps
     * them. Each is re-stamped with a positional id, so two cards whose abilities share a printed id
     * stay two abilities. A face-down card has no abilities to lend (CR 708.2).
     */
    private fun donatedTriggeredAbilities(
        state: GameState,
        effect: CreateTokenEffect,
        context: EffectContext,
    ): List<TriggeredAbility> {
        if (effect.triggeredAbilitiesOf.isEmpty()) return emptyList()
        val registry = cardRegistry ?: return emptyList()
        return effect.triggeredAbilitiesOf
            .flatMap { context.pipeline.storedCollections[it].orEmpty() }
            .distinct()
            .flatMap { donorId ->
                val container = state.getEntity(donorId) ?: return@flatMap emptyList()
                if (container.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()) {
                    return@flatMap emptyList()
                }
                val card = container.get<CardComponent>() ?: return@flatMap emptyList()
                registry.getCard(card.cardDefinitionId)?.script?.triggeredAbilities.orEmpty()
            }
            .mapIndexed { index, ability -> ability.copy(id = ability.id.qualifiedBy("copy:$index")) }
    }

    private companion object {
        /** Chosen-values key listing the players a fanned-out creation already made tokens for. */
        const val FAN_OUT_DONE_KEY = "__tokenFanOutDone"

        /** Chosen-values key listing the tokens those players got, so CREATED_TOKENS still holds them. */
        const val FAN_OUT_CREATED_KEY = "__tokenFanOutCreated"
    }
}
