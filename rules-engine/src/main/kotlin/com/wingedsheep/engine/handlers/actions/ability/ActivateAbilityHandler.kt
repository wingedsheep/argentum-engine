package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ActivateAbilityChooseManaXContinuation
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.CreatureStationedEvent
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TurnManager
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.event.PendingTrigger
import com.wingedsheep.engine.event.TriggerContext
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.CostPaymentChoices
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.EffectExecutorRegistry
import com.wingedsheep.engine.legalactions.utils.CastPermissionUtils
import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.mechanics.mana.AlternativePaymentHandler
import com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor
import com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.buildAbilityPaymentContext
import com.wingedsheep.engine.mechanics.mana.withSpendingColors
import com.wingedsheep.engine.mechanics.stack.StackResolver
import com.wingedsheep.engine.mechanics.targeting.TargetValidator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedEverComponent
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.DoubleFacedComponent
import com.wingedsheep.engine.state.components.player.EquipActivationsThisTurnComponent
import com.wingedsheep.engine.state.components.player.ExhaustAbilitiesActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.player.LoyaltyAbilitiesActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.PermanentAbilitiesActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.captureEntitySnapshots
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.targets.withCount
import kotlin.reflect.KClass

/**
 * Handler for the ActivateAbility action.
 *
 * Handles activating abilities on permanents, including:
 * - Mana abilities (immediate resolution)
 * - Non-mana abilities (go on stack)
 * - Planeswalker loyalty abilities
 *
 * Activation follows the activation procedure (CR 602.2, which runs the casting steps
 * CR 601.2b–h), one stage per collaborator:
 *  1. **Announce** ([announce]): look up the ability ([ActivatedAbilityResolver]), bound X, and
 *     determine the total cost ([ActivationCostTotaller]).
 *  2. **Choices** ([ActivationChoicePauses]): pause for any choice the action doesn't already
 *     carry — an opponent's targets, X, which objects pay a cost, an X-bounded target.
 *  3. **Pay** ([ActivationCostPayer]): alternative payments, mana abilities (explicit sources or
 *     [ActivationAutoTapper]), every cost atom, the X portion; capture last-known information.
 *  4. **Record** ([recordActivation]): the per-turn / once-ever / loyalty / equip / exhaust tallies.
 *  5. **Resolve or stack**: a mana ability resolves at once ([ActivatedManaAbilityResolver],
 *     CR 605.3); anything else goes on the stack ([putOnStack]), with any Station-style repeats.
 *
 * Legality is [ActivationValidator]'s job — one function per question.
 */
