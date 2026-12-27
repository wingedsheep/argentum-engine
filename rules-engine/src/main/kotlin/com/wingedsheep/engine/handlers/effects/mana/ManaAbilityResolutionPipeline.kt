package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.PermanentTappedForManaEvent
import com.wingedsheep.engine.core.permanentTappedForManaEvent
import com.wingedsheep.engine.core.ManaAddedEvent
import com.wingedsheep.engine.event.SourceTriggerDoublers
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.mana.matchesTap
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutorRegistry
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.BonusManaRecipient
import com.wingedsheep.sdk.scripting.AdditionalManaOnTap
import com.wingedsheep.sdk.scripting.DampLandManaProduction
import com.wingedsheep.sdk.scripting.TappedForManaType

/**
 * Everything that happens *after* a mana ability's own effect has resolved: the Damping Sphere
 * replacement, the triggered mana abilities that key off the tap, the "a land was tapped for mana"
 * event, and the any-color tap bonuses.
 *
 * There are two ways into this. A mana ability whose produced color is already known resolves in
 * one step inside `ActivateAbilityHandler`. One that must ask ("{T}: Add one mana of any color"
 * activated without a `manaColorChoice` — the path the AI and the gym always take) pauses for a
 * color decision and finishes inside
 * [com.wingedsheep.engine.handlers.continuations.ColorChoiceContinuationResumer]. Both call the
 * same two entry points here, in the same order, so the pausing path is not a lossy subset of the
 * synchronous one — Damping Sphere, Fertile Ground, Overabundance's damage rider and Twinflame
 * Travelers' doubling all apply either way.
 */
