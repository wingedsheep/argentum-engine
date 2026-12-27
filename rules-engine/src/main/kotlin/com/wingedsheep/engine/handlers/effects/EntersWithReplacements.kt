package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.core.activeConspiracies
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureOf
import com.wingedsheep.engine.state.components.battlefield.entitiesChoice
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.state.components.stack.AdditionalEntryCounters
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.KeywordGrantedEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantActivatedAbilityExecutor
import com.wingedsheep.engine.handlers.effects.permanent.abilities.GrantTriggeredAbilityExecutor
import com.wingedsheep.sdk.scripting.effects.GrantActivatedAbilityEffect
import com.wingedsheep.sdk.scripting.effects.GrantTriggeredAbilityEffect
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.RIOT_MODE_COUNTER
import com.wingedsheep.sdk.dsl.RIOT_MODE_HASTE
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.engine.core.CountersRemovedEvent
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.handlers.effects.permanent.counters.RemoveAllCountersExecutor
import com.wingedsheep.sdk.scripting.effects.RemoveAllCountersEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.EntersRemovingCounters
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.EntersWithAbilities
import com.wingedsheep.sdk.scripting.EntersAs
import com.wingedsheep.engine.handlers.effects.zones.CharacteristicsEntry
import com.wingedsheep.sdk.scripting.Vanishing
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs

/**
 * Applies "enters with …" replacement effects (CR 614.1c) — counters
 * ([EntersWithCounters] / [EntersWithDynamicCounters]), abilities ([EntersWithAbilities]) and added
 * characteristics ([EntersAs]) —
 * both the entering permanent's own effects and global ones sourced from *other* battlefield
 * permanents (e.g., Gev, Scaled Scorch granting +1/+1 counters to creatures you control that
 * enter the battlefield).
 *
 * Used by [com.wingedsheep.engine.mechanics.stack.StackResolver] when a spell resolves onto the
 * battlefield, by token-creation executors when tokens enter (tokens have no cast step but
 * Rule 614 replacement effects still apply to them), and by non-stack entry paths such as
 * [com.wingedsheep.engine.handlers.effects.zones.MoveToZoneEffectExecutor] (reanimation).
 */
object EntersWithReplacements {

    /**
     * Apply a **granted-Riot** chosen branch to [entityId] (controlled by [controllerId]): the
     * `counter` mode adds one +1/+1 counter (honoring counter-placement replacements); the `haste`
     * mode grants a [Duration.Permanent] floating HASTE.
     *
     * This is a **deliberate parallel apply path**, not a duplicate: the printed `riot()` DSL applies
     * its branch via a mode-gated `EntersWithCounters` and a mode-gated `ConditionalStaticAbility`
     * that both live on the *printed card* and are read from its [CardDefinition]. A permanent that
     * merely has RIOT *granted* ("Other Spiders you control have riot") has none of those statics on
     * its own definition, so the printed path ([applyFromDefinition] / the layer system) has nothing
     * to fire. The chosen branch is therefore assembled here from the same primitives the printed
     * path uses ([ReplacementEffectUtils.applyCounterPlacementModifiers] for the counter,
     * `addFloatingEffect(GrantKeyword(HASTE))` for haste), so the two paths stay behaviorally aligned.
     *
     * [replacementSourceState]: see [ZoneMovementUtils.applySagaEntryIfNeeded].
     */
    fun applyGrantedRiotBranch(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        modeId: String,
        entityName: String,
        predicateEvaluator: PredicateEvaluator,
        replacementSourceState: GameState? = null,
    ): Pair<GameState, List<GameEvent>> {
        val context = EffectContext(sourceId = entityId, controllerId = controllerId)
        val events = mutableListOf<GameEvent>()
        return when (modeId) {
            com.wingedsheep.sdk.dsl.RIOT_MODE_COUNTER, com.wingedsheep.sdk.dsl.UNLEASH_MODE_COUNTER -> {
                val counterType = com.wingedsheep.sdk.core.CounterType.PLUS_ONE_PLUS_ONE
                val count = ReplacementEffectUtils.applyCounterPlacementModifiers(
                    prospectiveEntryView(state, entityId, replacementSourceState), entityId, counterType, 1, placerId = controllerId,
                    predicateEvaluator = predicateEvaluator, replacementSourceState = replacementSourceState, byEffect = true
                )
                // "If a creature entering the battlefield has riot but can't have a +1/+1 counter put
                // onto it, it gains haste" (Rhythm of the Wild ruling, 2019-01-25).
                if (count <= 0) {
                    if (modeId == com.wingedsheep.sdk.dsl.UNLEASH_MODE_COUNTER) return state to events
                    return applyGrantedRiotBranch(
                        state, entityId, controllerId, com.wingedsheep.sdk.dsl.RIOT_MODE_HASTE, entityName, predicateEvaluator, replacementSourceState
                    )
                }
                val current = state.getEntity(entityId)?.get<CountersComponent>() ?: CountersComponent()
                var newState = state.updateEntity(entityId) { c -> c.with(current.withAdded(counterType, count)) }
                val (afterMark, firstThisTurn, firstOfTypeThisTurn) = DamageUtils.recordCounterPlacement(
                    newState, entityId, counterType, byController = true
                )
                newState = afterMark
                events.add(CountersAddedEvent(entityId, CounterType.PLUS_ONE_PLUS_ONE, count, entityName, firstThisTurn, firstOfTypeThisTurn = firstOfTypeThisTurn, placedBy = controllerId))
                newState to events
            }
            com.wingedsheep.sdk.dsl.RIOT_MODE_HASTE -> {
                val newState = state.addFloatingEffect(
                    layer = Layer.ABILITY,
                    modification = SerializableModification.GrantKeyword(com.wingedsheep.sdk.core.Keyword.HASTE.name),
                    affectedEntities = setOf(entityId),
                    duration = Duration.Permanent,
                    context = context,
                )
                events.add(KeywordGrantedEvent(targetId = entityId, targetName = entityName, keyword = "haste", sourceName = entityName))
                newState to events
            }
            else -> state to events
        }
    }

