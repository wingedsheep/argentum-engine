package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.engine.mechanics.targeting.withTargetConstraints
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CastFromCollectionAnnounceXContinuation
import com.wingedsheep.engine.core.CastFromCollectionHalfContinuation
import com.wingedsheep.engine.core.CastFromCollectionTargetsContinuation
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.TargetRequirementInfo
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.continuations.exposeCollectionsToNextFrame
import com.wingedsheep.engine.handlers.continuations.withFreeCastFinish
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.handlers.effects.ChooserResolution
import com.wingedsheep.engine.handlers.actions.spell.CastSpellHandler
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.AfterResolveDestinationComponent
import com.wingedsheep.engine.state.components.identity.PlayWithAdditionalCostComponent
import com.wingedsheep.engine.state.components.identity.PlayWithCostIncreaseComponent
import com.wingedsheep.engine.state.components.identity.PlayWithCostReductionComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.engine.state.permissions.MayPlayPermission
import com.wingedsheep.engine.state.permissions.addMayPlayPermission
import com.wingedsheep.engine.state.permissions.removeMayPlayPermission
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import kotlin.reflect.KClass

/**
 * Executor for [CastFromCollectionWithoutPayingCostEffect].
 *
 * Reads the (typically 0..1) cards stored under [CastFromCollectionWithoutPayingCostEffect.from],
 * grants the first one free-cast permission, then casts it through the normal pipeline.
 *
 * A split card with no half chosen yet asks its caster which half first
 * ([CastFromCollectionHalfContinuation]), then runs again with the answer.
 *
 * Two paths after granting permission:
 *  - **Targetless or modal spell**: invoke `CastSpellHandler` directly. The handler pauses
 *    for X / mode prompts as needed; targetless spells (Goblin Sledder, Cultivate) resolve
 *    inline.
 *  - **Targeted spell** (`script.targetRequirements.isNotEmpty()`): build a
 *    [ChooseTargetsDecision] over the legal target pool, push a
 *    [CastFromCollectionTargetsContinuation], and pause. The resumer in
 *    `LibraryAndZoneContinuationResumer` consumes the player's picks, builds the
 *    `CastSpell` action with chosen targets, and invokes the handler.
 *
 * Empty collection → no-op. No legal targets for a required requirement → no-op (the card
 * stays where it is). Cast fails to initiate → no-op.
 *
 * Modal spells with per-mode target requirements fall back to the direct path because
 * `CastSpellHandler` already has its own modal target-selection pause flow
 * (`presentCastModalTargetDecision`) that triggers after mode selection.
 *
 * The handler is provided lazily so the executor can be constructed before
 * [com.wingedsheep.engine.core.EngineServices] has finished wiring the rest of the rules
 * engine.
 */
