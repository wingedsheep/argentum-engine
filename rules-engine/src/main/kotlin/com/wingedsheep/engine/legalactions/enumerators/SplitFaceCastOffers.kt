package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.mechanics.cost.ManaSymbolCosts
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.legalactions.surfacedRequirements
import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.engine.mechanics.cost.spell.SpellCostEnumeration
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardFace
import com.wingedsheep.sdk.model.EntityId

/**
 * The cast offer for one half of a split-layout card (CR 709.3 — only the chosen half goes on the
 * stack and is evaluated for legality). Shared by the hand enumerator ([CastSpellEnumerator]) and
 * the graveyard's aftermath offer ([CastFromZoneEnumerator]), which differ only in where the card
 * is and so in the [sourceZone] label the client groups the offer under.
 *
 * Each face has its own mana cost, type line (so timing is per-face), and — crucially — its own
 * `targetRequirements`. Reading the face's targets here is what makes targeted split halves
 * (Pain // Suffering, Stand // Deliver, Wax // Wane) actually offer their targets to the client;
 * without it the cast surfaces with no valid targets even though the validation layer
 * (`CastSpellHandler`) reads from the face script and expects them.
 *
 * The half's own printed additional costs (Finish's "sacrifice a creature") gate the offer and ride
 * on it as its picker — only the chosen half is evaluated (CR 709.3), so the other half's costs
 * never apply. A fused cast carries both halves' costs on its combined script.
 *
 * Modal effects, alternative costs, kicker, and convoke on a split half are not yet wired up —
 * cards that need them can extend this later.
 */
internal object SplitFaceCastOffers {

