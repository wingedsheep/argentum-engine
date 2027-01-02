package com.wingedsheep.engine.view

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.actions.spell.altAllows
import com.wingedsheep.engine.legalactions.*
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.ManaSpendingRules
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.buildAbilityPaymentContext
import com.wingedsheep.engine.mechanics.mana.isSatisfiedBy
import com.wingedsheep.engine.mechanics.mana.spellPaymentContextFor
import com.wingedsheep.engine.mechanics.mana.spellSubtypesOf
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot

/**
 * Thin mapping layer from engine [LegalAction] to server [LegalActionInfo] DTO.
 *
 * Adds presentation-only data: mana source info for the pre-cast UI.
 */
class LegalActionEnricher(
    private val manaSolver: ManaSolver,
    private val cardRegistry: CardRegistry,
    private val costCalculator: CostCalculator = CostCalculator(cardRegistry, PredicateEvaluator(cardRegistry)),
) {
    fun enrich(actions: List<LegalAction>, state: GameState, playerId: EntityId): List<LegalActionInfo> {
        val manaSourceInfos = buildManaSourceInfos(state, playerId)
        val restrictedMana = state.getEntity(playerId)?.get<ManaPoolComponent>()?.restrictedMana ?: emptyList()
        val unownedColors = ManaSpendingRules.grants(state, playerId)
            .takeIf { grants -> grants.any { it.unownedOnly } }
            ?.let { ManaSpendingRules.colors(it, includeUnowned = true).paymentColorSymbols() }
        return actions.map { action ->
            val payment = if ((restrictedMana.isNotEmpty() || unownedColors != null) && shouldExposeManaSources(action))
                paymentContext(state, action) else null
            toLegalActionInfo(
                action,
                manaSourceInfos,
                manaPaymentColors = unownedColors?.takeIf { payment?.isUnownedPayment == true },
                eligibleRestrictedMana = if (payment == null || restrictedMana.isEmpty()) null else restrictedMana
                    .filter { it.restriction.isSatisfiedBy(payment) }
                    .map { ClientRestrictedManaEntry(it.color?.symbol?.toString(), it.restriction.description) },
                targetPriceCountedIds = targetPriceCountedIds(state, action),
                castsBackFace = action.castsTransformed || castsModalBack(state, action),
            )
        }
    }

    /**
     * Which objects count as matching targets in [LegalAction.manaCostByTargetCount]'s key, when a
     * per-target modifier counts only matching targets ("for each creature it targets" —
     * Battlefield Thaumaturge). Null for every other action, and for a table keyed by different
     * targets alone. Derived from the state like the table's own key
     * ([CostCalculator.targetPriceCountedIds]), so the two agree.
     */
    private fun targetPriceCountedIds(state: GameState, action: LegalAction): List<EntityId>? {
        if (action.manaCostByTargetCount == null) return null
        val cast = action.action as? CastSpell ?: return null
        val cardDef = state.getEntity(cast.cardId)?.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: return null
        return costCalculator.targetPriceCountedIds(state, cardDef, cast.playerId)
    }

    /**
     * Whether [action] casts a modal DFC's back face (CR 712.11b), from whatever zone. A permanent
     * back is cast by its own alternative cost; a spell back is the card's `faceIndex`. Both are
     * the picture on the other side of the card, unlike an Adventure's or a split card's face.
     */
    private fun castsModalBack(state: GameState, action: LegalAction): Boolean {
        val cast = action.action as? CastSpell ?: return false
        if (cast.useAlternativeCost && cast.alternativeCostType == AlternativeCostType.MODAL_BACK_FACE) return true
        if (cast.faceIndex == null) return false
        return state.getEntity(cast.cardId)?.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) }?.layout == CardLayout.MODAL_DFC
    }

    /** The cast or activation being paid for, shared by restricted mana and scoped color grants. */
    private fun paymentContext(state: GameState, action: LegalAction): SpellPaymentContext? =
        when (val gameAction = action.action) {
            // CR 708.2 — a face-down cast is a nameless 2/2 creature spell, so it never carries
            // the printed card's characteristics into the restriction check.
            is CastSpell -> if (gameAction.castFaceDown) {
                SpellPaymentContext.faceDownCast(
                    isFromHand = action.sourceZone == null || action.sourceZone == "HAND"
                )
            } else state.getEntity(gameAction.cardId)?.get<CardComponent>()?.let { card ->
                spellPaymentContextFor(card, caster = gameAction.playerId, subtypes = spellSubtypesOf(state, gameAction.playerId, card),
                    colors = state.projectedState.colorSetOf(gameAction.cardId),
                    isKicked = gameAction.declaredCostSlot == ChoiceSlot.KICKED || gameAction.stickerKicks > 0,
                    spellCard = state.objectRef(gameAction.cardId),
                    isOwnCommander = state.getEntity(gameAction.cardId)
                        ?.get<com.wingedsheep.engine.state.components.identity.CommanderComponent>()?.ownerId == gameAction.playerId,
                    hasGrantedAbility = {
                        cardRegistry.getCard(card.cardDefinitionId)?.let {
                            com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver(cardRegistry)
                                .findGrant(state, gameAction.playerId, it, null, gameAction.cardId)
                        } != null
                    },
                    isFromExile = action.sourceZone == "EXILE",
                    // Null sourceZone means the standard hand cast.
                    isFromHand = action.sourceZone == null || action.sourceZone == "HAND",
                    isFromGraveyard = gameAction.cardId in state.getZone(
                        com.wingedsheep.engine.state.ZoneKey(gameAction.playerId, com.wingedsheep.sdk.core.Zone.GRAVEYARD)
                    ),
                    isFromAnyGraveyard = state.turnOrder.any {
                        gameAction.cardId in state.getZone(
                            com.wingedsheep.engine.state.ZoneKey(it, com.wingedsheep.sdk.core.Zone.GRAVEYARD)
                        )
                    },
                    isDisturbCast = gameAction.useAlternativeCost &&
                        gameAction.altAllows(com.wingedsheep.engine.core.AlternativeCostType.DISTURB),
                    isFlashbackCast = gameAction.useAlternativeCost &&
                        gameAction.altAllows(com.wingedsheep.engine.core.AlternativeCostType.FLASHBACK),
                )
            }
            is ActivateAbility -> state.getEntity(gameAction.sourceId)?.get<CardComponent>()?.let { card ->
                // Best-effort ability lookup: this is a presentation-only hint about which
                // restricted mana the client may show as spendable. An ability granted at runtime
                // isn't on the printed script, so the lookup can miss and the equip fact reads
                // false — the client then under-reports spendable mana rather than over-reporting
                // it, and the server's own payment check (which always has the ability) decides.
                val ability = com.wingedsheep.engine.state.components.identity.ownActivatedAbilities(state, gameAction.sourceId, card, cardRegistry.getCard(card.cardDefinitionId), classLevel = null)
                    .find { it.id == gameAction.abilityId }
                buildAbilityPaymentContext(card, state.projectedState, gameAction.sourceId, ability, gameAction.playerId)
            }
            else -> null
        }

    private fun toLegalActionInfo(
        action: LegalAction,
        manaSourceInfos: List<ManaSourceInfo>?,
        eligibleRestrictedMana: List<ClientRestrictedManaEntry>?,
        castsBackFace: Boolean,
        manaPaymentColors: Map<String, List<String>>?,
        targetPriceCountedIds: List<EntityId>? = null,
    ): LegalActionInfo {
        return LegalActionInfo(
            actionType = action.actionType,
            description = action.description,
            action = action.action,
            isAffordable = action.affordable,
            validTargets = action.validTargets,
            requiresTargets = action.requiresTargets,
            targetCount = action.targetCount,
            minTargets = action.minTargets,
            targetDescription = action.targetDescription,
            targetRequirements = action.targetRequirements?.map { it.toDto() },
            xConstrainsTargetManaValue = action.xConstrainsTargetManaValue,
            xConstrainsTargetManaValueExactly = action.xConstrainsTargetManaValueExactly,
            xConstrainsTargetPower = action.xConstrainsTargetPower,
            xConstrainsTargetPowerAtMost = action.xConstrainsTargetPowerAtMost,
            xConstrainsTargetCount = action.xConstrainsTargetCount,
            xConstrainsTargetCountExactly = action.xConstrainsTargetCountExactly,
            validAttackers = action.validAttackers,
            mandatoryAttackers = action.mandatoryAttackers,
            loneAttackers = action.loneAttackers,
            validAttackTargets = action.validAttackTargets,
            attackTargetsByAttacker = action.attackTargetsByAttacker,
            validBlockers = action.validBlockers,
            proposedBlockerAssignments = action.proposedBlockerAssignments,
            blockableAttackers = action.blockableAttackers,
            blockerMaxBlockCounts = action.blockerMaxBlockCounts,
            mandatoryBlockerAssignments = action.mandatoryBlockerAssignments,
            hasXCost = action.hasXCost,
            maxAffordableX = action.maxAffordableX,
            xAlsoPaidInLife = action.xAlsoPaidInLife,
            xManaColors = action.xManaColors.takeIf { it.isNotEmpty() }?.sorted()?.map { it.symbol.toString() },
            maxAdditionalManaForCounters = action.maxAdditionalManaForCounters,
            minX = action.minX,
            isManaAbility = action.isManaAbility,
            requiresManaColorChoice = action.requiresManaColorChoice,
            availableManaColors = action.availableManaColors?.map { it.name },
            additionalCostInfo = action.additionalCostInfo?.toDto(),
            hasConvoke = action.hasConvoke,
            validConvokeCreatures = action.convokeCreatures?.map { it.toDto() },
            hasTapForGeneric = action.hasTapForGeneric,
            validTapForGenericPermanents = action.tapForGenericPermanents?.map { it.toDto() },
            tapForGenericAmount = action.tapForGenericAmount,
            tapForGenericLabel = action.tapForGenericLabel,
            hasDelve = action.hasDelve,
            validDelveCards = action.delveCards?.map { it.toDto() },
            minDelveNeeded = action.minDelveNeeded,
            hasHarmonize = action.hasHarmonize,
            validHarmonizeCreatures = action.harmonizeCreatures?.map { it.toDto() },
            manaCostString = action.manaCostString,
            manaCostByTargetCount = action.manaCostByTargetCount,
            targetPriceCountedIds = targetPriceCountedIds,
            minimumManaCostString = minimumManaCostString(action),
            requiresDamageDistribution = action.requiresDamageDistribution,
            totalDamageToDistribute = action.totalDamageToDistribute,
            totalDamageByX = action.totalDamageByX,
            minDamagePerTarget = action.minDamagePerTarget,
            distributionUnit = action.distributionUnit,
            distributionTargetGroup = action.distributionTargetGroup,
            autoTapPreview = action.autoTapPreview,
            availableManaSources = if (shouldExposeManaSources(action)) manaSourceInfos else null,
            eligibleRestrictedMana = eligibleRestrictedMana,
            manaPaymentColors = manaPaymentColors,
            sourceZone = action.sourceZone,
            castsTransformed = castsBackFace,
            tapForPower = action.tapForPower,
            tapForPowerRequired = action.tapForPowerRequired,
            tapForPowerCreatures = action.tapForPowerCreatures?.map { it.toDto() },
            maxRepeatableActivations = action.maxRepeatableActivations,
            modalEnumeration = action.modalEnumeration?.toDto(),
            holdPriority = action.holdPriority,
            inertReason = action.inertReason,
            onlyThisStep = action.onlyThisStep
        )
    }

    /**
     * The floor of [action]'s mana cost once every alternative payment it already carries is spent
     * to the maximum — see [LegalActionInfo.minimumManaCostString] for what the client does with it.
     * Null when the action offers none of those keywords, or when none of them can move this
     * particular cost (an all-colored cost with no convoke creature of a matching color, say).
     *
     * Derived here rather than at each of the dozen `LegalAction(...)` emission sites because it is a
     * pure function of fields the action already carries: every enumerator that offers one of these
     * keywords — cast from hand, cast from graveyard, the modal per-mode variants — gets it for free,
     * and there is no second copy of the arithmetic to drift.
     */
    private fun minimumManaCostString(action: LegalAction): String? {
        val printed = action.manaCostString?.let { ManaCost.parse(it) } ?: return null
        var floor = printed

        // Convoke (CR 702.51a): each untapped creature pays either one generic mana or one pip of a
        // color that creature is. `reduceByConvoke` is the rule; the colors decide how far it goes.
        action.convokeCreatures?.takeIf { it.isNotEmpty() }?.let { creatures ->
            floor = floor.reduceByConvoke(creatures.map { it.colors })
        }
        // Delve (CR 702.66a): each card exiled from the graveyard pays one generic mana.
        action.delveCards?.takeIf { it.isNotEmpty() }?.let { cards ->
            floor = floor.reduceGeneric(cards.size)
        }
        // Tap-for-generic (improvise CR 702.126a, waterbend): each tapped permanent pays {1} of the
        // generic, capped at `tapForGenericAmount` where one applies (waterbend {N}). A null cap is
        // improvise or the "waterbend {X}" shape, whose bound is just the generic in the cost —
        // every tappable permanent counts toward the floor there.
        action.tapForGenericPermanents?.takeIf { it.isNotEmpty() }?.let { permanents ->
            floor = floor.reduceGeneric(action.tapForGenericAmount?.coerceAtMost(permanents.size) ?: permanents.size)
        }
        // Harmonize: at most one creature may be tapped, so the floor comes from the best power on
        // offer, not from their sum.
        action.harmonizeCreatures?.takeIf { it.isNotEmpty() }?.let { creatures ->
            floor = floor.reduceGeneric(creatures.maxOf { it.power }.coerceAtLeast(0))
        }

        // The reductions don't preserve symbol order, so an unchanged cost can still compare unequal
        // — mana value is what says whether anything actually moved. A cost reduced away entirely
        // renders as "{0}" rather than the empty string the symbol list would produce.
        if (floor.cmc >= printed.cmc) return null
        return floor.toString().ifEmpty { "{0}" }
    }

    /**
     * A Phyrexian cost always exposes its sources: the server's [LegalAction.autoTapPreview] solves
     * the cost with mana only, so `{4}{G/P}` off four Plains has no preview even though it's
     * affordable with 2 life — and without sources the client's picker can't tap the Plains for
     * the {4} once the player chooses to pay the pip with life (CR 107.4f).
     */
    private fun shouldExposeManaSources(action: LegalAction): Boolean =
        action.autoTapPreview != null ||
            (action.hasXCost && action.manaCostString != null) ||
            action.hasConvoke ||
            action.hasTapForGeneric ||
            action.hasDelve ||
            action.hasHarmonize ||
            hasPhyrexianPip(action.manaCostString)

    private fun hasPhyrexianPip(manaCostString: String?): Boolean =
        manaCostString != null && manaCostString.contains("/P}") &&
            ManaCost.parse(manaCostString).phyrexianSymbols.isNotEmpty()

    private fun ModalLegalEnumeration.toDto() = ModalLegalEnumerationInfo(
        chooseCount = chooseCount,
        minChooseCount = minChooseCount,
        allowRepeat = allowRepeat,
        additionalManaCostPerExtraMode = additionalManaCostPerExtraMode,
        additionalCostPerExtraMode = additionalCostPerExtraMode?.toDto(),
        modes = modes.map { it.toDto() },
        unavailableIndices = unavailableIndices
    )

    private fun ModalEnumerationMode.toDto() = ModalEnumerationModeInfo(
        index = index,
        description = description,
        available = available,
        additionalManaCost = additionalManaCost,
        additionalCostInfo = additionalCostInfo?.toDto(),
        targetRequirements = targetRequirements.map { it.toDto() }
    )

    private fun buildManaSourceInfos(state: GameState, playerId: EntityId): List<ManaSourceInfo>? {
        // Sacrifice-requiring sources (e.g. Treasure tokens) are excluded from the
        // spell-cast pre-cast picker because the cast/payment pipeline doesn't yet
        // sacrifice on selection. They remain selectable in resolution-time mana
        // menus (ward, may-pay), which do sacrifice — see ManaPaymentContinuationResumer.
        val sources = manaSolver.findAvailableManaSources(state, playerId)
            .filter { !it.requiresSacrifice }
        if (sources.isEmpty()) return null
        return sources.map { source ->
            val card = state.getEntity(source.entityId)?.get<CardComponent>()
            // The entity's own imageUri carries the printing the player actually put in their deck
            // (stamped by CardEntityFactory); the definition lookup is only a fallback for entities
            // with no image stamped. Deriving it from the definition alone would show the original
            // printing's art for a reprint, so the mana picker wouldn't match the battlefield.
            val imageUri = card?.imageUri
                ?: card?.let { cardRegistry.getCard(it.cardDefinitionId)?.metadata?.imageUri }
            ManaSourceInfo(
                entityId = source.entityId,
                name = source.name,
                imageUri = imageUri,
                producesColors = source.producesColors.map { it.symbol.toString() },
                producesColorless = source.producesColorless,
                manaAmount = source.manaAmount,
                bonusMana = source.totalBonusMana
            )
        }
    }

    // Extension functions for DTO conversion

    private fun TargetInfo.toDto() = LegalActionTargetInfo(
        index = index,
        description = description,
        minTargets = minTargets,
        maxTargets = maxTargets,
        validTargets = validTargets,
        validTargetsByPrefix = validTargetsByPrefix,
        selectionGroups = selectionGroups,
        exclusiveGroups = exclusiveGroups,
        distinctCategories = distinctCategories,
        requiredTargets = requiredTargets,
        targetZone = targetZone,
        xConstrainsManaValue = xConstrainsManaValue,
        xConstrainsManaValueExactly = xConstrainsManaValueExactly,
        xConstrainsPower = xConstrainsPower,
        xConstrainsPowerAtMost = xConstrainsPowerAtMost,
        xConstrainsCount = xConstrainsCount,
        xConstrainsCountExactly = xConstrainsCountExactly,
        mustDifferFromEarlier = mustDifferFromEarlier
    )

    private fun AdditionalCostData.toDto(): AdditionalCostInfo = AdditionalCostInfo(
        description = description,
        costType = costType,
        validSacrificeTargets = validSacrificeTargets,
        sacrificeCount = sacrificeCount,
        sacrificeMinPowerIsX = sacrificeMinPowerIsX,
        countIsX = countIsX,
        costAfterSacrifice = costAfterSacrifice,
        validTapTargets = validTapTargets,
        tapCount = tapCount,
        tapBatchMaxActivations = tapBatchMaxActivations,
        validDiscardTargets = validDiscardTargets,
        discardCount = discardCount,
        discardMaxCount = discardMaxCount,
        discardSelectionGroups = discardSelectionGroups,
        discardDistinctNames = discardDistinctNames,
        validBounceTargets = validBounceTargets,
        bounceCount = bounceCount,
        validExileTargets = validExileTargets,
        exileMinCount = exileMinCount,
        exileMaxCount = exileMaxCount,
        exileMinTotalWeight = exileMinTotalWeight,
        exileCardWeights = exileCardWeights,
        exileWeightUnit = exileWeightUnit,
        exileCardTypes = exileCardTypes,
        exileWeightPerTarget = exileWeightPerTarget,
        validBeholdTargets = validBeholdTargets,
        beholdCount = beholdCount,
        validRevealTargets = validRevealTargets,
        revealCount = revealCount,
        counterRemovalCreatures = counterRemovalCreatures.map { it.toDto() },
        validBlightTargets = validBlightTargets,
        validCounterPlacementTargets = validCounterPlacementTargets,
        blightAmount = blightAmount,
        blightVariableMaxX = blightVariableMaxX,
        payXLifeMaxX = payXLifeMaxX,
        distributedCounterRemovalTotal = distributedCounterRemovalTotal,
        counterRemovalSingleObject = counterRemovalSingleObject,
        validCraftMaterials = validCraftMaterials,
        craftMinCount = craftMinCount,
        craftMaxCount = craftMaxCount,
        tapForPowerCreatures = tapForPowerCreatures.map { it.toDto() },
        tapForPowerRequired = tapForPowerRequired,
        alsoRequired = alsoRequired.map { it.toDto() }
    )

    private fun ConvokeCreatureData.toDto() = ConvokeCreatureInfo(
        entityId = entityId,
        name = name,
        colors = colors
    )

    private fun TapForGenericPermanentData.toDto() = TapForGenericPermanentInfo(
        entityId = entityId,
        name = name,
        isCreature = isCreature
    )

    private fun DelveCardData.toDto() = DelveCardInfo(
        entityId = entityId,
        name = name,
        imageUri = imageUri
    )

    private fun HarmonizeCreatureData.toDto() = HarmonizeCreatureInfo(
        entityId = entityId,
        name = name,
        power = power
    )

    private fun TapForPowerCreatureData.toDto() = TapForPowerCreatureInfo(
        entityId = entityId,
        name = name,
        power = power,
        canAttack = canAttack
    )

    private fun CounterRemovalCreatureData.toDto() = CounterRemovalCreatureInfo(
        entityId = entityId,
        name = name,
        availableCounters = availableCounters,
        availableCountersByType = availableCountersByType,
        imageUri = imageUri
    )
}
