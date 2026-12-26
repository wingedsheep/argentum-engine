package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.registry.TokenArtRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.DoubleFacedComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect
import kotlin.reflect.KClass

/**
 * Unified executor for all predefined token types (Treasure, Food, Lander, etc.).
 *
 * Looks up the token's CardDefinition from the CardRegistry to read type line, imageUri,
 * and abilities. The CardDefinition name must match [CreatePredefinedTokenEffect.tokenType].
 *
 * To add a new predefined token type, define it in `PredefinedTokens.kt` and add a facade
 * method to `Effects.kt` — no new executor needed.
 */
class CreatePredefinedTokenExecutor(
    private val cardRegistry: CardRegistry,
    private val staticAbilityHandler: StaticAbilityHandler? = null,
    private val amountEvaluator: DynamicAmountEvaluator,
    private val tokenArtRegistry: TokenArtRegistry? = null
) : EffectExecutor<CreatePredefinedTokenEffect> {

    override val effectType: KClass<CreatePredefinedTokenEffect> = CreatePredefinedTokenEffect::class

    /** Builds the substitute tokens of a `ReplaceTokenCreationWithToken` (Draconic Visitor). */
    private val substituteExecutor by lazy {
        CreateTokenExecutor(amountEvaluator, staticAbilityHandler, cardRegistry, tokenArtRegistry)
    }

    override fun execute(
        state: GameState,
        effect: CreatePredefinedTokenEffect,
        context: EffectContext
    ): EffectResult = execute(state, effect, context, rootEffect = effect)

    /**
     * [rootEffect] is the instruction a replacement question re-runs from the top once answered —
     * [effect] itself, or the instruction that delegated here (investigate), so the re-run redoes
     * that instruction's own bookkeeping too.
     */
    internal fun execute(
        state: GameState,
        effect: CreatePredefinedTokenEffect,
        context: EffectContext,
        rootEffect: com.wingedsheep.sdk.scripting.effects.Effect,
        substituteController: EntityId? = null,
        alreadyApplied: Set<com.wingedsheep.engine.replacement.ActiveReplacement> = emptySet()
    ): EffectResult {
        // The board before the creation event: see CreateTokenExecutor.
        val board = TokenEntryGroups.boardBefore(state, context)
        val cardDef = definitionAtCreation(board, effect, context)
            ?: return EffectResult.error(state, "No CardDefinition registered for predefined token '${effect.tokenType}'")

        // A named controller that resolves to nobody ("its controller" after an "up to one
        // target" chose none) creates nothing — it never falls back to the source's controller.
        val controller = effect.controller
        val wouldBeControllerId = if (controller != null) {
            context.resolvePlayerTarget(controller, state)
                ?: return EffectResult.success(state)
        } else {
            context.controllerId
        }
        // "Created under your control instead" (Crafty Cutpurse) before any other token
        // replacement; a batch already redirected its whole event.
        val tokenControllerId = substituteController ?: if (TokenCreationBatch.active(context)) wouldBeControllerId
        else when (val redirect = TokenCreationReplacementHelper.redirectController(
            state, wouldBeControllerId, prospectiveToken(cardDef, effect, wouldBeControllerId),
            context, rootEffect, amountEvaluator.predicates
        )) {
            is TokenControllerRedirect.Resolved -> redirect.controllerId
            is TokenControllerRedirect.Ask -> return redirect.result
        }

        // Evaluate dynamic count if set (e.g. Lobelia's "X = the exiled card's power"),
        // otherwise use the fixed count. Coerced to >= 0 — a negative count would be a
        // bug elsewhere, but clamping defends against odd dynamic-amount edge cases.
        val baseTokenCount = effect.dynamicCount?.let { dyn ->
            amountEvaluator.evaluate(board, dyn, context).coerceAtLeast(0)
        } ?: effect.count

        // Token-count replacements (Doubling Season, Mondrak, Glory Dominus) apply to predefined
        // tokens exactly as to CreateTokenEffect tokens — before any substitution gets a look,
        // the same order CreateTokenExecutor uses.
        val tokenCount = com.wingedsheep.engine.core.GameLimits.cappedTokenCount(
            if (substituteController != null || TokenCreationBatch.active(context)) baseTokenCount else TokenCreationReplacementHelper.applyCountReplacements(
                board, tokenControllerId, baseTokenCount,
                predicateEvaluator = amountEvaluator.predicates
            ),
            "predefined tokens"
        )

        // Check for token creation replacement effects (e.g., Mirrormind Crown)
        val replacementResult = if (substituteController != null || TokenCreationBatch.active(context)) null else TokenCreationReplacementHelper.checkReplacement(
            state, effect, context, tokenCount, tokenControllerId, cardRegistry, staticAbilityHandler,
            predicateEvaluator = amountEvaluator.predicates
        )
        if (replacementResult != null) return replacementResult

        // "If one or more artifact tokens would be created under your control, that many 5/5 red
        // Dragon creature tokens with flying are created instead" (Draconic Visitor). Treasure,
        // Clue, Food, Map and the rest are artifact tokens, so this is the path it bites hardest.
        val prospective = prospectiveToken(cardDef, effect, tokenControllerId)
        TokenCreationReplacementHelper.findTokenSubstitution(
            board, tokenControllerId, prospective,
            predicateEvaluator = amountEvaluator.predicates,
            alreadyApplied = alreadyApplied,
            choices = context.pipeline.chosenValues,
        )?.let { lookup ->
            return when (lookup) {
                is TokenSubstitution -> substituteExecutor.createSubstituteTokens(
                    state, lookup, context, tokenCount, tokenControllerId,
                    riders = TokenRiders(tapped = effect.tapped), rootEffect = rootEffect, alreadyApplied = alreadyApplied
                )
                is TokenSubstitutionChoice ->
                    TokenCreationReplacementHelper.askForSubstitution(state, lookup, rootEffect, context, tokenCount)
            }
        }

        // Art: an explicit per-card override wins, then the art printed by the set the creating
        // card came from (so a reprint mints its own set's Treasure), then the one canonical
        // printing shared engine-wide by PredefinedTokens.
        //
        // A list, because a set may have printed the same token with several illustrations: the
        // batch is dealt out of it in order and wraps. Indexing by position in the batch keeps it
        // deterministic, so a replay re-simulates the same board. See CreateTokenExecutor.
        val sourceCard = context.sourceId
            ?.let { state.getEntity(it) }
            ?.get<CardComponent>()
        val resolvedImageUris = effect.imageUri?.let(::listOf)
            ?: tokenArtRegistry?.resolveAll(
                sourceCardDefinitionId = sourceCard?.cardDefinitionId,
                tokenName = effect.nameOverride ?: effect.tokenType,
                sourcePrintingSetCode = sourceCard?.printingSetCode,
            )?.takeIf { it.isNotEmpty() }
            ?: listOf(cardDef.metadata.imageUri)

        var newState = state
        val createdTokenIds = mutableListOf<EntityId>()
        val divertedEvents = mutableListOf<ZoneChangeEvent>()

        repeat(tokenCount) { indexInBatch ->
            val resolvedImageUri = resolvedImageUris[indexInBatch % resolvedImageUris.size]
            val (tokenId, stateWithId) = newState.newEntity()
            newState = stateWithId
            createdTokenIds.add(tokenId)

            val tokenComponent = CardComponent(
                cardDefinitionId = effect.tokenType,
                name = effect.nameOverride ?: effect.tokenType,
                manaCost = cardDef.manaCost,
                typeLine = cardDef.typeLine,
                oracleText = cardDef.oracleText,
                baseStats = cardDef.creatureStats,
                baseKeywords = cardDef.keywords,
                // A token has no mana cost unless its creator defines one (CR 202.1b) — the
                // Spellgorger Weird is a {2}{R} token — so the definition's cost is carried as
                // printed (ManaCost.ZERO when it has none). A colored token without a cost has
                // its color in its color indicator (CR 204), stored as colorIdentityOverride;
                // otherwise its colors derive from that mana cost.
                colors = cardDef.colorIdentityOverride ?: cardDef.colors,
                ownerId = tokenControllerId,
                imageUri = resolvedImageUri
            )

            var container = ComponentContainer.of(
                tokenComponent,
                TokenComponent,
                ControllerComponent(tokenControllerId),
                SummoningSicknessComponent,
                EnteredThisTurnComponent
            )

            if (effect.tapped) {
                container = container.with(TappedComponent)
            }

            // Printed keyword abilities that live on their own component rather than in
            // `baseKeywords` — toxic N above all (the Phyrexian Mite's toxic 1) — are attached the
            // same way a card's are, so a predefined token never silently loses one.
            container = com.wingedsheep.engine.core.CardEntityFactory
                .applyDefinitionDecorations(container, cardDef)

            // Transforming double-faced tokens (CR 701.51b — Incubator). The token
            // enters with its front face up; the back face's CardDefinition is
            // already auto-registered in the CardRegistry by registry.register(...).
            cardDef.backFace?.let { backFace ->
                container = container.with(
                    DoubleFacedComponent(
                        frontCardDefinitionId = cardDef.name,
                        backCardDefinitionId = backFace.name,
                        currentFace = DoubleFacedComponent.Face.FRONT
                    )
                )
            }

            // Wire up static abilities (e.g., equip bonuses, lord effects) from the
            // predefined token's CardDefinition into a ContinuousEffectSourceComponent
            // so the StateProjector applies them.
            if (staticAbilityHandler != null) {
                container = staticAbilityHandler.addContinuousEffectComponent(container, cardDef)
                container = staticAbilityHandler.addReplacementEffectComponent(container, cardDef)
            }

            newState = newState.withEntity(tokenId, container)

            newState = com.wingedsheep.engine.handlers.effects.copy.GrantedEntryCopy.applyBeforeEntry(newState, tokenId, cardRegistry, amountEvaluator.predicates, board)
            // A battlefield-entry replacement sends it elsewhere instead (Hallowed Moonlight).
            TokenEntryRedirect.divert(newState, tokenId, board, amountEvaluator.predicates, cardRegistry)?.let { diverted ->
                newState = diverted.state
                createdTokenIds.remove(tokenId)
                divertedEvents.add(diverted.event)
                return@repeat
            }
            newState = com.wingedsheep.engine.handlers.effects.BattlefieldEntry
                .place(newState, tokenControllerId, tokenId)

            // Predefined Map/Treasure/Clue/etc. tokens honor global "[filter] enter tapped"
            // replacements (Dauntless Dismantler taps an opponent's artifact token).
            newState = com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
                .applyCreatedTokenEntryTap(
                    newState, tokenId, tokenControllerId, beforeEntry = board, definedTapped = effect.tapped,
                    predicateEvaluator = amountEvaluator.predicates
                )
        }

        val events = createdTokenIds.map { tokenId ->
            ZoneChangeEvent(
                entityId = tokenId,
                entityName = effect.nameOverride ?: effect.tokenType,
                fromZone = null,
                toZone = Zone.BATTLEFIELD,
                ownerId = tokenControllerId,
                oldObject = null,
                newObject = newState.objectRef(tokenId)
            )
        }.toMutableList<com.wingedsheep.engine.core.GameEvent>()
        events.addAll(0, divertedEvents)

        // Apply "create those tokens plus an additional X token" replacements (Worldwalker
        // Helm) once for this batch. Only the original tokens are matched against the filter,
        // so the added token can't recursively re-trigger.
        val (afterAdditional, additionalEvents) = if (TokenCreationBatch.active(context)) newState to emptyList() else TokenCreationReplacementHelper
            .applyAdditionalTokenReplacements(
                // Tokens a redirect sent elsewhere were still created (Worldwalker Helm still adds).
                newState, tokenControllerId, createdTokenIds + divertedEvents.map { it.entityId }, effect.tapped,
                cardRegistry, staticAbilityHandler, amountEvaluator.predicates, board
            )
        newState = afterAdditional
        events.addAll(additionalEvents)

        // Publish the freshly-created token entity IDs to the pipeline so
        // sibling effects in a CompositeEffect can address them via
        // EffectTarget.PipelineTarget(CREATED_TOKENS, index). This is how
        // Effects.Incubate(N) puts +1/+1 counters on the token it just
        // produced without threading an entity reference through a custom executor.
        return EffectResult(
            state = newState,
            events = events,
            updatedCollections = mapOf(CREATED_TOKENS to createdTokenIds)
        )
    }

    /** Resolve X/X before replacement effects inspect the would-be token (CR 111.3). */
    internal fun definitionAtCreation(
        state: GameState,
        effect: CreatePredefinedTokenEffect,
        context: EffectContext,
    ): com.wingedsheep.sdk.model.CardDefinition? {
        val definition = cardRegistry.getCard(effect.tokenType) ?: return null
        val power = effect.dynamicPower ?: return definition
        val toughness = effect.dynamicToughness ?: return definition
        return definition.copy(
            creatureStats = com.wingedsheep.sdk.model.CreatureStats(
                amountEvaluator.evaluate(state, power, context),
                amountEvaluator.evaluate(state, toughness, context),
            )
        )
    }

    /** The would-be predefined token, for the replacements that test a token before it exists. */
    internal fun prospectiveToken(
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        effect: CreatePredefinedTokenEffect,
        tokenControllerId: EntityId
    ) = CardComponent(
        cardDefinitionId = effect.tokenType,
        name = effect.nameOverride ?: effect.tokenType,
        manaCost = cardDef.manaCost,
        typeLine = cardDef.typeLine,
        oracleText = cardDef.oracleText,
        baseStats = cardDef.creatureStats,
        baseKeywords = cardDef.keywords,
        colors = cardDef.colorIdentityOverride ?: cardDef.colors,
        ownerId = tokenControllerId
    )
}
