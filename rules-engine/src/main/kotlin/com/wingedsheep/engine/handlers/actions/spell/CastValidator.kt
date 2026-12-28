package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.mechanics.BeamMeUp
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.engine.mechanics.withCastingCostsOf
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.core.AdditionalCostSelectionKind
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CastSpellAdditionalCostContinuation
import com.wingedsheep.engine.core.CastWithCreatureTypeContinuation
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.CountersRemovedEvent
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.LifeChangeReason
import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.engine.core.ManaSpentEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TurnManager
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.tap
import com.wingedsheep.engine.event.PendingTrigger
import com.wingedsheep.engine.event.TriggerContext
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.handlers.costs.ForageCostResolver
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.handlers.effects.bend.BendEvents
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.mechanics.DisturbCasts
import com.wingedsheep.engine.mechanics.EmergeCasts
import com.wingedsheep.engine.mechanics.EscalateCosts
import com.wingedsheep.engine.mechanics.FlashbackGrants
import com.wingedsheep.engine.mechanics.HarmonizeGrants
import com.wingedsheep.engine.mechanics.MayhemGrants
import com.wingedsheep.engine.mechanics.MiracleGrants
import com.wingedsheep.engine.mechanics.ModalChooseCounts
import com.wingedsheep.engine.mechanics.SneakWindow
import com.wingedsheep.engine.mechanics.SpliceCasts
import com.wingedsheep.engine.mechanics.WarpGrants
import com.wingedsheep.engine.mechanics.WebSlinging
import com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostCheck
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostLedger
import com.wingedsheep.engine.mechanics.cost.spell.SpellCosts
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.mechanics.mana.AlternativePaymentHandler
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.TapForGeneric
import com.wingedsheep.engine.mechanics.mana.paymentSubtypesOf
import com.wingedsheep.engine.mechanics.stack.StackResolver
import com.wingedsheep.engine.mechanics.targeting.ControllingOpponentTargets
import com.wingedsheep.engine.mechanics.targeting.TargetValidator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.battlefield.PreparedSpellCopyComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CopyOfComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.identity.PlayWithAdditionalCostComponent
import com.wingedsheep.engine.state.components.identity.PlayWithCostIncreaseComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.state.components.player.GrantedSpellKeywordsComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.ManaSpentOnSpellsThisTurnComponent
import com.wingedsheep.engine.state.components.player.PlayerCantPlayFromHandComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.captureEntitySnapshots
import com.wingedsheep.engine.state.permissions.activeMayPlayFor
import com.wingedsheep.sdk.core.BendType
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.giftForModes
import com.wingedsheep.sdk.dsl.giftKeyword
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.CardCostAction
import com.wingedsheep.sdk.scripting.CastRestriction
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern as SdkGameEvent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.MayPlayPermanentsFromGraveyard
import com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary
import com.wingedsheep.sdk.scripting.TapReason
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PermanentCostAction
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.StormCopyEffect
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlin.reflect.KClass

/**
 * Where a cast is being made from, and on what authority (CR 601.2a — the card moves from where it
 * is to the stack; casting it from anywhere but a hand needs a permission). Graveyard casts
 * share [CastZoneResolver.graveyardCastRoute] with pricing and permission accounting.
 */
internal enum class CastSourceRoute {
    HAND,
    TOP_OF_LIBRARY,
    EXILE_PERMISSION,
    SELF_ZONE_PERMISSION,
    PERMANENT_FROM_GRAVEYARD,
    FLASHBACK,
    BEAM_ME_UP,
    HARMONIZE,
    MAYHEM,
    ESCAPE,
    AFTERMATH,
    GRAVEYARD_PERMISSION,
    FORAGE_FROM_GRAVEYARD,
    WARP_FROM_GRAVEYARD,
    COMMANDER,
    GRAVEYARD_SNEAK,
    DISTURB,
}

/** The resolved source of a cast, and the face it puts on the stack when it is cast transformed. */
internal class CastSource(
    val route: CastSourceRoute,
    /**
     * The face this cast puts on the stack when it is cast **transformed** (CR 712.8c / 712.8f) —
     * it drives timing, targeting, the aura target, colors and subtypes, which must all read this
     * face rather than the printed front. Three sources, all meaning "back face up on the stack":
     * disturb's printed keyword, the modal-DFC face choice, and a may-play permission granted with
     * `castTransformed` (CR 310.12b — "exile it, then you may cast it transformed").
     */
    val transformedFace: CardDefinition?
) {
    val inHand: Boolean get() = route == CastSourceRoute.HAND
}

/**
 * Whether a [CastSpell] is legal (CR 601.2, with the illegal-cast rewind of CR 601.2e/733 as the
 * rejection) — one function per question, asked in the order the casting procedure raises them:
 * may the card be cast from where it is, at this time, with these announcements, for this cost,
 * at these targets.
 *
 * A `GameAction` is client-supplied, so every field is checked here rather than trusted because the
 * enumerator offered it.
 */
