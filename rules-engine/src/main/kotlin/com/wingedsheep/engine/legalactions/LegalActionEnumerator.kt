package com.wingedsheep.engine.legalactions

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.engine.mechanics.cost.spell.SpellCosts
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostOffer
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostEnumeration
import com.wingedsheep.engine.mechanics.CastCharacteristics
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.TurnManager
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.targeting.ControllingOpponentTargets
import com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow
import com.wingedsheep.engine.legalactions.enumerators.*
import com.wingedsheep.engine.mechanics.SplitSecond
import com.wingedsheep.engine.mechanics.FlashTypeGrants
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.forcedPlayFor
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId

/**
 * Coordinator that enumerates all legal actions for a player.
 *
 * This is the engine-level equivalent of the game-server's LegalActionsCalculator.
 * It delegates to specialized ActionEnumerators for each action category, mirrors
 * the ActionProcessor/ActionHandlerRegistry pattern for enumeration.
 */
class LegalActionEnumerator(
    private val cardRegistry: CardRegistry,
    private val manaSolver: ManaSolver,
    private val costCalculator: CostCalculator,
    private val predicateEvaluator: PredicateEvaluator,
    private val conditionEvaluator: ConditionEvaluator,
    private val turnManager: TurnManager
) {
    private val combatEnumerator = CombatEnumerator()
    private val mulliganEnumerator = MulliganEnumerator()

    private val enumerators: List<ActionEnumerator> = listOf(
        PassPriorityEnumerator(),
        PlayerActionEnumerator(),
        PlayLandEnumerator(),
        MorphCastEnumerator(),
        CastSpellEnumerator(predicateEvaluator = predicateEvaluator),
        SneakCastEnumerator(),
        EmergeCastEnumerator(),
        AnnouncedCharacteristicsCastEnumerator(CharacteristicsAnnouncement.BESTOW),
        AnnouncedCharacteristicsCastEnumerator(CharacteristicsAnnouncement.MUTATE),
        AnnouncedCharacteristicsCastEnumerator(CharacteristicsAnnouncement.PROTOTYPE),
        WebSlingingCastEnumerator(),
        CyclingEnumerator(),
        PlotEnumerator(),
        ForetellEnumerator(),
        CompanionEnumerator(),
        IgnoreStaticEffectEnumerator(),
        StopDelayedTriggerEnumerator(),
        SuspendEnumerator(),
        CastFromZoneEnumerator(predicateEvaluator = predicateEvaluator),
        ManaAbilityEnumerator(predicateEvaluator = predicateEvaluator),
        TurnFaceUpEnumerator(predicateEvaluator = predicateEvaluator),
        UnlockRoomDoorEnumerator(),
        ActivatedAbilityEnumerator(predicateEvaluator = predicateEvaluator),
        CrewEnumerator(),
        SaddleEnumerator(),
        ZoneActivatedAbilityEnumerator(Zone.GRAVEYARD, predicateEvaluator = predicateEvaluator),
        ZoneActivatedAbilityEnumerator(Zone.HAND, predicateEvaluator = predicateEvaluator),
        ZoneActivatedAbilityEnumerator(Zone.COMMAND, predicateEvaluator = predicateEvaluator),
        ZoneActivatedAbilityEnumerator(Zone.EXILE, predicateEvaluator = predicateEvaluator),
        ZoneActivatedAbilityEnumerator(Zone.STACK, predicateEvaluator = predicateEvaluator),
    )

    /**
     * Enumerate all legal actions for the given player in the given state.
     *
     * @param state The current game state
     * @param playerId The player to enumerate actions for
     * @param mode Controls what data is computed. [EnumerationMode.ACTIONS_ONLY] skips
     *   auto-tap preview computation for simulation/MCTS use.
     * @return All legal actions (including unaffordable ones marked with affordable=false)
     */
    fun enumerate(
        state: GameState,
        playerId: EntityId,
        mode: EnumerationMode = EnumerationMode.FULL
    ): List<LegalAction> {
        // The game is over (CR 104.1): the processor refuses every action.
        if (state.gameOver) return emptyList()
        if (state.continuationStack.any { it is com.wingedsheep.engine.core.FinishForcedPlayContinuation } &&
            state.pendingDecision != null && (state.pendingDecision !is com.wingedsheep.engine.core.PlayCardDecision ||
                state.pendingDecision?.playerId != playerId)) return emptyList()
        val context = EnumerationContext(
            state = state,
            playerId = playerId,
            cardRegistry = cardRegistry,
            manaSolver = manaSolver,
            costCalculator = costCalculator,
            predicateEvaluator = predicateEvaluator,
            conditionEvaluator = conditionEvaluator,
            turnManager = turnManager,
            mode = mode
        )

        // Before the first turn nobody has priority (CR 103.8): the opening-hand decisions are all
        // there is, and the processor refuses anything else until every hand is settled.
        if (com.wingedsheep.engine.handlers.MulliganHandler.openingHandsPending(state)) {
            return mulliganEnumerator.enumerate(context)
        }

        val forced = state.forcedPlayFor(playerId)
        // A resolving instruction can play its card during a combat declaration step.
        if (forced == null && combatEnumerator.isCombatDeclarationStep(context)) {
            return combatEnumerator.enumerate(context)
        }

        // Normal priority: enumerate all action categories
        val offers = (enumerators.flatMap { it.enumerate(context) } + optionalPaymentOffers(context)).filter { offer ->
            val cast = offer.action as? com.wingedsheep.engine.core.CastSpell
            if (cast != null && context.castPermissionUtils.blockedByResolvedCastRestriction(
                    state, cast, staticRestrictionPresent = context.perSpellCastRestrictionPresent)
            ) {
                return@filter false
            }
            // A half that can only be cast from a particular zone (aftermath, CR 702.127a) — the
            // same verdict the cast validator reaches through `reasonCannotCast`.
            if (cast != null && context.castPermissionUtils.castFaceZoneFailure(state, cast) != null) {
                return@filter false
            }
            forced == null || when (val action = offer.action) {
                is com.wingedsheep.engine.core.CastSpell -> action.cardId == forced.card.entityId
                is com.wingedsheep.engine.core.PlayLand -> action.cardId == forced.card.entityId
                else -> false
            }
        }
        // Split second (CR 702.61): while a spell with it is on the stack, withhold every spell and
        // non-mana activated ability — the same verdict ActionProcessor.validate reaches.
        val permitted = if (SplitSecond.isLocked(state, cardRegistry, conditionEvaluator)) {
            offers.filterNot { SplitSecond.forbids(it.action, it.isManaAbility) }
        } else {
            offers
        }.mapNotNull { leaveOpponentTargetsToOpponent(context, it) }
        return com.wingedsheep.engine.legalactions.enumerators.AdditionalManaForCountersOffer
            .annotate(context, flashChoices(context, permitted).flatMap { boundXAtSpellLimits(context, capXAtExactTargetCount(it)) }, predicateEvaluator = predicateEvaluator)
    }

    /** Preserve both timing choices if another effect also grants flash. */
    private fun flashChoices(context: EnumerationContext, offers: List<LegalAction>): List<LegalAction> {
        if (context.canPlaySorcerySpeed) return offers
        val state = context.state
        var expanded: MutableList<LegalAction>? = null
        for ((index, offer) in offers.withIndex()) {
            val cast = offer.action as? CastSpell
            val card = cast?.let { state.getEntity(it.cardId)?.get<CardComponent>() }
            val definition = card?.let { cardRegistry.getCard(it.cardDefinitionId) }
            val step = definition?.script?.flashSacrificeAtStep
            if (step == null || cast.castFaceDown || cast.faceIndex != null ||
                state.projectedState.hasLostAbilitiesInGraveyard(cast.cardId)) {
                expanded?.add(offer)
                continue
            }
            if (expanded == null) expanded = offers.subList(0, index).toMutableList()
            if (FlashTypeGrants.hasIndependentFlash(
                    state, cast.cardId, cast.playerId, definition, cardRegistry, predicateEvaluator, conditionEvaluator
                )) {
                expanded.add(offer.copy(action = cast.copy(useFlashSacrifice = false)))
            }
            expanded.add(offer.copy(
                action = cast.copy(useFlashSacrifice = true),
                description = "${offer.description} (sacrifice at next ${step.displayName.lowercase()})"
            ))
        }
        return expanded ?: offers
    }

    /**
     * A target "of an opponent's choice" (Evangelize) isn't the caster's to pick: the handler asks an
     * opponent once the spell is announced. Every casting rail lists it beside the caster's own
     * targets, which proves it has a legal object; take it back out of the offer here, or drop the
     * offer (null) when no opponent could make the choice.
     */
    private fun leaveOpponentTargetsToOpponent(context: EnumerationContext, offer: LegalAction): LegalAction? {
        val cast = offer.action as? com.wingedsheep.engine.core.CastSpell ?: return offer
        if (cast.castFaceDown || cast.chosenModes.isNotEmpty()) return offer
        val state = context.state
        val definition = state.getEntity(cast.cardId)
            ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: return offer
        // A disturb, modal back-face or "cast it transformed" cast targets what its back face says.
        val backFace = definition.backFace?.takeIf {
            cast.useAlternativeCost && (cast.alternativeCostType == com.wingedsheep.engine.core.AlternativeCostType.DISTURB ||
                cast.alternativeCostType == com.wingedsheep.engine.core.AlternativeCostType.MODAL_BACK_FACE) ||
                state.mayPlayPermissions.any {
                    it.castTransformed && it.controllerId == context.playerId && cast.cardId in it.cardIds
                }
        }
        val requirements = com.wingedsheep.engine.handlers.actions.spell.ownTargetRequirements(
            cast, com.wingedsheep.engine.mechanics.CastCharacteristics.definitionForCast(definition, cast) ?: definition, backFace
        )
        val theirs = requirements.indices.filter { ControllingOpponentTargets.isOpponentChosen(requirements[it]) }
        if (theirs.isEmpty()) return offer
        val theirInfos = context.targetUtils
            .buildSpellTargetInfos(state, context.playerId, theirs.map { requirements[it] }, cast.cardId)
        if (!context.targetUtils.allRequirementsSatisfied(theirInfos) || theirs.withIndex().any { (i, slot) ->
                ControllingOpponentTargets.nobodyCanChoose(state, requirements[slot], context.playerId, theirInfos[i].validTargets)
            }) return null
        // The spell's own requirements lead the list; aura, awaken and splice targets follow them.
        val own = offer.targetRequirements.orEmpty().filter { it.index !in theirs }
            .mapIndexed { i, info -> info.copy(index = i) }
        val first = own.firstOrNull()
        val picked = theirs.sumOf { requirements[it].count }
        return offer.copy(
            validTargets = first?.validTargets,
            requiresTargets = first != null,
            targetCount = first?.maxTargets ?: 1,
            minTargets = first?.minTargets ?: 1,
            targetDescription = first?.description,
            targetRequirements = own.surfacedRequirements(),
            // Priced per target: the client counts only the caster's picks, so key the prices by those.
            manaCostByTargetCount = offer.manaCostByTargetCount?.takeIf { first != null }
                ?.mapKeys { (count, _) -> count - picked }?.filterKeys { it >= 0 },
        )
    }

    /** Reuse every casting rail under an immutable declared-cost pricing context. */
    private fun optionalPaymentOffers(context: EnumerationContext): List<LegalAction> {
        val payments = costCalculator.optionalPayments(context.state, context.playerId)
        if (payments.isEmpty()) return emptyList()
        val groups = payments.groupBy { costCalculator.optionalModifier(context.state, it) }.values
        // Identical instances have identical outcomes; offer each count, not every permutation.
        var combinations = listOf(emptyList<com.wingedsheep.engine.core.CostModifierPayment>())
        for (group in groups) combinations = combinations.flatMap { selected ->
            (0..group.size).map { selected + group.take(it) }.filter { chosen ->
                context.state.canPayLife(context.playerId, chosen.sumOf {
                    costCalculator.optionalModifier(context.state, it)?.optionalLifePayment ?: 0
                }, LifePaymentPurpose.CAST_SPELL)
            }
        }
        return combinations.filter { it.isNotEmpty() }.flatMap { chosen ->
            val life = chosen.sumOf { costCalculator.optionalModifier(context.state, it)?.optionalLifePayment ?: 0 }
            val pricing = costCalculator.withOptionalPayments(chosen)
            val variant = EnumerationContext(context.state, context.playerId, cardRegistry,
                manaSolver.reservingLife(life), pricing, predicateEvaluator, conditionEvaluator, turnManager, context.mode)
            enumerators.asSequence().filter {
                it is CastSpellEnumerator || it is CastFromZoneEnumerator || it is SneakCastEnumerator ||
                    it is EmergeCastEnumerator || it is AnnouncedCharacteristicsCastEnumerator || it is WebSlingingCastEnumerator
            }.flatMap { it.enumerate(variant) }.mapNotNull { offer ->
                val action = offer.action as? com.wingedsheep.engine.core.CastSpell ?: return@mapNotNull null
                if (action.castFaceDown) return@mapNotNull null
                val component = context.state.getEntity(action.cardId)
                    ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>() ?: return@mapNotNull null
                val printed = cardRegistry.getCard(component.cardDefinitionId) ?: return@mapNotNull null
                val spell = pricing.optionalPaymentDefinition(context.state, action, printed)
                val zone = context.state.logicalZone(action.cardId)?.zoneType
                if (chosen.any { !pricing.optionalPaymentApplies(context.state, it, spell, context.playerId, zone,
                    declaredCostSlot = action.declaredCostSlot) }) return@mapNotNull null
                offer.copy(action = action.copy(optionalCostPayments = chosen), description = "${offer.description} — pay $life life")
            }.toList()
        }
    }

    /**
     * The spell's own X limits, read as X would be announced (CR 601.2b), applied in one pass over
     * every casting rail — hand, graveyard, exile permissions — so none offers an X the cast
     * validator then rejects:
     * - "X can't be greater than ..." ([com.wingedsheep.sdk.model.CardScript.xMaximum], Open the
     *   Way) caps [LegalAction.maxAffordableX].
     * - "Spend only black mana on X" ([com.wingedsheep.sdk.model.CardScript.xManaRestriction],
     *   Consume Spirit) caps it at the X those colors can pay.
     * - "X can't be 0" ([com.wingedsheep.sdk.model.CardScript.xMinimum], Mind Grind) floors
     *   [LegalAction.minX]; an offer whose affordable X is below the floor can't be cast, and a
     *   cast paying no X at all (without paying its mana cost, CR 107.3b: X must be 0) can't be
     *   cast either.
     * - "pay X life" beside an `{X}` mana cost ([CastCharacteristics.xAlsoPaidInLife], Bond of
     *   Agony) caps it at the life that is left for it.
     */
    private fun boundXAtSpellLimits(context: EnumerationContext, action: LegalAction): List<LegalAction> {
        val cast = action.action as? com.wingedsheep.engine.core.CastSpell ?: return listOf(action)
        val component = context.state.getEntity(cast.cardId)
            ?.get<com.wingedsheep.engine.state.components.identity.CardComponent>() ?: return listOf(action)
        val card = cardRegistry.getCard(component.cardDefinitionId) ?: return listOf(action)
        val script = card.script
        var bounded = action
        val maxX = bounded.maxAffordableX
        if (maxX != null) {
            val cap = context.legality.spellXMaximum(context.state, cast.playerId, cast.cardId, script)
            if (cap != null && cap < maxX) bounded = bounded.copy(maxAffordableX = cap)
        }
        if (bounded.hasXCost) bounded = capXAtRestrictedMana(context, bounded, cast, card)
        if (bounded.hasXCost) bounded = capXAtLife(context, bounded, cast, card)
        if (!bounded.hasXCost && cast.xValue == null) {
            context.legality.nonManaSpellX(context.state, cast, card)?.let { range ->
                bounded = bounded.copy(hasXCost = true, maxAffordableX = range.last)
            }
        }
        context.legality.definedSpellXValues(context.state, cast.playerId, cast.cardId, script)?.let { choices ->
            // A chosen opponent fixes X (CR 107.3c), including when the spell is free. Emit
            // a complete offer for each distinct value, not a slider admitting values in between. The
            // division (CR 601.2d) is priced here, where every casting rail passes with X settled.
            val division = com.wingedsheep.engine.handlers.effects.AnnouncedDivision.ofSpell(script.spellEffect)
            return choices.sorted().map { x ->
                val canPay = !bounded.hasXCost || x <= (bounded.maxAffordableX ?: 0)
                val canTarget = x == 0 || !bounded.xConstrainsTargetCount || !bounded.validTargets.isNullOrEmpty()
                bounded.copy(
                    action = cast.copy(xValue = x),
                    description = "${bounded.description} (X=$x)",
                    hasXCost = false,
                    minX = x,
                    maxAffordableX = x,
                    affordable = bounded.affordable && canPay && canTarget,
                    requiresTargets = bounded.requiresTargets && (x != 0 || !bounded.xConstrainsTargetCount)
                ).let { offer ->
                    if (division == null) offer else offer.copy(
                        requiresDamageDistribution = true,
                        totalDamageToDistribute = com.wingedsheep.engine.handlers.effects.AnnouncedDivision.total(
                            context.state, division,
                            com.wingedsheep.engine.handlers.EffectContext(
                                sourceId = cast.cardId, controllerId = cast.playerId, xValue = x
                            ),
                            predicateEvaluator.amounts, script.castTimeCaptures
                        ),
                        totalDamageByX = null,
                        minDamagePerTarget = com.wingedsheep.engine.handlers.effects.AnnouncedDivision.minPerTarget(division),
                        distributionUnit = com.wingedsheep.engine.handlers.effects.AnnouncedDivision.unit(division),
                        distributionTargetGroup = com.wingedsheep.engine.handlers.effects.AnnouncedDivision
                            .groupIndex(division, script.targetRequirements),
                    )
                }
            }
        }
        if (script.xMinimum > 0) {
            val minX = maxOf(bounded.minX, script.xMinimum)
            val reachable = bounded.hasXCost && (bounded.maxAffordableX ?: 0) >= minX
            bounded = bounded.copy(minX = minX, affordable = bounded.affordable && reachable)
        }
        return listOf(bounded)
    }

    /** [offer] with its X capped at what the mana allowed on X can pay, for "spend only [colors] on X". */
    private fun capXAtRestrictedMana(
        context: EnumerationContext, offer: LegalAction, cast: CastSpell, card: com.wingedsheep.sdk.model.CardDefinition,
    ): LegalAction {
        val maxX = offer.maxAffordableX ?: return offer
        val restriction = CastCharacteristics.xManaRestriction(context.state, card, cast)
        if (restriction.isEmpty()) return offer
        val cost = ManaCost.parse(offer.manaCostString.orEmpty())
        // Convoke, delve, improvise and harmonize pay generic mana without spending any, and what
        // the printed generic leaves over goes to X (`CastCostTotaller.paymentXValue`). A convoking
        // creature pays a pip of its color first, which frees that mana for X just the same.
        val convokers = offer.convokeCreatures.orEmpty()
        val afterConvoke = cost.reduceGeneric(cost.genericAmount).reduceByConvoke(convokers.map { it.colors })
        val convokedPips = cost.cmc - cost.genericAmount - afterConvoke.cmc
        val generic = convokers.size - convokedPips + offer.delveCards.orEmpty().size +
            offer.tapForGenericPermanents.orEmpty().size + (offer.harmonizeCreatures.orEmpty().maxOfOrNull { it.power } ?: 0)
        return offer.copy(xManaColors = restriction, maxAffordableX = context.manaSolver.maxXUnderRestriction(
            context.state, cast.playerId, afterConvoke, maxX, restriction, context.paymentFor(cast.cardId),
            context.availableManaSources, otherPayment = (generic - cost.genericAmount).coerceAtLeast(0),
        ))
    }

    /** [offer] with its X capped at what the caster can pay in both mana and life, when the X is owed in both. */
    private fun capXAtLife(
        context: EnumerationContext, offer: LegalAction, cast: com.wingedsheep.engine.core.CastSpell, card: com.wingedsheep.sdk.model.CardDefinition,
    ): LegalAction {
        val cost = CastCharacteristics.xAlsoPaidInLife(card, cast) ?: return offer
        val others = SpellCostOffer()
        SpellCosts.enumerateAll(
            SpellCostEnumeration(context, cast.cardId), context.additionalCosts.owedAdditionalCosts(context.state, cast, card), others,
        )
        val maxX = context.manaSolver.maxXAlsoPaidInLife(
            context.state, cast.playerId, offer.maxAffordableX ?: 0, ManaCost.parse(offer.manaCostString.orEmpty()),
            lifeOwed = others.lifeRequired, spellContext = context.paymentFor(cast.cardId),
        )
        val minX = maxOf(offer.minX, cost.minCount)
        return offer.copy(maxAffordableX = maxX, minX = minX, affordable = offer.affordable && maxX >= minX, xAlsoPaidInLife = true)
    }

    /**
     * "X target creatures" needs X distinct legal targets (CR 601.2c, 115.3), so an X larger than
     * the legal targets can't be cast: cap [LegalAction.maxAffordableX] at the smallest such
     * requirement's legal-target count (one per exclusive pool — "X target cards with different
     * mana values" offers one per value), and the client's X picker never offers an X the cast would
     * then be rejected for. The enumerated target list is permissive where an X-relative filter
     * narrows it later, so this is an upper bound — the validator still has the last word.
     */
    private fun capXAtExactTargetCount(action: LegalAction): LegalAction {
        val maxX = action.maxAffordableX ?: return action
        val requirementCaps = action.targetRequirements.orEmpty()
            .filter { it.xConstrainsCountExactly }
            .map { it.mostPicksUnderAnyPrefix() }
        val flatCap = if (action.xConstrainsTargetCountExactly) action.validTargets?.size else null
        val cap = (requirementCaps + listOfNotNull(flatCap)).minOrNull() ?: return action
        return if (cap < maxX) action.copy(maxAffordableX = cap) else action
    }

    /**
     * Enumerate only [playerId]'s mana abilities, ignoring priority.
     *
     * This is the CR 605.3a surface: while a rule or effect is asking a player for a mana payment
     * they hold no priority, but they may still activate mana abilities to produce the mana. See
     * [com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow].
     */
    fun enumerateManaAbilities(
        state: GameState,
        playerId: EntityId,
        mode: EnumerationMode = EnumerationMode.FULL
    ): List<LegalAction> {
        val context = EnumerationContext(
            state, playerId, cardRegistry, manaSolver, costCalculator,
            predicateEvaluator, conditionEvaluator, turnManager, mode,
        )
        return ManaAbilityEnumerator(predicateEvaluator = predicateEvaluator).enumerate(context) +
            ManaPaymentWindow.OFF_BATTLEFIELD_MANA_ZONES.flatMap {
                ZoneActivatedAbilityEnumerator(it, predicateEvaluator, manaOnly = true).enumerate(context)
            } +
            PlayerActionEnumerator(manaOnly = true).enumerate(context)
    }

    /**
     * Enumerate only the non-mana activated abilities of permanents (and emblems) [playerId] could
     * activate, ignoring who holds priority — the abilities anyone at the table can see.
     *
     * The surface the AI reads when it asks what an opponent's board can still do in a fight: no
     * spell from a hidden hand, no graveyard or hand ability, and none of the cost of enumerating
     * them. Timing is the enumerator's own (a sorcery-speed ability is offered only when the
     * player could play a sorcery), and so is affordability, so a caller reads
     * [LegalAction.affordable] exactly as it would from [enumerate].
     */
    fun enumeratePermanentAbilities(
        state: GameState,
        playerId: EntityId,
        mode: EnumerationMode = EnumerationMode.ACTIONS_ONLY
    ): List<LegalAction> {
        val context = EnumerationContext(
            state, playerId, cardRegistry, manaSolver, costCalculator,
            predicateEvaluator, conditionEvaluator, turnManager, mode,
        )
        return ActivatedAbilityEnumerator(predicateEvaluator = predicateEvaluator).enumerate(context)
    }

    companion object {
        /**
         * A standalone enumerator for a caller that holds only a [CardRegistry], backed by an engine
         * graph of its own. A caller that already has an [EngineServices] uses its
         * [EngineServices.legalActionEnumerator] instead, so the enumerator shares that engine's
         * turn manager and evaluators.
         */
        fun create(cardRegistry: CardRegistry): LegalActionEnumerator =
            EngineServices(cardRegistry).legalActionEnumerator
    }
}
