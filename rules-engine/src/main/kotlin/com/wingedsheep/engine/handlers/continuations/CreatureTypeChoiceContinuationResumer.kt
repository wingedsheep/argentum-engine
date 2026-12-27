package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.mergeOutputs
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.NotedCreatureTypesComponent
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.handlers.effects.library.ChooseCreatureTypePipelineExecutor

class CreatureTypeChoiceContinuationResumer(
    private val services: com.wingedsheep.engine.core.EngineServices
) : ContinuationResumerModule {

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(ChooseOptionPipelineContinuation::class, ::resumeChooseOptionPipeline),
        resumer(NoteCreatureTypePipelineContinuation::class, ::resumeNoteCreatureType),
        resumer(BecomeCreatureTypeContinuation::class, ::resumeBecomeCreatureType),
        resumer(ChooseCardTypeForProtectionContinuation::class, ::resumeChooseCardTypeForProtection),
        resumer(ChooseColorOrColorlessForProtectionContinuation::class, ::resumeChooseColorOrColorlessForProtection),
        resumer(EachPlayerChoosesCreatureTypeContinuation::class, ::resumeEachPlayerChoosesCreatureType)
    )

    /**
     * Resume after the controller chose a card type for
     * [com.wingedsheep.sdk.scripting.effects.GrantProtectionFromChosenCardTypeEffect]
     * (Pippin, Guard of the Citadel). Grants the target a floating
     * `PROTECTION_FROM_CARDTYPE_<TYPE>` keyword for the chosen duration.
     */
    fun resumeChooseCardTypeForProtection(
        state: GameState,
        continuation: ChooseCardTypeForProtectionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for card type selection")
        }

        val chosenType = continuation.cardTypes.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid card type index: ${response.optionIndex}")

        val targetId = continuation.targetId

        // Target may have left the battlefield between pause and resume.
        if (targetId !in state.getBattlefield()) {
            return checkForMore(state, emptyList())
        }

        val targetName = state.getEntity(targetId)?.get<CardComponent>()?.name ?: "creature"

        val context = EffectContext(
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.controllerId
        )
        val newState = state.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = SerializableModification.GrantProtectionFromCardType(chosenType.uppercase()),
            affectedEntities = setOf(targetId),
            duration = continuation.duration,
            context = context
        )

        val events = listOf(
            KeywordGrantedEvent(
                targetId = targetId,
                targetName = targetName,
                keyword = "Protection from ${chosenType.lowercase()}s",
                sourceName = continuation.sourceName ?: "Unknown"
            )
        )

        return checkForMore(newState, events)
    }

    /**
     * Resume after the controller chose colorless or a color for
     * [com.wingedsheep.sdk.scripting.effects.GrantProtectionFromColorlessOrChosenColorEffect]
     * (Angelic Intervention). Grants the target a floating `PROTECTION_FROM_<QUALITY>` keyword.
     */
    fun resumeChooseColorOrColorlessForProtection(
        state: GameState,
        continuation: ChooseColorOrColorlessForProtectionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for protection quality selection")
        }

        val quality = continuation.qualities.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid protection quality index: ${response.optionIndex}")

        val targetId = continuation.targetId
        if (targetId !in state.getBattlefield()) {
            return checkForMore(state, emptyList())
        }

        val targetName = state.getEntity(targetId)?.get<CardComponent>()?.name ?: "permanent"
        val context = EffectContext(
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.controllerId
        )
        val newState = state.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = SerializableModification.GrantProtectionFromColor(quality),
            affectedEntities = setOf(targetId),
            duration = continuation.duration,
            context = context
        )

        val events = listOf(
            KeywordGrantedEvent(
                targetId = targetId,
                targetName = targetName,
                keyword = "Protection from ${quality.lowercase()}",
                sourceName = continuation.sourceName ?: "Unknown"
            )
        )

        return checkForMore(newState, events)
    }

    /**
     * Resume after player chose a generic option in a pipeline context.
     *
     * Injects the chosen value into every EffectProgram on the stack
     * (via chosenValues map) so any downstream pipeline effect — including
     * ones in outer composites that wrap the choice (e.g., a ChooseOption
     * nested inside a Effects.May inside an outer CompositeEffect) — can
     * read it via EffectContext.chosenValues[storeAs].
     *
     * Special case: when storeAs == "chosenCreatureType", additionally
     * injects into the dedicated chosenCreatureType field for backward
     * compatibility with SelectFromCollectionExecutor and the
     * HasSubtypeFromVariable predicate.
     */
    fun resumeChooseOptionPipeline(
        state: GameState,
        continuation: ChooseOptionPipelineContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for generic option selection")
        }

        val chosenValue = continuation.options.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid option index: ${response.optionIndex}")

        val mirrorChosenCreatureType = continuation.storeAs ==
            ChooseCreatureTypePipelineExecutor.CHOSEN_CREATURE_TYPE_KEY

        val newState = recordChoiceOnSource(state, continuation, chosenValue).copy(
            continuationStack = injectChosenValueIntoStack(
                state.continuationStack,
                continuation.storeAs,
                chosenValue,
                mirrorChosenCreatureType = mirrorChosenCreatureType
            )
        )

        return checkForMore(newState, emptyList())
    }

    /**
     * Record a [ChooseOptionPipelineContinuation.recordSlot] choice durably on the source permanent
     * (replacing any prior value), the way the as-enters `EntersWithChoice` records it — a color as
     * a [ChoiceValue.ColorChoice], everything else as a [ChoiceValue.TextChoice]. Nothing is
     * recorded once the source is no longer the object that made the choice (CR 400.7).
     */
    private fun recordChoiceOnSource(
        state: GameState,
        continuation: ChooseOptionPipelineContinuation,
        chosenValue: String
    ): GameState {
        if (!continuation.noteCardName && continuation.recordSlot == null) return state
        val sourceId = continuation.sourceId ?: return state
        if (sourceId !in state.getBattlefield() ||
            !continuation.objectReferences.isCurrent(continuation.objectReferences.source, state)) return state
        if (continuation.noteCardName) {
            return state.updateEntity(sourceId) { container ->
                val choices = container.get<CastChoicesComponent>() ?: CastChoicesComponent()
                container.with(choices.copy(notedCardNames = choices.notedCardNames + chosenValue))
            }
        }
        val slot = continuation.recordSlot ?: return state
        val value = if (slot == ChoiceSlot.COLOR) {
            val color = Color.entries.firstOrNull { it.displayName.equals(chosenValue, ignoreCase = true) }
                ?: return state
            ChoiceValue.ColorChoice(color)
        } else {
            ChoiceValue.TextChoice(chosenValue)
        }
        return state.updateEntity(sourceId) { it.withCastChoice(slot, value) }
    }

    /**
     * Resume after the player picked a creature type for a [com.wingedsheep.sdk.scripting.effects.NoteCreatureTypeEffect].
     * Appends the chosen type to the source's [NotedCreatureTypesComponent] (creating the
     * component on demand) AND injects the chosen value into every `EffectProgram` on the
     * stack via `chosenValues[storeAs]` — same pattern as [resumeChooseOptionPipeline] so a
     * downstream pipeline step (e.g., the delayed-trigger spawn that fires "when you next cast
     * a creature spell of that type this turn") reads it the same way it would read any
     * `ChooseOption` result.
     */
    fun resumeNoteCreatureType(
        state: GameState,
        continuation: NoteCreatureTypePipelineContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for note-creature-type selection")
        }

        val chosenValue = continuation.options.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid option index: ${response.optionIndex}")

        // Source may have left play between pause and resume — guard before updating.
        val stateWithComponent = if (state.getEntity(continuation.sourceId) != null) {
            state.updateEntity(continuation.sourceId) { container ->
                val existing = container.get<NotedCreatureTypesComponent>() ?: NotedCreatureTypesComponent()
                // A secret note records *who* made it (CR 702.106b's "piece of paper kept with the
                // object"): that player is the only one who may see it, and the only one who may
                // reveal it later, even if someone else gains control of the permanent.
                val noted = existing.withAdded(chosenValue)
                container.with(
                    if (continuation.secret) noted.copy(secretTo = continuation.controllerId) else noted
                )
            }
        } else {
            state
        }

        val newState = stateWithComponent.copy(
            continuationStack = injectChosenValueIntoStack(
                stateWithComponent.continuationStack,
                continuation.storeAs,
                chosenValue
            )
        )

        return checkForMore(newState, emptyList())
    }

    /**
     * Resume after player chose a creature type for a "becomes the creature type
     * of your choice" effect. Creates a floating effect that replaces all creature
     * subtypes with the chosen type.
     */
    fun resumeBecomeCreatureType(
        state: GameState,
        continuation: BecomeCreatureTypeContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for creature type selection")
        }

        val chosenType = continuation.creatureTypes.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid creature type index: ${response.optionIndex}")

        val targetId = continuation.targetId

        // Target must still be on the battlefield
        if (targetId !in state.getBattlefield()) {
            return checkForMore(state, emptyList())
        }

        val targetCard = state.getEntity(targetId)?.get<CardComponent>()
        val targetName = targetCard?.name ?: "creature"

        // Create a floating effect that sets creature subtypes
        val context = EffectContext(
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.controllerId,
        )
        val newState = state.addFloatingEffect(
            layer = Layer.TYPE,
            modification = SerializableModification.SetCreatureSubtypes(
                subtypes = setOf(chosenType)
            ),
            affectedEntities = setOf(targetId),
            duration = continuation.duration,
            context = context
        )

        val events = listOf(
            CreatureTypeChangedEvent(
                targetId = targetId,
                targetName = targetName,
                newType = chosenType,
                sourceName = continuation.sourceName ?: "Unknown"
            )
        )

        return checkForMore(newState, events)
    }

    /**
     * Resume after a player chose a creature type for "each player chooses a creature type" effects.
     *
     * Records the chosen type, asks the next player if any remain,
     * or injects the chosen types into the EffectProgram below on the stack
     * via storedStringLists[storeAs].
     */
    fun resumeEachPlayerChoosesCreatureType(
        state: GameState,
        continuation: EachPlayerChoosesCreatureTypeContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option choice response for creature type selection")
        }

        val chosenType = continuation.creatureTypes.getOrNull(response.optionIndex)
            ?: return ExecutionResult.error(state, "Invalid creature type index: ${response.optionIndex}")

        val updatedChosenTypes = continuation.chosenTypes + chosenType

        // If there are more players, ask the next one
        if (continuation.remainingPlayers.isNotEmpty()) {
            val nextPlayer = continuation.remainingPlayers.first()
            val nextRemaining = continuation.remainingPlayers.drop(1)

            val question = { decisionId: String -> ChooseOptionDecision(
                id = decisionId,
                playerId = nextPlayer,
                prompt = "Choose a creature type",
                context = DecisionContext(
                    sourceId = continuation.sourceId,
                    sourceName = continuation.sourceName,
                    phase = DecisionPhase.RESOLUTION
                ),
                options = continuation.creatureTypes
            ) }

            val newContinuation = continuation.copy(
                currentPlayerId = nextPlayer,
                remainingPlayers = nextRemaining,
                chosenTypes = updatedChosenTypes
            )

            return state.suspendForDecision(
                question = question,
                answer = newContinuation,
                events = emptyList(),
            )
        }

        // All players have chosen — inject chosen types into EffectProgram below
        val nextFrame = state.peekContinuation()
        val newState = if (nextFrame is EffectProgram) {
            val (_, stateAfterPop) = state.popContinuation()
            stateAfterPop.pushContinuation(
                nextFrame.copy(effectContext = nextFrame.effectContext.mergeOutputs(
                    com.wingedsheep.engine.handlers.PipelineOutputs(stringLists = mapOf(continuation.storeAs to updatedChosenTypes)),
                    dedupSnapshots = true,
                ))
            )
        } else {
            state
        }

        return checkForMore(newState, emptyList())
    }

    /**
     * Copy [chosenValue] into `chosenValues[storeAs]` on every [EffectProgram] frame, so a
     * downstream pipeline step inside the same composite — or in an outer composite that wraps
     * the choice (a `ChooseOption` nested inside a `Effects.May` inside a `CompositeEffect`) —
     * reads the same value the original chooser saw. Within a program the value goes into every
     * open composite's entry as well, as it went into every per-composite frame before programs
     * existed. Non-effect frames pass through unchanged.
     *
     * Pass [mirrorChosenCreatureType] = true to also write the value into the legacy
     * `chosenCreatureType` field, kept for compatibility with `SelectFromCollectionExecutor` and
     * `HasSubtypeFromVariable` consumers that predate the generic `chosenValues` map.
     */
    private fun injectChosenValueIntoStack(
        stack: List<ContinuationFrame>,
        storeAs: String,
        chosenValue: String,
        mirrorChosenCreatureType: Boolean = false
    ): List<ContinuationFrame> = stack.map { frame ->
        if (frame !is EffectProgram) return@map frame
        val updated = frame.withOutputsEverywhere(
            com.wingedsheep.engine.handlers.PipelineOutputs(chosenValues = mapOf(storeAs to chosenValue))
        )
        // The legacy field isn't pipeline storage; an entry takes it from the frame's context.
        if (mirrorChosenCreatureType) updated.copy(effectContext = updated.effectContext.copy(chosenCreatureType = chosenValue))
        else updated
    }
}