    /**
     * Apply both the entering entity's own enters-with replacement effects (from its
     * [CardDefinition], looked up via [cardRegistry]) and any global ones sourced from other
     * battlefield permanents. Used by callers that put a permanent on the battlefield from a
     * non-stack zone.
     *
     * Stack resolution has its own pre-battlefield application path
     * ([com.wingedsheep.engine.mechanics.stack.StackResolver.applyEntersWithReplacements],
     * which passes the resolving spell's card definition and cast context explicitly) and
     * should not call this method; it would double-apply.
     *
     * [preEntryZone] is the zone the entrant was in before the move. A replacement effect modifies
     * the entry event itself, so a dynamic count is measured as though the card still sat there:
     * Ulamog, the Defiler entering from exile sees itself among "cards in exile", and Golgari
     * Grave-Troll returned from the graveyard counts itself as a creature card in it. Pass `null`
     * for an entrant with no prior zone (a token).
     */
    fun applyOnEntry(
        state: GameState,
        enteringEntityId: EntityId,
        enteringControllerId: EntityId,
        cardRegistry: CardRegistry,
        xValue: Int? = null,
        predicateEvaluator: PredicateEvaluator,
        preEntryZone: ZoneKey? = null,
        suppliedCounters: Map<CounterType, Int>? = null,
        replacementSourceState: GameState? = null
    ): Pair<GameState, List<GameEvent>> {
        val container = state.getEntity(enteringEntityId) ?: return state to emptyList()
        val cardComponent = container.get<CardComponent>() ?: return state to emptyList()
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return state to emptyList()

        var newState = prospectiveEntryView(state, enteringEntityId, replacementSourceState)
        val events = mutableListOf<GameEvent>()
        val counterTotals = suppliedCounters?.toMutableMap()

        // Its own "enters with" replacements are gone if a battlefield static strips its abilities
        // as it would exist there (Humility, Blood Sun — CR 614.12).
        val ownLost = EntryCharacteristics.wouldLoseAllAbilities(state, enteringEntityId, enteringControllerId, cardRegistry, predicateEvaluator)
        val (ownState, ownEvents) = if (ownLost || suppliedCounters != null && container.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()) {
            newState to emptyList<GameEvent>()
        } else applyFromDefinition(
            newState, enteringEntityId, cardDef, enteringControllerId, xValue,
            predicateEvaluator = predicateEvaluator, preEntryZone = preEntryZone, counterTotals = counterTotals
        )
        newState = ownState
        events.addAll(ownEvents)

        val (globalState, globalEvents) = applyGlobal(
            newState, enteringEntityId, enteringControllerId, cardRegistry,
            predicateEvaluator = predicateEvaluator, preEntryZone = preEntryZone,
            counterTotals = counterTotals, replacementSourceState = replacementSourceState
        )
        newState = globalState
        events.addAll(globalEvents)

        newState = withBattlefieldOf(state, newState, replacementSourceState, enteringEntityId)
        if (counterTotals != null) {
            for ((kind, amount) in counterTotals) {
                val (placed, placementEvents) = placeEntryCounters(
                    newState, enteringEntityId, kind, amount, enteringControllerId, cardComponent.name,
                    predicateEvaluator, replacementSourceState)
                newState = placed
                events.addAll(placementEvents)
                if (kind == CounterType.PLUS_ONE_PLUS_ONE && placementEvents.isEmpty() &&
                    cardDef.script.replacementEffects.filterIsInstance<EntersWithCounters>().any { isPrintedRiotCounter(cardDef, it) }) {
                    newState = fallBackToRiotHaste(newState, enteringEntityId)
                }
            }
        }
        // "This creature enters prepared" (CR 722.3a) — a token copy of a preparation creature too.
        // After the zone restore above: becoming prepared puts the prepare-spell copy into exile.
        if (!container.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()) {
            newState = com.wingedsheep.engine.mechanics.stack.PreparationLogic
                .enterPreparedIfKeyworded(newState, enteringEntityId, cardDef, enteringControllerId)
        }
        return newState to events
    }

    /**
     * The entrant's own [EntersWithCounters] that depend on an as-enters choice it has only now made:
     * those whose condition holds, but didn't before anything was chosen.
     */
    fun applyChosenCounters(
        state: GameState,
        entityId: EntityId,
        cardDef: CardDefinition,
        controllerId: EntityId,
        predicateEvaluator: PredicateEvaluator,
        replacementSourceState: GameState? = null,
    ): Pair<GameState, List<GameEvent>> {
        val view = prospectiveEntryView(state, entityId, replacementSourceState)
        val unchosen = view.updateEntity(entityId) {
            it.without<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()
        }
        val context = EffectContext(sourceId = entityId, controllerId = controllerId)
        val (countered, events) = applyFromDefinition(view, entityId, cardDef, controllerId, predicateEvaluator = predicateEvaluator, only = { effect ->
            effect is EntersWithCounters && effect.condition != null &&
                !predicateEvaluator.conditions.evaluate(unchosen, effect.condition!!, context)
        })
        return withBattlefieldOf(state, countered, replacementSourceState, entityId) to events
    }

