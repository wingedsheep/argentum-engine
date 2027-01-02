package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.mechanics.withCastingCostsOf
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.manaAbilitySourceAllowed
import com.wingedsheep.engine.mechanics.targeting.withTargetConstraints
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.giftForModes

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastGiftRecipientContinuation
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CastWithCreatureTypeContinuation
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.AdditionalCostSelectionKind
import com.wingedsheep.engine.core.CastSpellAdditionalCostContinuation
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.engine.core.LifeChangeReason
import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.ManaSpentEvent
import com.wingedsheep.engine.mechanics.DisturbCasts
import com.wingedsheep.engine.mechanics.EmergeCasts
import com.wingedsheep.engine.mechanics.SpliceCasts
import com.wingedsheep.engine.mechanics.EscalateCosts
import com.wingedsheep.engine.mechanics.FlashbackGrants
import com.wingedsheep.engine.mechanics.FlashTypeGrants
import com.wingedsheep.engine.state.forcedPlayFor
import com.wingedsheep.engine.mechanics.ModalChooseCounts
import com.wingedsheep.engine.mechanics.HarmonizeGrants
import com.wingedsheep.engine.mechanics.MayhemGrants
import com.wingedsheep.engine.mechanics.SneakWindow
import com.wingedsheep.engine.mechanics.WebSlinging
import com.wingedsheep.engine.mechanics.WarpGrants
import com.wingedsheep.engine.mechanics.MiracleGrants
import com.wingedsheep.engine.mechanics.mana.paymentSubtypesOf
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.core.tap
import com.wingedsheep.engine.core.TurnManager
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.event.PendingTrigger
import com.wingedsheep.engine.event.TriggerContext
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.bend.BendEvents
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.mechanics.mana.AlternativePaymentHandler
import com.wingedsheep.engine.mechanics.mana.TapForGeneric
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.LifePayableMana
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.ReplicateSource
import com.wingedsheep.engine.mechanics.stack.StackResolver
import com.wingedsheep.engine.mechanics.targeting.DynamicTargetCount
import com.wingedsheep.engine.mechanics.targeting.TargetValidator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.CountersRemovedEvent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.battlefield.PreparedSpellCopyComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.sdk.core.BendType
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.ForetoldComponent
import com.wingedsheep.engine.state.permissions.activeMayPlayFor
import com.wingedsheep.engine.state.components.identity.PlayWithAdditionalCostComponent
import com.wingedsheep.engine.state.components.identity.PlayWithCostIncreaseComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.PlayerCantPlayFromHandComponent
import com.wingedsheep.engine.state.components.player.CantCastFromNonHandZonesComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.player.ManaSpentOnSpellsThisTurnComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.TapReason
import com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.mechanics.mana.AdditionalManaForCounters
import com.wingedsheep.engine.state.components.stack.AdditionalEntryCounters
import com.wingedsheep.engine.mechanics.cost.spell.PutCountersOnPermanentCostKind
import com.wingedsheep.sdk.scripting.util.quantify
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostCheck
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostLedger
import com.wingedsheep.engine.mechanics.cost.spell.SpellCosts
import com.wingedsheep.engine.mechanics.cost.spell.AnnounceableX
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostAnnouncement
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostEnumeration
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import com.wingedsheep.sdk.scripting.CardCostAction
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PermanentCostAction
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.CastRestriction
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern as SdkGameEvent
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.StormCopyEffect
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.targets.withCount
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.MayPlayPermanentsFromGraveyard
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.core.Keyword

import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.state.components.player.GrantedSpellKeywordsComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.model.CastTimeCreatureTypeSource
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.captureEntitySnapshots
import kotlin.reflect.KClass
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.sdk.scripting.text.applyTextReplacement

/**
 * Handler for the CastSpell action.
 *
 * Orchestrates spell casting by delegating to focused components:
 * - [CastZoneResolver]: Determines where a card can be cast from
 * - [CastPaymentProcessor]: Handles mana payment via three strategies
 *
 * This handler owns the top-level validate/execute flow, cast restrictions,
 * additional cost processing, and trigger detection.
 */