class CastFromCollectionWithoutPayingCostExecutor(
    private val castSpellHandlerProvider: () -> CastSpellHandler,
    private val cardRegistry: CardRegistry,
    private val targetFinder: TargetFinder
) : EffectExecutor<CastFromCollectionWithoutPayingCostEffect> {

    override val effectType: KClass<CastFromCollectionWithoutPayingCostEffect> =
        CastFromCollectionWithoutPayingCostEffect::class

    override fun execute(
        state: GameState,
        effect: CastFromCollectionWithoutPayingCostEffect,
        context: EffectContext,
    ): EffectResult {
        val cards: List<EntityId> = context.pipeline.storedCollections[effect.from].orEmpty()
        if (cards.isEmpty()) return EffectResult.success(state)
        val cardId = cards.first()
        // A suspend cost may be paid to cast the card immediately. It is not the suspend
        // special action and does not put a time counter on the card.
        if (effect.castUsing == com.wingedsheep.sdk.core.Keyword.SUSPEND) {
            val cost = state.getEntity(cardId)?.get<CardComponent>()
                ?.let { cardRegistry.getCard(it.cardDefinitionId) }
                ?.keywordAbilities?.filterIsInstance<com.wingedsheep.sdk.scripting.KeywordAbility.Suspend>()
                ?.firstOrNull()?.cost ?: return EffectResult.success(state)
            return execute(state, effect.copy(castUsing = null, payManaCost = false, alternativeManaCost = cost), context)
        }
        // `Chooser.Controller` (the default) is `context.controllerId`; the only other value a
        // printed card needs is `SourceController`, which survives the per-iteration controller
        // swap `ForEachPlayerEffect` performs (Jetsam casts from each opponent's graveyard, but
        // *you* are the caster). Anything that can't be resolved — no opponent, several opponents
        // to pick between — falls back to the iterating controller rather than pausing: this
        // executor casts inside another effect's resolution and has no window to ask.
        val controllerId = (
            ChooserResolution.resolve(state, effect.caster, context, cards)
                as? ChooserResolution.Outcome.Resolved
            )?.playerId ?: context.controllerId

        // A split card is cast as one half (CR 709.3), and an adventurer, Omen or modal double-faced card as
        // either of its spells. When no earlier spell selection said which ("you may cast the copy"), the
        // caster says so now, and the cast runs again with the answer.
        val selectedFace = context.pipeline.storedNumbers[PipelineState.spellFaceKey(effect.from)]
        val halves = if (selectedFace != null || effect.castFaceDown || effect.castTransformed) null
            else castableFaces(state, controllerId, cardId, castSpellHandlerProvider(), cardRegistry, targetFinder)
        if (halves != null && halves.isEmpty()) return EffectResult.success(state)
        if (halves != null && halves.size > 1) {
            val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }
            return EffectResult.from(state.suspendForDecision(
                SelectFromCollectionExecutor.spellFaceQuestion(
                    state, cardRegistry, controllerId, context.sourceId, sourceName, cardId, halves
                ),
                CastFromCollectionHalfContinuation(effect = effect, effectContext = context, halves = halves),
            ))
        }
        val chosenFace = selectedFace ?: halves?.single()
        val faceIndex = chosenFace?.takeIf { it >= 0 }
        val castFused = chosenFace == com.wingedsheep.engine.mechanics.SplitSpellCasts.FUSED_FACE
        val castTransformed = effect.castTransformed || chosenFace == -2
        // "Cast it transformed" needs a face to turn over to. A card with no back face — a token,
        // or a single-faced card that became a copy of a transforming one — simply isn't cast, and
        // per the CR 310.12b ruling it stays where it is (in exile, for the Siege defeat trigger)
        // rather than being cast front face up.
        if (castTransformed && !hasBackFace(state, cardId)) {
            return EffectResult.success(state)
        }

        // "Cast it by paying its [keyword] cost" (the miracle trigger): the cast announces that
        // alternative cost. A keyword this engine can't cast with this way casts nothing.
        val castUsing = effect.castUsing?.let { keyword ->
            alternativeCostFor(keyword) ?: return EffectResult.success(state)
        }

        // "By paying [cost] rather than paying its mana cost": a cost the caster can't pay means the
        // cast can't be made (CR 601.2h), so nothing is offered and the card stays where it is. The
        // cast handler charges the cost authoritatively; this only avoids starting a doomed cast.
        val alternativeCost = effect.alternativeCost
        if (alternativeCost != null &&
            !PlayerCounterPayment.canAffordSpell(state, controllerId, listOf(alternativeCost), cardId)
        ) {
            return EffectResult.success(state)
        }

        // A cast prohibition (Drannith Magistrate, a per-turn cast limit) reaches resolution-time
        // casts too: the cast never initiates and the card stays where it is.
        if (castSpellHandlerProvider().resolutionCastProhibition(
                state,
                CastSpell(
                    controllerId, cardId, faceIndex = faceIndex, castFaceDown = effect.castFaceDown, castFused = castFused,
                    useAlternativeCost = castUsing != null, alternativeCostType = castUsing,
                ),
            ) != null
        ) {
            return EffectResult.success(state)
        }

        // Check targeting *before* granting: a grant made ahead of a cast that never happens
        // would follow the card out of exile and stay live until end-of-turn cleanup. A face-down
        // spell is a vanilla 2/2 (CR 708.2) — nothing on it targets.
        val prep = if (effect.castFaceDown) TargetPrep.NotNeeded else prepareTargetSelection(
            state, cardId, controllerId, cardRegistry, targetFinder, effect.storeCastTo,
            castTransformed = castTransformed,
            faceIndex = faceIndex,
            castFused = castFused,
        )
        if (prep is TargetPrep.NoLegalTargets) {
            // CR 601.2c — if no legal targets exist for a required slot, the cast can't
            // initiate; the chosen card simply stays where it is.
            return EffectResult.success(state)
        }

        // payManaCost casts route through the normal cost (Kaervek, the Punisher — "you may cast
        // the copy"); only the free-cast path stamps PlayWithoutPayingCostComponent. Both grant a
        // MayPlayPermission so the card is castable from its current (e.g. exile) zone.
        val (permId, newState) = grantFreeCast(
            state = state,
            cardId = cardId,
            controllerId = controllerId,
            sourceId = context.sourceId,
            withoutPayingCost = !effect.payManaCost && effect.alternativeManaCost == null,
            castTransformed = castTransformed,
            insteadOfGraveyard = effect.insteadOfGraveyard?.takeIf {
                effect.redirectSpellTypes.isEmpty() || matchesRedirectType(
                    state, cardId, effect, faceIndex, castTransformed, castFused
                )
            },
            faceIndex = faceIndex,
            alternativeCost = alternativeCost,
            additionalManaCost = effect.additionalManaCost,
            alternativeManaCost = effect.alternativeManaCost,
            costReduction = effect.costReduction,
            castFaceDown = effect.castFaceDown,
            turnsFaceUpInstead = effect.turnsFaceUpInstead,
            withAnyManaType = effect.withAnyManaType,
        )

        if (prep is TargetPrep.NeedsTargets) {
            val pending = prep.continuation.copy(
                grantedPermissionId = permId, alternativeCostType = castUsing,
                stampedAlternativeManaCost = effect.alternativeManaCost != null,
            )
            val asked = askXThenTargets(
                newState,
                CastSpell(
                    controllerId, cardId, faceIndex = faceIndex, castFused = castFused,
                    useAlternativeCost = castUsing != null, alternativeCostType = castUsing, askCostLeg = true,
                ),
                castSpellHandlerProvider(), prep.question, pending, castTransformed,
            )
            return if (asked.error == null) EffectResult.from(asked)
                else EffectResult.success(revokeFreeCast(newState, cardId, permId, pending.stampedAlternativeManaCost))
        }

        // No targets needed (or modal — CastSpellHandler will handle per-mode targets).
        return invokeCast(newState, controllerId, cardId, permId, emptyList(), effect.storeCastTo, faceIndex, effect.castFaceDown, castFused, castUsing,
            stampedAlternativeManaCost = effect.alternativeManaCost != null)
    }

    /** An Adventure or modal back face can have a different type from the targeted card. */
    private fun matchesRedirectType(
        state: GameState, cardId: EntityId, effect: CastFromCollectionWithoutPayingCostEffect,
        faceIndex: Int?, castTransformed: Boolean, castFused: Boolean
    ): Boolean {
        if (effect.castFaceDown) return com.wingedsheep.sdk.core.CardType.CREATURE in effect.redirectSpellTypes
        val card = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        val definition = cardRegistry.getCard(card.cardDefinitionId) ?: return false
        val types = when {
            castFused -> com.wingedsheep.engine.mechanics.SplitSpellCasts.fusedDefinition(definition).typeLine
            castTransformed -> definition.backFace?.typeLine
            faceIndex != null -> definition.cardFaces.getOrNull(faceIndex)?.typeLine
            else -> definition.typeLine
        }
        return types?.cardTypes?.any { it in effect.redirectSpellTypes } == true
    }

    /** True when [cardId]'s definition has a back face to be cast transformed as. */
    private fun hasBackFace(state: GameState, cardId: EntityId): Boolean {
        val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return false
        return cardRegistry.getCard(cardComponent.cardDefinitionId)?.backFace != null
    }

    private fun invokeCast(
        state: GameState,
        casterId: EntityId,
        cardId: EntityId,
        grantedPermissionId: EntityId,
        targets: List<com.wingedsheep.engine.state.components.stack.ChosenTarget>,
        storeCastTo: String?,
        faceIndex: Int?,
        castFaceDown: Boolean = false,
        castFused: Boolean = false,
        alternativeCostType: AlternativeCostType? = null,
        stampedAlternativeManaCost: Boolean = false,
    ): EffectResult {
        val castCollections = storeCastTo?.let { mapOf(it to listOf(cardId)) } ?: emptyMap()
        val stateForCast = state.copy(priorityPlayerId = casterId)
        val castResult = castSpellHandlerProvider().execute(
            stateForCast,
            CastSpell(
                casterId, cardId, targets, faceIndex = faceIndex, castFaceDown = castFaceDown, castFused = castFused,
                useAlternativeCost = alternativeCostType != null, alternativeCostType = alternativeCostType,
                askCostLeg = true,
            ),
        )

        if (castResult.error != null) {
            return EffectResult.success(revokeFreeCast(state, cardId, grantedPermissionId, stampedAlternativeManaCost))
        }

        // Paused inside the cast (a mode, X, kicker): the card is published to the program frame
        // beneath, or the grant revoked, once those questions settle whether it was cast.
        if (castResult.pendingDecision != null) {
            return EffectResult.propagatePause(
                castResult.state.withFreeCastFinish(stateForCast, CastFromCollectionTargetsContinuation(
                    cardId = cardId, casterId = casterId, storeCastTo = storeCastTo,
                    grantedPermissionId = grantedPermissionId, stampedAlternativeManaCost = stampedAlternativeManaCost,
                )),
                castResult.events,
            )
        }

        // Cast: publish the card to the program frame beneath, and on the result so a synchronous
        // caller folds it in directly. An enclosing Effects.IfYouDo gates "if you do" on it (Kaervek).

        // CastSpellHandler already detected + stacked this cast's triggers; propagate the flag so a
        // resuming caller (e.g. the gated Effects.May resumer -> SubmitDecisionHandler) doesn't re-scan
        // the SpellCastEvent and double-fire "whenever you cast a spell" triggers.
        return EffectResult.success(exposeCollectionsToNextFrame(castResult.state, castCollections), castResult.events)
            .copy(
                updatedCollections = castCollections,
            )
    }

    /** Outcome of [prepareTargetSelection] for a synthesized free/granted cast. */
    sealed interface TargetPrep {
        /** Targetless or modal spell — invoke `CastSpellHandler` directly; it drives any further prompts. */
        data object NotNeeded : TargetPrep

        /** A required target slot has no legal targets — the cast can't initiate (CR 601.2c). */
        data object NoLegalTargets : TargetPrep

        /** Describe a question and its answer operation; the caller grants permission before suspending. */
        data class NeedsTargets(
            val question: (String) -> ChooseTargetsDecision,
            val continuation: CastFromCollectionTargetsContinuation,
        ) : TargetPrep
    }

    companion object {
        /**
         * Whether [casterId] could cast [cardId] right now as spell face [face] (`-1` the card as
         * it is, `-2` its modal back face, [com.wingedsheep.engine.mechanics.SplitSpellCasts.FUSED_FACE]
         * fused, `n >= 0` its `cardFaces[n]`), during a resolution that ignores timing: no cast
         * prohibition stops it, and every required target slot has enough legal targets
         * (CR 601.2c). The "if able" test of a required spell selection — the same two checks
         * [execute] makes before it starts the cast.
         */
        fun faceCastable(
            state: GameState,
            casterId: EntityId,
            cardId: EntityId,
            face: Int,
            castSpellHandler: CastSpellHandler,
            cardRegistry: CardRegistry,
            targetFinder: TargetFinder,
        ): Boolean {
            val faceIndex = face.takeIf { it >= 0 }
            val castFused = face == com.wingedsheep.engine.mechanics.SplitSpellCasts.FUSED_FACE
            if (castSpellHandler.resolutionCastProhibition(
                    state, CastSpell(casterId, cardId, faceIndex = faceIndex, castFused = castFused)
                ) != null
            ) return false
            return prepareTargetSelection(
                state, cardId, casterId, cardRegistry, targetFinder,
                castTransformed = face == -2, faceIndex = faceIndex, castFused = castFused,
            ) !is TargetPrep.NoLegalTargets
        }

        /**
         * The spells card [cardId] could be cast as right now by [casterId] during a resolution
         * ([faceCastable]), as face keys: either half of a split card (CR 709.3) — fused too, when it is in
         * their hand and has fuse (CR 702.102a) — or the card itself, the Adventure or Omen on it, or the back
         * face of a modal double-faced card (CR 712.8b). Only those with mana value [maxManaValue] or less,
         * for cascade and discover, which judge the resulting spell (CR 702.85a, 701.57a). Empty when none
         * can be cast; null when the card is only one spell, so there is nothing to choose. Like
         * [faceCastable], this doesn't price a cast that is paid for.
         */
        fun castableFaces(
            state: GameState,
            casterId: EntityId,
            cardId: EntityId,
            castSpellHandler: CastSpellHandler,
            cardRegistry: CardRegistry,
            targetFinder: TargetFinder,
            maxManaValue: Int? = null,
        ): List<Int>? {
            val definition = state.getEntity(cardId)?.get<CardComponent>()
                ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: return null
            val split = com.wingedsheep.engine.mechanics.SplitSpellCasts
            val faces = buildList {
                if (!definition.isSplit) add(-1 to definition.manaCost)
                definition.backFace?.takeIf { definition.layout == com.wingedsheep.sdk.model.CardLayout.MODAL_DFC && !it.typeLine.isLand }
                    ?.let { add(-2 to it.manaCost) }
                if (!definition.isPreparation) definition.cardFaces.forEachIndexed { index, face ->
                    if (!face.typeLine.isLand) add(index to face.manaCost)
                }
                if (definition.isSplit && split.hasFuse(definition) && cardId in state.getHand(casterId)) {
                    add(split.FUSED_FACE to split.fusedDefinition(definition).manaCost)
                }
            }
            if (!definition.isSplit && faces.size == 1) return null
            return faces.filter { (face, cost) ->
                (maxManaValue == null || cost.cmc <= maxManaValue) &&
                    faceCastable(state, casterId, cardId, face, castSpellHandler, cardRegistry, targetFinder)
            }.map { it.first }
        }

        /**
         * The [AlternativeCostType] a [CastFromCollectionWithoutPayingCostEffect.castUsing] keyword
         * announces, or null when the engine can't cast with that keyword this way. Miracle is the
         * one cost that is cast only like this: its trigger is the sole way to pay it (CR 702.94a).
         */
        fun alternativeCostFor(keyword: Keyword): AlternativeCostType? = when (keyword) {
            Keyword.MIRACLE -> AlternativeCostType.MIRACLE
            else -> null
        }

        /**
         * Pause for the targets of a synthesized cast — after its X, when the caster still has one to
         * announce (CR 601.2b, then 601.2c): a target count that reads X (Avacyn's Judgment cast for
         * its madness cost, a cascaded Firestorm) can't be offered without it. An error, and no
         * question, when no value of X can be paid: the caller treats it as a cast that failed.
         */
        fun askXThenTargets(
            state: GameState,
            cast: CastSpell,
            castSpellHandler: CastSpellHandler,
            targetQuestion: (String) -> ChooseTargetsDecision,
            pending: CastFromCollectionTargetsContinuation,
            castTransformed: Boolean,
            events: List<com.wingedsheep.engine.core.GameEvent> = emptyList(),
        ): com.wingedsheep.engine.core.ExecutionResult {
            val asking = state.withPriority(cast.playerId)
            return when (val x = castSpellHandler.unannouncedX(state, cast)) {
                null -> asking.suspendForDecision(targetQuestion, pending, events)
                CastSpellHandler.UnannouncedX.Impossible ->
                    com.wingedsheep.engine.core.ExecutionResult.error(state, "Cannot pay additional cost: no value of X can be paid")
                is CastSpellHandler.UnannouncedX.Question -> asking.suspendForDecision(
                    x.ask, CastFromCollectionAnnounceXContinuation(pending, castTransformed = castTransformed), events
                )
            }
        }

        /**
         * Grant [controllerId] a one-shot cast of [cardId] from its current zone: a
         * [MayPlayPermission] covering the card and — unless [withoutPayingCost] is false
         * (Kaervek's "you may cast the copy", paying its cost) — a [PlayWithoutPayingCostComponent]
         * making the cast free. Returns the permission id so a cast that never happens can revoke
         * exactly this grant via [revokeFreeCast].
         *
         * Callers must only grant once the cast is known to be attemptable
         * ([prepareTargetSelection] first): the component is zone-agnostic and lives until
         * end-of-turn cleanup, so a leftover grant would let the card be cast for free from
         * wherever it lands (hand, library, exile).
         */
        fun grantFreeCast(
            state: GameState,
            cardId: EntityId,
            controllerId: EntityId,
            sourceId: EntityId?,
            withoutPayingCost: Boolean = true,
            castTransformed: Boolean = false,
            insteadOfGraveyard: AfterResolveDestination? = null,
            faceIndex: Int? = null,
            alternativeCost: AdditionalCost? = null,
            additionalManaCost: ManaCost? = null,
            alternativeManaCost: ManaCost? = null,
            costReduction: Int = 0,
            castFaceDown: Boolean = false,
            turnsFaceUpInstead: Boolean = false,
            withAnyManaType: Boolean = false,
        ): Pair<EntityId, GameState> {
            val (permId, withPermId) = state.newEntity()
            var stamped = if (!withoutPayingCost) withPermId else withPermId.updateEntity(cardId) { container ->
                container.with(PlayWithoutPayingCostComponent(controllerId = controllerId))
            }
            // "By paying [cost] rather than paying its mana cost": the mana cost is waived above and
            // the substitute is owed through the same runtime-cost stamp Cruelclaw's discard uses, so
            // CastSpellHandler validates and pays it with the spell's other additional costs.
            if (alternativeCost != null) {
                stamped = stamped.updateEntity(cardId) { container ->
                    container.with(PlayWithAdditionalCostComponent(controllerId, listOf(alternativeCost)))
                }
            }
            // "By paying {R}{R} in addition to its other costs": an additional mana cost (CR 601.2f),
            // owed through the same runtime cost-increase stamp as Soul Partition's tax so the
            // totaller adds it on top of the mana cost and every other increase.
            if (additionalManaCost != null) {
                stamped = stamped.updateEntity(cardId) { container ->
                    container.with(PlayWithCostIncreaseComponent(controllerId, additionalManaCost))
                }
            }
            // "By paying {1} rather than paying its mana cost" (Jadzi): a fixed alternative mana cost
            // (CR 118.9) through the stamp madness and airbend use. CastCostTotaller swaps it in for
            // the printed cost in any zone while this grant's permission lives; SpellCaster strips
            // it once the cast is made.
            if (alternativeManaCost != null) {
                stamped = stamped.updateEntity(cardId) { container ->
                    container.with(
                        PlayWithFixedAlternativeManaCostComponent(controllerId, alternativeManaCost, grantedPermissionId = permId)
                    )
                }
            }
            // "It costs {4} less to cast this way" (Uvilda): a reduction honoured only while this
            // grant's permission lives; SpellCaster strips it once the cast is made.
            if (costReduction > 0) {
                stamped = stamped.updateEntity(cardId) { container ->
                    container.with(PlayWithCostReductionComponent(controllerId, costReduction, grantedPermissionId = permId))
                }
            }
            // The cast-this-way rider rides the card, not the permission, so it survives the move
            // onto the stack and is still there when StackResolver picks the spell's destination.
            // Stamped here rather than by the caller so every entry point that grants a
            // synthesized cast — inline, post-target-pause, the any-number loop — carries it.
            if (insteadOfGraveyard != null) {
                stamped = stamped.updateEntity(cardId) { container ->
                    container.with(AfterResolveDestinationComponent(destination = insteadOfGraveyard))
                }
            }
            val stateWithPerm = stamped
            val granted = stateWithPerm.addMayPlayPermission(
                MayPlayPermission(
                    id = permId,
                    cardIds = setOf(cardId),
                    controllerId = controllerId,
                    sourceId = sourceId,
                    castTransformed = castTransformed,
                    castFaceDown = castFaceDown,
                    turnsFaceUpInstead = turnsFaceUpInstead,
                    castFaceIndex = faceIndex,
                    // "And mana of any type can be spent to cast that spell" (Summon: Esper
                    // Valigarmanda): the rider rides this one-shot grant, so CastCostPayer relaxes
                    // exactly this cast's pips (CR 118.14) and nothing outlives it.
                    withAnyManaType = withAnyManaType,
                    timestamp = stateWithPerm.timestamp,
                )
            )
            return permId to granted
        }

        /** Undo [grantFreeCast] when the synthesized cast didn't happen after all. */
        fun revokeFreeCast(
            state: GameState,
            cardId: EntityId,
            permissionId: EntityId?,
            stampedAlternativeManaCost: Boolean = false,
        ): GameState {
            val withoutPermission = permissionId?.let { state.removeMayPlayPermission(it) } ?: state
            return withoutPermission.updateEntity(cardId) { container ->
                container.without<PlayWithoutPayingCostComponent>()
                    // A cast that never initiated must not leave its destination rider behind on
                    // a card still sitting in exile or a graveyard: the next time that card was
                    // cast by any means it would silently skip the graveyard.
                    .without<AfterResolveDestinationComponent>()
                    // Nor its substitute cost, which would otherwise be owed by a later cast.
                    .without<PlayWithAdditionalCostComponent>()
                    .without<PlayWithCostIncreaseComponent>()
                    .without<PlayWithCostReductionComponent>()
                    // Only a cost this grant stamped: an airbend or madness cost the card already
                    // carried belongs to that other permission and must survive.
                    .let { if (stampedAlternativeManaCost) it.without<PlayWithFixedAlternativeManaCostComponent>() else it }
            }
        }

        /**
         * Determine whether a synthesized cast of [cardId] must pause for target selection first.
         *
         * Synthesized casts (Cascade, Discover, Sunbird's Invocation, …) can't carry targets
         * through the `CastSpell` action — there is no client action to supply them — and
         * `CastSpellHandler.validate` rejects `targets = []` for required slots (and `execute`,
         * invoked directly, would silently put the spell on the stack untargeted). Non-modal
         * spells with target requirements therefore need a [ChooseTargetsDecision] surfaced
         * before the cast. Modal spells fall through to [TargetPrep.NotNeeded] because
         * `CastSpellHandler` has its own per-mode target-selection pause after mode choice.
         *
         * Includes the aura's enchant target: an Aura carries its target in `auraTarget`, not in
         * `targetRequirements`, so a free-cast Aura (Pacifism) would otherwise reach
         * CastSpellHandler with no target. Mirrors CastSpellHandler's own
         * `targetRequirements + auraTarget` union.
         *
         * [castTransformed] reads all of that off the **back** face instead, because that is the
         * face the spell will have on the stack (CR 712.8c) — the same rule that makes a disturb
         * cast's targets come from the back face.
         */
        fun prepareTargetSelection(
            state: GameState,
            cardId: EntityId,
            casterId: EntityId,
            cardRegistry: CardRegistry,
            targetFinder: TargetFinder,
            storeCastTo: String? = null,
            castTransformed: Boolean = false,
            faceIndex: Int? = null,
            castFused: Boolean = false,
            xValue: Int? = null,
        ): TargetPrep {
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>()
            val printedDef = cardComponent?.let { cardRegistry.getCard(it.cardDefinitionId) }
            val cardDef = if (castFused && printedDef != null) com.wingedsheep.engine.mechanics.SplitSpellCasts.fusedDefinition(printedDef) else if (castTransformed) printedDef?.backFace ?: printedDef else printedDef
            val selectedFace = faceIndex?.let { printedDef?.cardFaces?.getOrNull(it) }
            val script = selectedFace?.script ?: cardDef?.script
            val isModalSpell = script?.spellEffect is ModalEffect
            // "Target creature with mana value X or less" reads the announced X; before it is known, any could be one.
            val announced = com.wingedsheep.engine.handlers.PredicateContext(controllerId = casterId, sourceId = cardId, xValue = xValue)
            // A target "of an opponent's choice" is asked for by the cast handler, not here; the cast
            // still can't be made when no opponent could choose one (CR 601.2c).
            val (opponentChosen, targetRequirements) = buildList {
                addAll(script?.targetRequirements.orEmpty())
                script?.castAuraTarget?.let { add(it) }
            }.applyTextReplacement(TextChanges.forSpell(state, cardId))
                .partition(com.wingedsheep.engine.mechanics.targeting.ControllingOpponentTargets::isOpponentChosen)
            val opponentCannotChoose = opponentChosen.any { requirement ->
                val legal = targetFinder.findLegalTargets(
                    state, requirement, casterId, cardId, targetingSourceType = TargetingSourceType.SPELL, pipelineContext = announced,
                )
                legal.size < requirement.effectiveMinCount || com.wingedsheep.engine.mechanics.targeting
                    .ControllingOpponentTargets.nobodyCanChoose(state, requirement, casterId, legal)
            }
            if (opponentCannotChoose) return TargetPrep.NoLegalTargets
            if (isModalSpell || targetRequirements.isEmpty()) {
                return TargetPrep.NotNeeded
            }

            val legalTargetsMap = mutableMapOf<Int, List<EntityId>>()
            val requirementInfos = targetRequirements.mapIndexed { index, requirement ->
                val legal = targetFinder.findLegalTargets(
                    state = state,
                    requirement = requirement,
                    controllerId = casterId,
                    sourceId = cardId,
                    targetingSourceType = TargetingSourceType.SPELL,
                    pipelineContext = announced,
                ) - cardId // It is on the stack as targets are chosen, never its own target (CR 601.2a, 115.5).
                val compatible = com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.eligible(state, legal, requirement)
                legalTargetsMap[index] = compatible
                // A dynamic count ("up to X targets", Avacyn's Judgment's madness cap) reads the
                // announced X and the card being cast, as cast validation does.
                val bounds = com.wingedsheep.engine.mechanics.targeting.DynamicTargetCount.bounds(requirement, xValue) { amount ->
                    targetFinder.predicateEvaluator.amounts.evaluate(
                        state, amount,
                        com.wingedsheep.engine.handlers.EffectContext(sourceId = cardId, controllerId = casterId, xValue = xValue),
                    )
                }
                TargetRequirementInfo(
                    index = index,
                    description = requirement.description,
                    mustDifferFromEarlier = requirement is com.wingedsheep.sdk.scripting.targets.TargetOther,
                    minTargets = bounds.min,
                    maxTargets = bounds.max?.let { minOf(it, compatible.size) }
                        ?: if (requirement.unlimited) compatible.size else requirement.count,
                ).withTargetConstraints(state, requirement, compatible)
            }
            // Fewer legal targets than a requirement's minimum — none for a mandatory one, or fewer
            // than an announced X for "X target …" — and the cast can't be made (CR 601.2c).
            val mandatoryRequirementHasNoTargets = requirementInfos.any { info ->
                info.minTargets > legalTargetsMap[info.index].orEmpty().size
            }
            if (mandatoryRequirementHasNoTargets) {
                return TargetPrep.NoLegalTargets
            }
            // Nothing can be chosen (an announced X of 0 capped every requirement): cast untargeted.
            // Only once X is known — before that an X-read cap is a placeholder.
            if (xValue != null && requirementInfos.all { it.maxTargets == 0 && it.minTargets == 0 }) {
                return TargetPrep.NotNeeded
            }

            // Name the face being cast — a transformed cast prompts for "Deluge of the Dead",
            // not for the front face the player exiled.
            val cardName = selectedFace?.name ?: (if (castTransformed) cardDef?.name else null) ?: cardComponent?.name ?: "spell"
            val question = { decisionId: String -> ChooseTargetsDecision(
                id = decisionId,
                playerId = casterId,
                prompt = "Choose targets for $cardName",
                context = DecisionContext(
                    sourceId = cardId,
                    sourceName = cardName,
                    phase = DecisionPhase.CASTING,
                ),
                targetRequirements = com.wingedsheep.engine.mechanics.targeting.RequiredTargets.describe(
                    state, casterId, requirementInfos, legalTargetsMap
                ),
                legalTargets = com.wingedsheep.engine.mechanics.targeting.RequiredTargets.forDecision(
                    state, casterId, requirementInfos, legalTargetsMap
                ),
                canCancel = false,
            ) }
            val continuation = CastFromCollectionTargetsContinuation(
                cardId = cardId,
                casterId = casterId,
                storeCastTo = storeCastTo,
                faceIndex = faceIndex,
                castFused = castFused,
            )
            return TargetPrep.NeedsTargets(question, continuation)
        }

    }
}