    /**
     * Apply the entering entity's *own* enters-with replacement effects from [cardDef].
     * Shared by [applyOnEntry] and the stack-resolution path (which has the resolving
     * spell's definition and cast context — [xValue] / [totalManaSpent] — at hand).
     * [preEntryZone]: see [applyOnEntry].
     */
    fun applyFromDefinition(
        state: GameState,
        entityId: EntityId,
        cardDef: CardDefinition,
        controllerId: EntityId,
        xValue: Int? = null,
        totalManaSpent: Int = 0,
        predicateEvaluator: PredicateEvaluator,
        preEntryZone: ZoneKey? = null,
        counterTotals: MutableMap<CounterType, Int>? = null,
        grantedReplacements: List<com.wingedsheep.sdk.scripting.ReplacementEffect> = emptyList(),
        discardedAsCostCards: List<EntityId> = emptyList(),
        only: (com.wingedsheep.sdk.scripting.ReplacementEffect) -> Boolean = { true },
    ): Pair<GameState, List<GameEvent>> {
        var newState = state
        val events = mutableListOf<GameEvent>()
        val entityName = newState.getEntity(entityId)?.get<CardComponent>()?.name ?: ""

        // Vanishing N (CR 702.63a), and fading N (CR 702.32a) with fade counters — "this permanent enters with N time counters on it" is an
        // ability of the keyword, not a line any vanishing card prints, so synthesize the
        // replacement from the printed `Vanishing N` and run it through the same path as an
        // authored one. Same `printed + listOfNotNull(synthetic)` shape as granted Riot's
        // enters-with choice in StackResolver.
        val vanishingEntry = (Vanishing.printedCount(cardDef)
            ?: state.getEntity(entityId)?.get<CardComponent>()?.copyNumericKeywords
                ?.firstOrNull { it.keyword == com.wingedsheep.sdk.core.Keyword.VANISHING }?.n)
            ?.let { Vanishing.entersWithCounters(it) }
        // [grantedReplacements]: enters-with effects the resolving spell gained on the stack
        // (CR 400.7a — Bloodlord of Vaasgoth's "it gains bloodthirst 3"), applied as its own.
        val replacementEffects = cardDef.script.replacementEffects + listOfNotNull(vanishingEntry, com.wingedsheep.sdk.scripting.Fading.printedEntry(cardDef)) +
            grantedReplacements

        for ((index, effect) in replacementEffects.withIndex()) {
            // A replacement effect that functions only from another zone (Dearly Departed's
            // graveyard-scoped grant, CR 113.6) is not live as its own card enters the battlefield —
            // entering *is* leaving the zone it works from. Guarded here as well as in the
            // [applyGlobal] sweeps so no entry path can fire it against the source itself.
            if (Zone.BATTLEFIELD !in effect.activeZones || !only(effect)) continue
            when (effect) {
                // "Choose a number at random" (Haktos the Unscarred): no player decides, so no entry
                // path prompts for it — the number is drawn here, on the path every entry shares,
                // and recorded where a chosen number would be.
                is EntersWithChoice -> if (effect.atRandom) {
                    val (offset, advanced) = newState.nextRandom { nextInt(effect.maxValue - effect.minValue + 1) }
                    newState = advanced.updateEntity(entityId) {
                        it.withCastChoice(ChoiceSlot.CHOSEN_NUMBER, ChoiceValue.NumberChoice(effect.minValue + offset))
                    }
                }
                is EntersWithCounters -> {
                    // Skip "other only" effects when applying to self (Metallic Mimic's "each other
                    // creature you control … enters with an additional +1/+1 counter" must not
                    // counter the Mimic itself). Mirrors the EntersWithDynamicCounters path below.
                    if (effect.otherOnly) continue
                    if (effect.condition != null) {
                        val condContext = EffectContext(
                            sourceId = entityId,
                            controllerId = controllerId,
                        )
                        if (!predicateEvaluator.conditions.evaluate(newState, effect.condition!!, condContext)) continue
                    }
                    // CR 122.6a — who puts them on: the controller, or (Tribute, CR 702.104a) the
                    // opponent who chose to pay — the same opponent an `AnOpponent` entry choice asked:
                    // the one the controller picked (recorded under ChoiceSlot.OPPONENT) when there
                    // were several, else the only one.
                    val placerId = when (effect.placedBy) {
                        Player.AnOpponent -> newState.getEntity(entityId)?.chosenOpponent()
                            ?: newState.getOpponents(controllerId).firstOrNull() ?: controllerId
                        else -> controllerId
                    }
                    // Supplied-counter totals are the controller's placement; another placer's
                    // counters are a placement of their own.
                    if (counterTotals != null && placerId == controllerId) {
                        counterTotals[effect.counterType] = (counterTotals[effect.counterType] ?: 0) + effect.count
                        continue
                    }
                    val (afterCounters, counterEvents) = placeEntryCounters(
                        newState, entityId, effect.counterType, effect.count, controllerId, entityName,
                        predicateEvaluator = predicateEvaluator, placerId = placerId
                    )
                    newState = afterCounters
                    events.addAll(counterEvents)
                    if (counterEvents.isEmpty() && isPrintedRiotCounter(cardDef, effect)) {
                        newState = fallBackToRiotHaste(newState, entityId)
                    }
                }
                is EntersRemovingCounters -> {
                    // Match once, before removing any counters. The prospective view already
                    // omits simultaneous entrants, but can include the entering object.
                    val prior = preEntryView(newState, entityId, preEntryZone)
                    val context = EffectContext(sourceId = entityId, controllerId = controllerId)
                    val predicate = PredicateContext.fromEffectContext(context)
                    val remove = RemoveAllCountersExecutor()
                    val chosen = if (effect.chosenOnly) {
                        newState.getEntity(entityId)?.entitiesChoice(ChoiceSlot.CREATURE)?.entityIds
                            ?: setOfNotNull(newState.chosenCreatureOf(entityId))
                    } else null
                    var count = 0
                    for (id in prior.getBattlefield()) {
                        if (chosen != null && id !in chosen) continue
                        if (id == entityId || prior.getEntity(id)?.get<CountersComponent>() == null) continue
                        if (!predicateEvaluator.matches(prior, prior.projectedState, id, effect.filter, predicate)) continue
                        val result = remove.execute(newState, RemoveAllCountersEffect(EffectTarget.SpecificEntity(id)), context)
                        newState = result.state
                        events += result.events
                        for (event in result.events) {
                            if (event is CountersRemovedEvent) count = GameLimits.addClamped(count, event.amount)
                        }
                    }
                    if (count == 0) continue
                    count = GameLimits.mulClamped(count, effect.multiplier)
                    val kind = effect.counterType
                    if (counterTotals != null) {
                        counterTotals[kind] = GameLimits.addClamped(counterTotals[kind] ?: 0, count)
                    } else {
                        val (placed, added) = placeEntryCounters(
                            newState, entityId, kind, count, controllerId, entityName, predicateEvaluator
                        )
                        newState = placed
                        events += added
                    }
                }
                is EntersWithDynamicCounters -> {
                    // Skip "other only" effects when applying to self (e.g., Gev)
                    if (effect.otherOnly) continue
                    val context = EffectContext(
                        sourceId = entityId,
                        controllerId = controllerId,
                        xValue = xValue,
                        totalManaSpent = totalManaSpent,
                        discardedAsCostCards = discardedAsCostCards
                    )
                    val quantity = predicateEvaluator.amounts.evaluate(
                        preEntryView(newState, entityId, preEntryZone), effect.count, context
                    )
                    val sides = effect.rollSides
                    val count = if (sides == null || quantity <= 0) quantity else {
                        val roll = com.wingedsheep.engine.handlers.effects.composite.RollDiceExecutor(
                            predicateEvaluator.amounts, requireNotNull(predicateEvaluator.cardRegistry)
                        ).execute(
                            newState,
                            com.wingedsheep.sdk.scripting.effects.RollDiceEffect(
                                count = com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed(quantity),
                                sides = sides, storeTotalAs = "entryTotal"
                            ),
                            context
                        )
                        newState = roll.state
                        events += roll.events
                        roll.updatedStoredNumbers.getValue("entryTotal")
                    }
                    if (counterTotals != null) {
                        counterTotals[effect.counterType] = (counterTotals[effect.counterType] ?: 0) + count
                        continue
                    }
                    val (afterCounters, counterEvents) = placeEntryCounters(
                        newState, entityId, effect.counterType, count, controllerId, entityName,
                        predicateEvaluator = predicateEvaluator
                    )
                    newState = afterCounters
                    events.addAll(counterEvents)
                }
                is EntersWithAbilities -> {
                    val context = EffectContext(
                        sourceId = entityId,
                        controllerId = controllerId,
                    )
                    if (effect.condition != null &&
                        !predicateEvaluator.conditions.evaluate(newState, effect.condition!!, context)
                    ) continue
                    val (grantState, grantEvents) = grantEntryAbilities(newState, effect, entityId, entityName, context)
                    newState = grantState
                    events.addAll(grantEvents)
                }
                is EntersAs -> {
                    val entry = if (index < cardDef.script.replacementEffects.size) effect.printedOn(state, entityId) else effect
                    newState = entry.applyToSelf(newState, entityId, controllerId, predicateEvaluator)
                }
                else -> { /* Other replacement effects handled elsewhere */ }
            }
        }
        return newState to events
    }