    fun offer(
        context: EnumerationContext,
        cardId: EntityId,
        cardDef: CardDefinition,
        faceIndex: Int?,
        face: CardFace,
        result: MutableList<LegalAction>,
        sourceZone: String? = null,
        descriptionSuffix: String = "",
        castFused: Boolean = false,
        useWithoutPayingManaCost: Boolean = false,
    ) {
        val state = context.state
        val playerId = context.playerId
        val description = "Cast ${face.name}$descriptionSuffix"

        // Per-face timing: only the chosen half is judged (CR 709.3a).
        val faceDef = context.costCalculator.faceCharacteristics(cardDef, face)
        if (!context.castTimingAllows(cardId, faceDef)) return

        // The half's own additional costs: an unpayable one makes the half uncastable.
        val faceCosts = face.script.additionalCosts + ManaSymbolCosts.spell(state, faceDef.manaCost)
        val (costsPayable, costInfo) = if (faceCosts.isEmpty()) true to null
            else additionalCostPresentation(SpellCostEnumeration(context, cardId), faceCosts)
        if (!costsPayable) return

        val cachedSources = context.availableManaSources
        val free = useWithoutPayingManaCost || state.getEntity(cardId)?.has<com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent>() == true
        // A paid half is priced by its own target count; a free cast pays no mana cost to price.
        val pricing = if (free) null else context.costCalculator.priceByTargets(
            state, faceDef, playerId, cardId, withTable = !context.skipAutoTapPreview,
            fromZone = if (sourceZone == "GRAVEYARD") com.wingedsheep.sdk.core.Zone.GRAVEYARD else null, card = cardDef,
        )
        val effectiveCost = pricing?.min ?: context.costCalculator.calculateFreeCastCost(state,
            faceDef, playerId, fromZone = com.wingedsheep.sdk.core.Zone.HAND, card = cardDef, spellId = cardId)
        val costByTargetCount = pricing?.byCountStrings()
        val proposed = CastSpell(playerId, cardId, faceIndex = faceIndex, castFused = castFused, useWithoutPayingManaCost = useWithoutPayingManaCost)
        // Relaxed for payment only: the offer keeps showing the printed cost.
        val payableCost = if (free) effectiveCost else
            context.castPermissionUtils.relaxSpellCostColorsIfAny(state, playerId, cardId, effectiveCost, proposed)
        val payment = context.paymentForFace(cardId, faceDef)
        if (!context.canPayForSpell(state, effectiveCost, payment) &&
            (payableCost == effectiveCost || !context.canPayForSpell(state, payableCost, payment))) return

        val autoTapPreview = if (context.skipAutoTapPreview) null else {
            context.manaSolver
                .solve(state, playerId, payableCost, spellContext = payment, precomputedSources = cachedSources)
                ?.sources?.map { it.entityId }
        }
        val manaCostString = effectiveCost.toString()
        val hasXCost = effectiveCost.hasX
        val maxAffordableX = if (hasXCost) {
            val available = context.manaSolver.getAvailableManaCount(state, playerId, precomputedSources = cachedSources)
            context.costCalculator.maxAffordableX(
                state, faceDef, playerId, cardId, payable = available - context.manaSolver.leastManaOwed(state, playerId, effectiveCost), xCount = effectiveCost.xCount,
                fromZone = if (sourceZone == "GRAVEYARD") com.wingedsheep.sdk.core.Zone.GRAVEYARD else null,
            )
        } else null


        val targetReqs = face.script.targetRequirements
        if (targetReqs.isEmpty()) {
            result.add(
                LegalAction(
                    actionType = "CastSpell",
                    description = description,
                    action = proposed,
                    manaCostString = manaCostString,
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview,
                    hasXCost = hasXCost,
                    maxAffordableX = maxAffordableX,
                    sourceZone = sourceZone,
                    additionalCostInfo = costInfo,
                )
            )
            return
        }

        val targetInfos = context.targetUtils.buildSpellTargetInfos(state, playerId, targetReqs, cardId)
        if (!context.targetUtils.allRequirementsSatisfied(targetInfos)) return
        val firstReq = targetReqs.first()
        val firstInfo = targetInfos.first()

        // Auto-select a sole legal player target (e.g. "target player" in a 2-player game where
        // only one player is legal), matching the normal cast path's UX.
        val canAutoSelect = targetReqs.size == 1 &&
            TargetEnumerationUtils.shouldAutoSelectPlayerTarget(firstReq, firstInfo.validTargets)
        if (canAutoSelect) {
            val autoTarget = ChosenTarget.Player(firstInfo.validTargets.first())
            result.add(
                LegalAction(
                    actionType = "CastSpell",
                    description = description,
                    action = proposed.copy(targets = listOf(autoTarget)),
                    manaCostString = manaCostString,
                    manaCostByTargetCount = costByTargetCount,
                    autoTapPreview = autoTapPreview,
                    hasXCost = hasXCost,
                    maxAffordableX = maxAffordableX,
                    sourceZone = sourceZone,
                    additionalCostInfo = costInfo,
                )
            )
            return
        }

        // The chosen half alone announces its division alongside its targets (CR 709.3a, 601.2d).
        val division = AnnouncedDivision.ofSpell(face.script.spellEffect)
        val total = division?.let {
            AnnouncedDivision.total(
                state, it, EffectContext(sourceId = cardId, controllerId = playerId),
                context.predicateEvaluator.amounts, face.script.castTimeCaptures
            )
        }
        val announced = division?.takeIf {
            AnnouncedDivision.mustBeAnnouncedAtCast(it) || (!face.manaCost.hasX && (total ?: 0) > 0)
        }
        result.add(
            LegalAction(
                actionType = "CastSpell",
                description = description,
                action = proposed,
                validTargets = firstInfo.validTargets,
                requiresDamageDistribution = announced != null,
                totalDamageToDistribute = total,
                minDamagePerTarget = announced?.let(AnnouncedDivision::minPerTarget),
                distributionUnit = announced?.let(AnnouncedDivision::unit),
                distributionTargetGroup = announced?.let { AnnouncedDivision.groupIndex(it, targetReqs) },
                requiresTargets = true,
                targetCount = firstInfo.maxTargets,
                minTargets = firstInfo.minTargets,
                targetDescription = firstReq.description,
                targetRequirements = targetInfos.surfacedRequirements(),
                manaCostString = manaCostString,
                manaCostByTargetCount = costByTargetCount,
                autoTapPreview = autoTapPreview,
                hasXCost = hasXCost,
                maxAffordableX = maxAffordableX,
                sourceZone = sourceZone,
                additionalCostInfo = costInfo,
            )
        )
    }
}
