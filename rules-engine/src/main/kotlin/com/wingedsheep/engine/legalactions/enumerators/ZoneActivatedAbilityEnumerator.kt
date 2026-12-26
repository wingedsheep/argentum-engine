package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.handlers.actions.ability.extractPutOnLibraryCost
import com.wingedsheep.engine.mechanics.cost.PutOnLibraryCost
import com.wingedsheep.engine.mechanics.cost.SacrificeCostAssignment
import com.wingedsheep.engine.mechanics.cost.SameNameDiscardCost
import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.legalactions.surfacedRequirements
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.ActionEnumerator
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.legalactions.utils.AbilityCostReduction
import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.isFaceDownObject
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.manaCostOrNull
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Enumerates activated abilities on cards in a non-battlefield [zone] the player owns —
 * one instance per zone (registered for [Zone.GRAVEYARD], [Zone.HAND], [Zone.COMMAND], [Zone.EXILE]
 * and [Zone.STACK]). A spell has a controller, so on the stack it is the spell's controller who may
 * activate, or anyone when the ability says "any player may" (CR 602.2).
 *
 * The abilities surfaced are those whose `activateFromZone` matches this enumerator's [zone]:
 * - **Graveyard** — Undead Gladiator ({1}{B}, Discard a card: Return this from your graveyard…),
 *   Renew, and the Blight/return-to-hand graveyard shells.
 * - **Hand** — the "discard this card from hand" activated abilities such as Steel Wrecking Ball
 *   ({1}{R}, Discard this card: Destroy target artifact) and Stegron the Dinosaur Man, plus
 *   Urban Retreat's "{2}, Return a tapped creature you control: put this onto the battlefield".
 * - **Command zone** — the Momir Basic avatar, Derevi's "put Derevi onto the battlefield from the
 *   command zone", and commander ninjutsu (a `ReturnToHand` cost, like hand ninjutsu).
 * - **Exile** — a printed exile-zone ability (Torrent Elemental's "{3}{B/G}{B/G}: Put this card
 *   from exile onto the battlefield tapped"), or one a resolving effect granted to one exiled card
 *   (Q, Stacking the Deck's "Exile a card from your hand: Create a copy of this card. You may cast
 *   the copy. Activate only if this card is exiled."). The grant ends as the card leaves exile
 *   (CR 400.7). A card exiled face down has no printed abilities (CR 406.3a).
 * - **Stack** — Lightning Storm's "Any player may activate this ability but only if this is on the
 *   stack". Offered with [LegalAction.holdPriority] while its spell is on top: once everyone
 *   passes, the spell resolves and the chance is gone, so its caster is not auto-passed.
 *
 * Handles cost checking for Mana, Discard, DiscardSelf, ExileSelf, Blight, Sacrifice (one or several
 * atoms, jointly — [SacrificeCostAssignment]), and Composite (with
 * ReturnToHand), plus target requirements and X/auto-tap info.
 * [com.wingedsheep.engine.handlers.actions.ability.ActivateAbilityHandler] already accepts any
 * non-battlefield `activateFromZone` generically (owner + zone-membership check), so no handler
 * change is needed.
 */
class ZoneActivatedAbilityEnumerator(
    private val zone: Zone,
    private val predicateEvaluator: PredicateEvaluator,
    /**
     * Surface only mana abilities — the CR 605.3a payment-window surface
     * ([com.wingedsheep.engine.legalactions.LegalActionEnumerator.enumerateManaAbilities]), where
     * a hand mana ability (Simian Spirit Guide) is as activatable as a land.
     */
    private val manaOnly: Boolean = false,
) : ActionEnumerator {

    override fun enumerate(context: EnumerationContext): List<LegalAction> {
        val result = mutableListOf<LegalAction>()
        val state = context.state
        val playerId = context.playerId

        val zoneCards = if (zone == Zone.STACK) state.stack.filter(state::isSpellOnStack) else state.getZone(playerId, zone)
        if (zoneCards.isEmpty()) return emptyList()
        val hasStaticGrants = context.castPermissionUtils.hasStaticActivatedAbilityGrantsInZone(state, zone)
        for (entityId in zoneCards) {
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue

            val definition = context.cardRegistry.getCard(cardComponent.name)
            // A static discard permission (Circling Vultures) is independent of activation locks.
            if (zone == Zone.HAND && !manaOnly && AbilityFlag.MAY_DISCARD_SELF in definition?.flags.orEmpty() &&
                state.hasPriority(playerId) && !state.isPaused()
            ) {
                result += LegalAction(
                    actionType = "ActivateAbility",
                    description = "Discard ${cardComponent.name}",
                    action = ActivateAbility(playerId, entityId, ActivateAbility.DISCARD_FROM_HAND),
                    sourceZone = zone.name
                )
            }

            // Granted abilities count alongside printed ones: a card can be *given* a
            // graveyard-activated ability at runtime (Cursecloth Wrappings granting embalm), and
            // that grant is keyed to the card entity, not to its definition — so a card whose
            // definition has no zone ability at all must still be considered.
            val grantedZoneAbilities = state.grantedActivatedAbilities
                .filter { it.entityId == entityId && it.ability.activateFromZone == zone }
                .filterNot { state.projectedState.graveyardGrantLost(entityId, it.timestamp) }
                .map { it.abilityIn(state) }
            // A card exiled face down has no characteristics (CR 406.3a), so its printed
            // exile-zone ability (Torrent Elemental's "put this card from exile onto the
            // battlefield") isn't there to activate. Abilities an effect grants it still are.
            val printedZoneAbilities = if (hasNoPrintedAbilities(state, entityId)) emptyList()
            else definition
                ?.script?.activatedAbilities
                ?.filter { it.activateFromZone == zone }
                ?.withTextChangesOf(state, entityId)
                .orEmpty()
            val staticZoneAbilities = if (hasStaticGrants) context.castPermissionUtils
                .getStaticGrantedActivatedAbilities(entityId, state)
                .filter { it.activateFromZone == zone } else emptyList()
            val zoneAbilities = (printedZoneAbilities + grantedZoneAbilities + staticZoneAbilities)
                .distinctBy { it.id }
                .filter { zone != Zone.STACK || LegalityKernel.mayActivateOnStack(container, it, playerId) }
            if (zoneAbilities.isEmpty()) continue
            val holdsPriority = zone == Zone.STACK && entityId == state.stack.last()

            for (ability in zoneAbilities) {
                if (manaOnly && !ability.isManaAbility) continue
                if (ability.effect is com.wingedsheep.sdk.scripting.effects.ModalEffect) {
                    val picker = com.wingedsheep.engine.handlers.actions.ability.ActivationModalChoices(
                        com.wingedsheep.engine.handlers.TargetFinder(context.predicateEvaluator), context.conditionEvaluator)
                    if (picker.validate(state, ActivateAbility(playerId, entityId, ability.id), ability.effect) != null) continue
                }


                // "Activate only as a sorcery" — Renew and similar zone-activated abilities are
                // gated to sorcery timing. Mirrors ActivatedAbilityEnumerator's battlefield check
                // so the action is never offered at instant speed (where the handler would reject
                // it anyway).
                if (ability.timing == TimingRule.SorcerySpeed && !context.canPlaySorcerySpeed) continue

                // Kang the Conqueror's turn-scoped power-up lockout is zone-independent, and so is
                // the matching check in `ActivateAbilityHandler.validate`. Every printed power-up
                // ability activates from the battlefield, so this only guards future cards.
                if (context.castPermissionUtils.isPowerUpActivationRestricted(state, ability)) continue

                // An any-zone "players can't activate abilities" (Yuriko, Blade of the Mighty) or
                // name lock (Pithing Needle) — the same check `ActivateAbilityHandler.validate`
                // makes off the battlefield.
                if (context.castPermissionUtils.isActivationForbidden(
                        state, entityId, playerId, abilityIsManaAbility = ability.isManaAbility
                    )
                ) continue

                // Check activation restrictions
                if (!context.legality.activationRestrictionsMet(state, playerId, entityId, ability)) continue

                // Check cost requirements and build cost info. A *defined* {X} (CR 107.3c) and
                // the ability's generic cost reduction are both resolved here for the same reason
                // the battlefield enumerator resolves them: the affordability check below and the
                // cost shown in the menu have to be the number the handler will charge, not an
                // unresolved `{X}` or an unreduced cost. Without the reduction, a channel land
                // ("costs {1} less to activate for each legendary creature you control", activated
                // by discarding it from hand) is hidden from the menu whenever the player can
                // afford only the reduced price.
                // Then the board's statics, as the activation handler's totaller applies them —
                // an "abilities you activate" reduction (Zirda) reaches a hand or graveyard card.
                // A cost naming the card's own mana cost (a granted scavenge, Young Deathclaws) is
                // lowered to that card's printed cost; one left un-lowered has no mana cost to pay.
                val effectiveCost = context.castPermissionUtils.applyActivatedAbilityCostReduction(
                    AbilityCostReduction.apply(
                        context.castPermissionUtils.applyDefinedXValue(
                            context.castPermissionUtils.lowerReferencedManaCost(state, entityId, ability.cost),
                            ability, state, entityId, playerId
                        ),
                        ability, state, entityId, playerId, context.targetUtils,
                        predicateEvaluator = predicateEvaluator
                    ),
                    state, entityId, playerId, ability.onceOnlyKind, ability.isManaAbility,
                    chosenTargetIds = if (ability.targetRequirements.isEmpty()) emptyList() else null,
                    abilityKeyword = ability.keyword,
                )
                if (effectiveCost.containsUnpayableOwnManaCost()) continue
                val displayDescription = AbilityCostReduction.describe(ability, effectiveCost)

                var costCanBePaid = true
                var discardCost: CostAtom.Discard? = null
                var discardTargets: List<EntityId> = emptyList()
                fun canDiscard(atom: CostAtom.Discard): Boolean {
                    val candidates = SameNameDiscardCost.eligible(
                        state, atom, context.costUtils.findDiscardTargets(state, playerId, atom.filter, entityId)
                    )
                    // A random discard is made as the cost is paid; there is nothing to choose.
                    if (!atom.random) {
                        discardCost = atom
                        discardTargets = candidates
                    }
                    return candidates.size >= atom.count
                }
                var blightCost: AbilityCost.Blight? = null
                var blightCreatures: List<EntityId> = emptyList()

                val abilityContext = com.wingedsheep.engine.mechanics.mana.buildAbilityPaymentContext(
                    cardComponent, context.projected, entityId, ability, playerId
                )

                if (!com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment.canAffordAbility(state, playerId, effectiveCost)) continue

                val libraryCost = effectiveCost.extractPutOnLibraryCost()
                if (libraryCost != null && PutOnLibraryCost.candidates(
                        state, playerId, entityId, libraryCost, context.predicateEvaluator
                    ).size < libraryCost.count
                ) continue

                // Sacrifice atoms ("Sacrifice a Swamp and a Forest: Return Jarad from your graveyard")
                // are unpayable without enough permanents — and, with several atoms, without one
                // disjoint assignment (a lone Swamp Forest dual pays one atom, not both). The engine
                // asks which permanents when the bare action arrives, so there's no payload to build.
                val sacrificeGroups = SacrificeCostAssignment.groups(state, effectiveCost, playerId, entityId, context.predicateEvaluator)
                if (sacrificeGroups.isNotEmpty() && !SacrificeCostAssignment.hasDisjointAssignment(sacrificeGroups)) continue

                when (effectiveCost) {
                    is AbilityCost.Atom -> when (val atom = effectiveCost.atom) {
                        is CostAtom.Mana -> {
                            if (!context.manaSolver.canPay(state, playerId, atom.cost, precomputedSources = context.availableManaSources, spellContext = abilityContext)) costCanBePaid = false
                        }
                        is CostAtom.Discard -> if (!canDiscard(atom)) costCanBePaid = false
                        is CostAtom.ExileFrom -> if (!canExile(context, playerId, entityId, atom)) costCanBePaid = false
                        // Other atoms — engine validates at payment.
                        else -> {}
                    }
                    is AbilityCost.Blight -> {
                        blightCost = effectiveCost
                        blightCreatures = context.projected.getBattlefieldControlledBy(playerId)
                            .filter { context.projected.isCreature(it) && context.projected.canReceiveCounters(it, com.wingedsheep.sdk.core.CounterType.MINUS_ONE_MINUS_ONE) }
                        if (blightCreatures.isEmpty()) costCanBePaid = false
                    }
                    is AbilityCost.Composite -> {
                        // Cheap structural checks (an unblocked attacker to return for ninjutsu, a
                        // card to discard) before the mana solve, so a hand full of ninjutsu cards
                        // outside combat costs no solver run per priority pass.
                        val cheapFirst = effectiveCost.costs.sortedBy { (it as? AbilityCost.Atom)?.atom is CostAtom.Mana }
                        for (subCost in cheapFirst) {
                            when (subCost) {
                                is AbilityCost.Atom -> when (val atom = subCost.atom) {
                                    is CostAtom.Mana -> {
                                        if (!context.manaSolver.canPay(state, playerId, atom.cost, precomputedSources = context.availableManaSources, spellContext = abilityContext)) {
                                            costCanBePaid = false; break
                                        }
                                    }
                                    is CostAtom.Discard -> if (!canDiscard(atom)) {
                                        costCanBePaid = false; break
                                    }
                                    is CostAtom.ReturnToHand -> {
                                        val targets = context.costUtils.findAbilityBounceTargets(state, playerId, atom.filter, atom.youControl, entityId)
                                        if (targets.size < atom.count) {
                                            costCanBePaid = false; break
                                        }
                                    }
                                    is CostAtom.ExileFrom -> if (!canExile(context, playerId, entityId, atom)) {
                                        costCanBePaid = false; break
                                    }
                                    // Other atoms — engine validates at payment.
                                    else -> {}
                                }
                                // Costs paid with the card itself are always payable — the card is in [zone].
                                is AbilityCost.ExileSelf, is AbilityCost.DiscardSelf,
                                is AbilityCost.PutSelfIntoLibrary, is AbilityCost.RevealSelf -> {}
                                is AbilityCost.Blight -> {
                                    blightCost = subCost
                                    blightCreatures = context.projected.getBattlefieldControlledBy(playerId)
                                        .filter { context.projected.isCreature(it) && context.projected.canReceiveCounters(it, com.wingedsheep.sdk.core.CounterType.MINUS_ONE_MINUS_ONE) }
                                    if (blightCreatures.isEmpty()) {
                                        costCanBePaid = false; break
                                    }
                                }
                                else -> {}
                            }
                        }
                    }
                    else -> {}
                }
                if (!costCanBePaid) continue

                // Build cost info for bounce or discard costs
                val bounceCostFromZone: CostAtom.ReturnToHand? = when (effectiveCost) {
                    is AbilityCost.Composite -> effectiveCost.costs
                        .firstNotNullOfOrNull { (it as? AbilityCost.Atom)?.atom as? CostAtom.ReturnToHand }
                    is AbilityCost.Atom -> effectiveCost.atom as? CostAtom.ReturnToHand
                    else -> null
                }
                val costInfo = if (bounceCostFromZone != null) {
                    val bounceTargets = context.costUtils.findAbilityBounceTargets(
                        state, playerId, bounceCostFromZone.filter, bounceCostFromZone.youControl, entityId
                    )
                    AdditionalCostData(
                        description = bounceCostFromZone.description.replaceFirstChar { it.uppercase() },
                        costType = "BouncePermanent",
                        validBounceTargets = bounceTargets,
                        bounceCount = bounceCostFromZone.count
                    )
                } else if (blightCost != null) {
                    AdditionalCostData(
                        description = "creature to blight",
                        costType = "Blight",
                        validBlightTargets = blightCreatures,
                        blightAmount = blightCost.amount
                    )
                } else discardCost?.let { discard ->
                    SameNameDiscardCost.withNameGroups(
                        state,
                        AdditionalCostData(
                            description = discard.description.replaceFirstChar { it.uppercase() },
                            costType = "DiscardCard",
                            validDiscardTargets = discardTargets,
                            discardCount = discard.count,
                            discardSameName = discard.sameName,
                        )
                    )
                }

                // Calculate X cost info
                val abilityManaCost = when (val c = effectiveCost) {
                    is AbilityCost.Atom -> c.manaCostOrNull
                    is AbilityCost.Composite -> c.costs.firstNotNullOfOrNull { it.manaCostOrNull }
                    else -> null
                }
                val zoneManaCostString = abilityManaCost?.toString()
                val abilityHasXCost = abilityManaCost?.hasX == true || context.costUtils.hasPlayerChosenNonManaX(effectiveCost)
                val abilityMaxAffordableX: Int? = if (abilityHasXCost) {
                    context.costUtils.calculateMaxAffordableX(state, playerId, effectiveCost, abilityManaCost,
                        precomputedSources = context.availableManaSources, sourceId = entityId,
                        lifePurpose = LifePaymentPurpose.activating(ability.isManaAbility))
                } else null

                // Compute auto-tap preview for UI highlighting (skipped in ACTIONS_ONLY mode)
                val abilityAutoTapPreview = if (context.skipAutoTapPreview || abilityManaCost == null || abilityHasXCost) null
                else context.manaSolver.solve(state, playerId, abilityManaCost, precomputedSources = context.availableManaSources)?.sources?.map { it.entityId }

                // Check for target requirements
                val targetReqs = ability.targetRequirements
                if (targetReqs.isNotEmpty()) {
                    val targetInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = entityId, targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY)
                    val allSatisfied = context.targetUtils.allRequirementsSatisfied(targetInfos)
                    if (!allSatisfied) continue

                    val firstReq = targetReqs.first()
                    val firstInfo = targetInfos.first()

                    if (targetReqs.size == 1 &&
                        TargetEnumerationUtils.shouldAutoSelectPlayerTarget(firstReq, firstInfo.validTargets)
                    ) {
                        val autoSelectedTarget = ChosenTarget.Player(firstInfo.validTargets.first())
                        result.add(
                            LegalAction(
                                actionType = "ActivateAbility",
                                description = displayDescription,
                                action = ActivateAbility(
                                    playerId, entityId, ability.id,
                                    targets = listOf(autoSelectedTarget)
                                ),
                                additionalCostInfo = costInfo,
                                hasXCost = abilityHasXCost,
                                maxAffordableX = abilityMaxAffordableX,
                                autoTapPreview = abilityAutoTapPreview,
                                manaCostString = zoneManaCostString,
                                isManaAbility = ability.isManaAbility,
                                sourceZone = zone.name,
                                holdPriority = holdsPriority
                            )
                        )
                    } else {
                        result.add(
                            LegalAction(
                                actionType = "ActivateAbility",
                                description = displayDescription,
                                action = ActivateAbility(playerId, entityId, ability.id),
                                validTargets = firstInfo.validTargets,
                                requiresTargets = true,
                                targetCount = firstInfo.maxTargets,
                                minTargets = firstInfo.minTargets,
                                targetDescription = firstReq.description,
                                targetRequirements = targetInfos.surfacedRequirements(),
                                xConstrainsTargetManaValue = targetInfos.size == 1 && firstInfo.xConstrainsManaValue,
                                xConstrainsTargetManaValueExactly = targetInfos.size == 1 && firstInfo.xConstrainsManaValueExactly,
                                xConstrainsTargetPower = targetInfos.size == 1 && firstInfo.xConstrainsPower,
                                xConstrainsTargetCount = targetInfos.size == 1 && firstInfo.xConstrainsCount,
                                xConstrainsTargetCountExactly = targetInfos.size == 1 && firstInfo.xConstrainsCountExactly,
                                additionalCostInfo = costInfo,
                                hasXCost = abilityHasXCost,
                                maxAffordableX = abilityMaxAffordableX,
                                autoTapPreview = abilityAutoTapPreview,
                                manaCostString = zoneManaCostString,
                                isManaAbility = ability.isManaAbility,
                                sourceZone = zone.name,
                                holdPriority = holdsPriority
                            )
                        )
                    }
                } else {
                    result.add(
                        LegalAction(
                            actionType = "ActivateAbility",
                            description = displayDescription,
                            action = ActivateAbility(playerId, entityId, ability.id),
                            additionalCostInfo = costInfo,
                            hasXCost = abilityHasXCost,
                            maxAffordableX = abilityMaxAffordableX,
                            autoTapPreview = abilityAutoTapPreview,
                            manaCostString = zoneManaCostString,
                            isManaAbility = ability.isManaAbility,
                            sourceZone = zone.name,
                            holdPriority = holdsPriority
                        )
                    )
                }
            }
        }

        return result
    }

    private fun hasNoPrintedAbilities(state: com.wingedsheep.engine.state.GameState, entityId: EntityId): Boolean =
        (zone == Zone.EXILE && com.wingedsheep.engine.state.isFaceDownInExile(state, entityId)) ||
            // A spell cast face down has only its face-down characteristics (CR 708.4).
            (zone == Zone.STACK && state.getEntity(entityId)?.isFaceDownObject == true) ||
            // "Cards in graveyards lose all abilities" (Yixlid Jailer).
            state.projectedState.hasLostAbilitiesInGraveyard(entityId)

    /**
     * Whether [playerId] has enough cards to pay an exile-from-zone cost of the ability on
     * [sourceId]. The card activating from its own graveyard is left out for an "exile **another**
     * …" cost (Gallia, Tragic Host) — otherwise a graveyard holding only the source would offer an
     * ability that payment then rejects. The *which cards* choice is made at activation
     * (`ActivateAbilityHandler` pauses when there are more candidates than the count).
     */
    private fun canExile(
        context: EnumerationContext,
        playerId: EntityId,
        sourceId: EntityId,
        atom: CostAtom.ExileFrom,
    ): Boolean = context.costUtils.findExileTargets(
        context.state, playerId, atom,
        excludeSelfId = if (atom.excludeSelf) sourceId else null, sourceId = sourceId,
    ).size >= atom.count
}

private fun AbilityCost.containsUnpayableOwnManaCost(): Boolean = when (this) {
    is AbilityCost.OwnManaCost -> true
    is AbilityCost.Composite -> costs.any { it.containsUnpayableOwnManaCost() }
    else -> false
}