class CastSpellHandler(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val turnManager: TurnManager,
    private val manaSolver: ManaSolver,
    private val costCalculator: CostCalculator,
    private val alternativePaymentHandler: AlternativePaymentHandler,
    private val costHandler: CostHandler,
    private val stackResolver: StackResolver,
    private val targetValidator: TargetValidator,
    private val conditionEvaluator: ConditionEvaluator,
    private val manaAbilitySideEffectExecutor: com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor,
    private val legality: LegalityKernel,
    private val targetFinder: TargetFinder,
    private val effectExecutors: com.wingedsheep.engine.handlers.effects.EffectExecutorRegistry,
) : ActionHandler<CastSpell> {
    override val actionType: KClass<CastSpell> = CastSpell::class
    private val predicateEvaluator = conditionEvaluator.predicates

    private val opponentTargets = com.wingedsheep.engine.handlers.actions.OpponentChosenTargets(targetFinder)
    private val zoneResolver = CastZoneResolver(cardRegistry, conditionEvaluator, legality)
    private val castPermissionUtils = com.wingedsheep.engine.legalactions.utils.CastPermissionUtils(
        cardRegistry, predicateEvaluator, conditionEvaluator
    )
    private val castCostTotaller = CastCostTotaller(
        cardRegistry, costCalculator, alternativePaymentHandler, zoneResolver, predicateEvaluator
    )
    private val paymentProcessor = CastPaymentProcessor(zones, manaSolver, costHandler, manaAbilitySideEffectExecutor)
    private val castCostPayer = CastCostPayer(
        zones,
        cardRegistry, costHandler, costCalculator, manaSolver, alternativePaymentHandler, paymentProcessor,
        castCostTotaller, zoneResolver, castPermissionUtils, conditionEvaluator, predicateEvaluator,
    )
    private val castRecords = CastRecords(
        cardRegistry, zoneResolver, costCalculator, castCostTotaller, stackResolver, predicateEvaluator
    )
    private val grantedKeywordResolver = com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver(cardRegistry)
    private val castTriggers = CastTriggers(predicateEvaluator, grantedKeywordResolver, stackResolver)
    private val castValidator = CastValidator(
        cardRegistry, turnManager, costCalculator, alternativePaymentHandler, costHandler, targetValidator,
        conditionEvaluator, zoneResolver, castPermissionUtils, castCostTotaller, castCostPayer,
        grantedKeywordResolver, predicateEvaluator, legality, targetFinder,
    )
    private val costEnumerationUtils = com.wingedsheep.engine.legalactions.utils.CostEnumerationUtils(
        manaSolver, costCalculator, predicateEvaluator, cardRegistry
    )
    private val targetEnumerationUtils = com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils(predicateEvaluator)

    /**
     * Older clients can ask for an alternative cost without naming it. Pin a graveyard
     * cast to the same alternative the price selects before interpreting its targets,
     * costs or resolution. For example, granted flashback cannot also apply overload.
     */
    private fun resolveGraveyardAlternative(state: GameState, action: CastSpell): CastSpell? {
        if (!action.useAlternativeCost || action.alternativeCostType != null ||
            state.turnOrder.none { action.cardId in state.getGraveyard(it) }
        ) return action
        val printed = state.getEntity(action.cardId)?.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId)?.withCastingCostsOf(state, action.cardId) } ?: return null
        val definition = com.wingedsheep.engine.mechanics.CastCharacteristics.definitionForCast(printed, action)
        val type = castCostTotaller.paidAlternativeCostType(state, action, definition) ?: return null
        return action.copy(alternativeCostType = type)
    }

    override fun validate(state: GameState, action: CastSpell): String? {
        val cast = resolveGraveyardAlternative(state, action) ?: return "No alternative casting cost available"
        return castValidator.validate(state, cast)
    }

    fun executeDuringResolution(state: GameState, action: CastSpell): ExecutionResult {
        if (com.wingedsheep.engine.mechanics.SplitSecond.isLocked(state, cardRegistry, conditionEvaluator)) {
            return ExecutionResult.error(state, com.wingedsheep.engine.mechanics.SplitSecond.REJECTION)
        }
        val cast = resolveGraveyardAlternative(state, action)
            ?: return ExecutionResult.error(state, "No alternative casting cost available")
        val error = castValidator.validate(state, cast, duringResolution = true)
        // A resolving instruction supplies its own permission to cast.
        return if (error != null) ExecutionResult.error(state, error)
        else execute(state, cast.copy(useFlashSacrifice = false))
    }

    /**
     * Why the cast an effect makes *while resolving* (cascade, discover, "cast it without paying its
     * mana cost") is forbidden, or null when it may proceed. Those casts skip the priority-window
     * [validate] — timing doesn't apply to them — but a cast prohibition still does: Drannith
     * Magistrate stops a cascaded card cast from exile, a "can't cast more than one spell each turn"
     * limit stops a second one. Checked against the card in the zone it is cast from, before any
     * free-cast grant or target prompt, so a forbidden cast simply never initiates and the effect
     * takes its "if you don't cast it" branch.
     *
     * Every such cast is made without paying the spell's mana cost, so its X must be 0 (CR 107.3b):
     * a spell whose own X can't be 0 ([com.wingedsheep.sdk.model.CardScript.xMinimum], Mind Grind)
     * can't be cast this way at all. Nor can an aftermath half from anywhere but a graveyard.
     */
    fun resolutionCastProhibition(state: GameState, action: CastSpell): String? =
        castPermissionUtils.castProhibition(state, action.playerId, action.cardId, action)
            ?: freeCastXFloorProhibition(state, action)
            ?: com.wingedsheep.engine.mechanics.AftermathCasts.zoneFailure(
                state, cardRegistry.getCard(state.getEntity(action.cardId)
                    ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.cardDefinitionId ?: ""), action
            )

    private fun freeCastXFloorProhibition(state: GameState, action: CastSpell): String? {
        val definitionId = state.getEntity(action.cardId)
            ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.cardDefinitionId ?: return null
        val floor = cardRegistry.getCard(definitionId)?.script?.xMinimum ?: 0
        return if (floor > 0) "X can't be 0, so this spell can't be cast without paying its mana cost" else null
    }

    /** Each cost the caster owes, reduced to the leg they took (see [SpellCosts.reduceAlternatives]). */
    private fun reduceCostAlternatives(
        costs: List<AdditionalCost>,
        state: GameState,
        playerId: EntityId,
        payment: AdditionalCostPayment?,
        choices: Map<ChoiceSlot, Int>,
        leg: com.wingedsheep.engine.mechanics.cost.spell.CostLeg?,
    ): List<AdditionalCost> = SpellCosts.reduceAlternatives(costs, state, playerId, payment, costHandler, choices, leg)

    /**
     * Ask how a cast an effect makes while it resolves ([CastSpell.askCostLeg]: cascade, discover,
     * "cast it without paying its mana cost") pays its either/or additional costs — "sacrifice a
     * creature or pay {3}{B}", "blight 2 or pay {1}" — before any cost is paid (CR 601.2b). Such a
     * cast arrives with no payment, which would otherwise always read as the mana half; a free cast
     * still owes that mana (CR 601.2f). Offers only the ways the caster can pay now and that this
     * cast can prompt for; one way left is taken without asking, none leaves the cast as it was.
     */
    private fun surfaceCostLegAnnouncement(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        cardComponent: CardComponent,
    ): ExecutionResult? {
        if (!action.askCostLeg || action.costLeg != null || action.castFaceDown || cardDef == null) return null
        val costs = com.wingedsheep.engine.mechanics.CastCharacteristics.scriptForCast(cardDef, action).additionalCosts
        val legs = com.wingedsheep.engine.mechanics.cost.spell.CostLegs.of(costs)
        if (legs.size <= 1) return null
        val payment = action.additionalCostPayment
        // A half the payment already supplies was announced with it.
        if (!payment?.blightTargets.isNullOrEmpty() ||
            SpellCosts.orPayHalvesTaken(costs, payment).values.any { it }) return null
        val offered = legs.indices
            // A named choice's branch is announced on its own (surfaceAdditionalCostChoice).
            .filter { i -> legs[i].choices.all { (slot, option) -> action.additionalCostChoices[slot]?.equals(option) ?: true } }
            .distinctBy { Triple(legs[it].insteadOfMana, legs[it].blight, legs[it].options) }
            .filter { legPayable(state, action.copy(costLeg = it), legs[it], cardDef, cardComponent) }
        when (offered.size) {
            0 -> return null
            1 -> return execute(state, action.copy(costLeg = offered.single()))
        }
        val cardName = state.getEntity(action.cardId)?.get<CardComponent>()?.name ?: "the spell"
        return state.withPriority(action.playerId).suspendForDecision(
            question = { id -> ChooseOptionDecision(
                id = id,
                playerId = action.playerId,
                prompt = "Choose how to pay $cardName's additional cost",
                context = DecisionContext(sourceId = action.cardId, sourceName = cardName, phase = DecisionPhase.CASTING),
                options = offered.map { legLabel(legs[it]) },
            ) },
            answer = com.wingedsheep.engine.core.CastCostLegContinuation(action, offered),
        )
    }

    /**
     * What [leg] pays, as an option: "Sacrifice a creature", "Blight 2", "Pay {3}{B}" — or, for the
     * declined half of an optional cost ("you may blight 1"), "Pay no additional cost".
     */
    private fun legLabel(leg: com.wingedsheep.engine.mechanics.cost.spell.CostLeg): String = buildList {
        leg.blight?.let { add("Blight ${it.blightAmount}") }
        leg.insteadOfMana.mapTo(this) { it.description }
        leg.options.mapTo(this) { it.description }
        if (leg.surcharge != ManaCost.ZERO) add("Pay ${leg.surcharge}")
    }.joinToString(", ") { it.replaceFirstChar(Char::uppercase) }.ifEmpty { "Pay no additional cost" }

    /**
     * Whether the caster can pay [leg] now, by a payment this handler can prompt for: each non-mana
     * half a selection [surfaceUnpaidAdditionalCostSelection] asks for, or one paid unprompted
     * (life); a blight half needs a creature to blight. The mana is what the cast would charge with
     * [legCast] announcing that leg — its surcharge and the spell's own cost when it isn't free,
     * after every increase and reduction (CR 601.2f).
     */
    private fun legPayable(
        state: GameState,
        legCast: CastSpell,
        leg: com.wingedsheep.engine.mechanics.cost.spell.CostLeg,
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        cardComponent: CardComponent,
    ): Boolean {
        val playerId = legCast.playerId
        val halves = SpellCosts.flattenComposites(leg.insteadOfMana + leg.options)
        val announcement = costAnnouncement(state, legCast, halves)
        val promptable = halves.all { SpellCosts.paysUnprompted(it) || SpellCosts.selection(announcement, it) != null }
        if (!promptable || !halves.all { SpellCosts.canPay(state, it, playerId, costHandler) }) return false
        if (leg.blight != null && blightableCreatures(state, playerId).isEmpty()) return false
        val playForFree = zoneResolver.hasPlayWithoutPayingCost(state, playerId, legCast.cardId) ||
            legCast.useWithoutPayingManaCost
        val mana = castCostTotaller.totalCost(
            state, legCast, cardDef, cardComponent, playForFree,
            castingFromCommandZone = zoneResolver.hasCommanderCastPermission(state, playerId, legCast.cardId),
        ) ?: cardComponent.manaCost // as execute() charges a server-initiated cast with no base
        return mana.isEmpty() || manaSolver.canPay(state, playerId, mana)
    }

    private fun blightableCreatures(state: GameState, playerId: EntityId): List<EntityId> {
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).filter {
            projected.isCreature(it) && projected.canReceiveCounters(it, com.wingedsheep.sdk.core.CounterType.MINUS_ONE_MINUS_ONE)
        }
    }

    /**
     * The creature a resolution-time cast that announced the blight half ([CastSpell.costLeg]) puts
     * its -1/-1 counters on: no client sent a blight target, so ask, or take the only one.
     */
    private fun surfaceUnpaidBlight(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
    ): ExecutionResult? {
        val blight = com.wingedsheep.engine.mechanics.cost.spell.CostLegs.announced(action, cardDef)?.blight ?: return null
        if (!action.additionalCostPayment?.blightTargets.isNullOrEmpty()) return null
        val options = blightableCreatures(state, action.playerId)
        if (options.isEmpty()) return ExecutionResult.error(state, "Cannot pay additional cost: no creature to blight")
        if (options.size == 1) return execute(state, withAdditionalCostSelection(action, AdditionalCostSelectionKind.BLIGHT, options))
        val cardName = state.getEntity(action.cardId)?.get<CardComponent>()?.name ?: "spell"
        return state.withPriority(action.playerId).suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = "Choose a creature you control to blight ${blight.blightAmount} for $cardName",
                    context = DecisionContext(sourceId = action.cardId, sourceName = cardName, phase = DecisionPhase.CASTING),
                    options = options,
                    minSelections = 1,
                    maxSelections = 1,
                    useTargetingUI = true,
                )
            },
            answer = CastSpellAdditionalCostContinuation(
                cardId = action.cardId,
                casterId = action.playerId,
                baseCastAction = action,
                costKind = AdditionalCostSelectionKind.BLIGHT,
            ),
        )
    }

    /**
     * Casts the spell, one stage of the casting procedure (CR 601.2) after another:
     *  1. announce it — which face, which modes, which targets for each mode (601.2a–c);
     *  2. determine the total cost (601.2f) and the additional costs it owes;
     *  3. pay (601.2g–h);
     *  4. record the cast (601.2i) and put it on the stack;
     *  5. the abilities and riders the cast itself sets off.
     * Any stage can pause for a player's choice; a pause before payment leaves no side effects, so
     * the re-entry with the answer merged into the action is safe.
     */
    override fun execute(state: GameState, action: CastSpell): ExecutionResult = executeWithLockedManaCost(state, action, null)

    internal fun executeWithLockedManaCost(state: GameState, action: CastSpell, lockedCost: ManaCost?, lockedAdditionalCosts: List<AdditionalCost>? = null,
        assist: AssistPayment? = null,
        selfGrantsAsTargeted: Map<EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>? = null,
        lockedReplicateSources: List<ReplicateSource?>? = null,
    ): ExecutionResult {
        val cast = resolveGraveyardAlternative(state, action)
            ?: return ExecutionResult.error(state, "No alternative casting cost available")
        val result = executeAnnounced(state, cast, lockedCost, lockedAdditionalCosts, assist,
            selfGrantsWhenTargeted = selfGrantsAsTargeted, lockedReplicateSources = lockedReplicateSources)
        // An unfinished cost/target picker still presents a card in its original zone. Rebuild
        // the announcement when resumed; cancellation must not leave Aura characteristics behind.
        return if (action.cardId !in result.state.stack && action.cardId !in result.state.getBattlefield()) {
            result.copy(state = com.wingedsheep.engine.mechanics.CastCharacteristics.end(result.state, action.cardId))
        } else result
    }

    private fun surfaceAdditionalCostChoice(
        state: GameState,
        action: CastSpell,
        costs: List<AdditionalCost>,
    ): ExecutionResult? {
        val choice = SpellCosts.flattenComposites(costs).filterIsInstance<AdditionalCost.Choice>()
            .firstOrNull { it.choiceSlot != null && it.choiceSlot !in action.additionalCostChoices }
            ?: return null
        val offered = choice.options.indices.filter {
            com.wingedsheep.engine.handlers.costs.ChoiceCostResolver.optionCostInfo(
                state, action.playerId, choice.options[it], costEnumerationUtils, action.cardId
            ) != null
        }
        if (offered.isEmpty()) return ExecutionResult.error(state, "Cannot pay any additional-cost branch")
        return state.withPriority(action.playerId).suspendForDecision(
            question = { id -> com.wingedsheep.engine.core.ChooseOptionDecision(
                id = id,
                playerId = action.playerId,
                prompt = "Choose an additional cost",
                context = DecisionContext(sourceId = action.cardId, phase = DecisionPhase.CASTING),
                options = offered.map { choice.options[it].description },
                canCancel = true,
            ) },
            answer = com.wingedsheep.engine.core.CastCostChoiceContinuation(action, choice.choiceSlot!!, offered),
        )
    }

    /** The `{X}` alternative cost a resolution-time miracle or madness cast is about to pay, or null. */
    private fun unannouncedXCost(state: GameState, action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition): ManaCost? {
        if (action.useAlternativeCost && action.alternativeCostType == AlternativeCostType.MIRACLE) {
            return MiracleGrants.effectiveMiracle(state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator)
                ?.cost?.takeIf { it.hasX }
        }
        if (action.useAlternativeCost || madnessChoice(state, action).isEmpty()) return null
        return state.getEntity(action.cardId)?.get<PlayWithFixedAlternativeManaCostComponent>()
            ?.costFor(null, action.useOtherFixedCost)?.takeIf { it.hasX }
    }

    /** The most the caster can make for the {X} in [cost] after its fixed part, like a cycling {X}. */
    private fun xManaCeiling(
        state: GameState, action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition, cost: ManaCost,
    ): Int {
        val playerId = action.playerId
        val payable = LifePayableMana.apply(state, cardRegistry, playerId, cost)
        val most = ((manaSolver.getAvailableManaCount(state, playerId) - manaSolver.leastManaOwed(state, playerId, payable)) /
            cost.xCount.coerceAtLeast(1)).coerceAtLeast(0)
        return manaSolver.maxXUnderRestriction(state, playerId, payable, most,
            com.wingedsheep.engine.mechanics.CastCharacteristics.xManaRestriction(state, cardDef, action))
    }

    /** [action] as [costs] are announced and chosen for: what each says of its X, and still needs picked. */
    private fun costAnnouncement(state: GameState, action: CastSpell, costs: List<AdditionalCost>) = SpellCostAnnouncement(
        SpellCostEnumeration(state, action.playerId, action.cardId, costEnumerationUtils, predicateEvaluator), action, costs, costHandler
    )

    /**
     * The additional costs [action] is known to owe while it is announced. An either/or cost whose
     * way of being paid ([CastSpell.costLeg]) is still to be asked owes neither half yet. So an X
     * inside one half, which no card prints, is asked for only after a non-modal spell's targets.
     */
    private fun announcedCosts(state: GameState, action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition): List<AdditionalCost> {
        val owed = castCostPayer.owedAdditionalCosts(state, action, cardDef)
        if (action.costLeg == null && action.additionalCostChoices.isEmpty()) return owed
        return reduceCostAlternatives(
            owed, state, action.playerId, action.additionalCostPayment, action.additionalCostChoices,
            com.wingedsheep.engine.mechanics.cost.spell.CostLegs.announced(action, cardDef),
        )
    }

    /**
     * The values of X the caster may announce for the additional costs of a cast an effect makes as
     * it resolves ([CastSpell.askCostLeg]) — "sacrifice X creatures", "pay X life", "discard X
     * cards" — or null when none has an X. Such a cost is owed, and its X chosen, even when the mana
     * cost isn't paid (CR 118.9d, 601.2b). Each cost says which values it allows beside the others
     * ([SpellCosts.announceableX]); the cast itself caps them at the tightest of
     *  - the mana they can make, when the spell also charges an {X} (Aether Tide) — or 0 when its {X}
     *    mana cost is replaced by nothing or by a cost without {X} (CR 107.3b);
     *  - the legal targets of an "X target …" (CR 601.2c), as `LegalActionEnumerator` caps an offer.
     */
    private fun additionalCostX(state: GameState, action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition): AnnounceableX? {
        if (!action.askCostLeg || action.castFaceDown) return null
        val announcement = costAnnouncement(state, action, announcedCosts(state, action, cardDef))
        val owed = SpellCosts.announceableX(announcement) ?: return null
        val cardComponent = state.getEntity(action.cardId)?.get<CardComponent>() ?: return null
        val transformedFace = transformedCastFace(state, action, null)

        val charged = castCostTotaller.totalCost(
            state, action, cardDef, cardComponent,
            playForFree = zoneResolver.hasPlayWithoutPayingCost(state, action.playerId, action.cardId) || action.useWithoutPayingManaCost,
            castingFromCommandZone = zoneResolver.hasCommanderCastPermission(state, action.playerId, action.cardId),
        )
        val printed = action.faceIndex?.let { cardDef.cardFaces.getOrNull(it)?.manaCost }
            ?: (transformedFace ?: cardDef).manaCost
        val manaCap = when {
            charged?.hasX == true -> xManaCeiling(state, action, cardDef, charged).let { ceiling ->
                val life = com.wingedsheep.engine.mechanics.CastCharacteristics.xAlsoPaidInLife(cardDef, action)
                    ?: return@let ceiling
                manaSolver.maxXAlsoPaidInLife(state, action.playerId, ceiling, charged, announcement.lifeOwedBeside(life))
            }
            printed.hasX && SpellCosts.xIsZero(
                announcement,
                action.faceIndex?.let { cardDef.cardFaces.getOrNull(it)?.script?.additionalCosts }
                    ?: castCostPayer.additionalCostsForModes(cardDef, action),
            ) -> 0
            else -> Int.MAX_VALUE
        }

        val requirements = spellTargeting(state, action, cardDef, transformedFace).requirements
        val targetCap = targetEnumerationUtils.buildSpellTargetInfos(state, action.playerId, requirements, action.cardId)
            .filter { it.xConstrainsCountExactly }
            // The spell is on the stack by now, and never a legal target for itself (CR 115.5).
            .minOfOrNull { info ->
                info.copy(
                    validTargets = info.validTargets - action.cardId,
                    validTargetsByPrefix = info.validTargetsByPrefix?.mapValues { (_, legal) -> legal - action.cardId },
                ).mostPicksUnderAnyPrefix()
            } ?: Int.MAX_VALUE
        return owed.atMost(minOf(manaCap, targetCap))
    }

    /**
     * The values the caster may announce for the X (CR 601.2b) a cast made while an effect resolves
     * still owes, or null when it owes none: an X an opponent defines (Spoils of War, CR 107.3c), one
     * in an additional cost ([additionalCostX]), a miracle cast (Entreat the Angels' {X}{W}{W}) or a
     * madness cast (From Under the Floorboards' madness {X}{B}{B}, CR 702.35b — madness follows the
     * alternative-cost rules of 601.2b). A miracle or madness {X} is bounded by the mana the caster
     * can make after the cost's fixed part, like a cycling {X}; the payment still charges the total
     * authoritatively.
     */
    private fun xToAnnounce(state: GameState, action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition): AnnounceableX? =
        definedXValues(state, action, cardDef)?.let(AnnounceableX::of)
            ?: additionalCostX(state, action, cardDef)
            ?: legality.nonManaSpellX(state, action, cardDef)?.let { AnnounceableX(it) }
            ?: unannouncedXCost(state, action, cardDef)?.let { AnnounceableX(0..xManaCeiling(state, action, cardDef, it)) }

    /** What a cast that hasn't announced its X owes the caster: a [Question], or [Impossible]. */
    sealed interface UnannouncedX {
        data class Question(val ask: (String) -> com.wingedsheep.engine.core.ChooseNumberDecision) : UnannouncedX

        /** No value of X can be paid — "at least three" of what the caster has two of: the spell can't be cast (CR 601.2h). */
        data object Impossible : UnannouncedX
    }

    /**
     * The X announcement [action] still owes, or null: the question no client asked, without which
     * the spell would be cast with X = 0.
     *
     * Public so the synthesized cast that picks targets for such a spell can ask X *first*: a
     * target count or division that reads X (Avacyn's Judgment) is announced after it (601.2c–d).
     */
    fun unannouncedX(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition? = state.getEntity(action.cardId)
            ?.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId)?.withCastingCostsOf(state, action.cardId) },
    ): UnannouncedX? {
        if (action.xValue != null || cardDef == null) return null
        val x = xToAnnounce(state, action, cardDef) ?: return null
        if (x.isEmpty) return UnannouncedX.Impossible
        val cardName = state.getEntity(action.cardId)?.get<CardComponent>()?.name ?: "the spell"
        return UnannouncedX.Question { id -> com.wingedsheep.engine.core.ChooseNumberDecision(
            id = id,
            playerId = action.playerId,
            prompt = "Choose X for $cardName (${x.values?.joinToString(" or ") ?: "${x.min}-${x.max}"})",
            context = DecisionContext(sourceId = action.cardId, sourceName = cardName, phase = DecisionPhase.CASTING),
            minValue = x.min,
            maxValue = x.max,
        ) }
    }

    private fun definedXValues(state: GameState, action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition): Set<Int>? =
        if (action.castFaceDown || action.faceIndex != null) null
        else legality.definedSpellXValues(state, action.playerId, action.cardId, cardDef.script)?.takeIf { it.isNotEmpty() }

    /** Why [x] can't answer [unannouncedX], or null: a number between two opponents' counts is not legal. */
    fun announcedXError(state: GameState, action: CastSpell, x: Int): String? {
        val cardDef = state.getEntity(action.cardId)?.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId)?.withCastingCostsOf(state, action.cardId) } ?: return null
        val legal = xToAnnounce(state, action, cardDef) ?: return null
        return if (x in legal) null else "X must be ${legal.values?.joinToString(" or ") ?: "from ${legal.min} to ${legal.max}"}"
    }

    /** [CastValidator.requiredTargetError] for a cast whose targets were chosen after validation. */
    internal fun requiredTargetError(state: GameState, action: CastSpell): String? {
        val definition = com.wingedsheep.engine.mechanics.CastCharacteristics.definitionForCast(
            state.getEntity(action.cardId)?.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId) }, action
        )
        return castValidator.requiredTargetError(state, action, definition, transformedCastFace(state, action, null))
    }

    /** Ask for the X [unannouncedX] finds still owed, then re-enter the cast with it. */
    private fun surfaceUnannouncedX(state: GameState, action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition?): ExecutionResult? =
        when (val owed = unannouncedX(state, action, cardDef)) {
            null -> null
            UnannouncedX.Impossible -> ExecutionResult.error(state, "Cannot pay additional cost: no value of X can be paid")
            is UnannouncedX.Question -> state.withPriority(action.playerId).suspendForDecision(
                question = owed.ask,
                answer = com.wingedsheep.engine.core.CastChooseXContinuation(action),
            )
        }

    /** [action] with the X announced for an effect's cast recorded where a cost paid by an amount ("pay X life") reads it. */
    private fun withAnnouncedX(state: GameState, action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition?): CastSpell {
        val x = action.xValue ?: return action
        if (!action.askCostLeg || action.castFaceDown || cardDef == null) return action
        return action.copy(additionalCostPayment = SpellCosts.announceX(announcedCosts(state, action, cardDef), x, action.additionalCostPayment))
    }

    /**
     * Ask for the division of damage, or of damage prevention, (CR 601.2d) a spell cast while an effect resolves reaches the
     * handler without — Avacyn's Judgment cast for its madness cost, a cascaded Arc Lightning. A
     * cast a player submits can't get here undivided (the validator demands the split), but a
     * synthesized one has no client to announce it; left alone, the damage would only be divided
     * as the spell resolves, after a target may have become illegal — and the ruling is that the
     * original division still applies to the survivors. The total reads the announced X and, for a
     * madness cast, `Conditions.MadnessCostWasPaid`, exactly as the validator and the executor do.
     */
    private fun surfaceUnannouncedDivision(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        transformedFace: com.wingedsheep.sdk.model.CardDefinition?,
    ): ExecutionResult? {
        if (action.damageDistribution != null || cardDef == null) return null
        val division = castValidator.castDivision(action, cardDef)?.takeIf {
            com.wingedsheep.engine.handlers.effects.AnnouncedDivision.mustBeAnnouncedAtCast(it) ||
                cardDef.script.xDefinedByOpponent != null
        } ?: return null
        val targets = castValidator.dividedTargets(state, action, cardDef, division, transformedFace)
            .map { it.toEntityId() }.distinct()
        if (targets.size < 2) return null
        val total = divisionTotal(state, action, cardDef, division, castValidator.announcedX(action, cardDef))
        val minPerTarget = com.wingedsheep.engine.handlers.effects.AnnouncedDivision.minPerTarget(division)
        // Each target must be assigned at least 1 (CR 601.2d). A free cast whose target prompt
        // couldn't see the total (a cascaded X spell divides X = 0) can't be divided now; it keeps
        // the resolution-time division rather than failing a cast the player already made.
        if (total < targets.size * minPerTarget) return null
        val cardName = state.getEntity(action.cardId)?.get<CardComponent>()?.name ?: "the spell"
        return state.withPriority(action.playerId).suspendForDecision(
            question = { id -> com.wingedsheep.engine.core.DistributeDecision(
                id = id,
                playerId = action.playerId,
                prompt = com.wingedsheep.engine.handlers.effects.AnnouncedDivision.prompt(division, total, targets.size),
                context = DecisionContext(sourceId = action.cardId, sourceName = cardName, phase = DecisionPhase.CASTING),
                totalAmount = total,
                targets = targets,
                minPerTarget = minPerTarget,
                preventsDamage = com.wingedsheep.engine.handlers.effects.AnnouncedDivision.preventsDamage(division),
                dealsDamage = com.wingedsheep.engine.handlers.effects.AnnouncedDivision.dealsDamage(division),
            ) },
            answer = com.wingedsheep.engine.core.CastDivideDamageContinuation(action),
        )
    }

    private fun divisionTotal(
        state: GameState, action: CastSpell, cardDef: com.wingedsheep.sdk.model.CardDefinition,
        division: com.wingedsheep.sdk.scripting.effects.Effect, x: Int?,
    ): Int = com.wingedsheep.engine.handlers.effects.AnnouncedDivision.total(
        state, division, EffectContext(sourceId = action.cardId, controllerId = action.playerId, xValue = x),
        predicateEvaluator.amounts, cardDef.script.castTimeCaptures,
    )

    /**
     * What a lone target of the spell's division was assigned at announcement (CR 601.2d), read from
     * the state before costs were paid; [costDefinedX] is an X only the payment fixes.
     */
    private fun soleShare(
        originState: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        transformedFace: com.wingedsheep.sdk.model.CardDefinition?,
        costDefinedX: Int?,
    ): Map<EntityId, Int>? {
        if (cardDef == null || action.targets.isEmpty()) return null
        val division = castValidator.castDivision(action, cardDef) ?: return null
        val recipients = castValidator.dividedTargets(originState, action, cardDef, division, transformedFace)
        return com.wingedsheep.engine.handlers.effects.AnnouncedDivision.soleShare(division, recipients) {
            divisionTotal(originState, action, cardDef, division, costDefinedX ?: castValidator.announcedX(action, cardDef))
        }
    }

    /**
     * Ask an opponent for the targets "of an opponent's choice" (Evangelize), after the caster's own
     * (CR 601.7b) and before any cost is paid.
     */
    private fun surfaceOpponentChosenTargets(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        transformedFace: com.wingedsheep.sdk.model.CardDefinition?,
        cardComponent: CardComponent,
    ): ExecutionResult? {
        if (action.castFaceDown || action.opponentTargetChooserId != null) return null
        val requirements = spellTargeting(state, action, cardDef, transformedFace).requirements
            .applyTextReplacement(com.wingedsheep.engine.state.components.identity.TextChanges.forSpell(state, action.cardId))
        return opponentTargets.ask(state, action, cardComponent.name, requirements)
    }

    private fun chooseCastingOpponent(
        state: GameState,
        action: CastSpell,
        sourceName: String,
        opponents: List<EntityId>,
        choosingMode: Boolean = false,
    ): ExecutionResult = state.withPriority(action.playerId).suspendForDecision(
        question = { id ->
            ChooseOptionDecision(
                id = id,
                playerId = action.playerId,
                prompt = if (choosingMode) "Choose an opponent to choose the mode"
                    else "Choose an opponent to receive the gift",
                context = DecisionContext(action.cardId, sourceName, DecisionPhase.CASTING),
                options = opponents.map { state.getEntity(it)?.get<PlayerComponent>()?.name ?: "Opponent" },
                canCancel = true,
            )
        },
        answer = CastGiftRecipientContinuation(action, opponents, choosingMode),
    )

    /** A helper's agreed [share] and how to charge it, run as the spell itself is paid for. */
    internal class AssistPayment(val share: Assist.Share, val charge: (GameState) -> ExecutionResult)

    internal fun resumeAssist(
        state: GameState,
        frame: com.wingedsheep.engine.core.CastAssistContinuation,
        assist: AssistPayment?,
    ): ExecutionResult = executeAnnounced(
        state.withPriority(frame.action.playerId), frame.action, frame.cost.reduceGeneric(assist?.share?.amount ?: 0),
        assist = assist, assistAnswered = true, selfGrantsWhenTargeted = frame.selfGrantsAsTargeted,
    )

    private fun executeAnnounced(
        inputState: GameState, declaration: CastSpell, lockedCost: ManaCost? = null,
        lockedAdditionalCosts: List<AdditionalCost>? = null,
        assist: AssistPayment? = null, assistAnswered: Boolean = false,
        selfGrantsWhenTargeted: Map<EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>? = null,
        lockedReplicateSources: List<ReplicateSource?>? = null,
    ): ExecutionResult {
        val contribution = assist?.share?.amount ?: 0
        val state = com.wingedsheep.engine.mechanics.CastCharacteristics.announce(inputState, declaration, cardRegistry)
        val cardComponent = state.getEntity(declaration.cardId)?.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Card not found")
        val cardDef = com.wingedsheep.engine.mechanics.CastCharacteristics.definitionForCast(
            cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, declaration.cardId), declaration
        )

        // A mode picker resumes here with the branch fixed. Lock the recipient before any
        // cost is paid, including when a later payment step must suspend and resume the cast.
        val action = withAnnouncedX(state, if (!declaration.castFaceDown && declaration.giftRecipient == null &&
            cardDef?.giftForModes(declaration.chosenModes) != null
        ) {
            val opponents = state.getOpponents(declaration.playerId)
            when (opponents.size) {
                0 -> return ExecutionResult.error(state, "No opponent can receive the gift")
                1 -> declaration.copy(giftRecipient = opponents.single())
                else -> return chooseCastingOpponent(state, declaration, cardComponent.name, opponents)
            }
        } else declaration, cardDef)

        // --- 1. Announce (CR 601.2a–c) -----------------------------------------------------------

        // Modal DFC back face (CR 712.11b) — resolved pre-cast, while the card is still in hand. Kept
        // apart from `transformedFace` because the cast's mana value reads *this* face's printed cost,
        // which the merged face alone can't distinguish from the other routes.
        val modalBackFace = if (action.useAlternativeCost && action.altAllows(AlternativeCostType.MODAL_BACK_FACE)) {
            zoneResolver.modalBackCastFace(state, action.playerId, action.cardId)
        } else null
        val transformedFace = transformedCastFace(state, action, modalBackFace)

        // Rule 400.7: a card that changed zones is a new object. Drop any stale LinkedExileComponent
        // carried over from a previous battlefield visit (e.g. Veteran Survivor bounced to hand, then
        // recast) before additional costs run — a behold-and-exile cost on this same cast will attach
        // a fresh one afterwards.
        val announcedState = state.updateEntity(action.cardId) { c -> c.without<LinkedExileComponent>() }
        val rawCosts = lockedAdditionalCosts ?: castCostPayer.owedAdditionalCosts(announcedState, action, cardDef)
        SpellCosts.validateChoiceDeclarations(rawCosts, action.additionalCostChoices)?.let {
            return ExecutionResult.error(state, it)
        }
        val typeChoice = cardDef?.script?.castTimeCreatureTypeChoice?.takeUnless { action.castFaceDown }
        if (typeChoice != null) {
            announceCreatureType(announcedState, action, typeChoice, cardComponent.name)?.let { return it }
        } else if (action.chosenCreatureType != null) {
            return ExecutionResult.error(state, "This spell does not choose a creature type")
        }
        surfaceAdditionalCostChoice(announcedState, action, rawCosts)?.let { return it }
        surfaceCostLegAnnouncement(announcedState, action, cardDef, cardComponent)?.let { return it }
        val leg = com.wingedsheep.engine.mechanics.cost.spell.CostLegs.announced(action, cardDef)
        surfaceUnannouncedX(announcedState, action, cardDef)?.let { return it }
        pauseForUnannouncedModesOrTargets(announcedState, action, cardDef, cardComponent)?.let { return it }
        surfaceOpponentChosenTargets(announcedState, action, cardDef, transformedFace, cardComponent)?.let { return it }
        surfaceUnannouncedDivision(announcedState, action, cardDef, transformedFace)?.let { return it }
        val authorization = castRecords.captureAuthorization(announcedState, action, cardComponent)

        // --- 2. Determine the total cost (CR 601.2f) ---------------------------------------------

        // Targets are chosen now (CR 601.2c); every payment and any mana made for one comes later.
        val untargeted = action.targets.isEmpty() && action.modeTargetsOrdered.all { it.isEmpty() }
        val selfGrantsAsTargeted = selfGrantsWhenTargeted ?: if (untargeted) null
            else com.wingedsheep.engine.event.ConditionalSelfGrants.asTargetsWereChosen(
                announcedState, action.cardId, cardRegistry, conditionEvaluator)

        // Free if PlayWithoutPayingCostComponent is present, or if a MayCastWithoutPayingManaCost
        // battlefield source (e.g. Weftwalking) is the chosen alt; mutual exclusion and the gate were
        // already enforced in validate(). The card may have left the command zone in `state` since
        // validate(), but `announcedState` still has it there because `castSpell` hasn't run.
        val playForFree = zoneResolver.hasPlayWithoutPayingCost(announcedState, action.playerId, action.cardId) ||
            action.useWithoutPayingManaCost
        val totalCost = lockedCost ?: castCostTotaller.totalCost(
            announcedState, action, cardDef, cardComponent, playForFree,
            castingFromCommandZone = zoneResolver.hasCommanderCastPermission(announcedState, action.playerId, action.cardId),
        )
            // validate() rejects a cast with no available base, so this is only reached by a
            // server-initiated cast that skipped it; pay the printed cost rather than nothing.
            ?: cardComponent.manaCost

        val owedCosts = lockedAdditionalCosts ?: reduceCostAlternatives(
            rawCosts, announcedState, action.playerId, action.additionalCostPayment, action.additionalCostChoices, leg
        )
        // The declared optional cost, put through the *same* reduction as the full list, so payment
        // can recognise it by equality. Reducing both sides is what makes the match survive an
        // `AdditionalCost.Composite` or `Choice` wrapper: the reduction flattens composites and picks
        // a Choice's leg, so an unreduced wrapper would never match and would silently drop the tap
        // cause.
        val declaredSlotCosts = reduceCostAlternatives(
            listOfNotNull(castCostPayer.declaredSlotCost(announcedState, action, cardDef)), announcedState, action.playerId, action.additionalCostPayment, action.additionalCostChoices, leg
        )

        // Server-initiated free cast: pay the spell's printed additional costs even though the mana
        // cost is waived (CR 601.2f / 118.9). A normal client cast arrives with the selections already
        // in `additionalCostPayment` (validated in validate()); copy-and-cast pipelines (Roving
        // Actuator, Shiko, Cascade) call execute() directly with no payment, so the selection is
        // surfaced here. The pause sits before any cost is paid, so the re-entry on resume (with the
        // chosen entities merged into the payment) is side-effect free.
        surfaceUnpaidAdditionalCostSelection(announcedState, action, owedCosts)?.let { return it }
        surfaceUnpaidBlight(announcedState, action, cardDef)?.let { return it }
        if (action.additionalCostChoices.isNotEmpty()) {
            val check = com.wingedsheep.engine.mechanics.cost.spell.SpellCostCheck(
                announcedState, action, costHandler, predicateEvaluator
            )
            owedCosts.firstNotNullOfOrNull { SpellCosts.validate(check, it) }?.let {
                return ExecutionResult.error(announcedState, it)
            }
        }

        val assistGrants = if (totalCost.genericAmount > 0 || assist != null)
            Assist.grants(announcedState, action.playerId, cardRegistry) else emptyList()
        val printedAssist = !action.castFaceDown && cardDef?.hasKeyword(Keyword.ASSIST) == true
        if (lockedCost == null && totalCost.genericAmount > 0 && (printedAssist || assistGrants.isNotEmpty())) {
            // A spell cast face down has no name to give away (CR 708.4).
            val spellName = if (action.castFaceDown) com.wingedsheep.engine.state.FACE_DOWN_DISPLAY_NAME else cardComponent.name
            val candidates = announcedState.getOtherPlayers(action.playerId)
            if (candidates.isNotEmpty()) return inputState.withPriority(action.playerId).suspendForDecision(
                question = { id -> ChooseOptionDecision(
                    id = id, playerId = action.playerId, prompt = "Ask another player to help pay for ${spellName}?",
                    context = DecisionContext(action.cardId, spellName, DecisionPhase.CASTING),
                    options = listOf("Pay on my own") + candidates.map {
                        announcedState.getEntity(it)?.get<PlayerComponent>()?.name ?: "Player"
                    },
                    canCancel = true
                ) },
                answer = com.wingedsheep.engine.core.CastAssistContinuation(action, totalCost, candidates, spellName,
                    selfGrantsAsTargeted = selfGrantsAsTargeted)
            )
        }

        val replicateSources = lockedReplicateSources ?: castTriggers.replicateSources(announcedState, action, cardDef)

        // Mana auto-pay never spends — a life-funded mana action, a hand mana ability — is produced
        // by the player, so when auto-pay alone falls short surface the mana window
        // before any cost is committed, retaining both the announcement and its locked price.
        if ((lockedCost == null || assistAnswered) && action.paymentStrategy is com.wingedsheep.engine.core.PaymentStrategy.AutoPay &&
            com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow.hasManualOnlyMana(announcedState, action.playerId, cardRegistry, manaSolver)) {
            val computed = castCostTotaller.validationCost(announcedState, action, cardDef, cardComponent, playForFree,
                zoneResolver.hasCommanderCastPermission(announcedState, action.playerId, action.cardId))
                ?.let { it.copy(cost = it.cost.reduceGeneric(contribution)) }
            if (computed != null) {
                val sources = manaSolver.findAvailableManaSources(announcedState, action.playerId)
                    .filter { !it.requiresSacrifice && it.tapPermanentsSubCost == null }.map { it.entityId }
                val explicit = action.copy(paymentStrategy = com.wingedsheep.engine.core.PaymentStrategy.Explicit(sources))
                if (castCostPayer.validateManaPayment(announcedState, explicit, computed.cost, computed.paymentXValue) != null) {
                    val cost = castCostPayer.relaxForCastPermission(announcedState, action, computed.cost, computed.paymentXValue)
                        .withXAs(computed.paymentXValue)
                    // A cast restricted to certain sources' mana (Security Rhox) offers only those
                    // sources and counts only their floating mana — when the window opens and when
                    // its answer floats the chosen mana, so every non-matching source (sacrifice
                    // sources included) is refused on both sides.
                    val restricted = castCostPayer.manaSourceRestriction(announcedState, action, cardDef)
                    val windowState = restricted?.state ?: announcedState
                    val refused = if (restricted == null) emptySet() else manaSolver
                        .findAvailableManaSources(announcedState, action.playerId).map { it.entityId }
                        .filterNot { windowState.manaAbilitySourceAllowed(action.playerId, it, predicateEvaluator) }
                        .toSet()
                    return announcedState.suspendForDecision(
                        question = { id -> com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow.buildDecision(
                            windowState, action.playerId, cost, id, "Produce mana for ${cardComponent.name}",
                            DecisionContext(sourceId = action.cardId, sourceName = cardComponent.name, phase = DecisionPhase.CASTING),
                            true, manaSolver, excludeSources = refused,
                            spellContext = castCostPayer.spellPaymentContext(announcedState, action, cardComponent),
                        ) },
                        answer = com.wingedsheep.engine.core.ManaActionPaymentContinuation(action, cost, lockedCastCost = totalCost, lockedAdditionalCosts = owedCosts,
                            excludedSources = refused, assist = assist?.share,
                            paymentContext = castCostPayer.spellPaymentContext(announcedState, action, cardComponent),
                            selfGrantsAsTargeted = selfGrantsAsTargeted, lockedReplicateSources = replicateSources),
                    )
                }
            }
        }

        // "You may pay any amount of mana" as an additional cost (Chorus of the Conclave): the {N}
        // is part of the total cost above. The grant is read *now*, before any cost is paid: the
        // payment was announced while the source was on the battlefield (CR 601.2b), so sacrificing
        // that source to another cost of this same spell doesn't take the counters back.
        val additionalEntryCounters = if (action.additionalManaForCounters > 0) {
            AdditionalManaForCounters.applicableGrant(announcedState, action.playerId, action.cardId, cardRegistry, predicateEvaluator = predicateEvaluator)
                ?.let { listOf(AdditionalEntryCounters(it.counterType, action.additionalManaForCounters)) }
                .orEmpty()
        } else emptyList()

        // --- 3. Pay (CR 601.2g–h) ----------------------------------------------------------------

        val helped = assist?.charge?.invoke(announcedState)
        helped?.error?.let { return ExecutionResult.error(announcedState, it) }
        val ledger = SpellCostLedger(
            state = helped?.state ?: announcedState,
            action = action,
            castCardName = cardComponent.name,
            cardDefinitionName = cardDef?.name,
            cardRegistry = cardRegistry,
            zones = zones,
            costHandler = costHandler,
            declaredSlotCosts = declaredSlotCosts,
            events = helped?.events.orEmpty().toMutableList(),
        )
        val casterPayment = when (val outcome = castCostPayer.pay(ledger, cardComponent, cardDef, totalCost, owedCosts, playForFree)) {
            is CastPaymentOutcome.Failed -> return ExecutionResult.error(ledger.state, outcome.reason)
            is CastPaymentOutcome.Paid -> outcome.payment
        }

        val paid = if (contribution == 0) casterPayment else CastPayment(
            casterPayment.payment, casterPayment.manaSpent + contribution,
            casterPayment.manaSpentEvent
        )

        // Only a cast that announced targets has a split to bind; binding an empty list would narrow
        // every requirement to zero. A choose-N modal cast may announce them per mode only, and the
        // validator binds each slice against its own mode. Fixed-size groups bind one way only.
        val unbound = spellTargeting(state, action, cardDef, transformedFace)
        val announced = action.targets.isNotEmpty() || action.modeTargetsOrdered.any { it.isNotEmpty() } ||
            unbound.requirements.any { DynamicTargetCount.objectOf(it)?.ownerDistribution != null }
        val targeting = if (!announced || TargetValidator.hasFixedGroups(unbound.requirements)) unbound
            else unbound.boundTo(castValidator.targetBinding(state, action, cardDef, transformedFace, announcement = false)
                ?.takeIf { it.error == null }?.counts)

        val returned = castCostPayer.returnForAlternativeCost(ledger, cardDef)

        // --- 4. Record the cast (CR 601.2i) and put it on the stack ------------------------------

        val (afterMarks, marks) = castRecords.markAlternativeCost(ledger.state, action, cardDef)
        val (afterRecord, stormCount) = castRecords.recordSpellCast(
            afterMarks, action, cardDef, cardComponent, transformedFace, modalBackFace, marks.wasWarped, paid.payment
        )
        var currentState = afterRecord

        // Splice (CR 702.47a): reveal each spliced card from hand. The reveal is public — it is how
        // opponents learn what text the spell gained — but the caster picked the cards, so it doesn't
        // get an overlay of its own choice. The cards are *not* moved: they stay in hand, castable
        // later or splice-able onto a later spell, and can even be discarded to pay a discard cost of
        // the very spell they were spliced onto.
        val splicedCardNames = action.splicedCardIds.mapNotNull { splicedId ->
            currentState.getEntity(splicedId)?.get<CardComponent>()?.name
        }
        if (splicedCardNames.isNotEmpty()) {
            ledger.events.add(
                CardsRevealedEvent(
                    revealingPlayerId = action.playerId,
                    cardIds = action.splicedCardIds,
                    cardNames = splicedCardNames,
                    source = "Splice",
                    revealToSelf = false,
                    fromZone = Zone.HAND,
                    toZone = Zone.HAND
                )
            )
        }

        val castResult = putSpellOnStack(
            currentState, state, action, cardDef, transformedFace, ledger, paid, targeting, returned, marks, splicedCardNames,
            additionalEntryCounters, selfGrantsAsTargeted,
        )
        if (castResult.outcome !is Outcome.Done) {
            return castResult
        }
        // Read timing before payment (the spell itself would otherwise make the stack nonempty).
        val flashSacrifice = cardDef?.script?.flashSacrificeAtStep?.takeIf {
            !action.castFaceDown && action.faceIndex == null && action.useFlashSacrifice != false &&
                state.forcedPlayFor(action.playerId) == null && !turnManager.canPlaySorcerySpeed(state, action.playerId) &&
                (action.useFlashSacrifice == true || !FlashTypeGrants.hasIndependentFlash(
                    state, action.cardId, action.playerId, cardDef, cardRegistry, predicateEvaluator, conditionEvaluator
                ))
        }
        currentState = castResult.newState.updateEntity(action.cardId) { container ->
            // The cast's position in the turn's cast order ("the second spell cast this turn").
            container.get<SpellOnStackComponent>()
                ?.let { container.with(it.copy(castOrdinalThisTurn = stormCount + 1, flashSacrificeAtStep = flashSacrifice)) } ?: container
        }

        // --- 5. What the cast sets off -----------------------------------------------------------

        currentState = castRecords.applyCastThisWayRiders(currentState, action, cardComponent, authorization)
        val spell = CastSpellOnStack(
            action, cardDef, cardComponent, targeting.requirements,
            castFromZone = castCostTotaller.castSourceZone(state, action.cardId)
        )
        val (afterPermissionRider, permissionTriggers) =
            castTriggers.applyTopLibraryRider(currentState, spell, authorization.topLibraryRiders)
        val (afterManaRiders, riderTriggers) =
            castTriggers.applyManaRiders(afterPermissionRider, spell, paid.payment.consumedRiders)
        currentState = castRecords.consumeCastPermissions(
            afterManaRiders, state, action, cardDef, cardComponent, authorization
        )
        val copyTriggers = castTriggers.copyTriggers(currentState, spell, stormCount, replicateSources)
        val afterRiders = castTriggers.consumeNextSpellRiders(currentState, spell, ledger.events + castResult.events)
        if (afterRiders.outcome !is Outcome.Done) return afterRiders
        currentState = afterRiders.newState

        // Storm, conspire, casualty and rider triggers are known here rather than detected from an
        // event. They join the waiting queue ahead of the triggers the settle boundary detects from
        // the cast events (including additional-cost events like a sacrifice). Within a player's own
        // triggers that order is kept, so Storm goes on the stack just above the spell that caused it
        // (CR 702.40a), and APNAP order puts non-active players' triggers above.
        val assistTriggers = if (assist == null) emptyList() else assistGrants.mapNotNull { grant ->
            grant.ability.whenAssisted?.let { castTriggers.assisted(currentState, spell, assist.share.helper, grant, it) }
        }
        val synthesizedTriggers = permissionTriggers + riderTriggers + copyTriggers + assistTriggers
        if (synthesizedTriggers.isNotEmpty()) {
            currentState = currentState.copy(pendingTriggers = currentState.pendingTriggers + synthesizedTriggers)
        }
        val complete = ExecutionResult.success(currentState.withPriority(action.playerId), afterRiders.events)
        return if (action.stickerKicks == 0) complete
            else com.wingedsheep.engine.mechanics.StickerKicker.applyCost(complete, action, effectExecutors)
    }

    /**
     * The face this cast puts on the stack when it is cast **transformed**, resolved against the
     * pre-cast state while the card is still in its origin zone. Non-null means the back face
     * supplies the spell's characteristics (CR 712.8c / 712.8f). Three routes, mirroring validate():
     * disturb (CR 702.146a) casts transformed from the graveyard for its disturb cost; the modal-DFC
     * face choice (CR 712.11b) casts the back face from hand for its own mana cost; and a
     * `castTransformed` may-play permission casts transformed from wherever the permission covers
     * (CR 310.12b — "exile it, then you may cast it transformed").
     */
    private fun transformedCastFace(state: GameState, action: CastSpell, modalBackFace: com.wingedsheep.sdk.model.CardDefinition?): com.wingedsheep.sdk.model.CardDefinition? =
        (if (action.useAlternativeCost && action.altAllows(AlternativeCostType.DISTURB)) {
            zoneResolver.disturbCastFace(state, action.playerId, action.cardId)
        } else null)
            ?: modalBackFace
            ?: zoneResolver.permissionTransformedCastFace(state, action.playerId, action.cardId)

    /**
     * The mode and target announcements (CR 601.2b–c) the action arrived without, asked for before
     * anything is paid so cancelling leaves no side effects.
     *
     * - Modes: applies uniformly to choose-1 and choose-N modal spells. The web client supplies
     *   `chosenModes` up front for choose-1 spells (the local mode picker), so it bypasses this pause;
     *   synthesized free casts (Sunbird's Invocation, Cascade) and any other server-initiated cast
     *   that doesn't pre-supply a mode hits it. The resolution-time mode picker in
     *   [com.wingedsheep.engine.handlers.effects.composite.ModalEffectExecutor] remains for modal
     *   *triggered* / *activated* abilities (CR 603.3c), which don't go through the cast pipeline.
     * - Per-mode targets: a modal cast whose modes were chosen up front but whose targets were
     *   deferred to the engine — the single-panel client mode selector submits `chosenModes` only and
     *   lets the server drive on-battlefield targeting. This runs the same per-mode target flow the
     *   sequential mode-selection pause transitions into, then re-enters execute() with a
     *   fully-populated action so cost payment and stack placement happen exactly once. The choose-1
     *   client path and AI supply flat `targets`, so they skip this and fall through to
     *   deriveModeTargetsFromFlat.
     */
    private fun pauseForUnannouncedModesOrTargets(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        cardComponent: CardComponent,
    ): ExecutionResult? {
        val modalEffect = cardDef?.script?.spellEffect as? ModalEffect ?: return null
        if (action.chosenModes.isEmpty() && modalEffect.chooseCount >= 1) {
            return pauseForCastTimeModeSelection(state, action, cardComponent, modalEffect)
        }
        if (action.chosenModes.isNotEmpty() &&
            action.modeTargetsOrdered.isEmpty() &&
            action.targets.isEmpty() &&
            action.chosenModes.any { modalEffect.modes.getOrNull(it)?.targetRequirements?.isNotEmpty() == true }
        ) {
            return presentCastModalTargetDecision(
                state = state,
                cardId = action.cardId,
                casterId = action.playerId,
                cardName = cardComponent.name,
                baseCastAction = action,
                modes = modalEffect.modes,
                chosenModeIndices = action.chosenModes,
                resolvedModeTargets = emptyList(),
                currentOrdinal = 0
            )
        }
        return null
    }

    /** What the spell targets, for resolution-time re-validation (CR 608.2b). */
    private class SpellTargeting(
        /** The spell's own requirements, then the aura target, then each spliced card's. */
        val requirements: List<TargetRequirement>,
        /** For a modal spell with modes chosen at cast time, each chosen mode's own requirements. */
        val perMode: Map<Int, List<TargetRequirement>>,
        val modalEffect: ModalEffect?,
        /** The chosen modes, in order, while their requirements are bound to [requirements]' counts. */
        val chosenModes: List<Int> = emptyList(),
    ) {
        /**
         * Narrow each requirement to the number of targets the announcement bound to it (CR 601.2c).
         * Everything after the cast walks the flat target list by `count` — named targets, the 608.2b
         * re-check, splice slices, mode slices, copies — so a partly filled "up to N" group must
         * record what it holds, or every later group would read the wrong slots. A mode chosen more
         * than once keeps its printed requirements in [perMode], which cannot hold distinct
         * occurrences; resolution slices the bound flat requirements for each occurrence instead.
         */
        fun boundTo(counts: List<Int>?): SpellTargeting {
            if (counts == null || counts.size != requirements.size) return this
            val bound = requirements.zip(counts) { req, count -> req.withCount(count) }
            if (chosenModes.isEmpty() || chosenModes.distinct().size != chosenModes.size) {
                return SpellTargeting(bound, perMode, modalEffect, chosenModes)
            }
            var cursor = 0
            val boundPerMode = chosenModes.associateWith { mode ->
                val size = perMode[mode].orEmpty().size
                bound.subList(cursor, cursor + size).also { cursor += size }
            }
            return SpellTargeting(bound, boundPerMode, modalEffect, chosenModes)
        }
    }

    private fun spellTargeting(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        transformedFace: com.wingedsheep.sdk.model.CardDefinition?,
    ): SpellTargeting {
        val modalEffect = cardDef?.script?.spellEffect as? ModalEffect
        val perMode: Map<Int, List<TargetRequirement>> =
            if (modalEffect != null && action.chosenModes.isNotEmpty()) {
                action.chosenModes.distinct().associateWith { idx ->
                    modalEffect.modes.getOrNull(idx)?.targetRequirements ?: emptyList()
                }
            } else emptyMap()

        if (cardDef == null) return SpellTargeting(emptyList(), perMode, modalEffect)
        val baseTargetReqs = if (action.chosenModes.isNotEmpty() && modalEffect != null) {
            // Modal spell with modes chosen at cast time — the union of the per-mode requirements,
            // so resolution can re-check every targeted slot.
            action.chosenModes.flatMap { idx -> modalEffect.modes.getOrNull(idx)?.targetRequirements ?: emptyList() }
        } else {
            ownTargetRequirements(action, cardDef, transformedFace)
        }
        val requirements = buildList {
            addAll(baseTargetReqs)
            // Awaken (CR 702.113b): the awaken land target, after the spell's own — mirrors validate().
            awakenOf(action, cardDef)?.let { add(it.landTarget) }
            (transformedFace ?: cardDef).script.auraTarget?.let { add(it) }
            // Splice (CR 702.47d): the spliced text's own requirements, appended in splice order.
            // They must be here and not only in validate(): this list becomes the spell's
            // TargetsComponent, which drives resolution-time 608.2b re-validation and the tail that
            // StackResolver slices off to hand each spliced card its own targets.
            addAll(SpliceCasts.targetRequirementsFor(state, action.splicedCardIds, cardRegistry))
        }
        return SpellTargeting(requirements, perMode, modalEffect, action.chosenModes.takeIf { perMode.isNotEmpty() }.orEmpty())
    }

    /**
     * CR 702.143c: a spell "was foretold" when it was a foretold card in exile before it was cast —
     * whatever cost then paid for it. Recorded on the same cast-choice rail as kicker, so
     * `Conditions.WasForetold` reads it from the resolving spell and from the permanent it becomes.
     */
    private fun foretoldChoice(originState: GameState, action: CastSpell): Map<ChoiceSlot, Int> =
        if (originState.getEntity(action.cardId)?.get<ForetoldComponent>() != null &&
            castCostTotaller.castSourceZone(originState, action.cardId) == Zone.EXILE
        ) mapOf(ChoiceSlot.FORETOLD to 1) else emptyMap()

    /**
     * CR 702.35: a spell's "madness cost was paid" when it is cast from exile — where the madness
     * replacement discarded it — paying the madness cost the engine stamped on it, rather than its
     * mana cost. A free cast of the same exiled card (CR 118.9: a "without paying its mana cost"
     * permission is itself an alternative cost) or one announcing a different alternative cost paid
     * something else, so neither counts. Recorded on the cast-choice rail like [foretoldChoice], so
     * `Conditions.MadnessCostWasPaid` reads it from the resolving spell and from the permanent it
     * becomes.
     */
    private fun madnessChoice(originState: GameState, action: CastSpell): Map<ChoiceSlot, Int> {
        val paidMadness = !action.useAlternativeCost &&
            com.wingedsheep.engine.mechanics.MadnessGrants.castPaysMadnessCost(originState, action.cardId)
        return if (paidMadness) mapOf(ChoiceSlot.MADNESS_CAST to 1) else emptyMap()
    }

    /** Puts the paid-for spell on the stack with everything its resolution will read. */
    private fun putSpellOnStack(
        state: GameState,
        originState: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        transformedFace: com.wingedsheep.sdk.model.CardDefinition?,
        ledger: SpellCostLedger,
        paid: CastPayment,
        targeting: SpellTargeting,
        returned: ReturnedForAlternativeCost,
        marks: AlternativeCostMarks,
        splicedCardNames: List<String>,
        additionalEntryCounters: List<AdditionalEntryCounters>,
        selfGrantsAsTargeted: Map<EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>?,
    ): ExecutionResult {
        // Derive per-mode target groups from the flat target list when the action arrived with
        // chosenModes but no modeTargetsOrdered (current web-client cast-time UI for choose-1 modal
        // spells). Slice action.targets in mode order using each mode's total target slot count so
        // modal resolution can read per-mode targets.
        val modalEffect = targeting.modalEffect
        val effectiveModeTargetsOrdered = if (
            action.modeTargetsOrdered.isEmpty() && action.chosenModes.isNotEmpty() &&
            modalEffect != null && action.targets.isNotEmpty()
        ) {
            deriveModeTargetsFromFlat(modalEffect, action.chosenModes, action.targets, targeting.perMode)
        } else {
            action.modeTargetsOrdered
        }

        // Pay-X-life additional cost (AdditionalCost.PayXLife): record the declared X (non-null,
        // including 0) only when the spell actually carries this cost, so it's coalesced into the
        // resolution X value. Other spells leave this null and keep xValue purely from {X}.
        val castTimeScript = action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.script } ?: cardDef?.script
        val payXLifeAmount: Int? =
            if (castTimeScript?.additionalCosts?.any { it is AdditionalCost.PayXLife } == true) {
                cardDef?.let { castValidator.announcedX(action, it) } ?: 0
            } else null

        val manaSpentEvent = paid.manaSpentEvent
        return stackResolver.castSpell(
            state,
            action.cardId,
            action.playerId,
            action.targets,
            // An "exile X cards" cost defines X as it's paid (CR 107.3a) — a flashback cost that
            // doesn't carry the card's {X} still gives the spell its X.
            ledger.costDefinedX ?: action.xValue,
            ledger.sacrificedSnapshots,
            castFaceDown = action.castFaceDown,
            chosenCreatureType = action.chosenCreatureType,
            castTransformed = transformedFace != null,
            damageDistribution = action.damageDistribution
                ?: soleShare(originState, action, cardDef, transformedFace, ledger.costDefinedX),
            targetRequirements = targeting.requirements,
            exiledCardCount = ledger.exiledCardCount,
            additionalCostBlightAmount = action.additionalCostPayment?.blightAmount ?: 0,
            additionalCostPayXLifeAmount = payXLifeAmount,
            declaredCostSlot = action.declaredCostSlot,
            // Plus which kicker(s) of a two-kicker card were paid (CR 702.33f), recorded on the
            // same cast-choice rail so the linked "kicked with its [A] kicker" abilities read them.
            additionalCostChoices = action.additionalCostChoices +
                (if (action.declaredSecondCostTimes > 0 && action.declaredCostSlot == ChoiceSlot.ADDITIONAL_COST_PAID) mapOf(
                    ChoiceSlot.SECOND_ADDITIONAL_COST_PAID to action.declaredSecondCostTimes
                ) else emptyMap()) +
                listOfNotNull(action.declaredCostSlot?.takeIf {
                    declaredOptionalCosts(action, cardDef?.keywordAbilities
                        ?.filterIsInstance<KeywordAbility.OptionalAdditionalCost>().orEmpty()).any { it.multi }
                }?.let { it to action.declaredCostTimes }).toMap() + linkedKickerChoices(
                action, cardDef?.keywordAbilities?.filterIsInstance<KeywordAbility.OptionalAdditionalCost>().orEmpty()
            ) + foretoldChoice(originState, action) + madnessChoice(originState, action),
            wasBlightPaid = (action.additionalCostPayment?.blightTargets?.isNotEmpty() == true),
            // True when the spell's waterbend additional cost was paid (Avatar) — mandatory costs
            // always, optional "you may waterbend {N}" only when the player elected it.
            wasWaterbendPaid = cardDef?.script?.spellWaterbend?.let { !it.optional || action.wasWaterbendPaid } == true,
            additionalEntryCounters = additionalEntryCounters,
            // Gift (CR 702.174a): the promised opponent, elected as part of casting. Only honored
            // for a card that actually has gift — validate() rejects the flag otherwise.
            giftRecipient = action.giftRecipient,
            modeChooserId = action.modeChooserId,
            wasWarped = marks.wasWarped,
            wasDashed = marks.wasDashed,
            wasBlitzed = marks.wasBlitzed,
            wasEvoked = marks.wasEvoked,
            wasImpending = marks.wasImpending,
            wasCleaved = marks.wasCleaved,
            wasOverloaded = marks.wasOverloaded,
            wasSneaked = returned.wasSneaked,
            sneakAttackDefenderId = returned.sneakAttackDefenderId,
            wasWebSlung = returned.wasWebSlung,
            webSlungReturnedManaValue = returned.webSlungReturnedManaValue,
            wasMayhem = marks.wasMayhem,
            chosenModes = action.chosenModes,
            modeTargetsOrdered = effectiveModeTargetsOrdered,
            modeTargetRequirements = targeting.perMode,
            modeDamageDistribution = action.modeDamageDistribution,
            // Splice (CR 702.47a): the *text* the spell gained, recorded by card name. The cards
            // themselves stay in hand — nothing about splicing moves them.
            splicedCardNames = splicedCardNames,
            totalManaSpent = paid.manaSpent,
            beheldCards = ledger.beheldCards,
            convokedCreatures = ledger.convokedCreatures,
            delvedCards = ledger.delvedCards,
            discardedAsCostCards = ledger.discardedAsCostCards,
            revealedAsCostSnapshots = ledger.revealedAsCostSnapshots,
            putIntoGraveyardAsCostSnapshots = ledger.putIntoGraveyardAsCostSnapshots,
            exiledAsCostCards = ledger.exiledAsCostCards,
            exiledAsCostSnapshots = ledger.exiledAsCostSnapshots,
            tappedPermanents = ledger.tappedAsCostPermanents,
            chosenEntitySnapshots = ledger.chosenEntitySnapshots,
            manaSpentWhite = manaSpentEvent?.white ?: 0,
            manaSpentBlue = manaSpentEvent?.blue ?: 0,
            manaSpentBlack = manaSpentEvent?.black ?: 0,
            manaSpentRed = manaSpentEvent?.red ?: 0,
            manaSpentGreen = manaSpentEvent?.green ?: 0,
            manaSpentColorless = manaSpentEvent?.colorless ?: 0,
            manaSpentOnXByColor = paid.payment.xManaSpentByColor,
            phyrexianLifePips = paid.payment.phyrexianLifePips,
            faceIndex = action.faceIndex,
            castFused = action.castFused,
            spentManaProvenance = paid.payment.spentManaProvenance,
            castTimeValues = castTimeValues(state, action, castTimeScript, ledger.costDefinedX ?: action.xValue ?: 0),
            // Every enumerated alternative-cost offer names its mechanic explicitly, so this is the
            // declared choice; an untyped cast records the base its price came from. Read by
            // Conditions.SelfAlternativeCostWasPaid and Escaped; the other mechanics' rules
            // consequences ride the `was*` flags above.
            alternativeCost = castCostTotaller.paidAlternativeCostType(originState, action, cardDef),
            freeCast = action.useWithoutPayingManaCost,
            castOriginState = originState,
            selfGrantsAsTargeted = selfGrantsAsTargeted
        )
    }

    /**
     * Evaluates the "as you cast this spell" captures (CR 601.2i). The spell has finished being cast
     * (costs paid) but isn't on the stack yet; freezing the numbers now lets the resolving effect
     * read the cast-time board even if it has since changed (Steer Clear's "if you controlled a Mount
     * as you cast this spell", Lethal Exploit's "for each modified creature you controlled as you
     * cast this spell"). The caster is the controller; the values are carried onto
     * SpellOnStackComponent.castTimeValues.
     */
    private fun castTimeValues(
        state: GameState,
        action: CastSpell,
        castTimeScript: com.wingedsheep.sdk.model.CardScript?,
        xValue: Int
    ): Map<String, Int> {
        val captures = castTimeScript?.castTimeCaptures.orEmpty()
        if (captures.isEmpty()) return emptyMap()
        val captureContext = EffectContext(sourceId = action.cardId, controllerId = action.playerId, targets = emptyList(), xValue = xValue)
        return captures.associate { it.captureName to conditionEvaluator.amounts.evaluate(state, it.value, captureContext) }
    }

    /** Make the choice before payment so resumption follows the ordinary cast and trigger paths. */
    private fun announceCreatureType(
        state: GameState,
        action: CastSpell,
        source: CastTimeCreatureTypeSource,
        sourceName: String
    ): ExecutionResult? {
        val byType = mutableMapOf<String, MutableList<EntityId>>()
        val options = when (source) {
            CastTimeCreatureTypeSource.ANY -> Subtype.ALL_CREATURE_TYPES
            CastTimeCreatureTypeSource.GRAVEYARD -> {
                for (id in state.getZone(ZoneKey(action.playerId, Zone.GRAVEYARD))) {
                    val type = state.getEntity(id)?.get<CardComponent>()?.typeLine ?: continue
                    if (type.isCreature) for (subtype in type.subtypes) {
                        byType.getOrPut(subtype.value) { mutableListOf() }.add(id)
                    }
                }
                byType.keys.sorted()
            }
        }
        if (action.chosenCreatureType != null) {
            return if (action.chosenCreatureType in options) null
                else ExecutionResult.error(state, "Invalid creature type")
        }
        if (options.isEmpty()) return null
        return state.withPriority(action.playerId).suspendForDecision(
            question = { id ->
                ChooseOptionDecision(
                    id = id,
                    playerId = action.playerId,
                    prompt = "Choose a creature type",
                    context = DecisionContext(
                        sourceId = action.cardId, sourceName = sourceName, phase = DecisionPhase.CASTING
                    ),
                    options = options,
                    optionCardIds = byType.mapKeys { (type, _) -> options.indexOf(type) }.takeIf { it.isNotEmpty() },
                    canCancel = true
                )
            },
            answer = CastWithCreatureTypeContinuation(action, options)
        )
    }

    /**
     * Initial entry point for choose-N modal cast-time mode selection (rule 700.2).
     *
     * Pre-filters modes by 700.2a target legality, then pauses with a ChooseOption
     * decision in the CASTING phase. The resumer iterates until `chooseCount` modes
     * are picked (or "Done" fires once `minChooseCount` is satisfied), then
     * transitions to per-mode target selection or directly back into [execute] with
     * a fully populated action.
     */
    private fun pauseForCastTimeModeSelection(
        currentState: GameState,
        action: CastSpell,
        cardComponent: CardComponent,
        modalEffect: ModalEffect
    ): ExecutionResult {
        // Apply chooseAllIfBlightPaid: if the player paid blight, force choosing all
        // modes; otherwise the regular [minChooseCount, chooseCount] range applies.
        val (effectiveMin, effectiveMax) = castValidator.effectiveModalChooseCounts(currentState, modalEffect, action)
        val effectiveModalEffect = if (effectiveMin == modalEffect.minChooseCount &&
            effectiveMax == modalEffect.chooseCount) {
            modalEffect
        } else {
            modalEffect.copy(chooseCount = effectiveMax, minChooseCount = effectiveMin)
        }

        if (modalEffect.modeChooser == Player.ChosenOpponent && action.modeChooserId == null) {
            val opponents = currentState.getOpponents(action.playerId)
            return when (opponents.size) {
                0 -> ExecutionResult.error(currentState, "No opponent can choose the mode")
                1 -> pauseForCastTimeModeSelection(
                    currentState, action.copy(modeChooserId = opponents.single()), cardComponent, modalEffect
                )
                else -> chooseCastingOpponent(currentState, action, cardComponent.name, opponents, choosingMode = true)
            }
        }
        val available = effectiveModalEffect.modes.withIndex()
            .filter { (_, mode) -> modeHasSatisfiableTargets(currentState, action.playerId, action.cardId, mode) }
            .map { it.index }

        if (available.size < effectiveModalEffect.minChooseCount) {
            return ExecutionResult.error(currentState, "No legal mode selection available for ${cardComponent.name}")
        }

        return presentCastModalModeDecision(
            state = currentState,
            cardId = action.cardId,
            casterId = action.playerId,
            cardName = cardComponent.name,
            baseCastAction = action,
            modalEffect = effectiveModalEffect,
            selectedModeIndices = emptyList(),
            availableIndices = if (effectiveModalEffect.allowRepeat) null else available,
            repeatAvailableIndices = if (effectiveModalEffect.allowRepeat) available else null
        )
    }

    /**
     * Check whether a modal mode can potentially be cast — either it has no targets, or
     * at least one legal target exists for each of its [TargetRequirement]s (rule 700.2a).
     */
    private fun modeHasSatisfiableTargets(
        state: GameState,
        casterId: EntityId,
        sourceId: EntityId,
        mode: com.wingedsheep.sdk.scripting.effects.Mode
    ): Boolean {
        if (mode.targetRequirements.isEmpty()) return true
        return mode.targetRequirements.applyTextReplacement(TextChanges.forSpell(state, sourceId)).all { req ->
            req.effectiveMinCount == 0 ||
                targetFinder.findLegalTargets(state, req, casterId, sourceId, targetingSourceType = TargetingSourceType.SPELL).isNotEmpty()
        }
    }

    /**
     * Mana-affordability gate for cast-time mode selection: can the caster still pay
     * the spell's total cost if [chosenIndices] end up being the chosen modes? Chosen
     * modes' additional mana costs stack (rule 700.2h), so a pick that is affordable
     * alone can become unpayable combined with earlier picks — and by the time payment
     * runs (after target selection) the only way out is cancelling the whole cast.
     *
     * The cost comes from [CastCostTotaller.validationCost] — the same pipeline payment uses —
     * so alternative costs, cost modifiers, and alternative payments (convoke/delve)
     * can't make the gate disagree with payment. A "without paying its mana cost" cast
     * still owes the stacked per-mode additional costs (CR 601.2b, 601.2f — additional
     * costs apply on top of an alternative cost).
     */
    private fun canPayModeSelection(
        state: GameState,
        action: CastSpell,
        modalEffect: ModalEffect,
        chosenIndices: List<Int>
    ): Boolean {
        // Escalate with a non-mana cost (CR 702.120a): each mode beyond the first owes another
        // discard / tap / …, so a pick can run the caster out of cards to pay with just as it can
        // run them out of mana.
        val escalatePayability = EscalateCosts.payability(
            state, action.playerId, action.cardId, modalEffect, costEnumerationUtils, predicateEvaluator
        )
        if (escalatePayability != null &&
            (chosenIndices.size - 1).coerceAtLeast(0) > escalatePayability.maxExtraModes
        ) {
            return false
        }

        // Nothing stacks — base-cost affordability was already validated on the cast action.
        val owesModeMana = chosenIndices.any { modalEffect.modes.getOrNull(it)?.additionalManaCost != null } ||
            (modalEffect.additionalManaCostPerExtraMode != null && chosenIndices.size > 1)
        if (!owesModeMana) return true
        val cardComponent = state.getEntity(action.cardId)?.get<CardComponent>() ?: return true
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return true
        val playForFree = zoneResolver.hasPlayWithoutPayingCost(state, action.playerId, action.cardId) ||
            action.useWithoutPayingManaCost
        val computed = castCostTotaller.validationCost(
            state,
            action.copy(chosenModes = chosenIndices),
            cardDef,
            cardComponent,
            playForFree,
            castingFromCommandZone = zoneResolver.hasCommanderCastPermission(state, action.playerId, action.cardId)
        ) ?: return false
        return castCostPayer.validateManaPayment(state, action, computed.cost, computed.paymentXValue) == null
    }

    /**
     * Build a ChooseOptionDecision + CastModalModeSelectionContinuation for the next
     * mode pick. Shared between the initial pause (here) and the iterative resumer.
     */
    internal fun presentCastModalModeDecision(
        state: GameState,
        cardId: EntityId,
        casterId: EntityId,
        cardName: String,
        baseCastAction: CastSpell,
        modalEffect: ModalEffect,
        selectedModeIndices: List<Int>,
        availableIndices: List<Int>?,
        repeatAvailableIndices: List<Int>?
    ): ExecutionResult {
        val candidateIndices = availableIndices ?: repeatAvailableIndices ?: modalEffect.modes.indices.toList()
        // Rule 700.2h — only offer a mode the caster can still pay for on top of the
        // modes already picked. Without this gate an unpayable combination sails
        // through mode + target selection and dead-ends at payment, where the pending
        // decision can never be answered legally (only cancelled).
        val offerIndices = candidateIndices.filter { candidate ->
            canPayModeSelection(state, baseCastAction, modalEffect, selectedModeIndices + candidate)
        }
        if (offerIndices.isEmpty() && selectedModeIndices.size < modalEffect.minChooseCount) {
            return ExecutionResult.error(
                state,
                "Cannot afford the additional cost of any remaining mode for $cardName"
            )
        }
        val doneOffered = selectedModeIndices.size >= modalEffect.minChooseCount &&
            selectedModeIndices.size < modalEffect.chooseCount

        val optionLabels = offerIndices.map { modalEffect.modes[it].description } +
            (if (doneOffered) listOf("Done") else emptyList())

        val pickNumber = selectedModeIndices.size + 1
        val alreadyPicked = if (selectedModeIndices.isNotEmpty()) {
            val labels = selectedModeIndices.map { modalEffect.modes[it].description }
            "\nAlready picked: ${labels.joinToString("; ")}"
        } else ""
        val prompt = "Choose a mode for $cardName ($pickNumber of ${modalEffect.chooseCount})$alreadyPicked"
        val continuation = com.wingedsheep.engine.core.CastModalModeSelectionContinuation(
            cardId = cardId,
            casterId = casterId,
            baseCastAction = baseCastAction,
            modes = modalEffect.modes,
            chooseCount = modalEffect.chooseCount,
            minChooseCount = modalEffect.minChooseCount,
            allowRepeat = modalEffect.allowRepeat,
            offeredIndices = offerIndices,
            availableIndices = availableIndices,
            selectedModeIndices = selectedModeIndices,
            doneOptionOffered = doneOffered
        )
        val chooser = baseCastAction.modeChooserId ?: casterId
        return state.withPriority(chooser).suspendForDecision(
            question = { decisionId ->
                ChooseOptionDecision(
                    id = decisionId,
                    playerId = chooser,
                    prompt = prompt,
                    context = DecisionContext(
                        sourceId = cardId,
                        sourceName = cardName,
                        phase = DecisionPhase.CASTING
                    ),
                    options = optionLabels,
                    // Only the caster may abandon a cast.
                    canCancel = chooser == casterId
                )
            },
            answer = continuation
        )
    }

    /**
     * Build a ChooseTargetsDecision + CastModalTargetSelectionContinuation for the next
     * mode that needs targets. Skips modes whose requirements are empty, advancing the
     * ordinal and appending an empty target list until it finds one that needs targets
     * or all modes are resolved.
     */
    /**
     * Surface the first selection-requiring additional cost on a server-initiated free cast that
     * the action hasn't already paid, pausing for the caster's choice. See
     * [CastSpellAdditionalCostContinuation] for the re-entry contract.
     *
     * - Which costs need a choice, and of what, is each cost's own to say ([SpellCosts.selection]).
     *   PayLife / mana / reveal-from-hand and a random discard are paid without one.
     * - Several costs can fill the same payment field ("discard a card" to cast it, then X more):
     *   each needs its own objects, so what the earlier ones took doesn't count for the next. One
     *   that takes no fixed number ("collect evidence 4") is asked last, after the others' share.
     * - A cost already satisfied by the action's payment (the normal client-cast path, which is
     *   gated by `validate()`) is skipped — so this never fires for a normal cast.
     * - If a mandatory cost can't be paid at all (fewer legal options than the count required),
     *   the cast can't be completed (CR 601.2h — unpayable costs can't be paid): return an error so
     *   the free-cast caller treats it as a no-op and the card stays where it is.
     *
     * Returns null when nothing needs choosing — the cast proceeds inline.
     */
    private fun surfaceUnpaidAdditionalCostSelection(
        state: GameState,
        action: CastSpell,
        flattenedCosts: List<AdditionalCost>,
    ): ExecutionResult? {
        val announcement = costAnnouncement(state, action, flattenedCosts)
        val takenBefore = mutableMapOf<AdditionalCostSelectionKind, Int>()
        val selections = flattenedCosts.mapNotNull { SpellCosts.selection(announcement, it) }.sortedBy { it.min != it.max }
        for (selection in selections) {
            if (selection.max <= 0 && selection.min <= 0) continue
            val before = takenBefore.getOrDefault(selection.kind, 0)
            takenBefore[selection.kind] = before + selection.min
            val alreadyPaid = paidSoFar(action.additionalCostPayment, selection.kind) - before
            // Supplied by the caller (normal cast), or chosen before this re-entry.
            if (alreadyPaid >= selection.min && (selection.min > 0 || alreadyPaid > 0)) continue

            // How many can be taken: each option once, or every counter it holds.
            val limits = selection.counters?.mapValues { (_, held) -> held.values.sum() }
            val available = limits?.values?.sum() ?: selection.options.size
            val enough = selection.minTotalManaValue?.let { floor ->
                selection.options.sumOf { state.getEntity(it)?.get<CardComponent>()?.manaValue ?: 0 } >= floor
            } ?: true
            if (available < selection.min || !enough) {
                // CR 601.2h — "Unpayable costs can't be paid": the additional cost can't be met,
                // so the cast can't be completed.
                return ExecutionResult.error(state, "Cannot pay additional cost: not enough valid choices")
            }

            // No real choice (exactly enough legal options, or one object to take every counter
            // from) — auto-pay and re-enter, so a forced single sacrifice doesn't prompt. The
            // re-entry sees this cost satisfied and moves on.
            // A pool drawn from a hidden zone ("discard a creature card") is forced only when the
            // zone's size says so: which of its cards match is hidden, and skipping the question
            // would tell the opponent the zone held no other eligible card (#3340).
            val forced = when {
                selection.min != selection.max -> null
                limits != null && (available == selection.min || limits.size == 1) ->
                    limits.flatMap { (id, held) -> List(minOf(held, selection.min)) { id } }
                limits == null && available == selection.min && (selection.hiddenPoolSize ?: selection.min) == selection.min -> selection.options
                else -> null
            }
            if (forced != null) {
                return execute(state, withAdditionalCostSelection(action, selection.kind, forced, selection.counters.orEmpty()))
            }

            val cardName = state.getEntity(action.cardId)?.get<CardComponent>()?.name ?: "spell"
            // Permanents you control are chosen on the battlefield; hidden/zone cards via overlay.
            val onBattlefield = state.getBattlefield().toSet().let { battlefield -> selection.options.all { it in battlefield } }
            return state.withPriority(action.playerId).suspendForDecision(
                question = { decisionId ->
                    SelectCardsDecision(
                        id = decisionId,
                        playerId = action.playerId,
                        prompt = "${selection.prompt} for $cardName",
                        context = DecisionContext(
                            sourceId = action.cardId,
                            sourceName = cardName,
                            phase = DecisionPhase.CASTING,
                        ),
                        options = selection.options,
                        minSelections = selection.min,
                        maxSelections = selection.max,
                        useTargetingUI = onBattlefield,
                        selectionLimits = limits,
                        minTotalManaValue = selection.minTotalManaValue,
                    )
                },
                answer = CastSpellAdditionalCostContinuation(
                    cardId = action.cardId,
                    casterId = action.playerId,
                    baseCastAction = action,
                    costKind = selection.kind,
                    counters = selection.counters.orEmpty(),
                )
            )
        }
        return null
    }

    /** How much [payment] already holds in the field [kind]'s choices are recorded in. */
    private fun paidSoFar(payment: AdditionalCostPayment?, kind: AdditionalCostSelectionKind): Int = when (kind) {
        AdditionalCostSelectionKind.SACRIFICE -> payment?.sacrificedPermanents?.size
        AdditionalCostSelectionKind.DISCARD -> payment?.discardedCards?.size
        AdditionalCostSelectionKind.EXILE -> payment?.exiledCards?.size
        AdditionalCostSelectionKind.TAP -> payment?.tappedPermanents?.size
        AdditionalCostSelectionKind.RETURN_TO_HAND -> payment?.bouncedPermanents?.size
        AdditionalCostSelectionKind.PUT_COUNTERS -> payment?.counterPlacementTargets?.size
        AdditionalCostSelectionKind.BLIGHT -> payment?.blightTargets?.size
        AdditionalCostSelectionKind.VARIABLE_PERMANENTS -> payment?.variableCostPermanents?.size
        AdditionalCostSelectionKind.REMOVE_COUNTERS -> payment?.distributedCounterRemovals?.sumOf { it.count }
    } ?: 0

    /**
     * Merge a chosen additional-cost payment into [base]'s [AdditionalCostPayment] for the given
     * [kind], appending to whatever was already paid. Used by the free-cast additional-cost
     * resumer to re-enter [execute] with the selection recorded. [counters] says what each choice
     * for [AdditionalCostSelectionKind.REMOVE_COUNTERS] can give up.
     */
    internal fun withAdditionalCostSelection(
        base: CastSpell,
        kind: AdditionalCostSelectionKind,
        chosen: List<EntityId>,
        counters: Map<EntityId, Map<com.wingedsheep.sdk.core.CounterType, Int>> = emptyMap(),
    ): CastSpell {
        val payment = base.additionalCostPayment ?: AdditionalCostPayment()
        val merged = when (kind) {
            AdditionalCostSelectionKind.SACRIFICE ->
                payment.copy(sacrificedPermanents = payment.sacrificedPermanents + chosen)
            AdditionalCostSelectionKind.DISCARD ->
                payment.copy(discardedCards = payment.discardedCards + chosen)
            AdditionalCostSelectionKind.EXILE ->
                payment.copy(exiledCards = payment.exiledCards + chosen)
            AdditionalCostSelectionKind.TAP ->
                payment.copy(tappedPermanents = payment.tappedPermanents + chosen)
            AdditionalCostSelectionKind.RETURN_TO_HAND ->
                payment.copy(bouncedPermanents = payment.bouncedPermanents + chosen)
            AdditionalCostSelectionKind.PUT_COUNTERS ->
                payment.copy(counterPlacementTargets = payment.counterPlacementTargets + chosen)
            AdditionalCostSelectionKind.BLIGHT ->
                payment.copy(blightTargets = payment.blightTargets + chosen)
            AdditionalCostSelectionKind.VARIABLE_PERMANENTS ->
                payment.copy(variableCostPermanents = payment.variableCostPermanents.orEmpty() + chosen)
            AdditionalCostSelectionKind.REMOVE_COUNTERS -> payment.copy(
                distributedCounterRemovals = payment.distributedCounterRemovals +
                    chosen.groupingBy { it }.eachCount().flatMap { (id, count) -> removals(id, count, counters[id].orEmpty()) }
            )
        }
        return base.copy(additionalCostPayment = merged)
    }

    /** [count] counters off [id], out of what it [holds], one kind after another. */
    private fun removals(id: EntityId, count: Int, holds: Map<com.wingedsheep.sdk.core.CounterType, Int>): List<DistributedCounterRemoval> {
        var left = count
        return holds.mapNotNull { (kind, held) ->
            minOf(held, left).takeIf { it > 0 }?.let { left -= it; DistributedCounterRemoval(id, kind.printed, it) }
        }
    }

    /**
     * How many targets a mode's requirement must and may take, for the cast-time per-mode decision.
     *
     * A [TargetRequirement.dynamicMaxCount] is authoritative when present — the static `count` is only
     * the placeholder the author writes when the real cap isn't knowable until cast time — and a
     * [TargetRequirement.dynamicMinCount] ("X target creatures": exactly X) is the floor. Both are read
     * through [DynamicTargetCount], exactly as [TargetValidator] reads them, so the count the player
     * is *offered* and the count the cast is *validated* against are the same numbers; otherwise
     * "up to X target creatures" offers one target at X = 3, or offers unbounded picks the validator
     * then rejects.
     */
    private fun resolveModeTargetCounts(
        state: GameState,
        requirement: TargetRequirement,
        casterId: EntityId,
        cardId: EntityId,
        xValue: Int?,
        declaredCostSlot: com.wingedsheep.sdk.scripting.ChoiceSlot?,
        declaredCostTimes: Int,
    ): DynamicTargetCount.Bounds {
        val unboundedFallback = if (requirement.unlimited) Int.MAX_VALUE else requirement.count
        val distributed = if (DynamicTargetCount.objectOf(requirement)?.ownerDistribution != null) {
            com.wingedsheep.engine.mechanics.targeting.OwnerTargetDistribution.bounds(state, requirement,
                targetFinder.findLegalTargets(state, requirement, casterId, cardId,
                    targetingSourceType = TargetingSourceType.SPELL,
                    pipelineContext = PredicateContext(controllerId = casterId, sourceId = cardId, xValue = xValue)))
        } else null
        val bounds = distributed ?: DynamicTargetCount.bounds(requirement, xValue) { amount ->
            conditionEvaluator.amounts.evaluate(
                state, amount, EffectContext(sourceId = cardId, controllerId = casterId, xValue = xValue,
                    declaredCostSlot = declaredCostSlot, declaredCostTimes = declaredCostTimes)
            )
        }
        return bounds.copy(max = bounds.max ?: unboundedFallback)
    }

    internal fun presentCastModalTargetDecision(
        state: GameState,
        cardId: EntityId,
        casterId: EntityId,
        cardName: String,
        baseCastAction: CastSpell,
        modes: List<com.wingedsheep.sdk.scripting.effects.Mode>,
        chosenModeIndices: List<Int>,
        resolvedModeTargets: List<List<ChosenTarget>>,
        currentOrdinal: Int
    ): ExecutionResult {
        var ordinal = currentOrdinal
        var targetsAccum = resolvedModeTargets

        while (ordinal < chosenModeIndices.size) {
            val modeIndex = chosenModeIndices[ordinal]
            val mode = modes[modeIndex]
            // Read through text-changing effects in force (CR 613.1c) — the spell exists (601.2a).
            val modeText = TextChanges.forSpell(state, cardId)
            val modeTargetReqs = mode.targetRequirements.applyTextReplacement(modeText)
            if (modeTargetReqs.isEmpty()) {
                targetsAccum = targetsAccum + listOf(emptyList())
                ordinal++
                continue
            }

            // Find legal targets per requirement. If any required slot has no legal
            // targets (and is mandatory), this mode can't resolve — surface an error.
            //
            // X was announced with the modes (CR 601.2b), so it is known here and every mode
            // that reads it must see it: as a filter bound ("creature card with mana value X or
            // less" — unbound, `manaValueAtMostX()` matches permissively and would offer targets
            // the cast then rejects) and as a target count ("up to X target creatures", a
            // `dynamicMaxCount` the static `count` placeholder would clamp to one).
            val xContext = PredicateContext(
                controllerId = casterId,
                sourceId = cardId,
                xValue = baseCastAction.xValue
            )
            // A slot whose filter reads an earlier slot of this mode ("up to three target cards
            // from their graveyard" after "target player", Quandrix Command) is offered per prefix.
            // Target discovery precedes the spell's stack component. Bind "that player"
            // only to this query so that cancelling doesn't leave a choice on the card.
            val targetState = baseCastAction.modeChooserId?.let { chooser ->
                state.updateEntity(cardId) { it.withCastChoice(ChoiceSlot.OPPONENT, ChoiceValue.EntityChoice(chooser)) }
            } ?: state
            val prefixTables = if (com.wingedsheep.engine.handlers.DependentTargetSelection.isRequired(modeTargetReqs)) {
                com.wingedsheep.engine.handlers.DependentTargetSelection.prefixTables(
                    targetState, modeTargetReqs, xContext, targetFinder, TargetingSourceType.SPELL
                )
            } else null
            val legalTargetsMap = mutableMapOf<Int, List<EntityId>>()
            modeTargetReqs.forEachIndexed { index, req ->
                legalTargetsMap[index] = prefixTables?.get(index)?.values?.flatten()?.distinct()
                    ?: targetFinder.findLegalTargets(
                        targetState, req, casterId, cardId,
                        targetingSourceType = TargetingSourceType.SPELL, pipelineContext = xContext
                    )
            }
            val modeCounts = modeTargetReqs.map { req ->
                resolveModeTargetCounts(state, req, casterId, cardId, baseCastAction.xValue,
                    baseCastAction.declaredCostSlot, baseCastAction.declaredCostTimes)
            }
            // A requirement needing more distinct objects than are legal can't be satisfied (CR
            // 601.2c, 115.3) — "X target creatures" at X = 3 with two creatures on the battlefield.
            val allSatisfied = modeTargetReqs.indices.all { index ->
                val legal = legalTargetsMap[index]?.size ?: 0
                val min = modeCounts[index].min
                min == 0 || (legal > 0 && legal >= min)
            }
            if (!allSatisfied) {
                return ExecutionResult.error(state, "No legal targets for mode: ${mode.description}")
            }
            val requirementInfos = modeTargetReqs.mapIndexed { index, req ->
                // Targets are distinct objects, so no requirement can take more than there are
                // legal ones — which also keeps an unbounded "any number of target …" mode from
                // handing the client Int.MAX_VALUE as its cap. The floor stays the requirement's
                // own minimum: a mandatory "two target creatures" with one legal creature is an
                // unsatisfiable mode, and shrinking its cap would quietly let it through with one.
                val legalCount = legalTargetsMap[index]?.size ?: 0
                val counts = modeCounts[index]
                val maxTargets = counts.max!!.coerceAtMost(maxOf(legalCount, counts.min))
                com.wingedsheep.engine.core.TargetRequirementInfo(
                    index = index,
                    description = req.description,
                    mustDifferFromEarlier = req is com.wingedsheep.sdk.scripting.targets.TargetOther,
                    minTargets = counts.min,
                    maxTargets = maxTargets,
                    legalTargetsByPrefix = prefixTables?.get(index)?.takeIf { index > 0 },
                    prefixLength = index.takeIf { prefixTables != null && index > 0 }
                ).withTargetConstraints(state, req, legalTargetsMap[index].orEmpty())
            }

            if (requirementInfos.any { it.minTargets > it.maxTargets }) {
                return ExecutionResult.error(state, "No compatible targets for mode: ${mode.description}")
            }
            val pickNumber = ordinal + 1
            val prompt = "Choose targets for $cardName — ${mode.description} ($pickNumber of ${chosenModeIndices.size})"
            val continuation = com.wingedsheep.engine.core.CastModalTargetSelectionContinuation(
                cardId = cardId,
                casterId = casterId,
                baseCastAction = baseCastAction,
                modes = modes,
                chosenModeIndices = chosenModeIndices,
                resolvedModeTargets = targetsAccum,
                currentOrdinal = ordinal
            )
            return state.withPriority(casterId).suspendForDecision(
                question = { decisionId ->
                    com.wingedsheep.engine.core.ChooseTargetsDecision(
                        id = decisionId,
                        playerId = casterId,
                        prompt = prompt,
                        context = DecisionContext(
                            sourceId = cardId,
                            sourceName = cardName,
                            phase = DecisionPhase.CASTING,
                            effectHint = mode.description
                        ),
                        targetRequirements = requirementInfos,
                        legalTargets = com.wingedsheep.engine.mechanics.targeting.RequiredTargets.forDecision(
                            targetState, casterId, requirementInfos, legalTargetsMap, targetsAccum.flatten()
                        ) {
                            chosenModeIndices.drop(ordinal + 1).flatMap { next ->
                                modes[next].targetRequirements.applyTextReplacement(modeText).flatMap { req ->
                                    targetFinder.findLegalTargets(targetState, req, casterId, cardId,
                                        targetingSourceType = TargetingSourceType.SPELL, pipelineContext = xContext)
                                }
                            }
                        },
                        // Cast-time per-mode target selection must be cancellable (K2 in plan):
                        // the pause sits before cost payment, so aborting rolls back cleanly.
                        canCancel = true
                    )
                },
                answer = continuation
            )
        }

        // All modes resolved without needing another decision — finalize directly.
        return finalizeModalCast(state, baseCastAction, chosenModeIndices, targetsAccum)
    }

    /**
     * Complete a choose-N modal cast by re-entering [execute] with a finalized
     * [CastSpell] action. `chosenModes`, `modeTargetsOrdered`, and the flat `targets`
     * union are populated so the normal cost / target / stack flow runs exactly once.
     */
    internal fun finalizeModalCast(
        state: GameState,
        baseCastAction: CastSpell,
        chosenModeIndices: List<Int>,
        resolvedModeTargets: List<List<ChosenTarget>>
    ): ExecutionResult {
        val flatTargets = resolvedModeTargets.flatten()
        val finalAction = baseCastAction.copy(
            chosenModes = chosenModeIndices,
            modeTargetsOrdered = resolvedModeTargets,
            targets = flatTargets
        )
        // Deferred mode targets bypass the initial validation. Check requirements once across
        // all the chosen modes before paying, never on an individual mode.
        requiredTargetError(state, finalAction)?.let { return ExecutionResult.error(state, it) }
        return execute(state, finalAction)
    }

    /**
     * Slice a flat target list into per-mode groups using each chosen mode's total
     * target slot count. Used when an action arrives with [CastSpell.chosenModes] and
     * [CastSpell.targets] populated but [CastSpell.modeTargetsOrdered] empty (the
     * web-client choose-1 modal cast path), so resolution can read targets per mode.
     *
     * If the flat target count doesn't line up with the modes' summed slot counts
     * (truncated, missing optional slots, etc.), returns an empty list — the cast
     * proceeds with the pre-existing flat-targets behavior rather than risking a
     * mis-sliced binding.
     */
    private fun deriveModeTargetsFromFlat(
        modalEffect: com.wingedsheep.sdk.scripting.effects.ModalEffect,
        chosenModes: List<Int>,
        flatTargets: List<ChosenTarget>,
        /** Each mode's requirements as the announcement bound them, when it could. */
        boundPerMode: Map<Int, List<TargetRequirement>> = emptyMap()
    ): List<List<ChosenTarget>> {
        // Choose-1: all flat targets belong to the single chosen mode. Using the mode's
        // max `count` here would mis-slice "up to N target" modes when the player picks
        // fewer than the maximum (e.g. Dewdrop Cure's "return up to two/three").
        if (chosenModes.size == 1) {
            return listOf(flatTargets.toList())
        }

        val perModeSlotCounts = chosenModes.map { idx ->
            (boundPerMode[idx] ?: modalEffect.modes.getOrNull(idx)?.targetRequirements)?.sumOf { it.count } ?: 0
        }
        if (perModeSlotCounts.sum() != flatTargets.size) return emptyList()

        val result = mutableListOf<List<ChosenTarget>>()
        var cursor = 0
        for (slotCount in perModeSlotCounts) {
            result.add(flatTargets.subList(cursor, cursor + slotCount).toList())
            cursor += slotCount
        }
        return result
    }

    companion object {
        fun create(services: EngineServices): CastSpellHandler {
            return CastSpellHandler(
                services.zones,
                services.cardRegistry,
                services.turnManager,
                services.manaSolver,
                services.costCalculator,
                services.alternativePaymentHandler,
                services.costHandler,
                services.stackResolver,
                services.targetValidator,
                services.conditionEvaluator,
                services.manaAbilitySideEffectExecutor,
                services.legalityKernel,
                services.targetFinder,
                services.effectExecutorRegistry,
            )
        }
    }
}