class ManaAbilityResolutionPipeline(
    private val cardRegistry: CardRegistry,
    private val conditionEvaluator: ConditionEvaluator,
    private val effectExecutorRegistry: EffectExecutorRegistry,
    private val predicateEvaluator: PredicateEvaluator,
    private val dynamicAmountEvaluator: DynamicAmountEvaluator
) {

    private val tappedForManaBonusResolver =
        TappedForManaBonusResolver(cardRegistry, dynamicAmountEvaluator)
    private val sourceTriggerDoublers =
        SourceTriggerDoublers(cardRegistry, predicateEvaluator, conditionEvaluator)

    /** The state after [applyLandManaDampening], and whether the replacement actually applied. */
    data class Dampening(val state: GameState, val dampened: Boolean)

    private data class AdditionalManaResult(
        val state: GameState,
        val events: List<GameEvent>,
        val choices: List<com.wingedsheep.engine.core.AnyColorTapBonus> = emptyList()
    )

    /**
     * Damping Sphere: "If a land is tapped for two or more mana, it produces {C} instead of any
     * other type and amount." Compares the tapper's pool across the mana ability's resolution
     * ([stateBeforeEffect] → [state]) rather than reading the effect, so it catches every shape of
     * multi-mana land — including one whose amount was only decided at resolution.
     *
     * The caller is responsible for reporting the replacement: when [Dampening.dampened] is true
     * the produced mana is one colorless, whatever the ability said it would be.
     */
    fun applyLandManaDampening(
        stateBeforeEffect: GameState,
        state: GameState,
        sourceCard: CardComponent?,
        tapperId: EntityId,
        sourceIsLand: Boolean = sourceCard?.typeLine?.isLand == true,
    ): Dampening {
        if (!sourceIsLand) return Dampening(state, false)
        if (!hasDampLandManaProduction(state)) return Dampening(state, false)

        val oldPool = stateBeforeEffect.getEntity(tapperId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
        val newPool = state.getEntity(tapperId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
        val totalManaProduced = (newPool.white - oldPool.white) +
            (newPool.blue - oldPool.blue) +
            (newPool.black - oldPool.black) +
            (newPool.red - oldPool.red) +
            (newPool.green - oldPool.green) +
            (newPool.colorless - oldPool.colorless) +
            (newPool.restrictedMana.size - oldPool.restrictedMana.size)
        if (totalManaProduced < 2) return Dampening(state, false)

        // Replace with 1 colorless mana: revert to old pool + 1 colorless.
        // Restricted mana and mana-source provenance the player had floating before this
        // activation are preserved — Damping Sphere only replaces what the land just
        // produced, not what was already in the pool. The replacement colorless carries no
        // provenance (it comes from the replacement effect, not the land).
        val dampenedPool = oldPool.copy(colorless = oldPool.colorless + 1)
        return Dampening(state.updateEntity(tapperId) { it.with(dampenedPool) }, true)
    }

    /**
     * The tap payoffs, in resolution order: aura bonuses attached to the source
     * ([AdditionalManaOnTap] — Elvish Guidance), global "whenever a matching source is tapped for
     * mana" statics ([AdditionalManaOnSourceTap] — Lavaleaper, Badgermole Cub, Overabundance), the
     * [PermanentTappedForManaEvent] that non-mana "whenever you tap a [permanent] for mana" triggers watch
     * (Forbidden Orchard), and finally the any-color tap bonuses (Fertile Ground), which may pause
     * for a color decision.
     *
     * [producedColors] and [producedColorless] describe the whole ability, before any tap bonuses.
     * [manaEvent] alone can report just the first part of a composite like "{T}: Add {G}{U}".
     * [carriedEvents] already includes [manaEvent] or its dampened replacement.
     */
    fun finishTapBonuses(
        state: GameState,
        sourceId: EntityId,
        sourceCard: CardComponent?,
        tapperId: EntityId,
        manaEvent: ManaAddedEvent?,
        carriedEvents: List<GameEvent>,
        producedColors: Set<Color> = manaEvent.producedColors(),
        producedColorless: Boolean = (manaEvent?.colorless ?: 0) > 0,
    ): ExecutionResult {
        val onTap = resolveAdditionalManaOnTap(state, sourceId, tapperId, carriedEvents)
        val onSourceTap = resolveAdditionalManaOnSourceTap(
            onTap.state, sourceId, tapperId, producedColors, producedColorless, onTap.events
        )
        var allManaEvents = onSourceTap.events

        // "Whenever you tap a land for mana" triggers (Forbidden Orchard) watch this event; the
        // auto-pay paths emit the same one through `tapForMana`. Only a mana ability with {T} in
        // its cost taps the land for mana — a tapped source is how that shows here, since the
        // color-choice resume path no longer holds the activation's TappedEvent. One that its own
        // ability sacrificed (Gemstone Mine's last counter) left the battlefield tapped.
        val source = onSourceTap.state.getEntity(sourceId)
        if (source?.has<TappedComponent>() == true ||
            source?.get<LastKnownPermanentComponent>()?.snapshot?.wasTapped == true
        ) {
            permanentTappedForManaEvent(onSourceTap.state, sourceId, tapperId, producedColors)
                ?.let { allManaEvents = allManaEvents + it }
        }

        val anyColorBonuses = tappedForManaBonusResolver.collect(onSourceTap.state, sourceId, tapperId)
        return tappedForManaBonusResolver.drive(onSourceTap.state, onSourceTap.choices + anyColorBonuses, allManaEvents)
    }

    /**
     * After a mana ability resolves on a permanent, check for auras attached to it
     * that have [AdditionalManaOnTap] (e.g., Elvish Guidance). These are triggered mana
     * abilities that resolve immediately without using the stack.
     */
    private fun resolveAdditionalManaOnTap(
        state: GameState,
        sourceId: EntityId,
        controllerId: EntityId,
        existingEvents: List<GameEvent>
    ): AdditionalManaResult {
        var currentState = state
        val events = existingEvents.toMutableList()

        // Find all auras attached to the source permanent
        for (entityId in currentState.getBattlefield()) {
            val container = currentState.getEntity(entityId) ?: continue
            val attachedTo = container.get<AttachedToComponent>()
            if (attachedTo?.targetId != sourceId) continue

            val card = container.get<CardComponent>() ?: continue
            val cardDef = currentState.functioningCardDefinition(entityId, cardRegistry) ?: continue

            // Check each static ability for AdditionalManaOnTap
            for (staticAbility in cardDef.script.staticAbilities.withTextChangesOf(currentState, entityId)) {
                val additionalMana = staticAbility as? AdditionalManaOnTap ?: continue

                // The controller of the enchanted land gets the mana
                val landController = currentState.getEntity(sourceId)
                    ?.get<ControllerComponent>()?.playerId ?: controllerId

                val context = EffectContext(
                    sourceId = entityId,
                    controllerId = landController,
                    targets = emptyList(),
                    xValue = null
                )

                val amount = dynamicAmountEvaluator.evaluate(currentState, additionalMana.amount, context)
                if (amount <= 0) continue

                // Resolve the color: if the ability specifies null, read the aura's chosen color.
                // If no color is chosen (e.g., somehow on battlefield without a choice), skip.
                val printedColor = additionalMana.color ?: container.chosenColor() ?: continue

                // Triggered mana ability — apply AdditionalSourceTriggers doublers
                // (e.g., Twinflame Travelers) so the bonus fires N+1 times.
                val auraController = currentState.projectedState.getController(entityId) ?: landController
                val manaColor = currentState.projectedState.coloredManaReplacement(auraController) ?: printedColor
                val extraFirings = countAdditionalSourceTriggerDoublers(currentState, entityId, auraController)
                val firings = 1 + extraFirings
                // The aura is the source of this mana (CR 106.3), so a snow aura's bonus is snow
                // mana whatever the land is (Glittering Frost).
                val snowAura = ManaProvenanceTracker.isSnowSource(currentState, entityId)
                repeat(firings) {
                    currentState = currentState.updateEntity(landController) { c ->
                        val pool = c.get<ManaPoolComponent>() ?: ManaPoolComponent()
                        val added = pool.add(manaColor, amount)
                        c.with(if (snowAura) added.markSnow(manaColor, amount) else added)
                    }

                    events.add(ManaAddedEvent(
                        playerId = landController,
                        sourceId = entityId,
                        sourceName = card.name,
                        white = if (manaColor == Color.WHITE) amount else 0,
                        blue = if (manaColor == Color.BLUE) amount else 0,
                        black = if (manaColor == Color.BLACK) amount else 0,
                        red = if (manaColor == Color.RED) amount else 0,
                        green = if (manaColor == Color.GREEN) amount else 0,
                        colorless = 0
                    ))
                }
            }
        }

        return AdditionalManaResult(currentState, events)
    }

    /**
     * After a permanent's mana ability resolves, check for [AdditionalManaOnSourceTap]
     * statics anywhere on the battlefield whose `sourceFilter` matches the tapped source.
     * Each match adds bonus mana to the pool of its [AdditionalManaOnSourceTap.recipient].
     *
     * Filter matching uses projected state so animated creature-lands and typeshifted
     * lands count under their projected types (Rule 613.1). The static-ability source's
     * controller is read from projected state so control-changing effects (Annex,
     * Ray of Command) correctly transfer the "you tap" condition along with the permanent.
     *
     * Triggered mana ability — resolves immediately without using the stack (Rule 605).
     */
    private fun resolveAdditionalManaOnSourceTap(
        state: GameState,
        sourceId: EntityId,
        tappingPlayerId: EntityId,
        producedColors: Set<Color>,
        producedColorless: Boolean,
        existingEvents: List<GameEvent>
    ): AdditionalManaResult {
        state.getEntity(sourceId) ?: return AdditionalManaResult(state, existingEvents)

        val producedColor = producedColors.firstOrNull()
        val choices = mutableListOf<com.wingedsheep.engine.core.AnyColorTapBonus>()

        var currentState = state
        val events = existingEvents.toMutableList()

        // Printed statics on the battlefield, plus statics granted at runtime. The grant channel is
        // what lets a *spell* create one of these at all — High Tide has no permanent to print it
        // on and grants it to its controller for the turn.
        val holders: List<Pair<EntityId, AdditionalManaOnSourceTap>> =
            currentState.getBattlefield().flatMap { entityId ->
                currentState.functioningPrintedStatics(entityId, cardRegistry)
                    .filterIsInstance<AdditionalManaOnSourceTap>()
                    .map { entityId to it }
            } + currentState.projectedState.liveStaticGrants.mapNotNull { granted ->
                (granted.ability as? AdditionalManaOnSourceTap)?.let { granted.entityId to it }
            }

        for ((entityId, onSourceTap) in holders) {
            val container = currentState.getEntity(entityId)
            val card = container?.get<CardComponent>()
            run {

                // Gate on the produced-mana type ("tap a land for {C}" only fires on a colorless tap).
                if (!producedManaMatches(onSourceTap.whenProducing, producedColor, producedColorless)) continue

                // "…add one or more mana of the chosen color" (Caged Sun): the color this static's
                // permanent chose as it entered must be among what the ability added — every color
                // of the ability, not just its first, so a {W}{U} producer fires a white Caged Sun.
                val chosenColor: Color? = if (onSourceTap.whenProducing == TappedForManaType.CHOSEN_COLOR) {
                    container?.chosenColor()?.takeIf { it in producedColors } ?: continue
                } else null

                // A grant held by a player entity has no controller of its own; the holder *is*
                // the player, which is the right "you" for any controller predicate in the filter.
                val staticController = currentState.projectedState.getController(entityId)
                    ?: entityId.takeIf { currentState.turnOrder.contains(it) }
                    ?: continue

                if (!onSourceTap.matchesTap(
                        currentState, sourceId, tappingPlayerId, entityId, staticController, predicateEvaluator
                    )) continue

                // The land may be gone: a mana ability can sacrifice its own source.
                val recipientId = when (onSourceTap.recipient) {
                    BonusManaRecipient.TAPPING_PLAYER -> tappingPlayerId
                    BonusManaRecipient.PERMANENT_CONTROLLER ->
                        currentState.projectedState.getController(sourceId)
                            ?: currentState.getEntity(sourceId)?.get<LastKnownPermanentComponent>()?.snapshot?.controllerId
                            ?: tappingPlayerId
                }
                val effectContext = EffectContext(
                    programOrigin = com.wingedsheep.engine.handlers.effects.composite.EffectProgramInterpreter
                        .startedBy(ManaAbilityResolutionPipeline::class),
                    sourceId = entityId,
                    triggeringEntityId = sourceId,
                    controllerId = tappingPlayerId,
                    targets = emptyList(),
                    xValue = null
                )
                val bonusAmount = dynamicAmountEvaluator.evaluate(currentState, onSourceTap.amount, effectContext)
                if (bonusAmount <= 0) continue

                if (onSourceTap.anyColor) {
                    repeat(1 + countAdditionalSourceTriggerDoublers(currentState, entityId, staticController)) {
                        choices += com.wingedsheep.engine.core.AnyColorTapBonus(entityId, recipientId, bonusAmount)
                    }
                    continue
                }

                // A fixed or gated bonus has no choice. A mirror chooses separately for each firing.
                val colorlessOnly = onSourceTap.whenProducing == TappedForManaType.COLORLESS
                val original = onSourceTap.color ?: chosenColor ?: if (colorlessOnly) null else producedColor
                val bonusColor = original?.let { currentState.projectedState.coloredManaReplacement(staticController) ?: it }
                val bonusColorless = bonusColor == null && producedColorless
                val copyColorless = producedColorless && onSourceTap.whenProducing == TappedForManaType.ANY
                val mirrorChoice = onSourceTap.color == null && chosenColor == null && !colorlessOnly &&
                    (producedColors.size > 1 || (copyColorless && producedColor != null))
                if (bonusColor == null && !bonusColorless) continue

                // Triggered mana abilities bypass the stack but are still triggered
                // abilities — so AdditionalSourceTriggers (Twinflame Travelers) doubles
                // them just like any other trigger. firings = 1 (natural) + N (doublers).
                val extraFirings = countAdditionalSourceTriggerDoublers(currentState, entityId, staticController)
                val firings = 1 + extraFirings
                // This static's permanent is the mana's source (CR 106.3): snow if it is snow.
                val snowSource = ManaProvenanceTracker.isSnowSource(currentState, entityId)
                repeat(firings) {
                    if (onSourceTap.optional && bonusColor != null) {
                        choices += com.wingedsheep.engine.core.AnyColorTapBonus(
                            entityId, recipientId, bonusAmount,
                            fixedColor = bonusColor, restriction = onSourceTap.restriction
                        )
                        return@repeat
                    }
                    if (mirrorChoice) {
                        // Each additional mana can independently mirror any produced type.
                        val types = if (copyColorless) producedColors.toList() + listOf(null) else producedColors.toList()
                        repeat(bonusAmount) {
                            choices += com.wingedsheep.engine.core.AnyColorTapBonus(
                                entityId, recipientId, 1, producedTypes = types
                            )
                        }
                    } else {
                        currentState = currentState.updateEntity(recipientId) { c ->
                            val pool = c.get<ManaPoolComponent>() ?: ManaPoolComponent()
                            val newPool = if (bonusColor != null) pool.add(bonusColor, bonusAmount)
                                          else pool.addColorless(bonusAmount)
                            c.with(if (snowSource) newPool.markSnow(bonusColor, bonusAmount) else newPool)
                        }

                        events.add(ManaAddedEvent(
                            playerId = recipientId,
                            sourceId = entityId,
                            sourceName = card?.name ?: "",
                            white = if (bonusColor == Color.WHITE) bonusAmount else 0,
                            blue = if (bonusColor == Color.BLUE) bonusAmount else 0,
                            black = if (bonusColor == Color.BLACK) bonusAmount else 0,
                            red = if (bonusColor == Color.RED) bonusAmount else 0,
                            green = if (bonusColor == Color.GREEN) bonusAmount else 0,
                            colorless = if (bonusColorless) bonusAmount else 0
                        ))
                    }

                    // Inline non-mana rider (Overabundance: "deals 1 damage to the player").
                    // Resolved with controllerId = the tapping player, sourceId = this static's
                    // source, so EffectTarget.Controller is the tapper and EffectTarget.Self is the
                    // enchantment. Riders here must not require player input (no stack).
                    val rider = onSourceTap.rider
                    if (rider != null) {
                        val riderResult = effectExecutorRegistry.execute(
                            currentState, rider, effectContext
                        )
                        currentState = riderResult.state
                        events.addAll(riderResult.events)
                    }
                }
            }
        }

        return AdditionalManaResult(currentState, events, choices)
    }

    /**
     * Whether a tap that produced [producedColor] (colored) or [producedColorless] (colorless)
     * satisfies an [AdditionalManaOnSourceTap]'s [TappedForManaType] gate.
     */
    private fun producedManaMatches(
        whenProducing: TappedForManaType,
        producedColor: Color?,
        producedColorless: Boolean
    ): Boolean = when (whenProducing) {
        TappedForManaType.ANY -> true
        TappedForManaType.COLORLESS -> producedColorless
        TappedForManaType.COLORED -> producedColor != null
        // Needs the static's chosen color; the caller checks it against every produced color.
        TappedForManaType.CHOSEN_COLOR -> true
    }

    /**
     * Count how many [com.wingedsheep.sdk.scripting.AdditionalSourceTriggers] doublers (printed or granted) on the battlefield apply to a
     * triggered ability with source [triggerSourceId] controlled by [triggerControllerId].
     *
     * Triggered mana abilities ([AdditionalManaOnTap], [AdditionalManaOnSourceTap]) bypass
     * the stack and are resolved synchronously, so they never flow through the normal
     * `TriggerDetector` doubling pass. This helper lets the inline mana resolution paths
     * apply the same doubling logic as the trigger pipeline.
     *
     * Returns N — N additional firings on top of the natural one (so total firings = N + 1).
     */
    private fun countAdditionalSourceTriggerDoublers(
        state: GameState,
        triggerSourceId: EntityId,
        triggerControllerId: EntityId
    ): Int = sourceTriggerDoublers.collect(state).count {
        sourceTriggerDoublers.doubles(state, it, triggerSourceId, triggerControllerId)
    }

    /**
     * Check if any permanent on the battlefield has DampLandManaProduction static ability.
     */
    private fun hasDampLandManaProduction(state: GameState): Boolean {
        for (playerId in state.turnOrder) {
            for (entityId in state.getBattlefield(playerId)) {
                val cardDef = state.functioningCardDefinition(entityId, cardRegistry) ?: continue
                if (cardDef.script.staticAbilities.any { it is DampLandManaProduction }) {
                    return true
                }
            }
        }
        return false
    }
}

/** The colors among the mana this event added — empty for colorless (or no event). */
private fun ManaAddedEvent?.producedColors(): Set<Color> {
    if (this == null) return emptySet()
    return buildSet {
        if (white > 0) add(Color.WHITE)
        if (blue > 0) add(Color.BLUE)
        if (black > 0) add(Color.BLACK)
        if (red > 0) add(Color.RED)
        if (green > 0) add(Color.GREEN)
    }
}

/** Whether the activation added any colorless mana, including restricted units. */
internal fun manaColorlessAdded(before: GameState, after: GameState, playerId: EntityId): Boolean {
    fun total(state: GameState): Int {
        val pool = state.getEntity(playerId)?.get<ManaPoolComponent>() ?: return 0
        return pool.colorless + pool.restrictedMana.count { it.color == null }
    }
    return total(after) > total(before)
}

/**
 * How much mana [playerId]'s pool gained between [before] and [after] — "the amount of mana this
 * creature produced" for [com.wingedsheep.engine.core.ManaAbilityResolvedEvent]. Read before
 * obligation tagging moves plain mana into per-unit entries, as [manaColorsAdded] is.
 */
fun manaAmountAdded(before: GameState, after: GameState, playerId: EntityId): Int {
    val old = before.getEntity(playerId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
    val new = after.getEntity(playerId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
    return (new.total - old.total).coerceAtLeast(0)
}

/** Every color the whole ability produced, including restricted units. */
fun manaColorsAdded(before: GameState, after: GameState, playerId: EntityId): Set<Color> {
    val old = before.getEntity(playerId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
    val new = after.getEntity(playerId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
    return Color.entries.filterTo(mutableSetOf()) { color ->
        new.getAmount(color) + new.restrictedMana.count { it.color == color } >
            old.getAmount(color) + old.restrictedMana.count { it.color == color }
    }
}