class ActivateAbilityHandler(
    private val cardRegistry: CardRegistry,
    private val turnManager: TurnManager,
    private val costHandler: CostHandler,
    private val manaSolver: ManaSolver,
    private val alternativePaymentHandler: AlternativePaymentHandler,
    private val effectExecutorRegistry: EffectExecutorRegistry,
    private val stackResolver: StackResolver,
    private val targetValidator: TargetValidator,
    private val conditionEvaluator: ConditionEvaluator,
    private val castPermissionUtils: CastPermissionUtils,
    private val legality: LegalityKernel,
    private val manaAbilitySideEffectExecutor: ManaAbilitySideEffectExecutor,
    private val zones: ZoneTransitionService,
    private val targetFinder: TargetFinder
) : ActionHandler<ActivateAbility> {
    override val actionType: KClass<ActivateAbility> = ActivateAbility::class

    private val abilityResolver = ActivatedAbilityResolver(cardRegistry, castPermissionUtils)
    private val costTotaller = ActivationCostTotaller(castPermissionUtils, conditionEvaluator)
    private val validator = ActivationValidator(
        cardRegistry = cardRegistry,
        turnManager = turnManager,
        costHandler = costHandler,
        manaSolver = manaSolver,
        alternativePaymentHandler = alternativePaymentHandler,
        targetValidator = targetValidator,
        castPermissionUtils = castPermissionUtils,
        abilityResolver = abilityResolver,
        costTotaller = costTotaller,
        legality = legality,
        predicateEvaluator = conditionEvaluator.predicates
    )
    internal val modalChoices = ActivationModalChoices(targetFinder, conditionEvaluator) { state, action ->
        validator.validate(state.withPriority(action.playerId), action)?.let { ExecutionResult.error(state, it) }
            ?: executeActivation(state.withPriority(action.playerId), action)
    }
    private val choicePauses = ActivationChoicePauses(costHandler, manaSolver, targetFinder = targetFinder, castPermissionUtils = castPermissionUtils, amountEvaluator = conditionEvaluator.amounts)
    private val autoTapper = ActivationAutoTapper(manaSolver, manaAbilitySideEffectExecutor)
    private val costPayer = ActivationCostPayer(costHandler, manaSolver, alternativePaymentHandler, autoTapper, predicateEvaluator = conditionEvaluator.predicates)
    private val manaAbilityResolver =
        ActivatedManaAbilityResolver(cardRegistry, conditionEvaluator, effectExecutorRegistry, predicateEvaluator = conditionEvaluator.predicates)

    override fun validate(state: GameState, action: ActivateAbility): String? {
        if (action.abilityId != ActivateAbility.DISCARD_FROM_HAND) return validator.validate(state, action)
        if (!state.hasPriority(action.playerId) || state.isPaused()) return "You need priority to discard"
        if (action != ActivateAbility(action.playerId, action.sourceId, ActivateAbility.DISCARD_FROM_HAND)) {
            return "Discarding a card takes no further choices"
        }
        if (action.sourceId !in state.getZone(action.playerId, Zone.HAND)) return "Card is not in your hand"
        val card = state.getEntity(action.sourceId)?.get<CardComponent>() ?: return "Card not found"
        if (AbilityFlag.MAY_DISCARD_SELF !in cardRegistry.getCard(card.name)?.flags.orEmpty()) {
            return "This card cannot be discarded at will"
        }
        return null
    }

    override fun execute(state: GameState, action: ActivateAbility): ExecutionResult {
        if (action.abilityId == ActivateAbility.DISCARD_FROM_HAND) {
            val discarded = zones.discardCard(state, action.playerId, action.sourceId)
            return ExecutionResult.success(discarded.state.withPriority(action.playerId), discarded.events)
        }
        val window = ManaPaymentWindow.openFor(state, action.playerId)
            ?: return executeActivation(state, action)
        return executeInManaPaymentWindow(state, action, window)
    }

    /**
     * Runs a mana ability activated while the engine is asking [action]'s player for a mana payment
     * (CR 605.3a — see [ManaPaymentWindow]).
     *
     * The window is set aside for the duration so the ability resolves against a decision-free
     * state, then re-raised. Two things must survive the round trip:
     *  - **Priority.** The mana-ability path ends with `withPriority(activatingPlayer)` when the
     *    activation cost fired a trigger. That's right at priority and wrong here — the payment
     *    resumer will hand priority back itself once the payment completes — so it's restored.
     *  - **The window.** If the ability paused for a decision of its own, the
     *    [ReopenManaPaymentDecisionContinuation] pushed by [ManaPaymentWindow.suspend] re-raises it
     *    afterwards; otherwise it's re-raised here.
     */
    private fun executeInManaPaymentWindow(
        state: GameState,
        action: ActivateAbility,
        window: SelectManaSourcesDecision
    ): ExecutionResult {
        val result = executeActivation(ManaPaymentWindow.suspend(state, window), action)

        // A failed activation must not eat the window — roll all the way back.
        result.error?.let { return ExecutionResult.error(state, it) }

        val restored = if (result.state.priorityPlayerId == state.priorityPlayerId) result.state
        else result.state.copy(
            priorityPlayerId = state.priorityPlayerId,
            priorityPassedBy = state.priorityPassedBy
        )
        if (result.outcome is Outcome.Paused) {
            return ExecutionResult.propagatePause(restored, result.events)
        }
        return ManaPaymentWindow.resumeIfPending(restored, result.events, manaSolver)
            ?: ExecutionResult.success(restored, result.events)
    }
    internal fun executeWithLockedCost(state: GameState, action: ActivateAbility, cost: AbilityCost, x: Int?,
        selfGrantsAsTargeted: Map<EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>? = null): ExecutionResult =
        executeActivation(state, action, cost, x, selfGrantsAsTargeted)

    private fun chooseEntityForX(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val card = activation.ability.xExiledCardChoices != null
        val candidates = if (card) {
            // With no exiled card X is zero and the resolving effect has nothing to copy.
            castPermissionUtils.cardsDefiningX(state, activation.ability, action.playerId).ifEmpty { return null }
        } else castPermissionUtils.playersDefiningX(state, activation.ability, action.playerId)
        fun choosing(id: EntityId) = if (card) action.copy(xCardId = id) else action.copy(xPlayerId = id)
        // Offer only choices payable at their own price, before any cost is paid.
        val eligible = candidates.filter { validator.validate(state, choosing(it)) == null }
        if (eligible.isEmpty()) return ExecutionResult.error(state, "No choice gives a payable X")
        if (eligible.size == 1) return executeActivation(state, choosing(eligible.single()))
        return state.suspendForDecision(
            question = { id ->
                ChooseOptionDecision(
                    id, action.playerId, if (card) "Choose an exiled card to determine X" else "Choose a player to determine X",
                    DecisionContext(action.sourceId, activation.sourceName, DecisionPhase.CASTING),
                    options = eligible.map { choice ->
                        val name = if (card) state.getEntity(choice)?.get<CardComponent>()?.name ?: "Card"
                            else state.getEntity(choice)?.get<PlayerComponent>()?.name ?: "Player"
                        val x = castPermissionUtils.definedXValue(
                            state, activation.ability, action.sourceId, action.playerId, choice
                        )
                        "$name (X = $x)"
                    },
                    canCancel = true
                )
            },
            answer = ActivateAbilityChooseManaXContinuation(action, eligible, card)
        )
    }

    private fun executeActivation(state: GameState, action: ActivateAbility, lockedCost: AbilityCost? = null, lockedX: Int? = null,
        selfGrantsWhenTargeted: Map<EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>? = null): ExecutionResult {
        // 1. Announce (CR 602.2a–b): the ability, X, and the total cost.
        val activation = when (val announced = announce(state, action)) {
            is Announcement.Announced -> if (lockedCost == null) announced.activation else announced.activation.copy(effectiveCost = lockedCost, effectiveXValue = lockedX)
            is Announcement.Rejected -> return ExecutionResult.error(state, announced.reason)
        }.let { choicePauses.withForcedSacrifices(state, it) }

        if (action.xChoiceId == null &&
            (activation.ability.xPlayerChoices != null || activation.ability.xExiledCardChoices != null)) {
            chooseEntityForX(state, activation)?.let { return it }
        }

        val modal = (activation.ability.effect as? com.wingedsheep.sdk.scripting.effects.ModalEffect)
        if (modal != null && action.chosenModes == null) {
            if (activation.effectiveXValue == null) {
                choicePauses.firstPendingChoice(state, activation)?.let { return it }
            }
            val modalAction = action.copy(xValue = activation.effectiveXValue)
            return modalChoices.presentModes(state, modalAction, modalChoices.effective(state, modalAction, modal))
        }
        modalChoices.validate(state, action, activation.ability.effect)?.let {
            return ExecutionResult.error(state, it)
        }

        if (lockedCost != null && lockedCost.hasTapCost() &&
            state.getEntity(action.sourceId)?.has<com.wingedsheep.engine.state.components.battlefield.TappedComponent>() == true) {
            return ExecutionResult.error(state, "The source is already tapped and cannot pay its tap cost")
        }

        // 2. Choices still to be made before any cost is paid (CR 601.2b–c): a target chosen at
        //    random, an opponent's targets, X, which objects pay a cost, a target bounded by a
        //    cost-defined X.
        drawRandomTarget(state, activation, lockedCost, lockedX)?.let { return it }
        choicePauses.firstPendingChoice(state, activation)?.let { return it }

        // Targets are chosen by now (CR 602.2b, 601.2c); every payment and any mana made for one comes later.
        val selfGrantsAsTargeted = selfGrantsWhenTargeted ?: if (action.targets.isEmpty()) null
            else com.wingedsheep.engine.event.ConditionalSelfGrants.asTargetsWereChosen(state, null, cardRegistry, conditionEvaluator)

        // 3. Pay the total cost (CR 601.2g–h): mana abilities first, then every cost atom.
        val paymentContext =
            buildAbilityPaymentContext(activation.cardComponent, state.projectedState, action.sourceId, activation.ability, action.playerId)
        if (lockedCost == null && action.paymentStrategy is com.wingedsheep.engine.core.PaymentStrategy.AutoPay &&
            com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow.hasManualOnlyMana(state, action.playerId, cardRegistry, manaSolver)) {
            var previewMana = activation.effectiveCost.extractManaCost()
            val alternative = action.alternativePayment
            if (previewMana != null && alternative != null && !alternative.isEmpty) {
                if (activation.ability.hasConvoke) previewMana = alternativePaymentHandler
                    .applyConvokeForAbility(state, previewMana, alternative, action.playerId).reducedCost
                if (activation.ability.hasWaterbend) previewMana = alternativePaymentHandler
                    .applyWaterbendForAbility(state, previewMana, alternative, action.playerId).reducedCost
            }
            val mana = previewMana?.withXAs(activation.effectiveXValue ?: 0)
            if (mana != null && !ManaPaymentWindow.floatingManaCovers(state, action.playerId, mana)) {
                val pool = state.getEntity(action.playerId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
                val remaining = ManaPool(pool.white, pool.blue, pool.black, pool.red, pool.green, pool.colorless,
                    restrictedMana = pool.restrictedMana,
                    snowMana = pool.snowMana,
                    manaUnits = pool.manaUnits,
                    snowColorless = pool.snowColorless).withSpendingColors(state, action.playerId).payPartial(mana, paymentContext).remainingCost
                val excluded = if (activation.effectiveCost.hasTapCost()) setOf(action.sourceId) else emptySet()
                if (manaSolver.solve(state, action.playerId, remaining, excludeSources = excluded, spellContext = paymentContext) == null) {
                    return state.suspendForDecision(
                        question = { id -> ManaPaymentWindow.buildDecision(
                            state, action.playerId, mana, id, "Produce mana for ${activation.sourceName}",
                            com.wingedsheep.engine.core.DecisionContext(sourceId = action.sourceId, sourceName = activation.sourceName,
                                phase = com.wingedsheep.engine.core.DecisionPhase.CASTING), true, manaSolver,
                            excludeSources = excluded, spellContext = paymentContext,
                        ) },
                        answer = com.wingedsheep.engine.core.ManaActionPaymentContinuation(action, mana,
                            lockedAbilityCost = activation.effectiveCost, lockedAbilityX = activation.effectiveXValue,
                            excludedSources = excluded, paymentContext = paymentContext,
                            selfGrantsAsTargeted = selfGrantsAsTargeted),
                    )
                }
            }
        }
        // The source as it was when the activation began — before a sacrifice or tap cost moves or
        // changes it (a Treasure is gone once paid for) — for the per-turn activation memory.
        val sourceSnapshot = com.wingedsheep.engine.core.activationSourceSnapshot(state, action.sourceId)
        val rawPayment = when (val paid = costPayer.pay(state, activation, paymentContext)) {
            is ActivationPaymentOutcome.Paid -> paid.payment
            is ActivationPaymentOutcome.Failed -> return ExecutionResult.error(state, paid.reason)
        }

        // 4. Activation is complete: record it for the activation limits.
        val recordedActivation = com.wingedsheep.engine.core.recordPermanentActivation(
            recordActivation(rawPayment.state, activation), action.playerId, sourceSnapshot,
            onceOnlyKind = activation.ability.onceOnlyKind,
            tappedForMana = activation.ability.isManaAbility && activation.effectiveCost.hasTapCost()
        ).let { recorded ->
            if (action.targets.isEmpty()) return@let recorded
            val targets = action.targets.mapNotNull { target ->
                val permanent = target as? com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent
                    ?: return@mapNotNull null
                com.wingedsheep.engine.core.activationSourceSnapshot(state, permanent.entityId)
            }
            if (targets.isEmpty()) recorded else recorded.updateEntity(action.playerId) { player ->
                val previous = player.get<PermanentAbilitiesActivatedThisTurnComponent>()
                    ?: PermanentAbilitiesActivatedThisTurnComponent()
                player.with(previous.copy(targetedPermanents = (previous.targetedPermanents + targets).distinct()))
            }
        }.let { recorded ->
            if (activation.ability.activateFromZone != com.wingedsheep.sdk.core.Zone.GRAVEYARD) recorded
            else recorded.updateEntity(action.playerId) { player ->
                val previous = player.get<PermanentAbilitiesActivatedThisTurnComponent>()
                    ?: PermanentAbilitiesActivatedThisTurnComponent()
                player.with(previous.copy(graveyardActivations = previous.graveyardActivations + 1))
            }
        }
        // Choosing the modes of a modal ability is facing a dilemma.
        val (recorded, dilemmaEvents) = if (modal != null) {
            com.wingedsheep.engine.mechanics.modal.Dilemmas.face(
                recordedActivation, action.playerId, activation.sourceName,
                action.chosenModes.orEmpty().size
            )
        } else recordedActivation to emptyList()
        val payment = if (dilemmaEvents.isEmpty()) rawPayment else rawPayment.copy(events = rawPayment.events + dilemmaEvents)

        val effect = if (modal != null && action.chosenModes?.isEmpty() == true) {
            com.wingedsheep.sdk.scripting.effects.CompositeEffect(emptyList())
        } else activation.ability.effect

        // 5. Mana abilities don't use the stack (CR 605.3); everything else goes on it.
        if (activation.ability.isManaAbility) {
            return manaAbilityResolver.resolve(
                stateBeforeActivation = state,
                state = recorded,
                activation = activation,
                effect = effect,
                payment = payment,
            )
        }
        val placed = putOnStack(state, recorded, activation, effect, payment, paymentContext, selfGrantsAsTargeted)
        // CR 602.2: the ability is on the stack while paying its cost. A roll may pause for
        // replacements, so bind X to that stack object when the final result is known.
        val die = activation.ability.rollForX ?: return placed
        val roll = com.wingedsheep.engine.handlers.effects.composite.RollDiceExecutor(
            conditionEvaluator.amounts, cardRegistry
        ).rollActivationCost(
            placed.state,
            com.wingedsheep.engine.handlers.EffectContext(sourceId = action.sourceId, controllerId = action.playerId),
            die, placed.state.stack.last()
        )
        return roll.copy(events = placed.events + roll.events).toExecutionResult()
    }

    private sealed interface Announcement {
        data class Announced(val activation: Activation) : Announcement
        data class Rejected(val reason: String) : Announcement
    }

    /**
     * Stage 1 (CR 602.2a–b): find the ability on the object, check the announced X against its
     * bounds, determine the total cost, and bind X as far as the action already allows.
     */
    private fun announce(state: GameState, action: ActivateAbility): Announcement {
        val sourceObject = state.objectRef(action.sourceId)
        // Keyed by the source's identity, like every other resolution key — never a UUID, so a
        // replay of the same seed and actions reproduces the state byte for byte. Only a mana
        // ability resolves under this key: one that uses the stack is re-keyed to its own stack
        // object (`EffectContext.forAbilityResolution`) when it resolves.
        val activationReferences = ObjectReferenceEnvironment(
            captured = true, origin = sourceObject, source = sourceObject,
            resolutionKey = "activation:${action.sourceId.value}:${sourceObject?.generation}",
        )

        val container = state.getEntity(action.sourceId)
            ?: return Announcement.Rejected("Source not found")

        val cardComponent = container.get<CardComponent>()
            ?: return Announcement.Rejected("Source is not a card")

        val sourceName = nameVisibleToAll(state, action.sourceId, cardComponent.name)

        // Retain which lookup branch supplied the concrete ability. A CardComponent on the
        // receiving permanent proves only that the object is a card; it does not make a runtime,
        // static, emblem-granted, or intrinsic ability part of that card's definition.
        val abilityLookup = abilityResolver.lookup(state, action.sourceId, action.abilityId)
            ?: return Announcement.Rejected("Ability not found")
        val ability = abilityLookup.ability
        if (ability.cost == AbilityCost.LoyaltyX && action.xValue != null) {
            val maxX = castPermissionUtils.maxLoyaltyX(state, action.sourceId, action.playerId)
            if (action.xValue !in 0..maxX) {
                return Announcement.Rejected("X must be between 0 and $maxX")
            }
        }

        // "X can't be 0" abilities (Gogo, Master of Mimicry): reject an engine-direct activation that
        // pre-fills an X below the ability's minimum. The legal-actions submission path enforces the
        // same bound via the X-choice decision's lower value.
        if (action.xValue != null && action.xValue < ability.minimumXValue) {
            return Announcement.Rejected("X must be at least ${ability.minimumXValue} for ${sourceName}")
        }

        // Resolve a *defined* {X} (CR 107.3c) before the reductions, matching validate() and the
        // enumerator so all three paths charge the same number.
        val definedXValue = castPermissionUtils.definedXValue(state, ability, action.sourceId, action.playerId, action.xChoiceId)
        val effectiveCost = costTotaller.total(state, action, ability)
            ?: return Announcement.Rejected(ActivationValidator.PAY_ONLY_WITH_MANA_OF_UNPAYABLE)

        // Variable-count "exile/sacrifice one or more permanents you control" cost: X is defined by
        // the payer's cost choice (CR 601.2b — a variable defined by a cost choice is announced as
        // the ability is activated), measured as the chosen set's total mana value (Fabrication
        // Foundry) or its size (Radiant Lotus). It bounds any X-limited target and is stored on the
        // stack for 608.2b re-validation and for `DynamicAmount.XValue` reads at resolution. When
        // the cost is being paid, the chosen set already rides on the action's costPayment.
        val variablePermanentsCost = effectiveCost.extractVariablePermanentsCost()
        val chosenForCost = action.costPayment?.variableCostPermanents
        // An X the ability's own text defines (CR 107.3c) outranks both: it is not the payer's to
        // choose, and it is the value every other instance of X on this activation uses (CR 107.3i)
        // — the X-linked non-mana costs and any `DynamicAmount.XValue` read at resolution.
        val effectiveXValue: Int? = definedXValue
            ?: if (variablePermanentsCost != null && chosenForCost != null)
                variableCostX(state, variablePermanentsCost, chosenForCost)
            else action.xValue ?: effectiveCost.xAnnouncedByHandPick(state, action)

        return Announcement.Announced(
            Activation(
                action = action,
                // A granted ability's granter is captured with its identity alongside the source,
                // so "return [the Equipment]" can't reach a granter that has left and come back.
                activationReferences = activationReferences.copy(
                    granter = abilityLookup.staticGranterId?.let(state::objectRef),
                ),
                container = container,
                cardComponent = cardComponent,
                sourceName = sourceName,
                abilityLookup = abilityLookup,
                effectiveCost = effectiveCost,
                effectiveXValue = effectiveXValue,
            )
        )
    }

    /**
     * Stage 4: record the activation on the trackers the activation limits read — per-turn and
     * once-ever restrictions, the planeswalker loyalty limit (CR 606.3), and the per-player equip
     * and exhaust tallies.
     */
    private fun recordActivation(state: GameState, activation: Activation): GameState {
        val action = activation.action
        val ability = activation.ability
        var currentState = state

        // "Was activated this turn" (Cut Short): any activation of any of its abilities counts, and
        // it stays counted even if the permanent later loses the ability. Only a permanent is
        // "activated" — a cycled or graveyard-activated card must not carry the mark onward.
        if (action.sourceId in currentState.getBattlefield()) {
            currentState = currentState.updateEntity(action.sourceId) { c ->
                val tracker = c.get<AbilityActivatedThisTurnComponent>() ?: AbilityActivatedThisTurnComponent()
                c.with(tracker.withAnyActivated())
            }
        }

        // Track per-turn activation if the ability has an OncePerTurn or MaxPerTurn restriction.
        // `trackActivations` opts an unrestricted ability into the same tally so its own effect can
        // read the count back (Farrelite Priest's burnout clause).
        if (ability.trackActivations || LegalityKernel.tracksActivationsPerTurn(ability)) {
            // Only track if source is still on the battlefield (it might have been bounced as cost)
            if (currentState.getEntity(action.sourceId) != null) {
                currentState = currentState.updateEntity(action.sourceId) { c ->
                    val tracker = c.get<AbilityActivatedThisTurnComponent>() ?: AbilityActivatedThisTurnComponent()
                    c.with(tracker.withActivated(ability.id))
                }
            }
        }

        // Track once-ever activation if the ability has an Once restriction
        if (LegalityKernel.tracksActivationsEver(ability)) {
            if (currentState.getEntity(action.sourceId) != null) {
                currentState = currentState.updateEntity(action.sourceId) { c ->
                    val tracker = c.get<AbilityActivatedEverComponent>() ?: AbilityActivatedEverComponent()
                    c.with(tracker.withActivated(ability.id))
                }
            }
        }

        // Track planeswalker loyalty ability activation (Rule 606.3: once per planeswalker per turn)
        if (ability.isPlaneswalkerAbility) {
            if (currentState.getEntity(action.sourceId) != null) {
                currentState = currentState.updateEntity(action.sourceId) { c ->
                    val tracker = c.get<AbilityActivatedThisTurnComponent>() ?: AbilityActivatedThisTurnComponent()
                    c.with(tracker.withLoyaltyActivated(action.playerId, ability.id))
                }
            }
        }

        // Track loyalty activations per player this turn ("if you've activated a loyalty ability
        // this turn" — Kiora of Salt and Sand). Counted at activation (CR 602.2), independent of the
        // per-planeswalker CR 606.3 tally above, which dies with the planeswalker.
        if (ability.isPlaneswalkerAbility) {
            currentState = currentState.updateEntity(action.playerId) { c ->
                val tracker = c.get<LoyaltyAbilitiesActivatedThisTurnComponent>()
                    ?: LoyaltyAbilitiesActivatedThisTurnComponent()
                c.with(tracker.copy(count = tracker.count + 1))
            }
        }

        // Track equip activations this turn (Forge Anew's free-first-equip keys off count == 0).
        if (ability.isEquipAbility) {
            currentState = currentState.updateEntity(action.playerId) { c ->
                val tracker = c.get<EquipActivationsThisTurnComponent>()
                    ?: EquipActivationsThisTurnComponent()
                c.with(tracker.copy(count = tracker.count + 1))
            }
        }

        // Track exhaust activations this turn (CR 702.177). Elvish Refueler's waiver of the
        // once-only memory holds only "as long as you haven't activated an exhaust ability this
        // turn", so the count has to advance for the very activation that used the waiver too —
        // which is why this is unconditional on whether the waiver applied.
        if (ability.isExhaust) {
            currentState = currentState.updateEntity(action.playerId) { c ->
                val tracker = c.get<ExhaustAbilitiesActivatedThisTurnComponent>()
                    ?: ExhaustAbilitiesActivatedThisTurnComponent()
                c.with(tracker.copy(count = tracker.count + 1))
            }
        }
        val modal = (ability.effect as? com.wingedsheep.sdk.scripting.effects.ModalEffect)
        if (modal != null && currentState.objectRef(action.sourceId) == activation.activationReferences.source) {
            for (index in action.chosenModes.orEmpty()) {
                currentState = com.wingedsheep.engine.mechanics.modal.ChosenModeMemory.record(
                    currentState, action.sourceId, index,
                    modal.excludePreviouslyChosenModes, modal.excludeModesChosenThisTurn
                )
            }
        }
        return currentState
    }

    /**
     * "… any target **chosen at random**" (Goblin Test Pilot): nobody picks the target — as the
     * ability is announced, before any cost is paid (CR 601.2c precedes 601.2g–h), the engine draws
     * one legal target uniformly from the game's seeded RNG, then re-enters the activation on the
     * advanced state with the drawn target on the action, marked
     * [ActivateAbility.opponentTargetsChosen] so the re-entry neither draws again nor routes the
     * target to anyone. The SDK pins a random target to an ability's only, single, mandatory
     * target requirement. `null` when this activation has no draw to make.
     */
    private fun drawRandomTarget(
        state: GameState,
        activation: Activation,
        lockedCost: AbilityCost?,
        lockedX: Int?
    ): ExecutionResult? {
        val action = activation.action
        if (action.opponentTargetsChosen) return null
        val requirement = activation.targetRequirements.singleOrNull()
            ?.takeIf { it.chooser == TargetChooser.Random } ?: return null
        val legalTargets = targetFinder.findLegalTargets(
            state, requirement, action.playerId, action.sourceId,
            targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY
        )
        // No legal target: the ability can't be activated (CR 601.2c via 602.2b).
        if (legalTargets.isEmpty()) return ExecutionResult.error(state, "${activation.sourceName} has no legal target to choose at random")
        val draw = com.wingedsheep.engine.handlers.effects.RandomTargetDraw.draw(
            state, action.playerId, action.sourceId, legalTargets, sourceName = activation.sourceName
        )
        val target = com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget(draw.state, draw.chosenId)
        val activated = executeActivation(draw.state, action.copy(targets = listOf(target), opponentTargetsChosen = true), lockedCost, lockedX)
        if (activated.outcome is com.wingedsheep.engine.core.Outcome.Rejected) return activated
        return activated.copy(events = listOf(draw.event, com.wingedsheep.engine.core.PlayerActionTakenEvent(
            action.playerId, "Selected a target at random", randomChoice = true
        )) + activated.events)
    }

    /**
     * The ability's requirements narrowed to how many of the action's flat targets each one owns —
     * see [TargetValidator.bindTargetGroups]. Bound against the state the activation was validated
     * in, so the split recorded is the split that was checked. Left as printed when an opponent
     * chooses some of the targets: their slots are merged in by the resume, not announced here.
     */
    private fun boundTargetRequirements(state: GameState, activation: Activation): List<TargetRequirement> {
        val requirements = activation.targetRequirements
        val action = activation.action
        if ((action.targets.isEmpty() && requirements.none {
                com.wingedsheep.engine.mechanics.targeting.DynamicTargetCount.objectOf(it)?.ownerDistribution != null
            }) || TargetValidator.hasFixedGroups(requirements) ||
            requirements.any { it.chooser != TargetChooser.Controller }
        ) return requirements
        val source = state.getEntity(action.sourceId)?.get<CardComponent>()
        val binding = targetValidator.bindTargetGroups(
            state, action.targets, requirements, action.playerId,
            sourceColors = if (source == null) emptySet() else state.projectedState.colorSetOf(action.sourceId),
            sourceSubtypes = source?.typeLine?.subtypes?.mapTo(mutableSetOf()) { it.value }.orEmpty(),
            sourceId = action.sourceId,
            xValue = activation.effectiveXValue,
            targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY,
            explicitCounts = action.targetGroupCounts
        )
        if (binding.error != null) return requirements
        return requirements.zip(binding.counts) { req, count -> req.withCount(count) }
    }

    /**
     * Stage 5 for a non-mana ability: put it on the stack, then queue any repeated activations
     * (repeatCount > 1).
     *
     * @param stateBeforeActivation the state the activation started from — the source's
     *   battlefield timestamp and face-change clock are read from it.
     */
    private fun putOnStack(
        stateBeforeActivation: GameState,
        state: GameState,
        activation: Activation,
        effect: Effect,
        payment: ActivationPayment,
        paymentContext: SpellPaymentContext?,
        selfGrantsAsTargeted: Map<EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>?,
    ): ExecutionResult {
        val action = activation.action
        val ability = activation.ability
        val effectiveCost = activation.effectiveCost
        val snapshots = payment.snapshots
        val events = payment.events.toMutableList()

        // Snapshot of the activation's cost-side events (cost payment + the {T}/tap/loyalty events)
        // before anything else is appended: the objects these events name are the ones the
        // resolving ability may refer back to.
        val activationCostEvents = payment.events

        val modal = effect as? com.wingedsheep.sdk.scripting.effects.ModalEffect
        val modeRequirements = modal?.modes?.mapIndexed { index, mode -> index to mode.targetRequirements }?.toMap() ?: emptyMap()
        val orderedModeRequirements = action.chosenModes.orEmpty().mapIndexed { ordinal, index ->
            val requirements = modeRequirements.getValue(index)
            val targets = action.modeTargetsOrdered[ordinal]
            val binding = targetValidator.bindTargetGroups(stateBeforeActivation, targets, requirements,
                action.playerId, sourceColors = modalChoices.sourceColors(stateBeforeActivation, action), sourceId = action.sourceId,
                sourceSubtypes = modalChoices.sourceSubtypes(stateBeforeActivation, action),
                xValue = activation.effectiveXValue, targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY,
                explicitCounts = action.modeTargetGroupCountsOrdered.getOrNull(ordinal))
            requirements.mapIndexed { i, req -> req.withCount(binding.counts[i]) }
        }
        // The target requirements for resolution-time re-validation, each narrowed to the targets the
        // activation bound to it (CR 601.2c via 602.2b).
        val effectiveTargetReqs = if (modal != null) {
            val outerCount = action.targets.size - action.modeTargetsOrdered.sumOf { it.size }
            val outer = activation.targetRequirements.take(activation.ability.targetRequirements.size)
            val binding = targetValidator.bindTargetGroups(stateBeforeActivation, action.targets.take(outerCount), outer,
                action.playerId, sourceColors = modalChoices.sourceColors(stateBeforeActivation, action), sourceId = action.sourceId,
                sourceSubtypes = modalChoices.sourceSubtypes(stateBeforeActivation, action),
                xValue = activation.effectiveXValue, targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY,
                explicitCounts = action.targetGroupCounts.takeIf { it?.size == outer.size })
            outer.mapIndexed { i, req -> req.withCount(binding.counts[i]) } + orderedModeRequirements.flatten()
        } else boundTargetRequirements(stateBeforeActivation, activation)

        val abilityOnStack = ActivatedAbilityOnStackComponent(
            lifePaid = payment.lifePaid,
            revealedHand = if (effectiveCost.extractRevealFromHandCost()?.entireHand == true) {
                stateBeforeActivation.getHand(action.playerId).mapNotNull(stateBeforeActivation::objectRef)
            } else emptyList(),
            chosenModes = action.chosenModes.orEmpty(),
            modeTargetsOrdered = action.modeTargetsOrdered,
            modeTargetRequirements = modeRequirements,
            modeTargetRequirementsOrdered = orderedModeRequirements,
            sourceId = action.sourceId,
            sourceName = activation.sourceName,
            controllerId = action.playerId,
            effect = if (modal != null && action.chosenModes?.isEmpty() == true) com.wingedsheep.sdk.scripting.effects.CompositeEffect(emptyList()) else effect,
            sacrificedPermanents = snapshots.sacrificed,
            // VariablePermanents X (exiled total mana value) is stored so 608.2b re-validation of the
            // "mana value X or less" target and any XValue read resolve against it; else action.xValue.
            xValue = activation.effectiveXValue,
            manaSpent = payment.manaSpent,
            tappedPermanents = payment.firstTapSlice,
            tappedEntitySnapshots = snapshots.tapped,
            // An exile cost records its selection so the resolving effect can refer back to the
            // cards it exiled (`CardSource.ExiledAsCost`) — the sum-gated form (Baron Helmut Zemo)
            // and the plain counted form (Necropolis) alike. Empty for an ability whose cost exiles
            // nothing, so nothing else changes.
            exiledAsCostCards = if (effectiveCost.hasExileAtom()) payment.exiledAsCost else emptyList(),
            exiledAsCostSnapshots = if (effectiveCost.hasExileAtom()) payment.exiledAsCostSnapshots else emptyList(),
            // Ninjutsu (CR 702.49c): what each attacker returned as the cost was attacking, read
            // off the pre-payment state — once in hand it is a new object with no combat state.
            returnedAttackerDefenders = action.costPayment?.bouncedPermanents.orEmpty().mapNotNull {
                stateBeforeActivation.getEntity(it)
                    ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()?.defenderId
            },
            // "The discarded card" (Hisoka, Minamo Sensei) — the activation counterpart of a
            // spell's additional discard cost, read at resolution as EffectTarget.DiscardedAsCost.
            discardedAsCostCards = payment.discardedCards,
            milledAsCostManaCosts = payment.milledManaCosts,
            putIntoGraveyardAsCostSnapshots = payment.putIntoGraveyardAsCostSnapshots,
            // "The number of aim counters removed this way" (Hankyu) — read as
            // DynamicAmount.CountersRemovedAsCost once the cost has already taken them off.
            countersRemovedAsCost = payment.countersRemovedAsCost,
            lastKnownSourceCounters = snapshots.lastKnownSourceCounters,
            lastKnownSourceSnapshot = snapshots.lastKnownSourceSnapshot,
            activatedFrom = activationZone(stateBeforeActivation, action.sourceId) ?: Zone.BATTLEFIELD,
            lastKnownSourceAttachments = snapshots.lastKnownSourceAttachments,
            revealedNotedCreatureType = snapshots.revealedNotedCreatureType,
            xCardId = action.xCardId,
            revealedOpponent = snapshots.revealedOpponent,
            descriptionOverride = ability.descriptionOverride,
            abilityIdentity = activation.abilityLookup.definitionIdentity,
            activatedAbility = ability,
            granterId = activation.staticGranterId,
            objectReferences = activation.activationReferences.authorize(activationCostEvents),
            sourceBattlefieldTimestamp = stateBeforeActivation.getEntity(action.sourceId)
                ?.get<BattlefieldEntryTimestampComponent>()?.timestamp,
            // CR 701.28f — freeze the source's face-change clock as the ability goes on the stack;
            // an instruction inside it to transform that same permanent is ignored if the permanent
            // turns over before this resolves.
            sourceFaceChanges = stateBeforeActivation.getEntity(action.sourceId)
                ?.get<DoubleFacedComponent>()
                ?.faceChanges,
            // "For as long as <source> remains tapped" counts from this moment: an untap before
            // resolution ends it before it begins (CR 611.2b, Entrancing Lyre ruling).
            sourceUntapCount = com.wingedsheep.engine.core.untapCount(stateBeforeActivation.getEntity(action.sourceId)),
            // Lock in the activation-time damage division (CR 601.2d) so removal in response
            // can't hand the controller a fresh division at resolution.
            damageDistribution = action.damageDistribution
                ?: soleShare(stateBeforeActivation, activation, effect, effectiveTargetReqs)
        )

        val activatedFrom = activationZone(stateBeforeActivation, action.sourceId)
        val stackResult = stackResolver.putActivatedAbility(
            state, abilityOnStack, action.targets,
            targetRequirements = effectiveTargetReqs,
            costsTap = effectiveCost.hasTapCost(),
            onceOnlyKind = ability.onceOnlyKind,
            cantBeCopied = ability.cantBeCopied,
            isLoyalty = ability.isPlaneswalkerAbility,
            loyaltyCountersRemoved = when (val cost = effectiveCost.extractLoyaltyCost()) {
                is AbilityCost.Loyalty -> if (cost.change < 0) -cost.change else 0
                AbilityCost.LoyaltyX -> activation.effectiveXValue ?: 0
                else -> 0
            },
            // A source its own cost took out of the zone it was activated from (CR 113.7a) — a
            // self-sacrifice, a "sacrifice a creature" cost that chose the source, a graveyard card
            // exiled for its own embalm — matched as it was there: "an ability of a land on the
            // battlefield" (Harsh Mentor), "an ability of a card in your graveyard" (Neerdiv).
            sourceLastKnown = activationSourceLastKnown(stateBeforeActivation, state, action.sourceId, activatedFrom) {
                snapshots.lastKnownSourceSnapshot
            },
            sourceZone = activatedFrom,
            selfGrantsAsTargeted = selfGrantsAsTargeted,
        )
        var currentState = stackResult.newState
        events.addAll(stackResult.events)
        stationedEvent(currentState, abilityOnStack)?.let(events::add)

        // Spent-mana triggers refer to the stack object, not the permanent that activated.
        // A mana ability resolves immediately and never reaches this path.
        if (payment.manaTriggers.isNotEmpty()) {
            val activated = currentState.stack.last()
            val ref = currentState.objectRef(activated)
            val triggers = payment.manaTriggers.map { rider ->
                PendingTrigger(
                    ability = TriggeredAbility(
                        id = AbilityId("activation_when_spent"),
                        trigger = EventPattern.AbilityActivatedEvent(),
                        effect = rider.effect,
                    ),
                    sourceId = action.sourceId,
                    sourceName = abilityOnStack.sourceName,
                    controllerId = action.playerId,
                    objectReferences = ObjectReferenceEnvironment(captured = true, triggering = ref),
                    triggerContext = TriggerContext(triggeringEntityId = activated, triggeringPlayerId = action.playerId),
                )
            }
            currentState = currentState.copy(pendingTriggers = currentState.pendingTriggers + triggers)
        }

        // Handle repeated activations (repeatCount > 1)
        if (action.repeatCount > 1) {
            currentState = putRepeatedActivationsOnStack(
                currentState, activation, effect, payment, paymentContext, effectiveTargetReqs,
                activationCostEvents, events
            )
        }

        val allEvents = events.toList()

        return ExecutionResult.success(currentState, allEvents)
    }

    /**
     * Activations 2..repeatCount of a repeated activation: each re-pays the cost from the current
     * pool (auto-tapping for its mana) and goes on the stack. Stops early — keeping what was
     * already queued — as soon as one can't be paid.
     */
    private fun putRepeatedActivationsOnStack(
        state: GameState,
        activation: Activation,
        effect: Effect,
        payment: ActivationPayment,
        paymentContext: SpellPaymentContext?,
        effectiveTargetReqs: List<TargetRequirement>,
        activationCostEvents: List<GameEvent>,
        events: MutableList<GameEvent>,
    ): GameState {
        val action = activation.action
        val ability = activation.ability
        val manaCost = payment.manaCost
        var currentState = state
        for (i in 2..action.repeatCount) {
            val stateBeforeRepeat = currentState
            // Each repeat chooses its targets anew, before its own cost is paid.
            val selfGrantsAsTargeted = if (action.targets.isEmpty()) null
                else com.wingedsheep.engine.event.ConditionalSelfGrants.asTargetsWereChosen(currentState, null, cardRegistry, conditionEvaluator)
            // Re-read mana pool from current state
            val repeatPoolComponent = currentState.getEntity(action.playerId)?.get<ManaPoolComponent>()
                ?: ManaPoolComponent()
            var repeatPool = ManaPool(
                white = repeatPoolComponent.white,
                blue = repeatPoolComponent.blue,
                black = repeatPoolComponent.black,
                red = repeatPoolComponent.red,
                green = repeatPoolComponent.green,
                colorless = repeatPoolComponent.colorless,
                restrictedMana = repeatPoolComponent.restrictedMana,
                manaBySubtype = repeatPoolComponent.manaBySubtype,
                manaBySource = repeatPoolComponent.manaBySource,
                manaByCardType = repeatPoolComponent.manaByCardType,
                snowMana = repeatPoolComponent.snowMana,
                manaUnits = repeatPoolComponent.manaUnits,
                snowColorless = repeatPoolComponent.snowColorless
            ).withSpendingColors(currentState, action.playerId)

            // Auto-tap for mana cost
            if (manaCost != null) {
                val autoTapResult = autoTapper.autoTapForManaCost(currentState, action.playerId, repeatPool, manaCost, 0, abilityContext = paymentContext)
                    ?: break // Can't afford — stop early
                currentState = autoTapResult.newState
                repeatPool = autoTapResult.newPool
                events.addAll(autoTapResult.events)
            }
            // Auto-tap floats what it taps, so this repeat spent the difference from here.
            val repeatSpentBaseline = repeatPool

            // Station-style batch: this activation taps the i-th chosen creature (1-indexed
            // list, so iteration `i` consumes element `i - 1`). Other repeatable abilities
            // (mana-only) carry no tap choices, so the slice is empty and the cost re-pays from
            // mana as before. Snapshot the creature before it's tapped (Rule 113.7a) so
            // DynamicAmount.StationCharge reads its power off this instance's own snapshot.
            val repeatTapSlice = if (payment.isTapBatch) listOf(action.costPayment!!.tappedPermanents[i - 1]) else emptyList()
            val repeatTapSnapshots = captureEntitySnapshots(repeatTapSlice, currentState.projectedState, currentState)

            // Pay the cost
            val repeatCostResult = costHandler.payAbilityCost(
                currentState, activation.effectiveCost, action.sourceId, action.playerId, repeatPool, CostPaymentChoices(tapChoices = repeatTapSlice), paymentContext
            )
            if (!repeatCostResult.success) break // Can't pay — stop early

            currentState = repeatCostResult.newState!!
            repeatPool = repeatCostResult.newManaPool!!
            events.addAll(repeatCostResult.events)

            // Update mana pool on state (consuming provenance for the floating mana this repeat
            // spent, same rule as the primary writeback in ActivationCostPayer).
            val repeatOriginalUnrestricted = repeatPoolComponent.white + repeatPoolComponent.blue +
                repeatPoolComponent.black + repeatPoolComponent.red + repeatPoolComponent.green +
                repeatPoolComponent.colorless
            val repeatFinalUnrestricted = repeatPool.white + repeatPool.blue + repeatPool.black +
                repeatPool.red + repeatPool.green + repeatPool.colorless
            val (repeatPoolAfterProvenance, _) =
                repeatPool.consumeProvenance(maxOf(0, repeatOriginalUnrestricted - repeatFinalUnrestricted))
            currentState = currentState.updateEntity(action.playerId) { c ->
                c.with(ManaPoolComponent(
                    white = repeatPool.white,
                    blue = repeatPool.blue,
                    black = repeatPool.black,
                    red = repeatPool.red,
                    green = repeatPool.green,
                    colorless = repeatPool.colorless,
                    restrictedMana = repeatPool.restrictedMana,
                    manaBySubtype = repeatPoolAfterProvenance.manaBySubtype,
                    manaBySource = repeatPoolAfterProvenance.manaBySource,
                    manaByCardType = repeatPoolAfterProvenance.manaByCardType,
                    snowMana = repeatPool.snowMana,
                    manaUnits = repeatPool.manaUnits,
                    snowColorless = repeatPool.snowColorless
                ))
            }

            // Put another ability on the stack
            val repeatAbilityOnStack = ActivatedAbilityOnStackComponent(
                lifePaid = repeatCostResult.events.lifePaidBy(action.playerId),
                sourceId = action.sourceId,
                objectReferences = activation.activationReferences.authorize(activationCostEvents),
                sourceName = activation.sourceName,
                controllerId = action.playerId,
                effect = effect,
                sacrificedPermanents = emptyList(),
                xValue = action.xValue,
                manaSpent = com.wingedsheep.engine.mechanics.mana.SpentMana.between(repeatSpentBaseline, repeatPool),
                tappedPermanents = repeatTapSlice,
                tappedEntitySnapshots = repeatTapSnapshots,
                descriptionOverride = ability.descriptionOverride,
                abilityIdentity = activation.abilityLookup.definitionIdentity,
                activatedAbility = ability,
                granterId = activation.staticGranterId,
                damageDistribution = soleShare(stateBeforeRepeat, activation, effect, effectiveTargetReqs)
            )
            val repeatStackResult = stackResolver.putActivatedAbility(
                currentState, repeatAbilityOnStack, action.targets,
                targetRequirements = effectiveTargetReqs,
                onceOnlyKind = ability.onceOnlyKind,
                selfGrantsAsTargeted = selfGrantsAsTargeted,
            )
            currentState = repeatStackResult.newState
            events.addAll(repeatStackResult.events)
            stationedEvent(currentState, repeatAbilityOnStack)?.let(events::add)
        }
        return currentState
    }

    /** Who stationed the permanent, when [activated] is a station ability (CR 702.184a). */
    private fun stationedEvent(state: GameState, activated: ActivatedAbilityOnStackComponent): CreatureStationedEvent? {
        val effect = activated.effect as? AddDynamicCountersEffect ?: return null
        if (effect.amount != DynamicAmount.StationCharge) return null
        val creatureId = activated.tappedPermanents.singleOrNull() ?: return null
        val context = EffectContext(
            sourceId = activated.sourceId, controllerId = activated.controllerId,
            tappedPermanents = activated.tappedPermanents, tappedEntitySnapshots = activated.tappedEntitySnapshots,
        )
        return CreatureStationedEvent(
            creatureId, activated.sourceId, activated.controllerId,
            power = conditionEvaluator.amounts.evaluate(state, DynamicAmount.StationCharge, context),
        )
    }

    /** What a lone target of the ability's division was assigned as it was activated, before costs (CR 601.2d). */
    private fun soleShare(
        state: GameState, activation: Activation, effect: Effect, requirements: List<TargetRequirement>
    ): Map<EntityId, Int>? {
        val action = activation.action
        if (action.targets.isEmpty()) return null
        val division = AnnouncedDivision.ofActivation(effect) ?: return null
        val context = EffectContext(
            sourceId = action.sourceId, controllerId = action.playerId, targets = action.targets,
            pipeline = PipelineState(namedTargets = EffectContext.buildNamedTargets(requirements, action.targets))
        )
        return AnnouncedDivision.soleShare(division, AnnouncedDivision.recipients(division, context)) {
            castPermissionUtils.divisionTotalAtActivation(
                state, division, activation.ability, action.sourceId, action.playerId, chosenX = activation.effectiveXValue
            )
        }
    }

    companion object {
        fun create(services: EngineServices): ActivateAbilityHandler {
            return ActivateAbilityHandler(
                services.cardRegistry,
                services.turnManager,
                services.costHandler,
                services.manaSolver,
                services.alternativePaymentHandler,
                services.effectExecutorRegistry,
                services.stackResolver,
                services.targetValidator,
                services.conditionEvaluator,
                services.castPermissionUtils,
                services.legalityKernel,
                services.manaAbilitySideEffectExecutor,
                services.zones,
                services.targetFinder
            )
        }
    }

    /**
     * The ability's X value for a [com.wingedsheep.sdk.scripting.costs.CostAtom.VariablePermanents]
     * cost, measured from the permanents the payer chose (CR 601.2b — a variable defined by a cost
     * choice is announced at activation). Read at target validation and stored on the stack for
     * resolution re-validation and `DynamicAmount.XValue`.
     *
     * Delegates to the shared [com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost.measure]
     * so the activated-ability path, the cast path, and the enumerators all measure a selection the
     * same way.
     */
    private fun variableCostX(
        state: GameState,
        atom: com.wingedsheep.sdk.scripting.costs.CostAtom.VariablePermanents,
        chosenIds: List<EntityId>,
    ): Int = com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
        .measure(state, atom.xMeasure, chosenIds)
}