    /**
     * Whether [effect] is the counter half of the printed `riot()` composition on [cardDef] — the
     * self-only +1/+1 [EntersWithCounters] gated on the riot `counter` mode.
     */
    private fun isPrintedRiotCounter(cardDef: CardDefinition, effect: EntersWithCounters): Boolean =
        Keyword.RIOT in cardDef.keywords &&
            effect.condition == SourceChosenModeIs(RIOT_MODE_COUNTER)

    /**
     * Riot (CR 702.136a): "You may have this permanent enter with an additional +1/+1 counter on it.
     * If you don't, it gains haste." When the counter was chosen but couldn't be placed, the
     * permanent didn't enter with it, so it gains haste (Rhythm of the Wild's ruling). Re-recording
     * the chosen mode as `haste` lets the printed mode-gated haste static grant it — the same
     * outcome as choosing haste.
     */
    private fun fallBackToRiotHaste(state: GameState, entityId: EntityId): GameState =
        state.updateEntity(entityId) { c ->
            c.withCastChoice(ChoiceSlot.MODE, ChoiceValue.TextChoice(RIOT_MODE_HASTE))
        }

    /**
     * Counters put on a permanent spell while it's on the stack — "that creature enters with an
     * additional +1/+1 counter on it" (Runadi, Behemoth Caller; Jade Orb of Dragonkind) — aren't
     * placed on the stack object. They're owed to the permanent the spell becomes and placed as it
     * enters (CR 122.6), which is when counter-placement replacements such as Hardened Scales see
     * them. Returns the updated state, or null when [entityId] isn't a permanent spell on the stack:
     * an instant or sorcery has the counters itself (Lightning Storm). Nothing is announced now; the
     * entry placement emits the [CountersAddedEvent].
     */
    fun oweToSpell(state: GameState, entityId: EntityId, counterType: CounterType, count: Int): GameState? {
        if (entityId !in state.stack) return null
        val container = state.getEntity(entityId) ?: return null
        val spell = container.get<SpellOnStackComponent>() ?: return null
        if (container.get<CardComponent>()?.isPermanent != true && !spell.castFaceDown) return null
        if (count <= 0) return state
        return state.updateEntity(entityId) { c ->
            c.with(spell.copy(additionalEntryCounters = spell.additionalEntryCounters + AdditionalEntryCounters(counterType, count)))
        }
    }

    /**
     * Place [count] counters of [counterType] on [entityId] as it enters (CR 614.1c), honouring
     * counter-placement modifiers (Hardened Scales, Solemnity) and recording the placement for
     * "put a counter on a permanent this turn" trackers.
     *
     * Shared by the enters-with replacement branches above and by the copy path
     * ([com.wingedsheep.engine.handlers.continuations.ModalAndCloneContinuationResumer]), where
     * `EntersAsCopy.entersWithCounters` carries the "except it enters with N additional +1/+1
     * counters on it" rider — the copy replaces the permanent's own text, so those counters can't
     * come from a self-targeted [EntersWithCounters]. A non-positive [count] is a no-op.
     */
    fun placeEntryCounters(
        state: GameState,
        entityId: EntityId,
        counterType: CounterType,
        count: Int,
        controllerId: EntityId,
        entityName: String,
        predicateEvaluator: PredicateEvaluator,
        replacementSourceState: GameState? = null,
        placerId: EntityId = controllerId,
    ): Pair<GameState, List<GameEvent>> {
        val prospective = entrantView(prospectiveEntryView(state, entityId, replacementSourceState), entityId)
        if (count <= 0 || !prospective.projectedState.canReceiveCounters(entityId)) return state to emptyList()
        val modifiedCount = ReplacementEffectUtils.applyCounterPlacementModifiers(
            prospective, entityId, counterType, count, placerId = placerId,
            predicateEvaluator = predicateEvaluator,
            // An entrant not yet placed is no source of its own broad modifiers.
            replacementSourceState = replacementSourceState ?: state.takeIf { it !== prospective },
            byEffect = true
        )
        // A modifier can cut the placement to nothing; then no counter was put on it (no event).
        if (modifiedCount <= 0) return state to emptyList()
        val current = state.getEntity(entityId)?.get<CountersComponent>() ?: CountersComponent()
        var newState = state.updateEntity(entityId) { c ->
            c.with(current.withAdded(counterType, modifiedCount))
        }
        // CR 122.6a — the entering object's controller is usually the one putting these counters on
        // ([placerId] says otherwise for Tribute), so the marker records both axes and a "you've put
        // +1/+1 counters on it this turn" filter (Kid Loki) sees a creature that *entered* with them.
        val (afterMark, firstThisTurn, firstOfTypeThisTurn) = DamageUtils.recordCounterPlacement(
            newState, entityId, counterType, byController = placerId == controllerId, entering = true
        )
        newState = afterMark
        return newState to listOf(
            CountersAddedEvent(
                entityId, counterType, modifiedCount, nameVisibleToAll(prospective, entityId, entityName),
                firstThisTurn, firstOfTypeThisTurn = firstOfTypeThisTurn, placedBy = placerId
            )
        )
    }

    /**
     * The counters, by kind, an `EntersAsCopy.entersWithCounters` rider puts on [entityId], which
     * entered as a copy of [copiedId]: none when the rider's `ifCopiedMatches` filter doesn't match the
     * copied object (read against [controllerId] — "if you control that creature") or its
     * `ifEntrantMatches` filter doesn't match the entrant itself, as the copy has made it. A rider
     * with a counter type gives its count of that kind; one without mirrors the copied object —
     * its count per counter, for every kind the copied object has right now (Dominion Saboteur).
     * Shared by the cast, direct-entry and effect-entry copy paths.
     */
    fun copyEntryCounters(
        state: GameState,
        rider: com.wingedsheep.sdk.scripting.CopyEntryCounters,
        entityId: EntityId,
        copiedId: EntityId?,
        controllerId: EntityId,
        xValue: Int?,
        predicateEvaluator: PredicateEvaluator,
    ): Map<CounterType, Int> {
        val perUnit = copyEntryCounterCount(state, rider, entityId, copiedId, controllerId, xValue, predicateEvaluator)
        if (perUnit <= 0) return emptyMap()
        val kind = rider.counterType ?: run {
            val copied = copiedId?.let { state.getEntity(it)?.get<CountersComponent>() } ?: return emptyMap()
            return copied.counters.filterValues { it > 0 }
                .mapValues { (_, n) -> (n.toLong() * perUnit).coerceAtMost(com.wingedsheep.engine.core.GameLimits.MAX_QUANTITY.toLong()).toInt() }
        }
        return mapOf(kind to perUnit)
    }

