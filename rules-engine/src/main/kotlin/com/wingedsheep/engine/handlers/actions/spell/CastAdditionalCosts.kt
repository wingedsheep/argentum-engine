package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.mechanics.cost.ManaSymbolCosts
import com.wingedsheep.engine.mechanics.cost.spell.SpellCosts
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.engine.mechanics.BeamMeUp
import com.wingedsheep.engine.mechanics.SpliceCasts
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.EscalateCosts
import com.wingedsheep.engine.mechanics.WarpGrants
import com.wingedsheep.engine.mechanics.EscapeCasts
import com.wingedsheep.engine.mechanics.FaceDownSpell
import com.wingedsheep.engine.mechanics.FlashbackGrants
import com.wingedsheep.engine.mechanics.MadnessGrants
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.MadnessComponent
import com.wingedsheep.engine.state.components.identity.PlayWithAdditionalCostComponent
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.ModalEffect

/** The same additional-cost terms for announcement, payment, and legal-action presentation. */
class CastAdditionalCosts(
    private val cardRegistry: CardRegistry,
    private val costCalculator: CostCalculator,
    private val zoneResolver: CastZoneResolver,
    private val predicateEvaluator: PredicateEvaluator,
) {
    /**
     * The additional costs a modal spell owes for the modes it chose: per-mode overrides where the
     * chosen modes declare them (their costs combine), card-level costs otherwise, plus the
     * non-mana escalate cost when the card has one ([EscalateCosts.additionalCostFor]).
     */
    fun additionalCostsForModes(cardDef: CardDefinition, action: CastSpell): List<AdditionalCost> {
        if (action.chosenModes.isEmpty()) return cardDef.script.additionalCosts
        val modalEffect = cardDef.script.spellEffect as? ModalEffect ?: return cardDef.script.additionalCosts

        val perModeOverrides = action.chosenModes.mapNotNull { modeIndex ->
            modalEffect.modes.getOrNull(modeIndex)?.additionalCosts
        }
        val base = if (perModeOverrides.isEmpty()) cardDef.script.additionalCosts else perModeOverrides.flatten()
        val escalate = EscalateCosts.additionalCostFor(modalEffect, action.chosenModes.size)
        return if (escalate == null) base else base + escalate
    }

    /**
     * The non-mana half of the optional cost the caster *declared* (kicker, bargain, teamwork —
     * `action.declaredCostSlot`). Kept apart from the card's printed additional costs because only
     * it carries the declared mechanic's identity, which is what names a tap's cause
     * ([com.wingedsheep.sdk.scripting.TapReason.forChoiceSlot]).
     */
    fun declaredSlotCost(state: GameState, action: CastSpell, cardDef: CardDefinition?): AdditionalCost? =
        optionalCostsAdditionalPaid(
            declaredOptionalCosts(
                action,
                com.wingedsheep.engine.mechanics.OffspringGrants.effectiveOptionalCosts(
                    state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator, action.faceIndex
                )
            ),
            action.declaredCostTimes, action.declaredSecondCostTimes, action.additionalCostPayment?.replicatePayments.orEmpty()
        )

    /**
     * Every additional cost this cast owes: the card's (or its chosen modes'), the declared optional
     * cost's non-mana half, the chosen alternative cost's bundled costs, and the costs a cast
     * permission attaches.
     */
    fun owedAdditionalCosts(state: GameState, action: CastSpell, cardDef: CardDefinition?): List<AdditionalCost> {
        val face = action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it) } ?: return collectOwedCosts(state, action, cardDef)
        // "Pay life equal to its mana value" reads the face being cast, which the card in hand can't tell.
        return collectOwedCosts(state, action, cardDef).map {
            if (it is AdditionalCost.PayLifeEqualToManaValueOfSpell) com.wingedsheep.sdk.dsl.Costs.additional.PayLife(face.manaCost.cmc) else it
        }
    }

    private fun collectOwedCosts(announced: GameState, action: CastSpell, cardDef: CardDefinition?): List<AdditionalCost> = buildList {
        val state = FaceDownSpell.asCast(announced, action)
        for (payment in action.optionalCostPayments) {
            costCalculator.optionalModifier(state, payment)?.optionalLifePayment?.let {
                add(com.wingedsheep.sdk.dsl.Costs.additional.PayLife(it))
            }
        }
        // A face cast owes the announced face's printed additional costs, not the primary's —
        // Allure of Power's sacrifice, never My Precious's (CR 715.3a / 720.3a).
        val faceDefinition = action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it) }
            ?.let { face -> cardDef?.let { costCalculator.faceCharacteristics(it, face) } }
        val costDefinition = faceDefinition ?: cardDef
        // Cast face down it has no text, so nothing printed on the card is owed (CR 708.2a).
        if (costDefinition != null && !action.castFaceDown) {
            // A madness cast uses the fixed exile permission. Charge its life component with
            // the other casting costs, only while that particular permission is being used.
            val madnessLife = state.getEntity(action.cardId)?.get<MadnessComponent>()?.payLife ?: 0
            if (madnessLife > 0 && !action.useAlternativeCost && MadnessGrants.castPaysMadnessCost(state, action.cardId)) {
                add(Costs.additional.PayLife(madnessLife))
            }
            addAll(SpellCosts.resolveCounts(additionalCostsForModes(costDefinition, action), state, action.playerId, predicateEvaluator))
            for (id in action.splicedCardIds) {
                SpliceCasts.spliceOf(state, id, cardRegistry)?.additionalCost?.let { add(it) }
            }
            addAll(ManaSymbolCosts.spell(state, costDefinition.manaCost))
        }
        val slotDefinition = if (action.alternativeCostType == AlternativeCostType.ESCAPE) costDefinition else cardDef
        declaredSlotCost(state, action, slotDefinition)?.let { add(it) }
        if (action.useAlternativeCost && cardDef != null) {
            // Each bundled additional cost is gated by the chosen alternative-cost type so a
            // collision (e.g. granted warp on a card also being evoked) doesn't drag in the
            // unchosen cost's bundled additional cost.
            if (action.alternativeCostType == AlternativeCostType.BESTOW) {
                cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Bestow>().firstOrNull()
                    ?.additionalCost?.let { add(it) }
            }
            val selfAltCost = cardDef.script.selfAlternativeCost
            if (selfAltCost != null && action.altAllows(AlternativeCostType.SELF_ALTERNATIVE)) addAll(selfAltCost.additionalCosts)
            // Evoke's non-mana half ("Evoke—Exile a green card from your hand", Endurance).
            if (action.altAllows(AlternativeCostType.EVOKE)) {
                cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Evoke>().firstOrNull()
                    ?.additionalCost?.let { add(it) }
            }
            // A battlefield-granted alternative cost's non-mana half (Conspiracy Unraveler's
            // "collect evidence 10"). The mana half was already substituted for the spell's mana
            // cost; this is the rest of the same cost, so it is paid by the ordinary additional-cost
            // kinds — which is also what makes it validate and surface a picker like every other
            // selection cost.
            if (action.altAllows(AlternativeCostType.GRANTED)) {
                costCalculator.chosenAlternativeCastingCost(state, action, faceDefinition ?: cardDef)
                    ?.let { addAll(it.additionalCosts) }
            }
            // Beam me up's non-mana half: return a creature. Which creatures qualify (the offer's
            // pool) is checked in CastValidator.validateAlternativeCostSelections.
            if (action.alternativeCostType == AlternativeCostType.BEAM_ME_UP &&
                BeamMeUp.selected(state, action, cardRegistry, predicateEvaluator) != null
            ) {
                add(Costs.additional.ReturnToHand(GameObjectFilter.Creature))
            }
            // Flashback's bundled additional cost (e.g., Behold three Elementals), off the flashback
            // being used: a granted one has none, even on a card whose printed one does.
            if (action.altAllows(AlternativeCostType.FLASHBACK) &&
                zoneResolver.hasFlashbackPermission(state, action.playerId, action.cardId)
            ) {
                FlashbackGrants.effectiveFlashback(
                    state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator, action.flashbackAbility
                )
                    ?.additionalCost
                    ?.let { add(it) }
            }
            // Escape's non-mana half (CR 702.138a — "Exile five other cards from your graveyard").
            if (action.altAllows(AlternativeCostType.ESCAPE) &&
                zoneResolver.hasEscapePermission(state, action.playerId, action.cardId)
            ) {
                EscapeCasts.effectiveEscape(state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator, action.escapeAbility)
                    ?.additionalCost
                    ?.let { add(it) }
            }
            // Warp's bundled additional cost (e.g., "Pay 2 life" on Timeline Culler). Use
            // [WarpGrants] so granted warps ([GrantWarpToCardsInHand]) participate too — currently
            // they carry no additional cost, but routing through the same helper keeps the seam.
            if (action.altAllows(AlternativeCostType.WARP) &&
                zoneResolver.hasWarpPermission(state, action.playerId, action.cardId)
            ) {
                WarpGrants.effectiveWarp(state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator)
                    ?.additionalCost
                    ?.let { add(it) }
            }
            // Blitz's bundled non-mana cost ("Blitz—{2}{B}{B}, Pay 2 life.", Tenacious Underdog).
            if (action.altAllows(AlternativeCostType.BLITZ) &&
                zoneResolver.hasBlitzPermission(state, action.playerId, action.cardId)
            ) {
                com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver(cardRegistry)
                    .blitz(state, action.playerId, cardDef, action.cardId, action.alternativeCostSource)
                    ?.additionalCost
                    ?.let { add(it) }
            }
        }
        // Runtime additional costs from entity component (e.g., The Infamous Cruelclaw)
        state.getEntity(action.cardId)
            ?.get<PlayWithAdditionalCostComponent>()
            ?.takeIf { it.controllerId == action.playerId }
            ?.let { addAll(it.additionalCosts) }

        // Linked-exile granter additional cost (e.g., Dawnhand Dissident's "remove three counters
        // from among creatures you control")
        zoneResolver.findLinkedExileGranter(state, action.playerId, action.cardId)
            ?.additionalCost?.let { add(it) }

        // Only the permission selected for the cast can add a cost. In particular a
        // creature cast through another route doesn't forage for Osteomancer Adept.
        val card = state.getEntity(action.cardId)?.get<CardComponent>()
        val route = card?.let { zoneResolver.graveyardCastRoute(state, action, it) }
        when (route) {
            null, CastSourceRoute.SELF_ZONE_PERMISSION ->
                zoneResolver.findMayCastSelfFromZoneAbility(state, action.playerId, action.cardId, action)
                    ?.additionalCost?.let { add(it) }
            CastSourceRoute.GRAVEYARD_PERMISSION -> {
                zoneResolver.selectedGraveyardGrant(state, action, card)?.additionalCost?.let { add(it) }
            }
            CastSourceRoute.FORAGE_FROM_GRAVEYARD -> add(AdditionalCost.Forage)
            else -> Unit
        }

        // Gwenom: pay-life additional cost for a spell cast from the top of the library. A card that may
        // itself be cast free (a ripple match on top of the library) goes through that permission instead.
        if (!zoneResolver.hasOwnFreeCastPermission(state, action.playerId, action.cardId)) {
            zoneResolver.topOfLibraryAlternativeGrant(state, action.playerId, action.cardId)
                ?.additionalCost?.let { add(it) }
        }

        // Falco Spara: a costed cast-from-top permission's additional cost ("by removing a counter
        // from a creature you control"), owed only when it is the permission the cast goes through.
        zoneResolver.topOfLibraryGrantAdditionalCost(state, action.playerId, action.cardId)?.let { add(it) }
    }
}