internal class CastValidator(
    private val cardRegistry: CardRegistry,
    private val turnManager: TurnManager,
    private val costCalculator: CostCalculator,
    private val alternativePaymentHandler: AlternativePaymentHandler,
    private val costHandler: CostHandler,
    private val targetValidator: TargetValidator,
    private val conditionEvaluator: ConditionEvaluator,
    private val zoneResolver: CastZoneResolver,
    private val castPermissionUtils: com.wingedsheep.engine.legalactions.utils.CastPermissionUtils,
    private val castCostTotaller: CastCostTotaller,
    private val castCostPayer: CastCostPayer,
    private val grantedKeywordResolver: com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver,
    private val predicateEvaluator: PredicateEvaluator,
    private val legality: com.wingedsheep.engine.legality.LegalityKernel,
    private val targetFinder: com.wingedsheep.engine.handlers.TargetFinder,
) {

    fun validate(inputState: GameState, action: CastSpell, duringResolution: Boolean = false): String? {
        if (action.declaredCostTimes > MAX_OPTIONAL_COST_REPEATS) {
            return "Optional cost payment count exceeds the engine safety limit"
        }
        val counts = action.additionalCostPayment?.replicatePayments.orEmpty()
        if (counts.isNotEmpty() && (
                action.declaredCostSlot != ChoiceSlot.REPLICATED || action.declaredSecondCostTimes != 0 ||
                    counts.size < 3 || counts.any { it !in 0..MAX_OPTIONAL_COST_REPEATS } ||
                    counts.sumOf { it.toLong() } != action.declaredCostTimes.toLong()
                )) return "Invalid replicate payments"
        if ((action.xValue ?: 0) < 0) return "X can't be negative"
        if (action.opponentTargetChooserId != null) return "Internal resume flag cannot be set by a player"
        if (com.wingedsheep.engine.mechanics.BestowCasts.selected(action) &&
            (action.castFaceDown || action.faceIndex != null || action.castFused)) return "Bestow cannot be combined with another face or face-down casting"
        if (com.wingedsheep.engine.mechanics.MutateCasts.selected(action) &&
            (action.castFaceDown || action.faceIndex != null || action.castFused || action.castPrototyped)) return "Mutate cannot be combined with another face or face-down casting"
        if (action.castPrototyped) {
            if (action.castFaceDown || action.faceIndex != null || action.castFused || com.wingedsheep.engine.mechanics.BestowCasts.selected(action)) {
                return "A prototyped spell is cast with its own characteristics only"
            }
            val printed = inputState.getEntity(action.cardId)?.get<CardComponent>()
                ?.let { cardRegistry.getCard(it.cardDefinitionId) }
            if (com.wingedsheep.engine.mechanics.PrototypeCasts.prototypeOf(printed) == null) return "This card has no prototype"
        }
        // CR 702.94a: the miracle cost is paid only by casting the card as its miracle trigger
        // resolves, which the trigger does itself — never from a priority window.
        if (!duringResolution && action.useAlternativeCost && action.alternativeCostType == AlternativeCostType.MIRACLE) {
            return "A spell is cast for its miracle cost only as its miracle trigger resolves"
        }
        val state = com.wingedsheep.engine.mechanics.CastCharacteristics.announce(inputState, action, cardRegistry)
        if (!duringResolution && !state.hasPriority(action.playerId)) {
            return "You don't have priority"
        }
        val container = state.getEntity(action.cardId)
            ?: return "Card not found: ${action.cardId}"
        val cardComponent = container.get<CardComponent>()
            ?: return "Not a card: ${action.cardId}"
        val printed = cardRegistry.getCard(cardComponent.cardDefinitionId)?.withCastingCostsOf(state, action.cardId)
        com.wingedsheep.engine.mechanics.SplitSpellCasts.choiceFailure(inputState, printed, action)?.let { return it }
        // An invalid face would borrow the front's timing while skipping its cast restrictions.
        action.faceIndex?.let { index ->
            if (printed?.cardFaces?.getOrNull(index) == null) return "This card has no such face"
        }
        // A stale graveyard offer must not turn into an ordinary cast after a zone change.
        if (action.graveyardCastRider != null && state.turnOrder.none { action.cardId in state.getGraveyard(it) }) {
            return "This card is no longer in a graveyard"
        }
        val source = castSource(state, action, cardComponent, duringResolution)
            ?: return "Card is not in your hand"
        val cardDef = com.wingedsheep.engine.mechanics.CastCharacteristics.definitionForCast(printed, action)

        // The tap reduces only the harmonize cost. Resolve unnamed alternative casts the
        // same way as pricing, including a card with more than one graveyard keyword.
        if (action.alternativePayment?.harmonizeCreature != null &&
            (action.castFaceDown || castCostTotaller.paidAlternativeCostType(state, action, cardDef) != AlternativeCostType.HARMONIZE)
        ) return "You can only tap a creature for harmonize when paying the harmonize cost"

        action.flashbackAbility?.let { selected ->
            if (!action.useAlternativeCost || action.alternativeCostType != AlternativeCostType.FLASHBACK ||
                FlashbackGrants.effectiveFlashback(
                    state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator, selected
                ) == null) return "This flashback cost is not available"
        }
        action.harmonizeAbility?.let { selected ->
            if (!action.useAlternativeCost || action.alternativeCostType != AlternativeCostType.HARMONIZE ||
                HarmonizeGrants.effectiveHarmonize(state, action.cardId, cardDef, selected) == null
            ) return "This harmonize cost is not available"
        }
        action.escapeAbility?.let { selected ->
            if (!action.useAlternativeCost || action.alternativeCostType != AlternativeCostType.ESCAPE ||
                com.wingedsheep.engine.mechanics.EscapeCasts.effectiveEscape(
                    state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator, selected
                ) == null) return "This escape cost is not available"
        }
        validateAuthority(state, action, cardComponent, cardDef, source)?.let { return it }
        if (action.optionalCostPayments.isNotEmpty()) {
            if (action.optionalCostPayments.distinct().size != action.optionalCostPayments.size) return "An optional cost can only be paid once"
            if (action.castFaceDown) return "This optional cost does not apply to a face-down spell"
            val spell = source.transformedFace ?: action.faceIndex?.let { index ->
                cardDef?.cardFaces?.getOrNull(index)?.let { costCalculator.faceCharacteristics(cardDef, it) }
            } ?: cardDef ?: return "Spell definition missing"
            val fromZone = castCostTotaller.castSourceZone(state, action.cardId)
            for (payment in action.optionalCostPayments) {
                if (!costCalculator.optionalPaymentApplies(state, payment, spell, action.playerId, fromZone,
                    action.targets.map { it.toEntityId() }, action.declaredCostSlot, action.xValue)) return "Optional cost is not available for this spell"
            }
            val life = action.optionalCostPayments.sumOf { costCalculator.optionalModifier(state, it)?.optionalLifePayment ?: 0 }
            if (!state.canPayLife(action.playerId, life, LifePaymentPurpose.CAST_SPELL)) return "Cannot pay optional life cost"
        }
        if (action.stickerKicks != 0) {
            if (action.stickerKicks !in 1..com.wingedsheep.engine.mechanics.StickerKicker.instances(state, action.playerId) ||
                com.wingedsheep.engine.mechanics.BestowCasts.selected(action) ||
                !action.castFaceDown && !castTypeLine(action, cardComponent, cardDef, source).isCreature
            ) return "Sticker kicker is not available for this spell"
        }
        if (action.castFaceDown) return validateFaceDownCast(state, action, cardDef, duringResolution)
        // A land is played, never cast (CR 305.1 / 305.9). Judged on the face being cast, so the spell side of
        // a land card (an Adventure, a modal double-faced card) still is castable.
        if (castTypeLine(action, cardComponent, cardDef, source).isLand) return "A land can't be cast"
        if (!duringResolution) validateTiming(state, action, cardComponent, cardDef, source)?.let { return it }
        if (!castCostTotaller.namesAvailableAlternative(state, action, cardDef)) return "No alternative casting cost available"
        validateAlternativeCostSelections(state, action, cardDef)?.let { return it }
        validateAnnouncements(state, action, cardDef)?.let { return it }
        validateOwedCosts(state, action, cardDef)?.let { return it }
        validateOptionalCostKeywords(state, action, cardComponent, cardDef, source)?.let { return it }
        validateTotalCost(state, action, cardComponent, cardDef, source)?.let { error ->
            if (opponentPicks(state, action, cardDef, source).none { picks ->
                    validateTotalCost(state, action.copy(targets = action.targets + picks), cardComponent, cardDef, source) == null
                }) return error
        }
        validateTargets(state, action, cardDef, source)?.let { return it }
        validateDamageDistribution(state, action, cardDef, source)?.let { return it }
        validateGraveyardLifeCost(state, action)?.let { return it }
        return validateTargetLifeTaxes(state, action)
    }

    /**
     * What an opponent could still pick for this cast's targets "of an opponent's choice": one entry
     * per legal pick, the other opponent-chosen slots filled with any legal one. The total cost is
     * determined once every target is chosen (CR 601.2f), so a discount for each target (Hinata,
     * Dawn-Crowned) counts these too. Empty when no opponent chooses.
     */
    private fun opponentPicks(
        state: GameState, action: CastSpell, cardDef: CardDefinition?, source: CastSource,
    ): Sequence<List<ChosenTarget>> {
        if (cardDef == null || action.castFaceDown) return emptySequence()
        val pools = ownTargetRequirements(action, cardDef, source.transformedFace)
            .filter(ControllingOpponentTargets::isOpponentChosen)
            .applyTextReplacement(TextChanges.forSpell(state, action.cardId))
            .map { targetFinder.findLegalTargets(state, it, action.playerId, action.cardId, targetingSourceType = TargetingSourceType.SPELL) }
        if (pools.isEmpty() || pools.any { it.isEmpty() }) return emptySequence()
        return pools.indices.asSequence().flatMap { slot ->
            pools[slot].asSequence().map { pick ->
                pools.mapIndexed { i, pool -> entityIdToChosenTarget(state, if (i == slot) pick else pool.first()) }
            }
        }
    }

    /** The life a graveyard-cast permission charges (Festival of Embers) is life paid to cast. */
    private fun validateGraveyardLifeCost(state: GameState, action: CastSpell): String? =
        if (!state.canPayLife(action.playerId, action.graveyardLifeCost, LifePaymentPurpose.CAST_SPELL)) {
            "Cannot pay ${action.graveyardLifeCost} life to cast this spell"
        } else null

    /**
     * The route this card is being cast by (CR 601.2a), or null when none applies. A card outside
     * the caster's hand needs a permission, and the routes are tried in a fixed order so a card two
     * of them could authorize is attributed to the first.
     */
    private fun castSource(
        state: GameState, action: CastSpell, cardComponent: CardComponent, duringResolution: Boolean
    ): CastSource? {
        val playerId = action.playerId
        val cardId = action.cardId
        val route = when {
            cardId in state.getZone(ZoneKey(playerId, Zone.HAND)) ||
                com.wingedsheep.engine.legalactions.utils.HandPlayGrants.isInOpenHand(state, playerId, cardId) ->
                CastSourceRoute.HAND
            // Casting a copy during resolution grants access to the copy alone, even when it
            // was made in another player's hand. The original stays in that hand.
            duringResolution && state.getEntity(cardId)?.has<CopyOfComponent>() == true &&
                state.turnOrder.any { cardId in state.getHand(it) } &&
                state.activeMayPlayFor(cardId, playerId, conditionEvaluator, cardRegistry).isNotEmpty() ->
                CastSourceRoute.HAND
            zoneResolver.isOnTopOfLibraryWithPermission(state, playerId, cardId) -> CastSourceRoute.TOP_OF_LIBRARY
            state.turnOrder.any { cardId in state.getGraveyard(it) } ->
                zoneResolver.graveyardCastRoute(state, action, cardComponent) ?: return null
            zoneResolver.isInExileWithPlayPermission(state, playerId, cardId) -> CastSourceRoute.EXILE_PERMISSION
            zoneResolver.hasMayCastSelfFromZonePermission(state, playerId, cardId, action) -> CastSourceRoute.SELF_ZONE_PERMISSION
            zoneResolver.hasCommanderCastPermission(state, playerId, cardId) -> CastSourceRoute.COMMANDER
            else -> return null
        }
        if (action.graveyardLifeCost != 0 && route != CastSourceRoute.GRAVEYARD_PERMISSION) return null
        val disturbFace = if (route == CastSourceRoute.DISTURB) {
            zoneResolver.disturbCastFace(state, playerId, cardId)
        } else null

        // Modal DFC back face (CR 712.11b) — the hand-side counterpart of disturb. The caster chose
        // the back face, so the card goes on the stack transformed for that face's own mana cost. No
        // zone guard is needed beyond the resolver's own (the hand, or a may-play permission that
        // covers the back face).
        val modalBackFace = if (action.useAlternativeCost && action.altAllows(AlternativeCostType.MODAL_BACK_FACE)) {
            zoneResolver.modalBackCastFace(state, playerId, cardId)
        } else null
        // The zone legality of a `castTransformed` permission was already settled by the exile /
        // self-zone routes, so that lookup only answers *which face*.
        val transformedFace = disturbFace
            ?: modalBackFace
            ?: zoneResolver.permissionTransformedCastFace(state, playerId, cardId)
        return CastSource(route, transformedFace)
    }

    /**
     * Whether this caster may cast this card by this route at all: the gift promise, hand- and
     * zone-scoped casting bans, the single cast-legality chokepoint, and what a may-play permission
     * authorizes.
     */
    private fun validateAuthority(
        state: GameState,
        action: CastSpell,
        cardComponent: CardComponent,
        cardDef: CardDefinition?,
        source: CastSource,
    ): String? {
        // Gift (CR 702.174a): the promise is an additional cost whose "payment" is choosing an
        // opponent, so the recipient must be an opponent of the caster and the card must actually
        // have gift.
        // These choices are locked by the server-side decision, never by the initial declaration.
        if (action.modeChooserId != null) return "The mode chooser is assigned while casting"
        if ((cardDef?.script?.spellEffect as? ModalEffect)?.modeChooser == com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent &&
            (action.chosenModes.isNotEmpty() || action.targets.isNotEmpty())) {
            return "An opponent chooses the mode before the caster chooses targets"
        }
        action.giftRecipient?.let { recipient ->
            if (action.castFaceDown || (cardDef?.giftKeyword() == null && cardDef?.giftForModes(action.chosenModes) == null)) {
                return "${cardComponent.name} has no gift cost to promise"
            }
            if (recipient !in state.getOpponents(action.playerId)) {
                return "A gift can only be promised to an opponent"
            }
        }

        // Memory Vessel: "they can't play cards from their hand" — hand-scoped, so casts from
        // exile/graveyard granted by a may-play permission still resolve.
        // Another player's hand opened by a PlayFromHandOf (Sen Triplets) is not "their hand".
        if (source.inHand && action.cardId in state.getHand(action.playerId) &&
            state.getEntity(action.playerId)?.has<PlayerCantPlayFromHandComponent>() == true
        ) {
            return "You can't play cards from your hand"
        }

        // Single cast-legality chokepoint: per-turn spell limit (Yawgmoth's Agenda), Silence-style
        // can't-cast, Avatar's Wrath hand-only casting, Mana Maze color sharing, and PlayersCantCastSpells (Voice of Victory, …) all
        // resolve to a reason here, or null if the cast is allowed.
        castPermissionUtils.reasonCannotCast(state, action.playerId, action.cardId, action)?.let { return it }

        // The spell being cast can't be one of the three cards it exiles to pay for itself, so it's
        // excluded from the forage exile pool here just as it is at payment time.
        if (source.route == CastSourceRoute.FORAGE_FROM_GRAVEYARD &&
            !ForageCostResolver.canPay(state, action.playerId, excludeCardId = action.cardId)
        ) {
            return "Cannot forage: need 3 other cards in graveyard or a Food"
        }

        return if (source.route == CastSourceRoute.EXILE_PERMISSION) {
            validatePermittedFace(state, action, cardComponent, cardDef)
        } else null
    }

    /**
     * Which faces a may-play permission authorizes ([MayPlayPermission.authorizesFace]): by default
     * every face the card can be cast as — an Adventure (CR 715.3), either face of a modal DFC
     * (CR 712.11b). A prepare-spell copy (Secrets of Strixhaven) or a permission carrying
     * `castFaceIndex` ("cast it from your graveyard as an Adventure" — Mosswood Dreadknight)
     * authorizes that one face, and the Adventure's own exile (CR 715.3d) only the creature.
     * `faceIndex` is client-supplied, so reject any face the permission doesn't cover — otherwise a
     * hand-constructed action could cast the cheap Adventure half of a card that was only granted
     * its creature half, or vice versa.
     *
     * Only permissions constrain faces. The exile route also covers a linked-exile static grant
     * (Valgavoth, Maralen), which carries no permission and no face notion — an empty permission
     * list means the authorization came from elsewhere, so it is left alone.
     */
    private fun validatePermittedFace(
        state: GameState,
        action: CastSpell,
        cardComponent: CardComponent,
        cardDef: CardDefinition?,
    ): String? {
        val permissions = state.activeMayPlayFor(action.cardId, action.playerId, conditionEvaluator, cardRegistry)
        if (permissions.isEmpty()) return null
        if (!action.useWithoutPayingManaCost && permissions.all { it.withoutPayingManaCost }) {
            return "You may only cast this card without paying its mana cost"
        }
        val isPrepareCopy = state.getEntity(action.cardId)?.has<PreparedSpellCopyComponent>() == true &&
            cardDef?.layout == com.wingedsheep.sdk.model.CardLayout.PREPARE
        val modalBack = action.useAlternativeCost && action.altAllows(AlternativeCostType.MODAL_BACK_FACE)
        val authorized = when {
            isPrepareCopy -> action.faceIndex == 0 && !modalBack
            modalBack -> permissions.any { it.authorizesModalBack }
            else -> permissions.any { it.authorizesFace(action.faceIndex, cardDef) }
        }
        if (!authorized) {
            val faceName = (if (modalBack) cardDef?.backFace?.name else null)
                ?: action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.name }
                ?: cardComponent.name
            return "You don't have permission to cast $faceName from there"
        }
        // "You may cast red spells from among them" (Chandra, Dressed to Kill −7). The colour
        // restriction is on the *spell*, so it is checked against the face being cast — a red
        // MDFC's blue back face is not castable through such a permission even though the exiled
        // card is red. Authoritative: the enumerator applies the same rule, but the action is
        // client-supplied.
        val castColors = state.projectedState.spellColors(
            action.playerId,
            (if (modalBack) cardDef?.backFace?.colors else null)
                ?: action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.manaCost?.colors }
                ?: cardDef?.colors
                ?: cardComponent.manaCost.colors,
            action.cardId,
        )
        // "Cast it if it's a creature spell" (Vivien, Champion of the Wilds): the card types of the
        // face being cast, by the same rule.
        val castTypes = ((if (modalBack) cardDef?.backFace?.typeLine else null)
            ?: action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.typeLine }
            ?: cardDef?.typeLine
            ?: cardComponent.typeLine).cardTypes
        if (permissions.none { it.authorizesSpell(castColors, castTypes) }) {
            val required = permissions.firstNotNullOfOrNull { it.castColorRestriction }?.name?.lowercase()?.let { "$it spells" }
                ?: permissions.firstNotNullOfOrNull { it.castColorCount }?.let { "spells with exactly $it colors" }
                ?: permissions.firstNotNullOfOrNull { it.castSpellTypes }
                    ?.joinToString(" or ") { it.displayName.lowercase() }?.let { "$it spells" }
            if (required == null && permissions.any { it.castTypeHistory != null }) {
                return "Each spell cast with this permission must use a different nonland card type"
            }
            return "You may only cast $required from there"
        }
        return null
    }

    /**
     * Face-down casting — morph (CR 702.37a) or disguise (CR 702.168a). Both are "cast this card
     * face down as a 2/2 for {3}" at sorcery speed, unless an effect lets the player cast a spell
     * with the face-down characteristics as though it had flash (CR 708.4: Vedalken Orrery, Scout's
     * Warning); the mode only decides what the resulting permanent looks like and costs to turn up.
     * Nothing printed on the card applies, so this is the whole check.
     */
    private fun validateFaceDownCast(state: GameState, action: CastSpell, cardDef: CardDefinition?, duringResolution: Boolean): String? {
        // It has no characteristics but being a 2/2 creature (CR 708.2), so nothing printed on the card is there to choose.
        val plain = action.copy(
            targets = emptyList(), xValue = null, damageDistribution = null, faceIndex = null, castFused = false, castPrototyped = false,
            chosenModes = emptyList(), modeTargetsOrdered = emptyList(), modeDamageDistribution = emptyMap(),
            declaredCostSlot = null, declaredCostIndices = emptySet(), giftRecipient = null, splicedCardIds = emptyList(),
            casualtyCreature = null, conspiredCreatures = emptyList(), additionalManaForCounters = 0, wasWaterbendPaid = false,
        )
        if (plain != action.copy(xValue = null) || (action.xValue ?: 0) != 0) return "A face-down spell has none of its card's choices"
        // A graveyard card that lost its abilities (Yixlid Jailer) has no morph to cast it with.
        val castableFaceDown = !state.projectedState.hasLostAbilitiesInGraveyard(action.cardId) &&
            cardDef?.keywordAbilities?.any {
                it is KeywordAbility.Morph || it is KeywordAbility.Disguise
            } == true
        // An effect may allow casting any card face down (Illusionary Mask), through a permission
        // naming the card; without one, only morph and disguise do (CR 702.37d / 702.168a).
        val permittedFaceDown = state.mayPlayPermissions.any {
            it.castFaceDown && it.controllerId == action.playerId && action.cardId in it.cardIds
        }
        if (!castableFaceDown && !permittedFaceDown) {
            return "This card cannot be cast face down (no morph or disguise ability)"
        }
        if (!duringResolution && !turnManager.canPlaySorcerySpeed(state, action.playerId) &&
            !zoneResolver.hasGrantedFlash(state, action.cardId, action.playerId, castFaceDown = true)
        ) {
            return "You can only cast face-down creatures at sorcery speed"
        }
        // "Cast it face down without paying its mana cost": the face-down {3} is waived too — but
        // only under that permission; morph's {3} is itself an alternative cost (CR 118.9a).
        if (permittedFaceDown && zoneResolver.hasPlayWithoutPayingCost(state, action.playerId, action.cardId)) return null
        if (action.useWithoutPayingManaCost) return "A face-down spell can't be cast without paying its mana cost"
        return castCostPayer.validateManaPayment(state, action, costCalculator.withStickerKicks(action.stickerKicks).calculateFaceDownCost(state, action.playerId))
    }

    /** The type line of the face this action casts: the chosen face, a transformed cast's back, or the card's own. */
    private fun castTypeLine(
        action: CastSpell,
        cardComponent: CardComponent,
        cardDef: CardDefinition?,
        source: CastSource,
    ) = action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.typeLine }
        ?: source.transformedFace?.typeLine
        ?: cardComponent.typeLine

    /**
     * Timing (CR 307.1 / 304.1 / 702.8a). For Adventure / split faces the face's type line decides
     * (CR 715 / 709.4); a transformed cast is timed by the back face it puts on the stack
     * (CR 712.8c).
     */
    private fun validateTiming(
        state: GameState,
        action: CastSpell,
        cardComponent: CardComponent,
        cardDef: CardDefinition?,
        source: CastSource,
    ): String? {
        val transformedFace = source.transformedFace
        val effectiveTypeLine = castTypeLine(action, cardComponent, cardDef, source)
        if (effectiveTypeLine.isInstant) return null
        // Printed and granted flash are judged on the same face as the type line above: CR 712.8c
        // evaluates only the face being cast, so a modal DFC whose *front* has flash, or is a
        // creature under a grant over creature spells, gives none to a sorcery-speed back. Null for
        // an ordinary cast, which reads the card's own characteristics.
        val castAs = action.faceIndex
            ?.let { index -> cardDef?.cardFaces?.getOrNull(index)?.let { costCalculator.faceCharacteristics(cardDef, it) } }
            ?: transformedFace
        val scriptForTiming = (castAs ?: cardDef)?.script
        scriptForTiming?.conditionalFlashTarget?.let { requirement ->
            val host = action.targets.singleOrNull() as? com.wingedsheep.engine.state.components.stack.ChosenTarget.Permanent
            if (host != null && predicateEvaluator.matchesChosenTarget(
                    state, state.projectedState, host.entityId, requirement.filter.baseFilter,
                    com.wingedsheep.engine.handlers.PredicateContext(controllerId = action.playerId, sourceId = action.cardId)
                )) return null
        }
        val grantedFlash = com.wingedsheep.engine.mechanics.FlashTypeGrants.hasPrintedFlash(state, action.cardId, castAs ?: cardDef) ||
            zoneResolver.hasGrantedFlash(state, action.cardId, action.playerId, action.xValue,
                castAs = castAs, allowFlashSacrifice = action.useFlashSacrifice != false)
        // A from-exile may-play permission with an "as though it had flash" rider (Azula, Cunning
        // Usurper) lets a non-instant exiled card be cast at instant speed (CR 702.8).
        val mayPlayFlash = state.activeMayPlayFor(action.cardId, action.playerId, conditionEvaluator, cardRegistry)
            .any { it.asThoughFlash }
        // A flash-timing kicker unlocks instant-speed casting when paid — whether the optional cost
        // is mana (Ghitu Fire) or a non-mana cost like Behold (Molten Exhale).
        val flashTimingKicker = declaredOptionalCosts(action, optionalCosts(state, action, cardDef)).any { it.grantsFlashTiming }
        // A battlefield-granted alternative cost whose cast carries flash (Primal Prayers: "If you
        // cast a spell this way, you may cast it as though it had flash"). Reads the same grant the
        // totaller charges, so the timing and the price can't come from two different grants. Needs
        // the explicit `GRANTED` choice: an untyped legacy alt cast could be priced by another
        // alternative cost and must not borrow this one's timing.
        val grantedAltCostFlash = action.useAlternativeCost && cardDef != null &&
            action.alternativeCostType == AlternativeCostType.GRANTED &&
            costCalculator.chosenAlternativeCastingCost(state, action, castDefinition(action, cardDef))?.asThoughFlash == true
        // The card's own alternative cost with a flash rider (Qasali Ambusher: "you may cast this
        // creature without paying its mana cost and as though it had flash"). Explicit
        // `SELF_ALTERNATIVE` only, for the same reason as the granted rider above.
        val selfAltCostFlash = action.useAlternativeCost && cardDef != null &&
            action.alternativeCostType == AlternativeCostType.SELF_ALTERNATIVE &&
            cardDef.script.selfAlternativeCost?.asThoughFlash == true
        val offering = action.useAlternativeCost && action.alternativeCostType == AlternativeCostType.EMERGE &&
            EmergeCasts.printedEmerge(cardDef)?.offeringType != null
        if (!offering && !grantedFlash && !mayPlayFlash && !flashTimingKicker && !grantedAltCostFlash && !selfAltCostFlash &&
            !isCastingForSneak(state, action, cardDef) &&
            !turnManager.canPlaySorcerySpeed(state, action.playerId)
        ) {
            return "You can only cast sorcery-speed spells during your main phase with an empty stack"
        }
        return null
    }

    /**
     * Sneak (CR 702.190a) grants an instant-speed casting permission during the active player's
     * declare blockers step — bypassing the normal sorcery-speed timing.
     */
    private fun isCastingForSneak(state: GameState, action: CastSpell, cardDef: CardDefinition?): Boolean =
        action.useAlternativeCost &&
            action.altAllows(AlternativeCostType.SNEAK) &&
            cardDef != null &&
            SneakWindow.effectiveSneakCost(state, cardDef, action.cardId, action.playerId, cardRegistry) != null

    /**
     * The selections an alternative cost's non-mana portion names: sneak and web-slinging each
     * return one creature, emerge sacrifices one.
     */
    private fun validateAlternativeCostSelections(state: GameState, action: CastSpell, cardDef: CardDefinition?): String? {
        // Sneak (CR 702.190a): legal only during the active player's declare blockers step, and the
        // player must return exactly one unblocked attacker they control to its owner's hand as the
        // non-mana portion of the cost.
        if (isCastingForSneak(state, action, cardDef)) {
            if (!SneakWindow.isWindowOpen(state, action.playerId)) {
                return "You can only cast this for its sneak cost during your declare blockers step while you control an unblocked attacker"
            }
            val bounced = action.additionalCostPayment?.bouncedPermanents ?: emptyList()
            if (bounced.size != 1) {
                return "Sneak requires returning exactly one unblocked attacker you control to its owner's hand"
            }
            if (bounced.first() !in SneakWindow.unblockedAttackers(state, action.playerId)) {
                return "The chosen creature is not an unblocked attacker you control"
            }
        }

        // Beam me up: the player returns exactly one creature from the chosen offer's pool — a
        // creature they control that isn't flagged CANT_BE_BEAMED_UP (Marooned) and passes the
        // granter's return filter (Scotty can't be returned for his own grant).
        if (action.useAlternativeCost && action.alternativeCostType == AlternativeCostType.BEAM_ME_UP) {
            val beam = BeamMeUp.selected(state, action, cardRegistry, predicateEvaluator)
                ?: return "This beam me up ability is not available"
            val returned = action.additionalCostPayment?.bouncedPermanents.orEmpty()
            if (returned.size != 1 || returned.single() !in beam.creatures) {
                return "Return one creature you control that can be beamed up"
            }
        }

        // Web-slinging (CR 702.188a): the player must return exactly one tapped creature they
        // control to its owner's hand as the non-mana portion of the alternative cost. Timing is the
        // spell's normal timing — web-slinging grants no extra permission.
        val castingForWebSling = action.useAlternativeCost &&
            action.altAllows(AlternativeCostType.WEB_SLINGING) &&
            cardDef != null &&
            WebSlinging.effectiveWebSlinging(state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator) != null
        if (castingForWebSling) {
            val bounced = action.additionalCostPayment?.bouncedPermanents ?: emptyList()
            if (bounced.size != 1) {
                return "Web-slinging requires returning exactly one tapped creature you control to its owner's hand"
            }
            if (bounced.first() !in WebSlinging.tappedCreaturesYouControl(state, action.playerId)) {
                return "The chosen creature is not a tapped creature you control"
            }
        }

        // Emerge (CR 702.119a-c): the player must sacrifice exactly one creature (or, for "emerge from
        // [quality]", one permanent of that quality) they control as the
        // non-mana portion of the alternative cost, chosen as they choose to pay the emerge cost
        // (CR 601.2b). Timing is the spell's normal timing — emerge grants no extra permission. The
        // chosen creature also fixes the generic reduction, so the total cost is priced against
        // exactly this selection.
        val emerge = if (action.useAlternativeCost && action.altAllows(AlternativeCostType.EMERGE)) {
            EmergeCasts.effectiveEmerge(state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator)
        } else null
        if (emerge != null) {
            val sacrificed = action.additionalCostPayment?.sacrificedPermanents ?: emptyList()
            if (sacrificed.size != 1) {
                return "Emerge requires sacrificing exactly one permanent you control"
            }
            // "Emerge from [quality]" (CR 702.119b) narrows what may be sacrificed.
            if (sacrificed.first() !in EmergeCasts.sacrificeCandidates(state, action.playerId, emerge, predicateEvaluator)) {
                return "The permanent chosen for emerge can't be sacrificed to pay its emerge cost"
            }
        }
        return null
    }

    /**
     * The card's own cast restrictions, and the choose-N modal shape (rules 700.2a / 700.2d) when
     * the action arrives with modes chosen — the cast-time continuation flow starts with none, which
     * falls through to the pause in execute().
     */
    /** The spell's printed optional costs plus any offspring a permanent grants it as it's cast. */
    private fun optionalCosts(state: GameState, action: CastSpell, cardDef: CardDefinition?) =
        com.wingedsheep.engine.mechanics.OffspringGrants.effectiveOptionalCosts(
            state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator, action.faceIndex
        )

    /** The characteristics [action] is cast with: the announced face's, or the whole card's. */
    private fun castDefinition(action: CastSpell, cardDef: CardDefinition): CardDefinition =
        action.faceIndex?.let { cardDef.cardFaces.getOrNull(it) }
            ?.let { costCalculator.faceCharacteristics(cardDef, it) } ?: cardDef

    /**
     * A Pay-X-life cost defines X before targets and division are announced, just like {X}. Beside an
     * {X} in the mana cost, that {X} is what announces it ([PayXLifeCostKind]).
     */
    internal fun announcedX(action: CastSpell, cardDef: CardDefinition): Int? {
        val cast = castDefinition(action, cardDef)
        return if (!cast.manaCost.hasX && cast.script.additionalCosts.any { it is AdditionalCost.PayXLife }) {
            action.additionalCostPayment?.payXLifeAmount ?: 0
        } else action.xValue
    }

    private fun validateAnnouncements(state: GameState, action: CastSpell, cardDef: CardDefinition?): String? {
        if (cardDef == null) return null
        val restrictions = com.wingedsheep.engine.mechanics.CastCharacteristics.scriptForCast(cardDef, action).castRestrictions
        if (restrictions.isNotEmpty()) {
            legality.castRestrictionsFailure(state, action.playerId, restrictions, action.cardId)?.let { return it }
        }
        // CR 107.3b: a granted alternative cost with no X symbol leaves no choice of X.
        if (action.useAlternativeCost && action.alternativeCostType == AlternativeCostType.GRANTED &&
            (action.xValue ?: 0) > 0 && castDefinition(action, cardDef).manaCost.hasX && cardDef.script.xDefinedByOpponent == null &&
            costCalculator.chosenAlternativeCastingCost(state, action, castDefinition(action, cardDef))?.manaCost?.hasX == false
        ) return "X must be 0 when the alternative cost contains no X"
        if (action.xValue != null && action.xValue != announcedX(action, cardDef)) {
            return "X must match the amount of life paid"
        }
        legality.definedSpellXValues(state, action.playerId, action.cardId, cardDef.script)?.let { choices ->
            if ((action.xValue ?: 0) !in choices) return "X must be one of ${choices.sorted()}"
        }
        legality.spellXMaximum(state, action.playerId, action.cardId, cardDef.script)?.let { cap ->
            if ((action.xValue ?: 0) > cap) return "X can't be greater than $cap"
        }
        // "X can't be 0" (Mind Grind): the spell's own floor, on every casting rail. A cast without
        // paying its mana cost has 0 as its only legal X (CR 107.3b), so with a floor it can't be
        // cast at all, whatever X it claims. Resolution-time free casts (cascade, discover) are
        // refused by CastSpellHandler.resolutionCastProhibition.
        if ((action.xValue ?: 0) > 0 && zoneResolver.graveyardGrantAdditionalCost(state, action)
            is com.wingedsheep.sdk.scripting.AdditionalCost.PayLifeEqualToManaValueOfSpell
        ) return "X must be zero when paying life instead of the mana cost"
        if (cardDef.script.xMinimum > 0 && action.useWithoutPayingManaCost) {
            return "X can't be 0, so this spell can't be cast without paying its mana cost"
        }
        if ((action.xValue ?: 0) < cardDef.script.xMinimum) {
            return if (cardDef.script.xMinimum == 1) "X can't be 0" else "X can't be less than ${cardDef.script.xMinimum}"
        }
        if (action.useAlternativeCost && action.altAllows(AlternativeCostType.FLASHBACK)) {
            val minX = FlashbackGrants.effectiveFlashback(
                state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator, action.flashbackAbility
            )?.minimumXValue ?: 0
            if ((action.xValue ?: 0) < minX) return "X can't be less than $minX when cast with flashback"
        }
        if (action.chosenModes.isNotEmpty()) {
            val modalEffect = cardDef.script.spellEffect as? ModalEffect
            if (modalEffect == null) return "This spell has no modes"
            validateChosenModeShape(state, modalEffect, action)?.let { return it }
        }
        // The declared optional additional cost (kicker/offspring/bargain): the card must actually
        // have a keyword declaring that slot, so a hand-built action can't claim to have bargained a
        // kicker spell (or bargained a card with no bargain at all).
        if (action.declaredCostSlot != null && declaredOptionalCosts(action, optionalCosts(state, action, cardDef)).isEmpty()) {
            val mechanic = when (action.declaredCostSlot) {
                ChoiceSlot.BARGAINED -> "bargain"
                ChoiceSlot.ENTWINED -> "entwine"
                ChoiceSlot.BOUGHT_BACK -> "buyback"
                ChoiceSlot.KICKED -> "kicker"
                ChoiceSlot.ADDITIONAL_COST_PAID -> "an optional additional cost"
                else -> action.declaredCostSlot.name.lowercase()
            }
            return "This card does not have $mechanic"
        }
        // The declared total fixes the number of targets. Neither filtering out a rate nor
        // moving more payments to the second rate than the total can change what is owed.
        val replicateCounts = action.additionalCostPayment?.replicatePayments.orEmpty()
        if (replicateCounts.isNotEmpty() &&
            replicateCounts.size != slotOptionalCosts(action, optionalCosts(state, action, cardDef)).size
        ) return "Wrong number of replicate costs"
        if (action.declaredSecondCostTimes !in 0..action.declaredCostTimes ||
            (action.declaredSecondCostTimes > 0 &&
                !slotOptionalCosts(action, optionalCosts(state, action, cardDef)).hasSplitRepeatableCost()) ||
            ((action.declaredCostSlot == ChoiceSlot.ADDITIONAL_COST_PAID || action.declaredCostSlot == ChoiceSlot.REPLICATED) &&
                action.declaredCostIndices.isNotEmpty())
        ) return "Invalid split of optional costs"
        // Picking among a slot's costs ("Kicker [A] and/or [B]", CR 702.33b): each index must name
        // one of the costs the card lists under that slot.
        if (action.declaredCostSlot != null && action.declaredCostIndices.isNotEmpty() &&
            action.declaredCostIndices.any { it !in slotOptionalCosts(action, optionalCosts(state, action, cardDef)).indices }
        ) {
            return "This card does not have that optional cost"
        }
        // Paying a declared optional cost more than once needs a repeatable one (replicate,
        // CR 702.56a); a zero or negative count is not a declaration at all.
        if (action.declaredCostTimes < 1) return "An optional cost must be paid at least once"
        if (action.declaredCostTimes > 1 &&
            (action.declaredCostSlot == null || declaredOptionalCosts(action, optionalCosts(state, action, cardDef)).none { it.multi })
        ) {
            return "This spell's optional cost can only be paid once"
        }
        // "Kicker {X}. X can't be 0" (Thieving Skydiver): paying the cost floors the spell's X.
        if (action.declaredCostSlot != null) {
            val minX = declaredOptionalCosts(action, optionalCosts(state, action, cardDef)).maxOfOrNull { it.minimumXValue } ?: 0
            if ((action.xValue ?: 0) < minX) return "X can't be less than $minX"
        }
        // "…rather than pay this spell's mana cost **if** <condition>" (Blasphemous Edict). Mirrors
        // the availability gate in CastSpellEnumerator so an authorization can't outlive the
        // enumeration that offered it.
        if (action.useAlternativeCost && action.altAllows(AlternativeCostType.SELF_ALTERNATIVE)) {
            val selfAltCondition = cardDef.script.selfAlternativeCost?.condition
            if (selfAltCondition != null && !conditionEvaluator.evaluate(
                    state, selfAltCondition, EffectContext(sourceId = action.cardId, controllerId = action.playerId)
                )
            ) {
                return "Alternative cost is not available: ${selfAltCondition.description}"
            }
        }
        return null
    }

    /**
     * Every additional cost the cast owes — the same list execute() pays
     * ([CastCostPayer.owedAdditionalCosts]) — against the submitted payment (CR 601.2h).
     */
    private fun validateOwedCosts(state: GameState, action: CastSpell, cardDef: CardDefinition?): String? =
        validateAdditionalCosts(
            state, castCostPayer.owedAdditionalCosts(state, action, cardDef), action,
            leg = com.wingedsheep.engine.mechanics.cost.spell.CostLegs.announced(action, cardDef),
        )

    /** The first reason the submitted payment can't pay [additionalCosts] (CR 601.2h), or null. */
    private fun validateAdditionalCosts(
        state: GameState,
        additionalCosts: List<AdditionalCost>,
        action: CastSpell,
        leg: com.wingedsheep.engine.mechanics.cost.spell.CostLeg?,
    ): String? {
        SpellCosts.validateChoiceDeclarations(additionalCosts, action.additionalCostChoices)?.let { return it }
        // Missing named branches are announced by execute() before targets or payment.
        val announcedCosts = SpellCosts.flattenComposites(additionalCosts).filterNot {
            it is AdditionalCost.Choice && it.choiceSlot != null && it.choiceSlot !in action.additionalCostChoices
        }
        // One object can't pay for two costs, nor twice for the same one.
        action.additionalCostPayment?.let { payment ->
            val repeats = com.wingedsheep.engine.mechanics.cost.spell.PaymentChannel.entries.any { channel ->
                channel.read(payment).let { it.size != it.toSet().size }
            }
            if (repeats) return "The same object can't be used to pay more than one cost"
        }
        val check = SpellCostCheck(state, action, costHandler, predicateEvaluator)
        val reduced = SpellCosts.reduceAlternatives(announcedCosts, state, action.playerId,
            action.additionalCostPayment, costHandler, action.additionalCostChoices, leg)
        val shares = SpellCosts.shares(check, reduced)
        reduced.withIndex().firstNotNullOfOrNull { (i, cost) -> SpellCosts.validate(check.sharing(shares[i]), cost) }?.let { return it }
        val totalLife = reduced.sumOf { SpellCosts.lifeToPay(check, it) }
        if (!state.canPayLife(action.playerId, totalLife, LifePaymentPurpose.CAST_SPELL)) return "Cannot pay combined additional life costs"
        return null
    }

    /**
     * The keyword-driven optional additional costs whose selection rides on its own action field:
     * conspire, casualty and splice. Each must be printed or granted on the spell.
     */
    private fun validateOptionalCostKeywords(
        state: GameState,
        action: CastSpell,
        cardComponent: CardComponent,
        cardDef: CardDefinition?,
        source: CastSource,
    ): String? {
        // Conspire (CR 702.78). Two untapped creatures the caster controls, each sharing a color
        // with the spell. The spell must have Conspire either printed or granted (e.g., Raiding
        // Schemes: "Each noncreature spell you cast has conspire").
        if (action.conspiredCreatures.isNotEmpty()) {
            if (cardDef == null) return "Conspire requires a card definition"
            validateConspire(state, action, cardDef)?.let { return it }
        }
        // Casualty (CR 702.153). One creature the caster controls with projected power >= the
        // spell's casualty threshold. The spell must have Casualty either printed or granted (e.g.,
        // Silverquill: "Each instant and sorcery spell you cast has casualty 1").
        if (action.casualtyCreature != null) {
            if (cardDef == null) return "Casualty requires a card definition"
            validateCasualty(state, action, cardDef)?.let { return it }
        }
        // Splice (CR 702.47). Each revealed card must be in the caster's hand, carry splice, splice
        // onto a quality this spell actually has, and appear at most once. Checked before the cost
        // is computed, because each splice cost is folded into the total cost (CR 601.2b/f).
        if (action.splicedCardIds.isNotEmpty()) {
            validateSplice(state, action, cardDef, cardComponent, source.transformedFace)?.let { return it }
        }
        return null
    }

    /**
     * The total cost (CR 601.2f), less what the declared tap/exile payments cover, can be paid the
     * way the caster said they'd pay it.
     */
    private fun validateTotalCost(
        state: GameState,
        action: CastSpell,
        cardComponent: CardComponent,
        cardDef: CardDefinition?,
        source: CastSource,
    ): String? {
        // "As an additional cost to cast creature spells, you may pay any amount of mana" (Chorus of
        // the Conclave). The amount is client-supplied, so it must be non-negative and backed by a
        // grant that applies to this very spell. A face-down cast is excluded: the grant's filter
        // can't be checked against the hidden card, and the enumerator never offers it.
        if (action.additionalManaForCounters < 0) return "Additional mana paid can't be negative"
        if (action.additionalManaForCounters > 0) {
            if (action.castFaceDown) return "Additional mana for counters can't be paid for a face-down spell"
            com.wingedsheep.engine.mechanics.mana.AdditionalManaForCounters.applicableGrant(state, action.playerId, action.cardId, cardRegistry, predicateEvaluator = predicateEvaluator)
                ?: return "No permanent you control lets you pay additional mana for this spell"
        }

        // Free if PlayWithoutPayingCostComponent is present, or if a MayCastWithoutPayingManaCost
        // battlefield source (e.g. Weftwalking) is the chosen alt.
        if (action.useWithoutPayingManaCost) {
            // CR 118.9a — only one alternative cost can apply to a given cast.
            if (action.useAlternativeCost) {
                return "Cannot combine 'without paying its mana cost' with another alternative cost"
            }
            // Pass the spell's origin zone so a zone-scoped `fromZones` source (Warped Space) validates an
            // exile cast while staying withheld from hand casts.
            val sourceZone = castCostTotaller.castSourceZone(state, action.cardId)
            val waived = sourceZone == Zone.EXILE &&
                state.activeMayPlayFor(action.cardId, action.playerId, conditionEvaluator, cardRegistry)
                    .any { it.withoutPayingManaCost }
            if (!waived && !costCalculator.hasFreeCastPermission(state, action.playerId, cardDef, sourceZone)) {
                return "'Without paying its mana cost' is not available (gate closed or no source on the battlefield)"
            }
        }
        val playForFree = zoneResolver.hasPlayWithoutPayingCost(state, action.playerId, action.cardId) ||
            action.useWithoutPayingManaCost
        // CR 107.3b applies only to chosen X. A value defined by the spell itself
        // still applies even if the mana cost isn't paid (CR 107.3c).
        if (playForFree && (action.xValue ?: 0) > 0 && cardComponent.manaCost.hasX && cardDef?.script?.xDefinedByOpponent == null) {
            return "X must be 0 when casting a spell without paying its mana cost"
        }
        if (com.wingedsheep.engine.mechanics.BestowCasts.selected(action) && (playForFree ||
            state.getEntity(action.cardId)?.get<PlayWithFixedAlternativeManaCostComponent>()?.appliesTo(state, action.playerId) == true)) {
            return "Bestow cannot be combined with another alternative cost"
        }
        // CR 118.9a — a free cast can't also pay the card's own alternative cost (Mastery ruling).
        if (playForFree && action.useAlternativeCost && action.alternativeCostType == AlternativeCostType.SELF_ALTERNATIVE) {
            return "Cannot combine 'without paying its mana cost' with another alternative cost"
        }
        if (com.wingedsheep.engine.mechanics.MutateCasts.selected(action) && (playForFree ||
            state.getEntity(action.cardId)?.get<PlayWithFixedAlternativeManaCostComponent>()?.appliesTo(state, action.playerId) == true)) {
            return "Mutate cannot be combined with another alternative cost"
        }
        // The engine, not the client, decides what a convoke/delve/improvise choice is worth: every
        // chosen permanent or card must be one the payment could actually use, or the cost stage
        // would price a payment `execute` then silently declines to apply. A free cast owes no
        // waterbend, so `execute` ignores tap-for-generic permanents on one unless they improvise
        // (they can pay a cost increase the free cast still owes, CR 601.2f); validation ignores
        // them the same way rather than rejecting a cast whose taps simply do nothing.
        val improvises = cardDef != null &&
            grantedKeywordResolver.hasKeyword(state, action.playerId, cardDef, Keyword.IMPROVISE, action.cardId)
        val alternativePayment = action.alternativePayment
            ?.let { if (playForFree && !improvises) it.copy(tapForGenericPermanents = emptySet()) else it }
        if (alternativePayment != null && !alternativePayment.isEmpty && cardDef != null) {
            val waterbendCap = castCostTotaller.spellWaterbendAmount(cardDef, action) +
                castCostTotaller.fixedAltWaterbendAmount(state, action, playForFree)
            val tapForGeneric = when {
                waterbendCap > 0 -> TapForGeneric.WATERBEND
                improvises -> TapForGeneric.IMPROVISE
                else -> null
            }
            alternativePaymentHandler.validateForSpell(
                state, alternativePayment, action.playerId, cardDef, action.cardId, tapForGeneric
            )?.let { return it }
        }
        val computedCost = castCostTotaller.validationCost(
            state, action, cardDef, cardComponent, playForFree,
            castingFromCommandZone = source.route == CastSourceRoute.COMMANDER,
        ) ?: return "No alternative casting cost available"
        if (alternativePayment != null) {
            // The card has left the graveyard for the stack before costs are paid.
            if (action.cardId in alternativePayment.delvedCards) return "A spell can't delve itself"
            alternativePaymentHandler.validateConvokeAndDelve(
                alternativePayment, computedCost.totalCost.withXAs(action.xValue ?: 0)
            )?.let { return it }
        }
        val xLife = xPaidInLifeToo(action, cardDef)
        // An alternative cost without the {X} leaves no X to pay in life either (CR 107.3b). An
        // announced X is priced as generic mana, so look for the {X} in the price without one.
        if (xLife > 0 && castCostTotaller.totalCost(
                state, action.copy(xValue = null), cardDef, cardComponent, playForFree,
                castingFromCommandZone = source.route == CastSourceRoute.COMMANDER,
            )?.hasX != true
        ) return "X must be 0 when the mana cost isn't paid"
        // Life can't pay for X and make mana both (CR 119.4).
        val payer = if (xLife == 0) state else state.withLifeTotal(action.playerId, state.lifeTotal(action.playerId) - xLife)
        val full = castCostPayer.validateManaPayment(payer, action, computedCost.cost, computedCost.paymentXValue)
        if (full == null || computedCost.cost.genericAmount == 0) return full
        val printedAssist = !action.castFaceDown && cardDef?.hasKeyword(Keyword.ASSIST) == true
        if (!printedAssist && Assist.grants(state, action.playerId, cardRegistry).isEmpty()) return full
        // The helper chooses how much to contribute during payment. Colored pips remain the caster's.
        return castCostPayer.validateManaPayment(
            payer, action, computedCost.cost.reduceGeneric(computedCost.cost.genericAmount), computedCost.paymentXValue
        )
    }

    /** The announced X when the spell pays it in life beside the {X} of its mana cost; 0 otherwise. */
    private fun xPaidInLifeToo(action: CastSpell, cardDef: CardDefinition?): Int =
        action.xValue?.takeIf {
            !action.castFaceDown && cardDef != null && com.wingedsheep.engine.mechanics.CastCharacteristics.xAlsoPaidInLife(cardDef, action) != null
        } ?: 0

    /**
     * The chosen targets (CR 601.2c), against the requirements of the face and modes being cast —
     * the aura target included, and each spliced card's own after the spell's.
     */
    private fun validateTargets(state: GameState, action: CastSpell, cardDef: CardDefinition?, source: CastSource): String? =
        targetBinding(state, action, cardDef, source.transformedFace)?.error

    /**
     * Why the otherwise legal targets of [action] break a requirement on the whole announcement
     * (CR 601.2c, "must choose at least one Flagbearer … if able"), or null. A cast made while an
     * effect resolves chooses its targets after [validate] would have run, so it asks this instead.
     */
    internal fun requiredTargetError(
        state: GameState,
        action: CastSpell,
        cardDef: CardDefinition?,
        transformedFace: CardDefinition?,
    ): String? {
        if (action.targets.isEmpty() || state.projectedState.requiredTargetSubtypes.isEmpty()) return null
        val binding = targetBinding(state, action, cardDef, transformedFace, announcement = false)
        if (binding == null || binding.error != null) return null
        return targetBinding(state, action, cardDef, transformedFace)?.error
    }

    /**
     * How the cast's flat target list splits across its requirements (CR 601.2c) — see
     * [TargetValidator.bindTargetGroups] — or null when the cast has no targets to bind. The same
     * requirements [validate] checks, so the handler records exactly the split that was validated.
     * [announcement] also applies the rules on the announcement as a whole ([RequiredTargets]),
     * which say nothing about how the list splits.
     */
    internal fun targetBinding(
        state: GameState,
        action: CastSpell,
        cardDef: CardDefinition?,
        transformedFace: CardDefinition?,
        announcement: Boolean = true,
    ): TargetValidator.TargetGroupBinding? {
        if (cardDef == null) return null
        // Adventure / split face cast (CR 715 / 709) — read targets from the face's script. A
        // disturb cast reads the back face's script instead (CR 712.8c): the Innistrad disturb
        // cycle's Aura backs choose what to enchant as the spell is cast.
        val faceScript = action.faceIndex?.let { cardDef.cardFaces.getOrNull(it)?.script }
            ?: transformedFace?.script
        val effectiveScript = faceScript ?: cardDef.script
        val modalEffect = effectiveScript.spellEffect as? ModalEffect
        // A choose-N modal cast that arrives with modes chosen but targets deferred (the
        // single-panel client mode selector submits `chosenModes` only) is target-validated later by
        // the cast-time per-mode target pause in execute(); skip the top-level target check here so
        // the deferred-targets action isn't rejected.
        val modalTargetsDeferred = modalEffect != null &&
            action.chosenModes.isNotEmpty() &&
            action.targets.isEmpty() &&
            action.modeTargetsOrdered.isEmpty()
        val baseTargetReqs = if (modalTargetsDeferred) {
            emptyList()
        } else if (action.chosenModes.isNotEmpty() && modalEffect != null) {
            // Modal spell with mode(s) chosen at cast time — validate against the union of per-mode requirements.
            action.chosenModes.flatMap { modeIndex ->
                modalEffect.modes.getOrNull(modeIndex)?.targetRequirements ?: emptyList()
            }
        } else {
            // A client-supplied target list on an overloaded cast is malformed, not ignorable.
            if (isOverloadCast(action, cardDef) && action.targets.isNotEmpty()) {
                return TargetValidator.TargetGroupBinding(emptyList(), "An overloaded spell has no targets")
            }
            val own = ownTargetRequirements(action, cardDef, transformedFace)
            // A target "of an opponent's choice" isn't the caster's to send: execute() asks an
            // opponent for it, and their pick is checked as they make it.
            val castersOwn = if (action.opponentTargetChooserId != null) own
                else own.filterNot(ControllingOpponentTargets::isOpponentChosen)
            if (castersOwn.isEmpty() && own.isNotEmpty() && action.targets.isNotEmpty()) {
                return TargetValidator.TargetGroupBinding(emptyList(), "This spell's targets aren't chosen by its caster")
            }
            castersOwn
        }
        // Read through text-changing effects in force (CR 613.1c): the spell exists from 601.2a,
        // before its targets are chosen, so the enumerator offered targets against the changed text.
        val castText = TextChanges.forSpell(state, action.cardId)
        val targetRequirements = buildList {
            addAll(baseTargetReqs)
            // Awaken (CR 702.113b): the awaken ability's "target land you control" is chosen only
            // when its cost is paid, after the spell's own targets.
            awakenOf(action, cardDef)?.let { add(it.landTarget) }
            // The cast-time choice: Dream Leash narrows it to a tapped permanent. The stack captures
            // the plain enchant restriction instead (see execute()), so 608.2b doesn't re-check it.
            (transformedFace ?: cardDef).script.castAuraTarget?.let { add(it) }
            // Splice (CR 702.47d): targets for the added text are chosen normally, as part of casting
            // this spell. They sit after the main spell's own requirements, so the flat target list
            // splits into the main slice followed by one slice per spliced card.
            addAll(SpliceCasts.targetRequirementsFor(state, action.splicedCardIds, cardRegistry))
        }.applyTextReplacement(castText)
        if (targetRequirements.isEmpty()) {
            // A list the spell never asked for would still make its objects "the target of a spell".
            val modesUndecided = modalEffect != null && action.chosenModes.isEmpty()
            return if (action.targets.isEmpty() || modalTargetsDeferred || modesUndecided) null
                else TargetValidator.TargetGroupBinding(emptyList(), "This spell has no targets")
        }
        // A prefilled "discard X cards" payment can announce X without sending xValue.
        // Validate its target count against the same X that the cost will record on the spell. A
        // random discard has no picks to announce X with, so there an unannounced X is 0.
        val targetX = announcedX(action, cardDef) ?: effectiveScript.additionalCosts
            .firstNotNullOfOrNull { cost -> (cost as? AdditionalCost.VariableCards)?.takeIf { it.action == CardCostAction.DISCARD } }
            ?.let { if (it.random) 0 else action.additionalCostPayment?.discardedCards?.size ?: 0 }
        // An off-battlefield SetColors (Mycosynth Lattice) recolors the spell being cast.
        val sourceColors = state.projectedState.offBattlefieldColors(action.cardId)
            ?.mapNotNullTo(linkedSetOf()) { name -> com.wingedsheep.sdk.core.Color.entries.firstOrNull { it.name == name } }
            ?: (transformedFace ?: cardDef).colors
        val sourceSubtypes = (transformedFace ?: cardDef).characteristicTypeLine.subtypes.map { it.value }.toSet()
        // A choose-N modal cast that sends its targets per mode already says which mode each target
        // belongs to, and those slices are what the stack records. Bind each slice against its own
        // mode — inferring a split of the union could hand one mode's target to another mode's
        // optional group — then the tail (spliced cards' targets) after them.
        val modeSlices = action.modeTargetsOrdered.takeIf {
            modalEffect != null && !modalTargetsDeferred && it.isNotEmpty() && it.size == action.chosenModes.size
        }
        var modeCounts: List<Int>? = null
        val flatTargets = if (modeSlices == null) action.targets else {
            val union = modeSlices.flatten()
            if (action.targets.isNotEmpty() && action.targets.take(union.size) != union) {
                return TargetValidator.TargetGroupBinding(targetRequirements.map { 0 }, "Targets don't match the per-mode targets")
            }
            var cursor = 0
            val perMode = action.chosenModes.zip(modeSlices).map { (mode, modeTargets) ->
                val size = modalEffect!!.modes.getOrNull(mode)?.targetRequirements?.size ?: 0
                targetValidator.bindTargetGroups(
                    state, modeTargets, targetRequirements.subList(cursor, cursor + size), action.playerId,
                    sourceColors, sourceSubtypes, action.cardId, targetX, TargetingSourceType.SPELL,
                    declaredCostSlot = action.declaredCostSlot, declaredCostTimes = action.declaredCostTimes,
                ).also { cursor += size }
            }
            val tailTargets = action.targets.drop(union.size)
            val tail = targetValidator.bindTargetGroups(
                state, tailTargets, targetRequirements.subList(cursor, targetRequirements.size), action.playerId,
                sourceColors, sourceSubtypes, action.cardId, targetX, TargetingSourceType.SPELL,
                declaredCostSlot = action.declaredCostSlot, declaredCostTimes = action.declaredCostTimes,
            )
            (perMode + tail).firstNotNullOfOrNull { it.error }?.let {
                return TargetValidator.TargetGroupBinding(targetRequirements.map { 0 }, it)
            }
            modeCounts = (perMode + tail).flatMap { it.counts }
            union + tailTargets
        }
        // Reject casting if spell requires targets but none were provided
        if (flatTargets.isEmpty() && targetRequirements.sumOf { it.effectiveMinCount } > 0) {
            return TargetValidator.TargetGroupBinding(targetRequirements.map { 0 }, "No valid targets available")
        }
        return targetValidator.bindTargetGroups(
            state,
            flatTargets,
            targetRequirements,
            action.playerId,
            sourceColors = sourceColors,
            sourceSubtypes = sourceSubtypes,
            sourceId = action.cardId,
            xValue = targetX,
            targetingSourceType = TargetingSourceType.SPELL,
            explicitCounts = action.targetGroupCounts ?: modeCounts,
            announcement = announcement,
            declaredCostSlot = action.declaredCostSlot,
            declaredCostTimes = action.declaredCostTimes,
        )
    }

    /**
     * What [action]'s cast divides among its targets as it is announced (CR 601.2d) — the kicked,
     * cleaved or overloaded effect when that variant is cast — or null when it divides nothing.
     */
    internal fun castDivision(action: CastSpell, cardDef: CardDefinition): Effect? {
        val spellEffect = if (action.declaredCostSlot.usesOptionalSpellText && cardDef.script.kickerSpellEffect != null) {
            cardDef.script.kickerSpellEffect
        } else if (isCleaveCast(action, cardDef) && cardDef.script.cleaveSpellEffect != null) {
            cardDef.script.cleaveSpellEffect
        } else if (isOverloadCast(action, cardDef) && cardDef.script.overloadSpellEffect != null) {
            cardDef.script.overloadSpellEffect
        } else {
            cardDef.script.spellEffect
        }
        return AnnouncedDivision.ofSpell(spellEffect)
    }

    /**
     * The targets [division] is announced among. A division scoped to one target requirement
     * (Magma Opus) is announced among that requirement's targets only — the slice of the flat list
     * its validated binding gives it. The bound requirements open with the cast variant's own
     * (kicked or not), so the requirement's index there is its index in the binding.
     */
    internal fun dividedTargets(
        state: GameState,
        action: CastSpell,
        cardDef: CardDefinition,
        division: Effect,
        transformedFace: CardDefinition?,
    ): List<ChosenTarget> {
        val requirements = if (action.declaredCostSlot.usesOptionalSpellText && cardDef.script.kickerTargetRequirements.isNotEmpty()) {
            cardDef.script.kickerTargetRequirements
        } else cardDef.script.targetRequirements
        if (AnnouncedDivision.groupIndex(division, requirements) == null) return action.targets
        val counts = targetBinding(state, action, cardDef, transformedFace)?.counts.orEmpty()
        return AnnouncedDivision.dividedTargets(division, requirements, counts, action.targets)
    }

    /**
     * A spell that divides among its targets announces the division as it is cast (CR 601.2d) —
     * required for divided damage or damage prevention among two or more targets: the distribution names exactly the chosen targets, sums to the amount divided, and
     * gives each at least the division's floor (1 for damage, the effect's `minPerTarget` for
     * counters). The kicked or cleaved effect is the one divided when that variant is cast. A
     * `dynamicTotal` is evaluated with the announced X — the same value the stack object carries to
     * resolution — so "X damage divided …" where X is fixed by a cost (Nahiri's Sacrifice) validates
     * against that X, and a counter pool that is an "as you cast this spell" capture (Undercity
     * Upheaval) is read from the capture's amount. A counter division may arrive unannounced — a pool
     * that reads a mana-paid {X} isn't offered at cast ([CastSpellEnumerator]) — and then divides at
     * resolution through a `DistributeDecision`, like an activated ability's.
     */
    private fun validateDamageDistribution(state: GameState, action: CastSpell, cardDef: CardDefinition?, source: CastSource): String? {
        if (cardDef == null) return null
        val division = castDivision(action, cardDef)
        // Whatever split arrives is checked — even for a single target, since the executors honor
        // an announced split verbatim — and a spell that divides nothing at cast takes none.
        val distribution = action.damageDistribution
        if (division == null) {
            return if (distribution != null) "This spell does not divide anything among its targets" else null
        }
        val required = AnnouncedDivision.mustBeAnnouncedAtCast(division) || cardDef.script.xDefinedByOpponent != null
        val unit = AnnouncedDivision.unit(division) ?: "damage"
        val dividedTargets = dividedTargets(state, action, cardDef, division, source.transformedFace)
        val castScript = castDefinition(action, cardDef).script
        if (dividedTargets.isEmpty() && (announcedX(action, cardDef) ?: 0) > 0 &&
            (castScript.xDefinedByOpponent != null || castScript.additionalCosts.any { it is AdditionalCost.PayXLife })
        ) return "A positive division requires at least one target"
        if (distribution == null) {
            // A counter division submitted without a split divides at resolution, as an activation's does.
            return if (required && dividedTargets.size > 1) {
                "This spell must divide its $unit when it has multiple targets"
            } else null
        }
        if (distribution.keys != dividedTargets.map { it.toEntityId() }.toSet()) {
            return "Distribution targets must match chosen targets"
        }
        val context = EffectContext(sourceId = action.cardId, controllerId = action.playerId, xValue = announcedX(action, cardDef))
        val total = AnnouncedDivision.total(state, division, context, predicateEvaluator.amounts, cardDef.script.castTimeCaptures)
        val totalDistributed = distribution.values.sum()
        if (totalDistributed != total) {
            return "Total distributed $unit ($totalDistributed) must equal $total"
        }
        val minPerTarget = AnnouncedDivision.minPerTarget(division)
        if (distribution.values.any { it < minPerTarget }) {
            return "Each target must receive at least $minPerTarget $unit"
        }
        return null
    }

    /**
     * The caster can afford any additional life cost opponents' permanents impose for what the
     * spell targets (ModifySpellCost + OpponentsCastTargeting + IncreaseLife — Terror of the Peaks:
     * "Spells your opponents cast that target this creature cost an additional 3 life to cast.").
     */
    private fun validateTargetLifeTaxes(state: GameState, action: CastSpell): String? {
        if (action.targets.isEmpty()) return null
        val additionalLifeCost = costCalculator.calculateAdditionalLifeCost(state, action.playerId, action.targets)
        if (!state.canPayLife(action.playerId, additionalLifeCost, LifePaymentPurpose.CAST_SPELL)) { // CR 810.9a — team's shared total
            return "Not enough life to pay additional life cost ($additionalLifeCost life required)"
        }
        return null
    }

    private fun validateConspire(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition
    ): String? {
        if (!grantedKeywordResolver.hasKeyword(state, action.playerId, cardDef, Keyword.CONSPIRE, action.cardId)) {
            return "This spell does not have conspire"
        }
        val chosen = action.conspiredCreatures
        if (chosen.size != 2) return "Conspire requires tapping exactly two creatures"
        if (chosen[0] == chosen[1]) return "Conspire requires two distinct creatures"
        val spellColors = state.projectedState.spellColors(action.playerId, cardDef.colors, action.cardId)
        if (spellColors.isEmpty()) return "Cannot conspire: a colorless spell has no color to share"
        val projected = state.projectedState
        val battlefield = state.getBattlefield()
        for (creatureId in chosen) {
            if (creatureId !in battlefield) return "Conspire creature is not on the battlefield"
            val container = state.getEntity(creatureId)
                ?: return "Conspire creature not found: $creatureId"
            if (projected.getController(creatureId) != action.playerId) {
                return "Conspire creature is not controlled by you"
            }
            if (!projected.isCreature(creatureId)) return "Conspire requires creatures"
            if (!state.canTapForCost(creatureId, container)) return state.tapCostError(creatureId, "Conspire creature is already tapped")
            val sharesColor = spellColors.any { projected.hasColor(creatureId, it) }
            if (!sharesColor) return "Conspire creature shares no color with this spell"
        }
        return null
    }

    private fun validateCasualty(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition
    ): String? {
        val casualty = grantedKeywordResolver.casualty(state, action.playerId, cardDef, action.cardId)
            ?: return "This spell does not have casualty"
        val creatureId = action.casualtyCreature ?: return "Casualty requires a creature to sacrifice"
        val projected = state.projectedState
        if (creatureId !in state.getBattlefield()) return "Casualty creature is not on the battlefield"
        state.getEntity(creatureId) ?: return "Casualty creature not found: $creatureId"
        if (projected.getController(creatureId) != action.playerId) {
            return "Casualty creature is not controlled by you"
        }
        if (!projected.isCreature(creatureId)) return "Casualty requires a creature"
        if (!com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, creatureId)) {
            return "That creature can't be sacrificed to cast this spell"
        }
        val power = projected.getPower(creatureId) ?: 0
        // Casualty X: the announced X (CR 601.2b) is the threshold; unannounced, X is the
        // sacrificed creature's power — the largest X that creature pays for.
        val threshold = casualty.threshold ?: (action.xValue ?: power)
        if (casualty.isVariable && threshold < 0) return "Casualty X can't be negative"
        if (power < threshold) return "Casualty creature must have power $threshold or greater"
        return null
    }

    /**
     * Validate the splice declarations on this cast (CR 702.47).
     *
     * [GameAction] is client-supplied, so every leg of "you may reveal this card from your hand as you
     * cast a [quality] spell" is re-checked here rather than trusted: the card is still in the caster's
     * *hand* (it is revealed, never cast — CR 702.47a), it actually has splice, the quality it splices
     * onto is one this spell has, and no card is spliced onto the same spell twice (CR 702.47b).
     *
     * Also enforces CR 702.47b's "you can't choose to use a splice ability if you can't make the
     * required choices (targets, etc.) for that card's rules text" — a splice card whose text needs a
     * target has nothing to point at if no legal target exists, so it can't be spliced at all. The
     * target *validity* check itself runs with the rest of the cast's targets below.
     */
    private fun validateSplice(
        state: GameState,
        action: CastSpell,
        cardDef: com.wingedsheep.sdk.model.CardDefinition?,
        cardComponent: CardComponent,
        transformedFace: com.wingedsheep.sdk.model.CardDefinition?,
    ): String? {
        // The quality is read off the face actually being cast (CR 702.47a checks the spell), so an
        // adventure / split cast — or a transformed one (disturb, modal DFC back, a `castTransformed`
        // permission) — is measured by the face on the stack, not the whole card.
        val castFace = action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it) }
        val spellTypes = castFace?.typeLine ?: transformedFace?.characteristicTypeLine
            ?: cardDef?.characteristicTypeLine ?: cardComponent.typeLine
        val spellSubtypes = spellTypes.subtypes.map { it.value }

        if (action.splicedCardIds.size != action.splicedCardIds.distinct().size) {
            return "Cannot splice the same card onto a spell more than once"
        }

        val hand = state.getZone(ZoneKey(action.playerId, Zone.HAND))
        for (splicedId in action.splicedCardIds) {
            if (splicedId == action.cardId) {
                return "Cannot splice a spell onto itself"
            }
            if (splicedId !in hand) {
                return "Spliced card is not in your hand"
            }
            val splicedDef = SpliceCasts.definitionOf(state, splicedId, cardRegistry)
                ?: return "Spliced card definition not found"
            val splice = SpliceCasts.printedSplice(splicedDef)
                ?: return "${splicedDef.name} does not have splice"
            if (!SpliceCasts.qualityMatches(splice, spellSubtypes, spellTypes.isInstant || spellTypes.isSorcery)) {
                return "${splicedDef.name} can only be spliced onto a ${splice.quality} spell"
            }
            // CR 702.47b — the splice is illegal outright when its own text couldn't be given the
            // targets it demands.
            val requiredTargets = splicedDef.script.targetRequirements.sumOf { it.effectiveMinCount }
            if (requiredTargets > 0 && action.targets.size < requiredTargets) {
                return "${splicedDef.name} needs targets for its spliced text"
            }
        }
        return null
    }

    /**
     * Validates the shape of a choose-N modal cast action (rules 700.2a / 700.2d).
     *
     * Checks: mode indices are in range, chosen count falls within
     * `[minChooseCount, chooseCount]`, duplicates only appear when `allowRepeat`, and
     * `modeTargetsOrdered` (if provided) is aligned 1:1 with `chosenModes`.
     */
    private fun validateChosenModeShape(state: GameState, modalEffect: ModalEffect, action: CastSpell): String? {
        val chosen = action.chosenModes
        for (idx in chosen) {
            if (idx < 0 || idx >= modalEffect.modes.size) {
                return "Invalid mode index: $idx"
            }
        }
        val (effectiveMin, effectiveMax) = effectiveModalChooseCounts(state, modalEffect, action)
        if (chosen.size < effectiveMin) {
            return "Too few modes chosen: ${chosen.size} (minimum $effectiveMin)"
        }
        if (chosen.size > effectiveMax) {
            return "Too many modes chosen: ${chosen.size} (maximum $effectiveMax)"
        }
        if (!modalEffect.allowRepeat && chosen.distinct().size != chosen.size) {
            return "Modes cannot be chosen more than once for this spell"
        }
        if (action.modeTargetsOrdered.isNotEmpty() && action.modeTargetsOrdered.size != chosen.size) {
            return "modeTargetsOrdered size (${action.modeTargetsOrdered.size}) must match chosenModes size (${chosen.size})"
        }
        return null
    }

    /**
     * The effective `[min, max]` range of mode counts this cast may choose.
     *
     * Delegates to [ModalChooseCounts], the authority the legal-action enumerator also uses, so an
     * advertised cast and a validated one can't disagree.
     */
    internal fun effectiveModalChooseCounts(
        state: GameState,
        modalEffect: ModalEffect,
        action: CastSpell
    ): Pair<Int, Int> {
        val range = ModalChooseCounts.forCast(
            state = state,
            modalEffect = modalEffect,
            cardId = action.cardId,
            controllerId = action.playerId,
            declaredCostSlot = action.declaredCostSlot,
            // A resolution-time cast that announced its blight half names the creature only after
            // its modes are chosen; the announcement is what commits it to paying (CR 601.2b).
            blightPaid = action.additionalCostPayment?.blightTargets?.isNotEmpty() == true ||
                announcedLegBlights(state, action),
            conditionEvaluator = conditionEvaluator
        )
        return range.first to range.last
    }

    private fun announcedLegBlights(state: GameState, action: CastSpell): Boolean {
        if (action.costLeg == null) return false
        val cardDef = state.getEntity(action.cardId)?.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId)?.withCastingCostsOf(state, action.cardId) }
        return com.wingedsheep.engine.mechanics.cost.spell.CostLegs.announced(action, cardDef)?.blight != null
    }
}