    private fun copyEntryCounterCount(
        state: GameState,
        rider: com.wingedsheep.sdk.scripting.CopyEntryCounters,
        entityId: EntityId,
        copiedId: EntityId?,
        controllerId: EntityId,
        xValue: Int?,
        predicateEvaluator: PredicateEvaluator,
    ): Int {
        rider.ifCopiedMatches?.let { filter ->
            if (copiedId == null) return 0
            val context = com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = entityId)
            if (!predicateEvaluator.matches(state, state.projectedState, copiedId, filter, context)) return 0
        }
        rider.ifEntrantMatches?.let { filter ->
            val context = com.wingedsheep.engine.handlers.PredicateContext(controllerId = controllerId, sourceId = entityId)
            if (!predicateEvaluator.matches(state, state.projectedState, entityId, filter, context)) return 0
        }
        val context = com.wingedsheep.engine.handlers.EffectContext(
            sourceId = entityId, controllerId = controllerId, xValue = xValue)
        return predicateEvaluator.amounts.evaluate(state, rider.count, context)
    }

    /**
     * [state] as [entityId] sees it while it enters: what was on the battlefield [beforeEntry] and
     * itself. The others entering at the same time aren't there yet, and what left since — devoured by
     * one of them — still is, with the effects that ended as it left.
     */
    fun prospectiveEntryView(state: GameState, entityId: EntityId, beforeEntry: GameState?): GameState {
        if (beforeEntry == null) return state
        val priorPermanents = beforeEntry.getBattlefield().toSet()
        // Nothing entered alongside: keep the instance, and with it the projection already computed.
        val current = state.getBattlefield()
        val departed = departedSince(beforeEntry, state, entityId)
        if (departed.isEmpty() && current.all { it == entityId || it in priorPermanents }) return state
        var view = state.copy(
            zones = (beforeEntry.zones.keys.filter { it.zoneType == Zone.BATTLEFIELD } + state.zones.keys).distinct().associateWith { zone ->
                val ids = state.zones[zone].orEmpty()
                if (zone.zoneType != Zone.BATTLEFIELD) ids.filterNot { it in departed }
                else ids.filter { it == entityId || it in priorPermanents } + beforeEntry.zones[zone].orEmpty().filter { it in departed }
            },
        )
        if (departed.isEmpty()) return view
        view = view.copy(
            floatingEffects = endedSince(beforeEntry.floatingEffects, state.floatingEffects) + state.floatingEffects,
            grantedStaticAbilities = endedSince(beforeEntry.grantedStaticAbilities, state.grantedStaticAbilities) + state.grantedStaticAbilities,
            objectIdentities = view.objectIdentities + departed.mapNotNull { id -> beforeEntry.objectIdentities[id]?.let { id to it } },
        )
        return departed.fold(view) { acc, id -> beforeEntry.getEntity(id)?.let { acc.withEntity(id, it) } ?: acc }
    }

    private fun departedSince(beforeEntry: GameState, state: GameState, entrant: EntityId): Set<EntityId> {
        val current = state.getBattlefield().toHashSet()
        return beforeEntry.getBattlefield().filterTo(HashSet()) { it != entrant && it !in current }
    }

    private fun <T> endedSince(before: List<T>, now: List<T>): List<T> = before - now.toSet()

    /**
     * [changed], worked out from the [prospectiveEntryView] of [state], with everything but the entrant
     * where it really is again.
     */
    private fun withBattlefieldOf(state: GameState, changed: GameState, beforeEntry: GameState?, entrant: EntityId): GameState {
        if (beforeEntry == null) return changed
        val standing = changed.copy(zones = state.zones)
        val departed = departedSince(beforeEntry, state, entrant)
        if (departed.isEmpty()) return standing
        val floating = endedSince(beforeEntry.floatingEffects, state.floatingEffects).toSet()
        val statics = endedSince(beforeEntry.grantedStaticAbilities, state.grantedStaticAbilities).toSet()
        val settled = standing.copy(
            floatingEffects = changed.floatingEffects.filterNot { it in floating },
            grantedStaticAbilities = changed.grantedStaticAbilities.filterNot { it in statics },
            objectIdentities = changed.objectIdentities - departed + state.objectIdentities.filterKeys { it in departed },
        )
        return departed.fold(settled) { acc, id -> state.getEntity(id)?.let { acc.withEntity(id, it) } ?: acc.withoutEntity(id) }
    }

    /**
     * Scan every source of enters-with replacement effects that apply to the entering entity and
     * apply them (counters added / keywords granted).
     *
     * Two sweeps, split by [com.wingedsheep.sdk.scripting.ReplacementEffect.activeZones]:
     *
     * - the **battlefield**, for the ordinary `{BATTLEFIELD}` case (Gev, Scaled Scorch granting
     *   +1/+1 counters to creatures you control that enter), and
     * - **every player's graveyard**, for the `{GRAVEYARD}` case — a card whose printed line says
     *   "As long as this creature is in your graveyard, …" (Dearly Departed, CR 113.6). Graveyard
     *   cards carry no [ReplacementEffectSourceComponent] (that component is stamped only at
     *   battlefield-entry sites), so this sweep reads the definition out of [cardRegistry] instead.
     *   The sweep is naturally cumulative: two Dearly Departeds in one graveyard are two sources
     *   and hand out two counters, which is the printed ruling.
     *
     * The `activeZones` filter runs on *both* sweeps, so declaring `{GRAVEYARD}` also switches the
     * effect off on the battlefield.
     *
     * @param state The game state as the entity enters: placed already, or (a resolving permanent
     *   spell) about to be ([entrantView]).
     * @param enteringEntityId The entity that just entered the battlefield.
     * @param enteringControllerId The controller of the entering entity.
     * @param cardRegistry Needed only for the graveyard sweep — a graveyard card's effects live on
     *   its [CardDefinition], not on a component. Callers that have no registry (the token
     *   executors, which cannot resolve a token's own definition either) skip that sweep; the
     *   battlefield sweep is unaffected.
     */
    fun applyGlobal(
        state: GameState,
        enteringEntityId: EntityId,
        enteringControllerId: EntityId,
        cardRegistry: CardRegistry? = null,
        predicateEvaluator: PredicateEvaluator,
        preEntryZone: ZoneKey? = null,
        counterTotals: MutableMap<CounterType, Int>? = null,
        replacementSourceState: GameState? = null
    ): Pair<GameState, List<GameEvent>> {
        // The permanents entering alongside it aren't there yet, so no count or condition sees them;
        // the battlefield they stand on is restored at the end.
        var newState = prospectiveEntryView(state, enteringEntityId, replacementSourceState)
        val events = mutableListOf<GameEvent>()
        // A face-down entrant (CR 708.2a) is named as it will be once it stands on the battlefield.
        val entityName = newState.getEntity(enteringEntityId)?.get<CardComponent>()?.name.orEmpty().let { name ->
            if (newState.getEntity(enteringEntityId)?.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>() == true) {
                nameVisibleToAll(entrantView(newState, enteringEntityId), enteringEntityId, name)
            } else name
        }
        // The entrant judged as it will be (CR 614.12), rebuilt only when an applied replacement changed it.
        var viewOf: GameState? = null
        var view: GameState = newState
        fun entrant(): GameState {
            if (viewOf !== newState) { view = entrantView(newState, enteringEntityId); viewOf = newState }
            return view
        }

        val sourceState = replacementSourceState ?: newState
        val sources = globalSources(sourceState, enteringEntityId, cardRegistry)
        for (source in sources) {
            val (sourceId, sourceControllerId, effects) = source
            for (effect in effects) {
                val applied = when (effect) {
                    is EntersWithCounters -> {
                        if (effect.selfOnly) continue
                        if (!matchesEnterFilter(effect.appliesTo, enteringEntityId, sourceId, sourceControllerId, entrant(), predicateEvaluator = predicateEvaluator)) continue
                        if (effect.condition != null) {
                            // A non-self "enters with counters" condition describes the ENTERING
                            // creature ("it was cast from your graveyard", Leonardo), not the
                            // replacement source — evaluate it against the entering entity, mirroring
                            // the EntersWithDynamicCounters path below. controllerId stays the source's
                            // controller so "you control" resolves to the effect's controller.
                            val condContext = EffectContext(
                                sourceId = enteringEntityId,
                                controllerId = sourceControllerId,
                                affectedEntityId = enteringEntityId,
                            )
                            if (!predicateEvaluator.conditions.evaluate(newState, effect.condition!!, condContext)) continue
                        }
                        val counterType = effect.counterType
                        if (counterTotals != null) {
                            counterTotals[counterType] = (counterTotals[counterType] ?: 0) + effect.count
                            newState = spendGrant(newState, source)
                            continue
                        }
                        val (placed, placedEvents) = placeEntryCounters(
                            newState, enteringEntityId, counterType, effect.count, enteringControllerId, entityName, predicateEvaluator
                        )
                        newState = placed
                        events.addAll(placedEvents)
                        true
                    }
                    is EntersWithDynamicCounters -> {
                        if (!effect.otherOnly) continue
                        if (!matchesEnterFilter(effect.appliesTo, enteringEntityId, sourceId, sourceControllerId, entrant(), predicateEvaluator = predicateEvaluator)) continue
                        val counterType = effect.counterType
                        // An "enters with N counters" count always describes the ENTERING object,
                        // not the replacement source — the counters go on the entering permanent and
                        // any "it" in the count refers to it (CR 121.6 / 614). Mirror the self path
                        // (StackResolver.applyEntersWithReplacements uses sourceId = the entering
                        // entity) so amounts like DistinctColorsManaSpent ("...colors of mana spent
                        // to cast IT") read the entering creature's own cast, not the source's.
                        // controllerId stays the source's controller so player-scoped counts (Gev's
                        // TurnTracking(Player.You)) keep reading the source controller's trackers.
                        // The replacement's source (a grant's anchor) is exposed as granterId, so a
                        // count that names it ("equal to Arwen's toughness") reads GrantingSource.
                        val context = EffectContext(
                            sourceId = enteringEntityId,
                            controllerId = sourceControllerId,
                            affectedEntityId = enteringEntityId,
                            granterId = sourceId,
                        )
                        val count = predicateEvaluator.amounts.evaluate(
                            preEntryView(newState, enteringEntityId, preEntryZone), effect.count, context
                        )
                        if (count > 0) {
                            if (counterTotals != null) {
                                counterTotals[counterType] = (counterTotals[counterType] ?: 0) + count
                                newState = spendGrant(newState, source)
                                continue
                            }
                            val (placed, placedEvents) = placeEntryCounters(
                                newState, enteringEntityId, counterType, count, enteringControllerId, entityName, predicateEvaluator
                            )
                            newState = placed
                            events.addAll(placedEvents)
                        }
                        count > 0
                    }
                    is EntersWithAbilities -> {
                        if (effect.selfOnly) continue
                        if (!matchesEnterFilter(effect.appliesTo, enteringEntityId, sourceId, sourceControllerId, entrant(), predicateEvaluator = predicateEvaluator)) continue
                        // Like the counters branch above: the condition describes the ENTERING
                        // permanent; controllerId stays the source's controller.
                        if (effect.condition != null) {
                            val condContext = EffectContext(
                                sourceId = enteringEntityId,
                                controllerId = sourceControllerId,
                                affectedEntityId = enteringEntityId,
                            )
                            if (!predicateEvaluator.conditions.evaluate(newState, effect.condition!!, condContext)) continue
                        }
                        // The grant itself is credited to the replacement's source permanent.
                        val grantContext = EffectContext(
                            sourceId = sourceId,
                            controllerId = sourceControllerId,
                            affectedEntityId = enteringEntityId,
                        )
                        val (grantState, grantEvents) = grantEntryAbilities(newState, effect, enteringEntityId, entityName, grantContext)
                        newState = grantState
                        events.addAll(grantEvents)
                        true
                    }
                    is EntersAs -> {
                        newState = effect.applyFromSource(
                            newState, entrant(), enteringEntityId, enteringControllerId, source, predicateEvaluator
                        ) ?: continue
                        true
                    }
                    else -> false /* Other replacement effects handled elsewhere */
                }
                if (applied) newState = spendGrant(newState, source)
            }
        }
        return withBattlefieldOf(state, newState, replacementSourceState, enteringEntityId) to events
    }

    /**
     * Apply every [EntersAs] that will change [entityId] as it enters — its own (not `otherOnly`) and
     * those of other battlefield permanents and durational grants (not `selfOnly`, `appliesTo`
     * matching) — to a **scratch** state where it already stands on the battlefield. This is what
     * pre-entry judgments ([EntryCharacteristics.projectedAsEntering]: "would a creature enter",
     * Sunburst) read, so they see the object as it will exist (CR 614.12); the real entry applies the
     * same effects through [applyFromDefinition] / [applyGlobal]. Never call it on live state.
     */
    fun applyEntersAsToScratch(
        scratch: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): GameState {
        var newState = scratch
        val cardDef = scratch.getEntity(entityId)?.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) }
        cardDef?.script?.replacementEffects?.filterIsInstance<EntersAs>()?.forEach { effect ->
            newState = effect.printedOn(scratch, entityId).applyToSelf(newState, entityId, controllerId, predicateEvaluator)
        }
        for (source in globalSources(scratch, entityId, cardRegistry = null)) {
            for (effect in source.effects) {
                if (effect !is EntersAs || Zone.BATTLEFIELD !in effect.activeZones) continue
                newState = effect.applyFromSource(
                    newState, newState, entityId, controllerId, source, predicateEvaluator
                ) ?: continue
            }
        }
        return newState
    }

    private fun EntersAs.printedOn(state: GameState, source: EntityId): EntersAs =
        TextChanges.of(state, source)?.let { applyTextReplacement(it) } ?: this

    private fun EntersAs.applyToSelf(
        state: GameState,
        entrant: EntityId,
        controller: EntityId,
        evaluator: PredicateEvaluator,
    ): GameState {
        if (otherOnly || Zone.BATTLEFIELD !in activeZones) return state
        val context = EffectContext(sourceId = entrant, controllerId = controller)
        condition?.let { if (!evaluator.conditions.evaluate(state, it, context)) return state }
        return CharacteristicsEntry.apply(state, entrant, controller, characteristics)
    }

    /** Preview and actual entry must agree. A null result leaves a one-use grant unspent. */
    private fun EntersAs.applyFromSource(
        state: GameState,
        entrantView: GameState,
        entrant: EntityId,
        controller: EntityId,
        source: GlobalReplacementSource,
        evaluator: PredicateEvaluator,
    ): GameState? {
        if (selfOnly) return null
        if (!matchesEnterFilter(appliesTo, entrant, source.sourceId, source.sourceControllerId, entrantView, evaluator)) return null
        condition?.let {
            val context = EffectContext(sourceId = entrant, controllerId = source.sourceControllerId, affectedEntityId = entrant)
            if (!evaluator.conditions.evaluate(state, it, context)) return null
        }
        return CharacteristicsEntry.apply(state, entrant, controller, characteristics)
    }

    private fun globalSources(
        sourceState: GameState,
        enteringEntityId: EntityId,
        cardRegistry: CardRegistry?,
    ): List<GlobalReplacementSource> {
        val sources = mutableListOf<GlobalReplacementSource>()
        for (sourceId in sourceState.getBattlefield()) {
            if (sourceId == enteringEntityId) continue
            val container = sourceState.getEntity(sourceId) ?: continue
            val replacementComponent = sourceState.activeReplacementSource(sourceId) ?: continue
            val sourceControllerId = container.get<ControllerComponent>()?.playerId ?: continue
            val effects = replacementComponent.replacementEffects.mapNotNull { effect ->
                when {
                    Zone.BATTLEFIELD !in effect.activeZones -> null
                    effect is EntersAs -> effect.printedOn(sourceState, sourceId)
                    else -> effect
                }
            }
            if (effects.isEmpty()) continue
            sources.add(GlobalReplacementSource(sourceId, sourceControllerId, effects))
        }
        if (cardRegistry != null) {
            for (playerId in sourceState.turnOrder) {
                for (sourceId in sourceState.activeConspiracies(playerId)) {
                    val card = sourceState.getEntity(sourceId)?.get<CardComponent>() ?: continue
                    val effects = cardRegistry.getCard(card.cardDefinitionId)?.script?.replacementEffects.orEmpty()
                    if (effects.isNotEmpty()) sources.add(GlobalReplacementSource(sourceId, playerId, effects))
                }
                for (sourceId in sourceState.getGraveyard(playerId)) {
                    if (sourceId == enteringEntityId) continue
                    val cardComponent = sourceState.getEntity(sourceId)?.get<CardComponent>() ?: continue
                    val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: continue
                    val effects = cardDef.script.replacementEffects
                        .filter { Zone.GRAVEYARD in it.activeZones }
                    if (effects.isEmpty()) continue
                    if (sourceState.projectedState.hasLostAbilitiesInGraveyard(sourceId)) continue
                    // A card outside the battlefield has no controller — "you control" on a
                    // graveyard-scoped effect means the graveyard's owner (CR 108.3).
                    sources.add(GlobalReplacementSource(sourceId, playerId, effects))
                }
            }
        }
        // Durational grants ("the next time one or more enchantment creatures you control enter
        // this turn, each enters with two additional +1/+1 counters" — Storyweave) stand on their
        // own once granted: "you" is the granting player and the anchor may be long gone.
        for ((index, grant) in sourceState.grantedReplacementEffects.withIndex()) {
            sources.add(GlobalReplacementSource(grant.entityId, grant.controllerId, listOf(grant.replacement), grantIndex = index))
        }

        return sources
    }

    /**
     * Mark a one-shot ([Duration.NextUse]) grant as spent once it has modified an entry. It keeps
     * applying to the objects entering simultaneously with this one and is purged at the next
     * event boundary ([com.wingedsheep.engine.replacement.ActiveReplacements.purgeSpent]).
     */
    private fun spendGrant(state: GameState, source: GlobalReplacementSource): GameState {
        val index = source.grantIndex ?: return state
        val grant = state.grantedReplacementEffects.getOrNull(index) ?: return state
        if (grant.duration !is Duration.NextUse || grant.spent || grant.replacement !in source.effects) return state
        return state.copy(
            grantedReplacementEffects = state.grantedReplacementEffects.toMutableList().also {
                it[index] = grant.copy(spent = true)
            }
        )
    }

    /**
     * One source of global enters-with replacement effects, already resolved to (source entity,
     * the player its "you" resolves to, the effects live in that source's zone).
     *
     * The indirection is what lets the battlefield sweep and the graveyard sweep share a single
     * application loop: the two differ only in where the effects come from (a component vs. the
     * card definition) and in how "you" is derived (controller vs. owner).
     */
    private data class GlobalReplacementSource(
        val sourceId: EntityId,
        val sourceControllerId: EntityId,
        val effects: List<com.wingedsheep.sdk.scripting.ReplacementEffect>,
        /** Index into [GameState.grantedReplacementEffects] when this source is a durational grant. */
        val grantIndex: Int? = null,
    )

    /**
     * Zone membership as it stood immediately before [entityId] entered the battlefield: the
     * entrant back in [preEntryZone], everything else (its components included) as it is now. A
     * read-only view for measuring an enters-with count — the replacement modifies the entry
     * event, so its value is fixed before the card leaves its old zone. Entries from the stack
     * need no view: a spell on the stack is in no zone a count reads.
     */
    private fun preEntryView(state: GameState, entityId: EntityId, preEntryZone: ZoneKey?): GameState {
        if (preEntryZone == null || preEntryZone.zoneType == Zone.BATTLEFIELD || preEntryZone.zoneType == Zone.STACK) {
            return state
        }
        val zones = state.zones.mapValues { (_, ids) -> if (entityId in ids) ids - entityId else ids }
        return state.copy(zones = zones + (preEntryZone to (zones[preEntryZone].orEmpty() + entityId)))
    }

    /**
     * Grant [effect]'s abilities to [enteringEntityId] for its time on the battlefield. The grant
     * is entry-timestamped (Rule 613 layer ordering: a later "loses all abilities" removes it)
     * and cleaned up when the permanent leaves the battlefield
     * ([ZoneMovementUtils.removeFloatingEffectsTargeting], CR 400.7).
     */
    private fun grantEntryAbilities(
        state: GameState,
        effect: EntersWithAbilities,
        enteringEntityId: EntityId,
        enteringEntityName: String,
        context: EffectContext,
    ): Pair<GameState, List<GameEvent>> {
        var newState = state
        val events = mutableListOf<GameEvent>()
        val sourceName = context.sourceId
            ?.let { newState.getEntity(it)?.get<CardComponent>()?.name }
            ?: enteringEntityName
        // Entry precedes the battlefield-zone check made on ordinary resolution. Use the
        // same grant records and timestamping so ability removal and zone changes apply.
        for (ability in effect.activatedAbilities) {
            val grant = GrantActivatedAbilityEffect(ability, EffectTarget.SpecificEntity(enteringEntityId), Duration.Permanent)
            newState = GrantActivatedAbilityExecutor().grant(newState, enteringEntityId, grant, context).state
        }
        for (ability in effect.triggeredAbilities) {
            val grant = GrantTriggeredAbilityEffect(ability, EffectTarget.SpecificEntity(enteringEntityId), Duration.Permanent)
            newState = GrantTriggeredAbilityExecutor().grant(newState, enteringEntityId, grant, context).state
        }
        for (keyword in effect.keywords) {
            newState = newState.addFloatingEffect(
                layer = Layer.ABILITY,
                modification = SerializableModification.GrantKeyword(keyword.name),
                affectedEntities = setOf(enteringEntityId),
                duration = Duration.Permanent,
                context = context
            )
            events.add(
                KeywordGrantedEvent(
                    targetId = enteringEntityId,
                    targetName = enteringEntityName,
                    keyword = keyword.name.lowercase().replace('_', ' '),
                    sourceName = sourceName
                )
            )
        }
        return newState to events
    }

    /**
     * Does [enteringEntityId] match the `appliesTo` filter of a replacement carried by
     * [replacementSourceId]? [view] has it standing on the battlefield ([entrantView]).
     *
     * `sourceId` in the predicate context is the **replacement's source**, not the entering
     * permanent: `appliesTo` describes the affected permanents *relative to the source*, so
     * source-relative predicates have to resolve against it — `HasChosenSubtype` reads the type
     * chosen as the source entered (Metallic Mimic), and `excludeSelf` means "other than the
     * source". (Conditions are the opposite and keep `sourceId = enteringEntityId`, because an
     * "enters with counters" condition describes the entering permanent — see the call sites.)
     */
    private fun matchesEnterFilter(
        event: com.wingedsheep.sdk.scripting.EventPattern,
        enteringEntityId: EntityId,
        replacementSourceId: EntityId,
        sourceControllerId: EntityId,
        view: GameState,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        if (event !is com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent) return false
        if (event.to != Zone.BATTLEFIELD) return false
        val filter = event.filter

        val predicateContext = PredicateContext(
            sourceId = replacementSourceId,
            controllerId = sourceControllerId
        )
        return predicateEvaluator.matches(view, view.projectedState, enteringEntityId, filter, predicateContext)
    }

    /**
     * [state] as it will be once [entityId] has entered (CR 614.12). A permanent spell resolves its
     * enters-with replacements before it is placed, so it is read off a scratch state where it
     * already stands on the battlefield and other permanents' continuous effects reach it — a Bear
     * is a Warrior to Bramblewood Paragon when Xenograft makes it one. Every other entry has already
     * placed it.
     */
    private fun entrantView(state: GameState, entityId: EntityId): GameState {
        if (entityId in state.getBattlefield()) return state
        val controllerId = state.getEntity(entityId)?.get<ControllerComponent>()?.playerId ?: return state
        return EntryCharacteristics.standingOnBattlefield(state, entityId, controllerId)
    }

    /**
     * Apply a graveyard-cast entry rider (The Tomb of Aclazotz) to a permanent that just resolved
     * onto the battlefield after being cast from the graveyard under a rider-bearing
     * [com.wingedsheep.sdk.scripting.MayCastFromGraveyard] grant (frozen at cast time on the stack
     * spell as [com.wingedsheep.engine.state.components.stack.CastThisWayEntryRiderComponent]):
     *  - it enters with one [counter] counter (CR 614.1c), emitting a [CountersAddedEvent] so the
     *    finality death-replacement (ZoneMovementUtils) and counter watchers see it; and
     *  - it gains [addedSubtype] "in addition to its other types" via a floating [Layer.TYPE]
     *    modification with [Duration.Permanent] — floating effects targeting an entity are removed
     *    when it leaves the battlefield, giving exactly the "…while on the battlefield" persistence.
     * The subtype is applied only to creatures (CR 205.1b).
     *  - it gains [grantedAbility] (Serra Paragon's exile-and-gain-life trigger) as a
     *    [Duration.Permanent] granted triggered ability. Object grants are dropped when the permanent
     *    leaves the battlefield (CR 400.7), after its own leaves-the-battlefield triggers are seen,
     *    so the ability lasts exactly as long as the permanent — granter gone or not.
     * Lands played from the graveyard under the same grant take this path too (`PlayLandHandler`).
     * Returns the new state and the events.
     */
    fun applyCastFromGraveyardRider(
        state: GameState,
        entityId: EntityId,
        controllerId: EntityId,
        counter: CounterType?,
        addedSubtype: String?,
        grantedAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
        predicateEvaluator: PredicateEvaluator,
        exileOnLeave: Boolean = false
    ): Pair<GameState, List<GameEvent>> {
        var newState = state
        if (exileOnLeave) {
            newState = newState.updateEntity(entityId) {
                it.with(com.wingedsheep.engine.state.components.battlefield.ExileOnLeaveBattlefieldComponent)
            }
        }
        val events = mutableListOf<GameEvent>()
        if (counter != null) {
            // An entry counter like any other — the placement replacements see it (CR 122.6).
            val name = newState.getEntity(entityId)?.get<CardComponent>()?.name ?: ""
            val (placed, placedEvents) = placeEntryCounters(
                newState, entityId, counter, 1, controllerId, name, predicateEvaluator
            )
            newState = placed
            events.addAll(placedEvents)
        }
        // Gate on the entering permanent's *base* type — the projected state isn't recomputed yet at
        // this ETB point, so it wouldn't yet see the just-resolved permanent as a creature.
        val entersAsCreature =
            newState.getEntity(entityId)?.get<CardComponent>()?.typeLine?.isCreature == true
        if (addedSubtype != null && entersAsCreature) {
            newState = newState.addFloatingEffect(
                layer = Layer.TYPE,
                modification = SerializableModification.AddSubtype(addedSubtype),
                affectedEntities = setOf(entityId),
                duration = Duration.Permanent,
                context = EffectContext(sourceId = entityId, controllerId = controllerId)
            )
        }
        if (grantedAbility != null) {
            newState = newState.copy(
                grantedTriggeredAbilities = newState.grantedTriggeredAbilities +
                    com.wingedsheep.engine.event.GrantedTriggeredAbility(
                        entityId = entityId,
                        ability = grantedAbility,
                        duration = Duration.Permanent,
                        sourceId = entityId,
                        timestamp = newState.timestamp
                    )
            ).tick()
        }
        return newState to events
    }
}
