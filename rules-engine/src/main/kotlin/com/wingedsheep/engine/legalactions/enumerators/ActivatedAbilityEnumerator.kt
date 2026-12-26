package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.mechanics.cost.PutOnLibraryCost
import com.wingedsheep.engine.handlers.actions.ability.hasTapCost
import com.wingedsheep.engine.state.components.battlefield.GainedEnchantRestrictionComponent
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
import com.wingedsheep.engine.handlers.actions.ability.tapXExcludedSource
import com.wingedsheep.engine.mechanics.cost.SacrificeCostAssignment
import com.wingedsheep.engine.handlers.actions.ability.extractVariablePermanentsCost
import com.wingedsheep.engine.handlers.actions.ability.extractDiscardXCost
import com.wingedsheep.engine.handlers.actions.ability.targetsFollowCostChoice
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.engine.handlers.effects.combat.eligibleLeavingAmountSources
import com.wingedsheep.engine.mechanics.cost.SharedCreatureTypeTapCost
import com.wingedsheep.engine.mechanics.cost.SameNameDiscardCost
import com.wingedsheep.engine.mechanics.cost.SharedColorRevealCost
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.effects.composite.asConditional
import com.wingedsheep.engine.mechanics.SummoningSicknessRules
import com.wingedsheep.engine.mechanics.mana.TapForGeneric
import com.wingedsheep.engine.legalactions.*
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.legalactions.utils.AbilityCostReduction
import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.*
import com.wingedsheep.engine.handlers.actions.ability.revealsChosenOpponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.EmblemOwnedActivatedAbilityComponent
import com.wingedsheep.engine.state.components.identity.emblemsWithOwnedActivatedAbilities
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.costs.manaCostOrNull
import com.wingedsheep.engine.mechanics.cost.ExiledCardManaCostPricing
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.text.applyTextReplacement

/**
 * Enumerates non-mana activated abilities on battlefield permanents.
 *
 * Handles:
 * 1. Own permanents: non-mana activated abilities (own + granted + static)
 * 2. Opponent permanents: "any player may activate" abilities
 */
class ActivatedAbilityEnumerator(
    private val predicateEvaluator: PredicateEvaluator
) : ActionEnumerator {

    private val standardPayment = booleanArrayOf(false)
    private val optionalPayments = booleanArrayOf(false, true)

    override fun enumerate(context: EnumerationContext): List<LegalAction> {
        val result = mutableListOf<LegalAction>()
        enumerateOwnPermanents(context, result)
        enumerateAnyPlayerMayAbilities(context, result)
        return result
    }

    /**
     * Non-mana activated abilities on permanents controlled by the player.
     */
    private fun enumerateOwnPermanents(context: EnumerationContext, result: MutableList<LegalAction>) {
        val state = context.state
        val playerId = context.playerId
        val projected = context.projected

        // An emblem with activated abilities of its own (Karn, Living Legacy's) is walked like one
        // of the player's permanents: it carries a characteristic-less CardComponent, resolves to
        // no definition, and offers only the abilities on its EmblemOwnedActivatedAbilityComponent.
        val sources = context.battlefieldPermanents + state.emblemsWithOwnedActivatedAbilities(playerId)
        for (entityId in sources) {
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue

            // A face-down permanent has no characteristics beyond those the rules that made it face
            // down list (CR 708.2), so none of its *card's* abilities are offered. Abilities another
            // effect grants it still are — those apply in Layer 6 to the object on the battlefield,
            // not to the hidden card (Etrata, Deadly Fugitive grants face-down creatures you control
            // a turn-up ability). Handled below by folding face-down into the same own-vs-granted
            // split the lost-all-abilities case uses, so this is not an early `continue`.
            val isFaceDown = container.has<FaceDownComponent>()

            // Activated abilities of permanents matching a PreventActivatedAbilities filter
            // (Cursed Totem etc.) can't be activated, including those granted by static effects;
            // PlayersCantActivateAbilities (Grand Abolisher etc.) additionally scopes by who is
            // activating and when. Either one's ability scope can split a planeswalker's
            // abilities by kind (The Immortal Sun forbids only loyalty abilities, Overwhelming
            // Splendor all but them), so both are asked once per kind, below.
            val nonLoyaltyPrevented =
                context.castPermissionUtils.isActivationPrevented(state, entityId, playerId) ||
                    context.castPermissionUtils.isActivationPreventedForPlayer(state, entityId, playerId)
            val loyaltyPrevented by lazy {
                context.castPermissionUtils.isActivationPrevented(state, entityId, playerId, abilityIsLoyaltyAbility = true) ||
                    context.castPermissionUtils.isActivationPreventedForPlayer(
                        state, entityId, playerId, abilityIsLoyaltyAbility = true
                    )
            }

            // Resolve by definition id, never by name. A copy effect may rename the copy
            // (CR 707.9 — Absorbing Man "becomes a copy of …, except his name is Absorbing Man"),
            // which leaves [CardComponent.name] pointing at the *printed* card while
            // [CardComponent.cardDefinitionId] is the definition the permanent actually presents.
            // The id is the identity that survives a copy; the name is a characteristic a copy
            // effect is allowed to change. `ActivateAbilityHandler` already resolves by id, so a
            // name lookup here would silently stop offering an ability the engine would happily
            // execute.
            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)
            // Include granted activated abilities alongside the card's own abilities (both temporary and static)
            val grantedAbilities = state.grantedActivatedAbilities
                .filter { it.entityId == entityId && !GrantDurationGate.activatedGrantLost(projected, it) }
                .map { it.ability }
            val staticGrants = context.castPermissionUtils.getStaticGrantedAbilitiesWithGranter(entityId, state)
            val staticAbilities = staticGrants.map { it.ability }
            val emblemAbilities =
                context.castPermissionUtils.getEmblemGrantedActivatedAbilities(entityId, state)
            // Which permanent granted each statically-granted ability, so a cost that names the
            // granter (AbilityCost.TapGrantingPermanent) can be gated on *its* state, not the host's.
            val granterByAbilityId = staticGrants.associate { it.ability.id to it.granterId }
            val emblemOwnAbilities = container.get<EmblemOwnedActivatedAbilityComponent>()?.abilities.orEmpty()
            val allAbilities = grantedAbilities + staticAbilities + emblemAbilities + emblemOwnAbilities

            // If no card definition (e.g., tokens) and no granted or copiable abilities, skip.
            // A token's own activated abilities are copiable text on its CardComponent (CR 111.3).
            if (cardDef == null && allAbilities.isEmpty() && cardComponent.copyActivatedAbilities.isEmpty()) continue

            // Get class level for Class enchantments (null for non-Class cards)
            val classLevelComponent = container.get<ClassLevelComponent>()
            val classLevel = classLevelComponent?.currentLevel

            // If entity lost all abilities — or is face down — suppress its own non-mana abilities
            val ownNonManaAbilities = if (isFaceDown || projected.hasLostAllAbilities(entityId)) emptyList()
            else com.wingedsheep.engine.state.components.identity.ownActivatedAbilities(cardComponent, cardDef, classLevel).filter {
                !it.isManaAbility && it.activateFromZone == Zone.BATTLEFIELD &&
                    it.id != container.get<GainedEnchantRestrictionComponent>()?.lostAbility
            }

            // Generate level-up abilities for Class enchantments
            val levelUpAbilities = if (cardDef != null && classLevelComponent != null && !isFaceDown && !projected.hasLostAllAbilities(entityId)) {
                generateClassLevelUpAbilities(cardDef, classLevelComponent)
            } else emptyList()

            val nonManaAbilities = ownNonManaAbilities + levelUpAbilities + allAbilities.filter { !it.isManaAbility && it.activateFromZone == Zone.BATTLEFIELD }

            // Apply text-changing effects to ability costs and targets
            val textReplacement = TextChanges.merge(context.globalTextChanges, container.get<TextReplacementComponent>())

            // "Activated abilities with {T} in their costs can't be activated" (Katabatic Winds). A
            // loyalty ability's cost is its loyalty symbol, so the ordinary kind is the only one to ask.
            val tapAbilitiesPrevented by lazy(LazyThreadSafetyMode.NONE) {
                context.castPermissionUtils.isActivationPrevented(state, entityId, playerId, hasTapSymbol = true)
            }
            for (ability in nonManaAbilities) for (payPrintedCost in
                if (context.castPermissionUtils.mayPayZeroForFirst(state, playerId, ability.onceOnlyKind))
                    optionalPayments else standardPayment
            ) {
                if (ability.cost.hasTapCost() && tapAbilitiesPrevented) continue
                if (if (ability.isPlaneswalkerAbility) loyaltyPrevented else nonLoyaltyPrevented) continue
                // Sorcery-speed abilities: skip during non-main phases / opponent's turn.
                // Equip abilities are exempt while the controller has an active instant-speed-equip
                // permission (Forge Anew "During your turn …", Leonin Shikari) — CR 702.6e timing lifted.
                // Loyalty abilities are exempt here too: their timing (and any instant-speed grant,
                // Jace's Machinations) is checked in the planeswalker block below, mirroring
                // ActivationValidator.checkSorcerySpeedTiming.
                if (ability.timing == TimingRule.SorcerySpeed && !context.canPlaySorcerySpeed &&
                    !ability.isPlaneswalkerAbility &&
                    !(ability.isEquipAbility && context.castPermissionUtils.canEquipAtInstantSpeed(state, playerId))
                ) continue

                // "During that turn, power-up abilities can't be activated" (Kang the Conqueror) —
                // a turn-scoped, all-players lockout recorded on the turn, not on a permanent.
                if (context.castPermissionUtils.isPowerUpActivationRestricted(state, ability)) continue

                // Planeswalker loyalty abilities: sorcery speed + once per turn + loyalty cost check
                if (ability.isPlaneswalkerAbility) {
                    if (context.cantActivateLoyaltyAbilities) continue
                    if (!context.canPlaySorcerySpeed &&
                        !context.castPermissionUtils.canActivateLoyaltyAtInstantSpeed(state, playerId, entityId)
                    ) continue
                    val tracker = container.get<AbilityActivatedThisTurnComponent>()
                    if (tracker != null && tracker.loyaltyActivationCount > 0) {
                        val allowance = context.castPermissionUtils.getLoyaltyAllowance(state, playerId, entityId)
                        if (tracker.hasReachedLoyaltyLimit(allowance)) continue
                    }
                    // Check loyalty cost payability for negative costs — as totalled, so Carth
                    // the Lion's [+1] surcharge lets a [−3] go with two loyalty.
                    val loyaltyCost = context.castPermissionUtils
                        .applyLoyaltyCostSurcharge(state, ability.cost, playerId, xValue = null) as? AbilityCost.Loyalty
                    if (loyaltyCost != null && loyaltyCost.change < 0) {
                        val counters = container.get<CountersComponent>()
                        val currentLoyalty = counters?.getCount(CounterType.LOYALTY) ?: 0
                        if (currentLoyalty < -loyaltyCost.change) continue
                    }
                }

                // Apply text replacement to cost filters (e.g., "Sacrifice a Goblin" -> "Sacrifice a Bird")
                val rawCost = if (textReplacement != null) {
                    ability.cost.applyTextReplacement(textReplacement)
                } else {
                    ability.cost
                }
                // Resolve a *defined* {X} (CR 107.3c — Soul Foundry's "X is the mana value of that
                // card") first, so the ability is offered at the price the player will actually pay
                // and never flagged as an X-picker cost. Then apply ability-specific generic cost
                // reduction so payability is checked against the locked-in cost (e.g., The Dominion
                // Bracelet — "{X} less, where X is this creature's power"). Then apply Forge Anew's
                // free-first-equip discount, so the displayed cost and affordability reflect the {0}
                // the player will actually pay.
                // A cost naming a mana cost (Merseine's "enchanted creature's mana cost") is priced
                // first, so the reductions below see the mana they apply to — as the totaller does.
                val costWithDefinedX = context.castPermissionUtils.applyDefinedXValue(
                    context.castPermissionUtils.lowerReferencedManaCost(
                        state, entityId,
                        // Carth the Lion's [+1] surcharge, as the totaller applies it.
                        context.castPermissionUtils.applyLoyaltyCostSurcharge(state, rawCost, playerId, xValue = null)
                    ),
                    ability, state, entityId, playerId
                )
                val effectiveCost = context.castPermissionUtils.applyPayOnlyWithManaOf(context.castPermissionUtils.relaxAbilityCostColorsIfAny(
                    state, entityId,
                    context.castPermissionUtils.applyFreeFirstEquipDiscount(
                        context.castPermissionUtils.applyEquipCostReduction(
                            context.castPermissionUtils.applyActivatedAbilityCostReduction(
                                AbilityCostReduction.apply(costWithDefinedX, ability, state, entityId, playerId, context.targetUtils, predicateEvaluator = predicateEvaluator),
                                state, entityId, playerId, ability.onceOnlyKind, ability.isManaAbility,
                                // Targets are chosen after this offer; a targeted ability is priced
                                // optimistically: a `targeting` reduction applies, a `targeting` tax
                                // (Kopala) is left off until the targets are known at payment.
                                chosenTargetIds = if (ability.targetRequirements.isEmpty()) emptyList() else null,
                                abilityKeyword = ability.keyword,
                                isLoyaltyAbility = ability.isPlaneswalkerAbility,
                                payPrintedCost = payPrintedCost,
                            ),
                            ability, state, playerId, abilitySourceId = entityId
                        ),
                        ability, state, playerId
                    ),
                    playerId
                ), ability, state, entityId, playerId)
                    // "Spend only mana of the chosen color" with no mana that qualifies (no color
                    // chosen, or a pip only other mana pays): never a matter of affordability.
                    ?: continue

                // Description shown to the player. When the effective cost differs from the printed
                // cost — a generic cost reduction (Starport Security "{3}{W}…" → "{1}{W}…"), or a
                // free-first-equip discount (Forge Anew dropping an equip to {0}) — rebuild the
                // prefix from [effectiveCost] so the menu reflects what the player will actually pay.
                // Cards with an explicit descriptionOverride keep it (we can't safely splice a cost
                // into custom text).
                val displayDescription = AbilityCostReduction.describe(ability, effectiveCost, rawCost)
                val abilityInertReason = inertReason(
                    context,
                    if (textReplacement != null) ability.effect.applyTextReplacement(textReplacement) else ability.effect,
                    entityId
                )

                // Ability payment context — lets the solver consider restricted mana that's
                // only spendable on this kind of activation (e.g., Steelswarm Operator's mana
                // restricted to abilities of artifact sources).
                val abilityContext = com.wingedsheep.engine.mechanics.mana.buildAbilityPaymentContext(cardComponent, projected, entityId, ability, playerId)

                // "Reveal the creature type you chose" is payable only by the player who made the
                // secret note (A Killer Among Us's ruling: a player who gains control of it "will
                // be unable to activate its last ability"). That is never a matter of affordability
                // — no amount of mana or board state makes it payable for anyone else — so the
                // ability is dropped outright rather than offered greyed out. Checked here, once,
                // because the cost reaches the `when` below as either a bare atom or a composite.
                if (effectiveCost.revealsChosenOpponent() &&
                    container.get<NotedOpponentComponent>()?.canReveal(playerId) != true
                ) continue
                if (costRevealsNotedCreatureType(effectiveCost) &&
                    container.get<NotedCreatureTypesComponent>()
                        ?.let { it.secretTo == playerId && it.types.isNotEmpty() } != true
                ) continue

                // Check cost requirements and gather sacrifice/tap/bounce targets if needed
                val costSelection = selectCosts(
                    context, container, projected, entityId, ability, effectiveCost, abilityContext,
                    granterId = granterByAbilityId[ability.id],
                ) ?: continue
                var sacrificeTargets = costSelection.sacrificeTargets
                var sacrificeCost = costSelection.sacrificeCost
                val tapTargets = costSelection.tapTargets
                val tapCost = costSelection.tapCost
                val bounceTargets = costSelection.bounceTargets
                val bounceCost = costSelection.bounceCost
                val hasForageCost = costSelection.hasForageCost
                val forageGraveyardCards = costSelection.forageGraveyardCards
                val forageFoodTargets = costSelection.forageFoodTargets
                val blightCost = costSelection.blightCost
                val blightCreatures = costSelection.blightCreatures
                val discardCost = costSelection.discardCost
                val discardTargets = costSelection.discardTargets
                val craftCost = costSelection.craftCost
                val craftMaterials = costSelection.craftMaterials
                val exileCost = costSelection.exileCost
                val exileTargets = costSelection.exileTargets
                val prebuiltCostInfo = costSelection.prebuiltCostInfo
                val costAffordable = costSelection.costAffordable
                val jointSacrifice = costSelection.jointSacrifice

                // Check activation restrictions
                if (!context.legality.activationRestrictionsMet(state, playerId, entityId, ability)) continue

                // Compute convoke creature data for abilities with hasConvoke
                val abilityConvokeCreatures = if (ability.hasConvoke) {
                    context.costUtils.findConvokeCreatures(state, playerId)
                } else null

                // Compute waterbend permanent data for abilities with hasWaterbend
                val abilityWaterbendPermanents = if (ability.hasWaterbend) {
                    context.costUtils.findTapForGenericPermanents(state, playerId, TapForGeneric.WATERBEND)
                } else null

                // Offer the ordinary payment alongside {0} only when the player can choose it.
                if (payPrintedCost && !costAffordable) continue
                val activation = ActivateAbility(playerId, entityId, ability.id, payPrintedCost = payPrintedCost)

                // If cost is unaffordable, add as greyed-out option and skip expensive computations
                if (!costAffordable) {
                    val abilityManaCostString = (effectiveCost.manaCostOrNull
                        ?: (effectiveCost as? AbilityCost.Composite)?.costs?.firstNotNullOfOrNull { it.manaCostOrNull })
                        ?.toString()
                    result.add(LegalAction(
                        actionType = "ActivateAbility",
                        description = displayDescription,
                        action = activation,
                        affordable = false,
                        manaCostString = abilityManaCostString
                    ))
                    continue
                }

                // Check for X-variable costs early (needed for counter removal info and cost info).
                // The predicate is shared with ManaAbilityEnumerator — a mana ability can carry the
                // same "remove any number of counters" X (the storage lands), and the two answers
                // must agree or the client's X picker appears for one and not the other.
                val hasNonManaXCost = context.costUtils.hasPlayerChosenNonManaX(effectiveCost)

                val hasTapXPermanentsCost = when (ability.cost) {
                    is AbilityCost.TapXPermanents -> true
                    is AbilityCost.Composite -> (ability.cost as AbilityCost.Composite).costs
                        .any { it is AbilityCost.TapXPermanents }
                    else -> false
                }

                // Build counter removal info for the shared RemoveCounters atom.
                val removeCountersAtom: CostAtom.RemoveCounters? = when (val cost = ability.cost) {
                    is AbilityCost.Atom -> (cost.atom as? CostAtom.RemoveCounters)
                    is AbilityCost.Composite -> cost.costs
                        .firstNotNullOfOrNull { (it as? AbilityCost.Atom)?.atom as? CostAtom.RemoveCounters }
                    else -> null
                }
                val counterRemovalCreatures = when {
                    // From itself, there's something to choose only between several kinds.
                    removeCountersAtom != null && (!removeCountersAtom.self || removeCountersAtom.counterType == null &&
                        com.wingedsheep.engine.mechanics.cost.CounterRemovalPool.removable(state, entityId).size > 1) -> context.costUtils.buildRemoveCountersPermanents(
                        state, playerId, removeCountersAtom, entityId
                    )
                    else -> emptyList()
                }

                // A joint sacrifice cost has no single picker the client could fill: the engine asks
                // atom by atom when the bare action arrives (ActivationChoicePauses), so surface no
                // sacrifice payload rather than the last atom's pool.
                if (jointSacrifice) {
                    sacrificeTargets = null
                    sacrificeCost = null
                }

                // Station-style multi-select shortcut (CR 702.184a): a single-creature tap cost
                // with no chosen targets and a per-activation effect that stacks can be queued
                // several times in one gesture — the player taps multiple distinct creatures and
                // one activation per creature goes on the stack (each taps exactly its creature,
                // each produces its own effect). This is a UX shortcut over repeated single
                // activations, not a rules change. Restricted to `count == 1` so the client offers
                // a plain 1..N creature pick (no multiple-of-count grouping); the once/max-per-turn
                // and "effect must stack" guards mirror the mana repeat path above.
                val tapBatchMaxActivations: Int = run {
                    val atom = tapCost
                    if (atom != null
                        && !atom.untaps
                        && atom.count == 1
                        && tapTargets != null
                        && tapTargets.size > 1
                        && ability.targetRequirements.isEmpty()
                        && effectStacksOnRepeat(ability.effect)
                        && !LegalityKernel.hasActivationCountLimit(ability)
                    ) tapTargets.size else 1
                }

                // Build additional cost info for sacrifice, tap, bounce, or counter removal costs
                val costInfo = buildAdditionalCostInfo(
                    ability, tapTargets, tapCost, hasTapXPermanentsCost,
                    sacrificeTargets, sacrificeCost, bounceTargets, bounceCost,
                    counterRemovalCreatures,
                    hasForageCost, forageGraveyardCards, forageFoodTargets,
                    blightCost, blightCreatures,
                    discardCost, discardTargets,
                    craftCost, craftMaterials,
                    exileCost, exileTargets,
                    prebuiltCostInfo,
                    tapBatchMaxActivations,
                    removeCountersAtom
                ).withCounterRemovalRules(removeCountersAtom)
                    ?.let { SameNameDiscardCost.withNameGroups(state, it) }

                // "Exile an instant or sorcery spell you control" (Nivmagus Elemental) is only
                // payable while our own spell waits on the stack — exactly the window auto-pass
                // skips. Hold priority when the spell on top can pay it, as a copy-spell ability does.
                val holdForOwnSpellCost = exileCost?.zone == Zone.STACK &&
                    state.stack.lastOrNull()?.let { it in exileTargets.orEmpty() } == true

                // Forage offers a choice of sub-costs (exile three cards / sacrifice a Food).
                // [costInfo] holds the primary mode; when both modes are available the emitted
                // legal action(s) are duplicated below — one per mode — so the player picks which.
                val forageModes = if (hasForageCost) {
                    com.wingedsheep.engine.handlers.costs.ForageCostResolver.costInfos(
                        com.wingedsheep.engine.handlers.costs.ForageCostResolver.Candidates(forageGraveyardCards, forageFoodTargets)
                    )
                } else emptyList()
                val forageEmissionStart = result.size

                // Calculate X cost info for activated abilities with X in their mana cost
                // or X determined by a variable counter-removal atom.
                // Use [effectiveCost] so generic-cost reductions (e.g., The Dominion Bracelet,
                // Starport Security) flow through to the displayed [manaCostString].
                val abilityManaCost = when (effectiveCost) {
                    is AbilityCost.Atom -> effectiveCost.manaCostOrNull
                    is AbilityCost.Composite -> effectiveCost.costs
                        .firstNotNullOfOrNull { it.manaCostOrNull }
                    else -> null
                }
                // A mana cost reduced all the way to {0} (e.g. Forge Anew's free first equip)
                // renders as an empty string; surface "{0}" so the client shows it as free rather
                // than falling back to the card's printed mana cost (ActionMenu's
                // `manaCostString || cardInfo.manaCost`).
                val abilityManaCostString = abilityManaCost?.toString()?.ifEmpty { "{0}" }
                if (payPrintedCost && abilityManaCost?.isEmpty() == true) continue
                val abilityHasXInManaCost = abilityManaCost?.hasX == true

                // Reuse the early check for X-variable costs. It already covers TapXPermanents,
                // so the OR below is belt-and-braces rather than two separate questions.
                // Note: an `ExileXFromGraveyard` cost is deliberately NOT an X-picker cost. There X
                // *is* the size of the graveyard selection, so the engine pauses for the cards and
                // derives X from the count rather than asking for a number up front (see
                // ActivateAbilityHandler's ExileXFromGraveyard pause). A `{X}` alongside it
                // (Necropolis Fiend) still flags here through [abilityHasXInManaCost], because
                // there X also has to be paid in mana.
                val abilityHasXCost = abilityHasXInManaCost || hasNonManaXCost || hasTapXPermanentsCost

                val abilityMaxAffordableX: Int? = if (abilityHasXCost) {
                    context.costUtils.calculateMaxAffordableX(
                        state, playerId, ability.cost, abilityManaCost, precomputedSources = context.availableManaSources, sourceId = entityId,
                        loyaltySurcharge = if (ability.cost == AbilityCost.LoyaltyX) context.castPermissionUtils.loyaltyCostSurcharge(state, playerId) else 0,
                    )
                } else null
                // "X can't be 0" abilities (Gogo, Master of Mimicry) surface a minimum X so the
                // client's X picker never offers 0. Enforced authoritatively by the X-choice
                // decision's lower bound in ActivateAbilityHandler.
                val abilityMinX = if (abilityHasXCost) ability.minimumXValue else 0

                // Compute auto-tap preview for UI highlighting (skipped in ACTIONS_ONLY mode).
                // The solver runs against the full ability cost; the client trims this set
                // down once convoke is applied, and the engine re-solves at payment time
                // with the non-chosen sources excluded (see ActivateAbilityHandler.execute).
                val abilityAutoTapPreview = if (context.skipAutoTapPreview || abilityManaCost == null || abilityHasXCost) null
                else context.manaSolver.solve(state, playerId, abilityManaCost, precomputedSources = context.availableManaSources)?.sources?.map { it.entityId }

                // Compute maxRepeatableActivations for eligible self-targeting abilities.
                // Eligible: pure mana cost, no X, no once-per-turn restriction, not a class level-up,
                // and the effect must "stack" when activated multiple times (e.g., +1/+0 modifiers).
                // Effects that REPLACE base characteristics (BecomeCreature, SetBasePowerToughness, etc.)
                // are excluded — repeating them only re-applies the same end state, so the prompt is meaningless.
                val isRepeatEligible = ability.cost.manaCostOrNull != null
                    && !abilityHasXCost
                    && ability.effect !is LevelUpClassEffect
                    && effectStacksOnRepeat(ability.effect)
                    && !LegalityKernel.hasActivationCountLimit(ability)
                val maxRepeatableActivations: Int? = if (isRepeatEligible && abilityManaCost != null && abilityManaCost.cmc > 0) {
                    // Upper bound assuming every available mana could pay for a colored symbol;
                    // color requirements only ever reduce this, so it's a safe search ceiling.
                    val availableSources = context.manaSolver.getAvailableManaCount(state, playerId, precomputedSources = context.availableManaSources)
                    val upperBound = availableSources / abilityManaCost.cmc
                    if (upperBound > 1) {
                        // Color-aware: dividing total mana by CMC over-counts (e.g. 3 red + 3 black
                        // can pay {R} only 3 times, not 6). canPay() honors color requirements, and
                        // affordability is monotonic (payable N times ⇒ payable N-1), so binary-search
                        // the largest N whose N-times-repeated cost is actually payable.
                        var lo = 1
                        var hi = upperBound
                        while (lo < hi) {
                            val mid = (lo + hi + 1) / 2
                            val affordable = context.manaSolver.canPay(
                                state, playerId, abilityManaCost * mid,
                                precomputedSources = context.availableManaSources
                            )
                            if (affordable) lo = mid else hi = mid - 1
                        }
                        if (lo > 1) lo else null
                    } else null
                } else null

                val modal = (ability.effect as? ModalEffect)
                if (modal != null) {
                    val picker = com.wingedsheep.engine.handlers.actions.ability.ActivationModalChoices(
                        com.wingedsheep.engine.handlers.TargetFinder(context.predicateEvaluator), context.conditionEvaluator)
                    val modalAction = activation
                    if (picker.validate(state, modalAction, modal) != null) continue
                }

                // Check for target requirements (apply text-changing effects to filter)
                val allTargetReqs = ability.targetRequirements.applyTextReplacement(textReplacement)
                // "… of an opponent's choice" requirements (Cuombajj Witches) are picked by an
                // opponent at announcement, not by the activating player. Gate activation on them
                // being satisfiable, but surface only the controller-chosen requirements for this
                // player to select; the handler routes the opponent's pick. Satisfiability is
                // computed relative to the controller (playerId), matching how the handler finds
                // legal targets for the opponent.
                if (allTargetReqs.any { it.chooser != com.wingedsheep.sdk.scripting.targets.TargetChooser.Controller }) {
                    val allReqInfos = context.targetUtils.buildTargetInfos(state, playerId, allTargetReqs, sourceId = entityId, targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY)
                    if (!context.targetUtils.allRequirementsSatisfied(allReqInfos)) continue
                    if (allTargetReqs.indices.any {
                            com.wingedsheep.engine.mechanics.targeting.ControllingOpponentTargets
                                .nobodyCanChoose(state, allTargetReqs[it], playerId, allReqInfos[it].validTargets)
                        }) continue
                }
                val targetReqs = allTargetReqs.filter { it.chooser == com.wingedsheep.sdk.scripting.targets.TargetChooser.Controller }
                if (targetReqs.isNotEmpty()) {
                    // Build target info for each requirement (same pattern as spells)
                    val targetReqInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = entityId, targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY)

                    // All requirements must be satisfiable
                    if (!context.targetUtils.allRequirementsSatisfied(targetReqInfos)) continue

                    // Fabrication Foundry: the reanimation target's "mana value X or less" legality
                    // depends on X (the exiled permanents' total mana value), which isn't known until
                    // the exile cost is chosen during activation (CR 601.2b). Don't gather the target
                    // client-side up front — that would let an over-MV target be picked and then
                    // fizzle. Surface a bare action; the handler pauses first for the exile selection,
                    // then for the X-bounded target, in order. (The satisfiability gate above still
                    // applies — no artifact card in the graveyard means no legal target at any X.)
                    // Kozilek, the Great Distortion ("discard a card with mana value X: counter target
                    // spell with mana value X") defers its target the same way: the discard is the pick.
                    if (effectiveCost.targetsFollowCostChoice()) {
                        // A single-permanent cost ("sacrifice an artifact with mana value X" —
                        // Scrap Welder) is unpayable when no pick leaves its X-bounded target a
                        // legal choice; the selection pause offers the same viable picks.
                        val single = effectiveCost.extractVariablePermanentsCost()?.takeIf { it.maxCount == 1 }
                        val measuredDiscard = effectiveCost.extractDiscardXCost()
                        val measuredCount = measuredDiscard?.count
                        if (measuredDiscard != null && measuredCount != null) {
                            val viable = com.wingedsheep.engine.mechanics.cost.CostDefinedX.viableDiscards(
                                state, measuredDiscard,
                                com.wingedsheep.engine.mechanics.cost.CostDefinedX.discardCandidates(
                                    state, playerId, entityId, measuredDiscard, context.predicateEvaluator
                                ),
                                null, targetReqs, playerId, entityId,
                                com.wingedsheep.engine.handlers.TargetFinder(context.predicateEvaluator)
                            )
                            if (viable.size < measuredCount) continue
                        }
                        if (single != null) {
                            val eligible = context.costUtils.findVariablePermanentCostTargets(
                                state, playerId, single, if (single.excludeSelf) entityId else null, sourceId = entityId
                            )
                            val viable = com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost.viableSinglePicks(
                                state, single, eligible, targetReqs, playerId, entityId,
                                com.wingedsheep.engine.handlers.TargetFinder(context.predicateEvaluator)
                            )
                            if (viable.size < single.minCount) continue
                        }
                        result.add(LegalAction(
                            actionType = "ActivateAbility",
                            description = displayDescription,
                            action = activation,
                            additionalCostInfo = costInfo,
                            manaCostString = abilityManaCostString
                        ))
                        continue
                    }

                    val firstReq = targetReqs.first()
                    val firstReqInfo = targetReqInfos.first()

                    // Check if we can auto-select player targets (single target requirement, single valid choice)
                    if (targetReqs.size == 1 && TargetEnumerationUtils.shouldAutoSelectPlayerTarget(firstReq, firstReqInfo.validTargets)) {
                        val autoSelectedTarget = ChosenTarget.Player(firstReqInfo.validTargets.first())
                        result.add(LegalAction(
                            actionType = "ActivateAbility",
                            description = displayDescription,
                            action = activation.copy(targets = listOf(autoSelectedTarget)),
                            additionalCostInfo = costInfo,
                            hasXCost = abilityHasXCost,
                            maxAffordableX = abilityMaxAffordableX,
                            minX = abilityMinX,
                            autoTapPreview = abilityAutoTapPreview,
                            manaCostString = abilityManaCostString,
                            hasConvoke = ability.hasConvoke,
                            convokeCreatures = abilityConvokeCreatures,
                            hasTapForGeneric = ability.hasWaterbend,
                            tapForGenericPermanents = abilityWaterbendPermanents,
                            tapForGenericLabel = TapForGeneric.WATERBEND.label.takeIf { ability.hasWaterbend },
                            inertReason = abilityInertReason
                        ))
                    } else if (targetReqs.size == 1 &&
                        firstReq.requiresExactlyOneTarget &&
                        firstReqInfo.validTargets.size == 1 &&
                        firstReqInfo.validTargets.first() == entityId
                    ) {
                        // Self-targeting: only valid target is the source itself — auto-select and offer repeat
                        val autoSelectedTarget = ChosenTarget.Permanent(entityId)
                        result.add(LegalAction(
                            actionType = "ActivateAbility",
                            description = displayDescription,
                            action = activation.copy(targets = listOf(autoSelectedTarget)),
                            additionalCostInfo = costInfo,
                            hasXCost = abilityHasXCost,
                            maxAffordableX = abilityMaxAffordableX,
                            minX = abilityMinX,
                            autoTapPreview = abilityAutoTapPreview,
                            maxRepeatableActivations = maxRepeatableActivations,
                            manaCostString = abilityManaCostString,
                            hasConvoke = ability.hasConvoke,
                            convokeCreatures = abilityConvokeCreatures,
                            hasTapForGeneric = ability.hasWaterbend,
                            tapForGenericPermanents = abilityWaterbendPermanents,
                            tapForGenericLabel = TapForGeneric.WATERBEND.label.takeIf { ability.hasWaterbend },
                            inertReason = abilityInertReason
                        ))
                    } else {
                        // Only hold priority when the top of the stack is something this
                        // ability could actually target — otherwise an idle holdPriority
                        // flag would stop auto-pass even when the ability has no relevant
                        // work to do (e.g. the trigger we wanted to copy isn't on top yet).
                        val holdPriorityForTopOfStack = ability.holdPriority &&
                            state.stack.lastOrNull()?.let { it in firstReqInfo.validTargets } == true
                        // "N damage divided as you choose among …" / "distribute N counters among …"
                        // — the division is part of activating the ability (CR 601.2d), so flag it
                        // here and let the client collect it after targeting, exactly as the cast
                        // path does for spells (Chandra, Flameshaper's −4; Ajani, Sleeper Agent's −3).
                        val division = AnnouncedDivision.ofActivation(ability.effect)
                        // A total that reads the activation's X (Huatli, Warrior Poet's −X: "X damage
                        // divided as you choose …") can't be priced before X is announced (CR 601.2b
                        // precedes 601.2d), so the offer carries the total for every X it may take.
                        val divisionByX = if (division != null && abilityHasXCost && abilityMaxAffordableX != null) {
                            (abilityMinX..abilityMaxAffordableX).associateWith { x ->
                                context.castPermissionUtils.divisionTotalAtActivation(state, division, ability, entityId, playerId, chosenX = x)
                            }.takeIf { byX -> byX.values.distinct().size > 1 }
                        } else null
                        result.add(LegalAction(
                            actionType = "ActivateAbility",
                            description = displayDescription,
                            action = activation,
                            validTargets = firstReqInfo.validTargets,
                            requiresTargets = true,
                            targetCount = firstReqInfo.maxTargets,
                            minTargets = firstReqInfo.minTargets,
                            targetDescription = firstReq.description,
                            targetRequirements = targetReqInfos.surfacedRequirements(),
                            xConstrainsTargetManaValue = targetReqInfos.size == 1 && firstReqInfo.xConstrainsManaValue,
                            xConstrainsTargetManaValueExactly = targetReqInfos.size == 1 && firstReqInfo.xConstrainsManaValueExactly,
                            xConstrainsTargetPower = targetReqInfos.size == 1 && firstReqInfo.xConstrainsPower,
                            xConstrainsTargetCount = targetReqInfos.size == 1 && firstReqInfo.xConstrainsCount,
                            xConstrainsTargetCountExactly = targetReqInfos.size == 1 && firstReqInfo.xConstrainsCountExactly,
                            additionalCostInfo = costInfo,
                            hasXCost = abilityHasXCost,
                            maxAffordableX = abilityMaxAffordableX,
                            minX = abilityMinX,
                            autoTapPreview = abilityAutoTapPreview,
                            manaCostString = abilityManaCostString,
                            hasConvoke = ability.hasConvoke,
                            convokeCreatures = abilityConvokeCreatures,
                            hasTapForGeneric = ability.hasWaterbend,
                            tapForGenericPermanents = abilityWaterbendPermanents,
                            tapForGenericLabel = TapForGeneric.WATERBEND.label.takeIf { ability.hasWaterbend },
                            holdPriority = holdPriorityForTopOfStack || holdForOwnSpellCost,
                            requiresDamageDistribution = division != null,
                            totalDamageToDistribute = division?.let {
                                context.castPermissionUtils.divisionTotalAtActivation(state, it, ability, entityId, playerId)
                            },
                            totalDamageByX = divisionByX,
                            minDamagePerTarget = division?.let(AnnouncedDivision::minPerTarget),
                            distributionUnit = division?.let(AnnouncedDivision::unit),
                            inertReason = abilityInertReason
                        ))
                    }
                } else {
                    result.add(LegalAction(
                        actionType = "ActivateAbility",
                        description = displayDescription,
                        action = activation,
                        additionalCostInfo = costInfo,
                        holdPriority = holdForOwnSpellCost,
                        hasXCost = abilityHasXCost,
                        maxAffordableX = abilityMaxAffordableX,
                        minX = abilityMinX,
                        autoTapPreview = abilityAutoTapPreview,
                        maxRepeatableActivations = maxRepeatableActivations,
                        manaCostString = abilityManaCostString,
                        hasConvoke = ability.hasConvoke,
                        convokeCreatures = abilityConvokeCreatures,
                        hasTapForGeneric = ability.hasWaterbend,
                        tapForGenericPermanents = abilityWaterbendPermanents,
                        tapForGenericLabel = TapForGeneric.WATERBEND.label.takeIf { ability.hasWaterbend },
                        inertReason = abilityInertReason
                    ))
                }

                // When forage can be paid both ways, the emission above used the primary (exile)
                // mode; emit a sibling legal action for the alternate (sacrifice) mode and label
                // both with their mode so the action menu offers the choice (the same multi-action
                // pattern used by the "OrPay" costs). Reuses the client's existing
                // ExileFromGraveyard / SacrificePermanent cost pickers — no new UI.
                if (forageModes.size > 1) {
                    val primaryMode = forageModes[0]
                    val alternateMode = forageModes[1]
                    val emitted = result.subList(forageEmissionStart, result.size).toList()
                    for ((offset, la) in emitted.withIndex()) {
                        if (la.action !is ActivateAbility || !la.affordable) continue
                        result[forageEmissionStart + offset] = la.copy(
                            description = "${la.description} — ${primaryMode.description}"
                        )
                        result.add(
                            la.copy(
                                description = "${la.description} — ${alternateMode.description}",
                                additionalCostInfo = alternateMode
                            )
                        )
                    }
                }
            }
        }
    }

    /** What paying an ability's cost asks of the player, as gathered by [selectCosts]. */
    private class CostSelection(
        val sacrificeTargets: List<EntityId>?,
        val sacrificeCost: CostAtom.Sacrifice?,
        val tapTargets: List<EntityId>?,
        val tapCost: CostAtom.TapPermanents?,
        val bounceTargets: List<EntityId>?,
        val bounceCost: CostAtom.ReturnToHand?,
        val hasForageCost: Boolean,
        val forageGraveyardCards: List<EntityId>,
        val forageFoodTargets: List<EntityId>,
        val blightCost: AbilityCost.Blight?,
        val blightCreatures: List<EntityId>,
        val discardCost: CostAtom.Discard?,
        val discardTargets: List<EntityId>?,
        val craftCost: AbilityCost.Craft?,
        val craftMaterials: List<EntityId>,
        val exileCost: CostAtom.ExileFrom?,
        val exileTargets: List<EntityId>?,
        val prebuiltCostInfo: AdditionalCostData?,
        val costAffordable: Boolean,
        val jointSacrifice: Boolean,
    )

    /**
     * Checks [effectiveCost] against the board and gathers the candidates for each choice it asks for.
     * Null when the ability isn't offered at all; an unaffordable one comes back with
     * [CostSelection.costAffordable] false.
     *
     * Kept out of [enumerateOwnPermanents] so both stay below HotSpot's 8000-byte limit for JIT
     * compilation (see MethodSizeTest).
     */
    private fun selectCosts(
        context: EnumerationContext,
        container: ComponentContainer,
        projected: ProjectedState,
        entityId: EntityId,
        ability: ActivatedAbility,
        effectiveCost: AbilityCost,
        abilityContext: com.wingedsheep.engine.mechanics.mana.SpellPaymentContext,
        granterId: EntityId?,
    ): CostSelection? {
        val state = context.state
        val playerId = context.playerId
        var sacrificeTargets: List<EntityId>? = null
        var sacrificeCost: CostAtom.Sacrifice? = null
        var tapTargets: List<EntityId>? = null
        var tapCost: CostAtom.TapPermanents? = null
        var bounceTargets: List<EntityId>? = null
        var bounceCost: CostAtom.ReturnToHand? = null
        var hasForageCost = false
        var forageGraveyardCards: List<EntityId> = emptyList()
        var forageFoodTargets: List<EntityId> = emptyList()
        var blightCost: AbilityCost.Blight? = null
        var blightCreatures: List<EntityId> = emptyList()
        var discardCost: CostAtom.Discard? = null
        var discardTargets: List<EntityId>? = null
        var craftCost: AbilityCost.Craft? = null
        var craftMaterials: List<EntityId> = emptyList()
        var exileCost: CostAtom.ExileFrom? = null
        var exileTargets: List<EntityId>? = null
        var prebuiltCostInfo: AdditionalCostData? = null
        var costAffordable = true

        if (!com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment.canAffordAbility(state, playerId, effectiveCost)) return null

        // Several sacrifice atoms in one cost ("Sacrifice a Swamp and a Forest") need one
        // disjoint assignment — a lone Swamp Forest dual pays one atom, not both. Each
        // atom's own count check below can't see that, so gate the whole cost here.
        val jointSacrifice = SacrificeCostAssignment.isJoint(effectiveCost)
        if (jointSacrifice && !SacrificeCostAssignment.hasDisjointAssignment(
                SacrificeCostAssignment.groups(state, effectiveCost, playerId, entityId, context.predicateEvaluator)
            )
        ) return null

        // The costs only the composite branch below selects for, standing alone ("Forage: …").
        val cost = when (effectiveCost) {
            is AbilityCost.Forage, is AbilityCost.TapXPermanents, is AbilityCost.Craft -> AbilityCost.Composite(listOf(effectiveCost))
            else -> effectiveCost
        }
        when (cost) {
            is AbilityCost.Tap -> {
                if (container.has<TappedComponent>()) return null
                if (projected.isCreature(entityId) &&
                    SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, projected)
                ) return null
            }
            // The untap symbol, CR 302.6's other half. Mirrors the `{T}` branch with the
            // tapped-check inverted — `{Q}` needs a *tapped* permanent to untap — so the
            // enumerator and `ActivateAbilityHandler`'s authoritative re-check agree.
            is AbilityCost.Untap -> {
                if (!container.has<TappedComponent>()) return null
                if (projected.isCreature(entityId) &&
                    SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, projected)
                ) return null
            }
            is AbilityCost.TapAttachedCreature -> {
                val attachedId = container.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId
                if (attachedId == null) return null
                val attachedEntity = state.getEntity(attachedId) ?: return null
                if (attachedEntity.has<TappedComponent>()) return null
            }
            // "Tap <the granting Equipment>" — an already-tapped (or departed) granter makes
            // the whole granted ability unactivatable (Fishing Pole).
            is AbilityCost.TapGrantingPermanent -> {
                if (!granterIsUntapped(state, granterId)) return null
            }
            // "Sacrifice <the granting permanent>" — unpayable while no cost may sacrifice it.
            is AbilityCost.SacrificeGrantingPermanent -> {
                if (!granterIsSacrificeable(state, granterId)) return null
            }
            // "Remove all aim counters from Hankyu" names the granter just as "Tap Fishing
            // Pole" does; it must still be there, though with no counters it pays nothing.
            is AbilityCost.RemoveAllCounters -> {
                if (cost.fromGrantingPermanent &&
                    granterId?.let { it in state.getBattlefield() } != true
                ) return null
            }
            is AbilityCost.Atom -> when (val atom = cost.atom) {
                is CostAtom.Mana -> {
                    if (!context.manaSolver.canPay(state, playerId, atom.cost, precomputedSources = context.availableManaSources, spellContext = abilityContext)) {
                        // If the ability has convoke or waterbend, check if the tap-to-pay
                        // helpers close the affordability gap.
                        val affordableViaConvoke = ability.hasConvoke &&
                            context.costUtils.canAffordWithConvoke(
                                state, playerId, atom.cost,
                                context.costUtils.findConvokeCreatures(state, playerId),
                                precomputedSources = context.availableManaSources,
                                spellContext = abilityContext
                            )
                        val affordableViaWaterbend = ability.hasWaterbend &&
                            context.costUtils.canAffordWithTapForGeneric(
                                state, playerId, atom.cost,
                                context.costUtils.findTapForGenericPermanents(state, playerId, TapForGeneric.WATERBEND),
                                precomputedSources = context.availableManaSources,
                                spellContext = abilityContext
                            )
                        if (!affordableViaConvoke && !affordableViaWaterbend) {
                            costAffordable = false
                        }
                    }
                }
                is CostAtom.Sacrifice -> {
                    sacrificeCost = atom
                    sacrificeTargets = context.costUtils.findAbilitySacrificeTargets(
                        state, playerId, atom.filter, if (atom.excludeSelf) entityId else null, sourceId = entityId
                    )
                    if (sacrificeTargets.size < atom.count) return null
                }
                is CostAtom.VariablePermanents -> {
                    // "Exile one or more other [filter] you control …" (Fabrication Foundry).
                    // Affordable when at least minCount eligible permanents exist; the player
                    // picks which during activation (the handler pauses). Same candidate pool
                    // as a sacrifice cost.
                    val eligible = context.costUtils.findVariablePermanentCostTargets(
                        state, playerId, atom, if (atom.excludeSelf) entityId else null, sourceId = entityId
                    )
                    if (eligible.size < atom.minCount) return null
                    // A total-power floor (Mossbridge Troll's "total power 10 or more")
                    // must be reachable too, or the activation can't be completed.
                    if (atom.minMeasure > 0 &&
                        !VariablePermanentsCost.canPay(state, playerId, atom, entityId, predicateEvaluator)
                    ) return null
                }
                is CostAtom.ReturnToHand -> {
                    bounceCost = atom
                    bounceTargets = context.costUtils.findAbilityBounceTargets(state, playerId, atom.filter, atom.youControl)
                    if (bounceTargets.size < atom.count) return null
                }
                is CostAtom.TapPermanents -> {
                    tapCost = atom
                    tapTargets = SharedCreatureTypeTapCost.eligible(
                        state, atom,
                        context.costUtils.findTapCostTargets(
                            state, playerId, atom,
                            if (atom.excludeSelf) entityId else null
                        )
                    )
                    if (tapTargets.size < atom.count) return null
                }
                // The activation handler asks for the cards and their order.
                is CostAtom.PutOnLibrary -> {
                    if (PutOnLibraryCost.candidates(state, playerId, entityId, atom, context.predicateEvaluator).size < atom.count) return null
                }
                is CostAtom.Discard -> {
                    val targets = SameNameDiscardCost.eligible(
                        state, atom, context.costUtils.findDiscardTargets(state, playerId, atom.filter)
                    )
                    if (targets.size < atom.count) return null
                    // Random discard is paid automatically at cost time — no player selection.
                    if (!atom.random) {
                        discardCost = atom
                        discardTargets = targets
                    }
                }
                is CostAtom.ExileFrom -> {
                    val targets = context.costUtils.findExileTargets(
                        state, playerId, atom,
                        excludeSelfId = if (atom.excludeSelf) entityId else null
                    )
                    if (targets.size < atom.count) return null
                    if (atom.distinctNames &&
                        CostPaymentService.distinctNameCount(state, targets) < atom.count
                    ) return null
                    exileCost = atom
                    exileTargets = targets
                }
                // CR 701.59b — the ability isn't activatable unless the graveyard's total
                // mana value reaches N, so an unreachable threshold drops the action
                // entirely rather than surfacing an unpayable one.
                is CostAtom.CollectEvidence -> {
                    prebuiltCostInfo = com.wingedsheep.engine.handlers.costs
                        .CollectEvidenceResolver.costInfo(
                            state, playerId,
                            com.wingedsheep.engine.handlers.costs.CostAtomAmounts
                                .evaluate(state, atom.amount),
                            predicateEvaluator = context.predicateEvaluator,
                        )
                        ?: return null
                }
                // Same fail-closed shape as collect evidence over a filtered pool: when the
                // matching graveyard cards can't reach the floor the action is dropped
                // entirely rather than offered and rejected at payment.
                is CostAtom.ExileFromGraveyardForTotal -> {
                    prebuiltCostInfo = com.wingedsheep.engine.handlers.costs
                        .GraveyardTotalExileResolver.costInfo(state, playerId, atom, excludeCardId = entityId.takeIf { atom.excludeSelf }, predicateEvaluator = context.predicateEvaluator)
                        ?: return null
                }
                // Pay life gates on payability (CR 119.4 / 119.8, and a cost-scoped
                // prohibition such as Karn's Sylex) but takes no selection.
                is CostAtom.PayLife -> {
                    if (!com.wingedsheep.engine.handlers.costs.CostAtomAmounts.canPayLife(state, playerId, com.wingedsheep.engine.handlers.costs.CostAtomAmounts.life(state, atom, playerId, predicateEvaluator, entityId), LifePaymentPurpose.ACTIVATE_ABILITY)) return null
                }
                // Putting counters on the source costs nothing the player must have — only
                // a source that can't have counters put on it (Solemnity) can't pay it
                // (CR 614.17b).
                is CostAtom.PutCountersOnSelf -> {
                    if (!state.projectedState.canReceiveCounters(entityId, atom.counterType)) return null
                }
                // CR 118.3 — unpayable with too few matching (for a shared-color reveal,
                // same-colored) cards in hand. The choice of cards is raised by
                // ActivateAbilityHandler as a pause, so nothing to surface.
                is CostAtom.RevealFromHand -> {
                    if (SharedColorRevealCost.eligible(
                            state, atom, context.costUtils.findDiscardTargets(state, playerId, atom.filter)
                        ).size < atom.count
                    ) return null
                }
                // PayCost-only (Tourach's Chant); no activated ability pays it, so there is
                // nothing to enumerate.
                is CostAtom.PutCountersOnPermanent,
                // Always payable and takes no selection: every card goes, and an empty hand
                // discards nothing (CR 118.3). Never gates enumeration.
                is CostAtom.DiscardHand -> {}
                // Same for sacrificing every matching permanent: controlling none of them
                // sacrifices nothing.
                is CostAtom.SacrificeAll -> {
                    // ...unless one of them is a permanent no cost may sacrifice.
                    if (!context.costUtils.canPaySacrificeAll(state, playerId, atom, entityId)) return null
                }
                // Gated above, before this `when` — only the chooser is offered the
                // ability at all — and it takes no enumeration-time selection.
                is CostAtom.RevealChosenOpponent, is CostAtom.RevealNotedCreatureType -> {}
                // "Unattach this Equipment" (Sunforger). No selection — the source detaches
                // from whatever it is on — but a *real* affordability gate: the ability is
                // not offered while the Equipment is unattached (its own 2020-08-07 ruling).
                // The granter-scoped form (Toralf's Hammer) gates on the granting
                // Equipment instead of the host that has the ability.
                is CostAtom.Unattach -> {
                    if (!unattachSubjectIsAttached(state, atom, entityId, granterId)) return null
                }
                // CR 701.17b — a mill cost is unpayable when the library holds fewer cards.
                // No selection: the milled cards are the top of the library.
                is CostAtom.Mill -> {
                    if (state.getZone(ZoneKey(playerId, Zone.LIBRARY)).size < atom.count) return null
                }
                // CR 118.3 — likewise for exiling the top N: a library too shallow to pay
                // makes the ability unactivatable, it does not exile what's left.
                is CostAtom.ExileTopOfLibrary -> {
                    if (state.getZone(ZoneKey(playerId, Zone.LIBRARY)).size < atom.count) return null
                }
                is CostAtom.PayPlayerCounters -> {
                    val needed = CostAtomAmounts.evaluate(state, atom.amount)
                    if (PlayerCounterPayment.available(
                            state, playerId, atom.counterType) < needed) return null
                }
                is CostAtom.RemoveCounters -> {
                    val needed = when (val count = atom.count) {
                        is com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed -> count.amount
                        else -> 0
                    }
                    if (atom.self) {
                        val available = com.wingedsheep.engine.mechanics.cost.CounterRemovalPool.countersOn(state, entityId, atom.counterType)
                        if (needed > 0 && available < needed) return null
                    } else if (needed > 0) {
                        val available = context.costUtils.buildRemoveCountersPermanents(
                            state, playerId, atom, entityId
                        ).sumOf { it.availableCounters }
                        if (available < needed) return null
                    }
                }
            }
            is AbilityCost.SacrificeChosenCreatureType -> {
                val chosenType = container.chosenCreatureType()
                if (chosenType == null) return null
                val dynamicFilter = GameObjectFilter.Creature.withSubtype(chosenType)
                sacrificeCost = CostAtom.Sacrifice(dynamicFilter)
                sacrificeTargets = context.costUtils.findAbilitySacrificeTargets(state, playerId, dynamicFilter, sourceId = entityId)
                if (sacrificeTargets.isEmpty()) return null
            }
            is AbilityCost.SacrificeSelf -> {
                // Source must be on battlefield (always true when iterating battlefield)
                if (!com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, entityId)) return null
                sacrificeTargets = listOf(entityId)
            }
            is AbilityCost.Blight -> {
                blightCost = cost
                blightCreatures = projected.getBattlefieldControlledBy(playerId)
                    .filter { projected.isCreature(it) && projected.canReceiveCounters(it, CounterType.MINUS_ONE_MINUS_ONE) }
                if (blightCreatures.isEmpty()) return null
            }
            is AbilityCost.ExileXFromGraveyard -> {
                // A bare exile-X cost whose X can't be 0 needs that many matching cards.
                if (ability.minimumXValue > 0 && context.costUtils.exileXCandidateCount(
                        state, playerId, cost, entityId
                    ) < ability.minimumXValue
                ) return null
            }
            is AbilityCost.DiscardLastDrawnThisTurn -> {
                // No player choice — engine picks the tracked entity at payment. Gate the
                // ability if the controller hasn't drawn a card this turn or the tracked
                // card has since left their hand (Jandor's Ring's "if you do not have the
                // card still in your hand, you can't pay the cost" ruling).
                val tracked = state.lastCardDrawnThisTurnByPlayer[playerId] ?: return null
                if (tracked !in state.getZone(ZoneKey(playerId, Zone.HAND))) return null
            }
            is AbilityCost.Composite -> {
                val compositeCost = cost
                var costCanBePaid = true
                // If composite cost includes Tap, exclude the source from mana solving
                val hasTapCost = compositeCost.costs.any { it is AbilityCost.Tap }
                val excludeFromMana = if (hasTapCost) setOf(entityId) else emptySet()
                for (subCost in compositeCost.costs) {
                    when (subCost) {
                        is AbilityCost.Tap -> {
                            if (container.has<TappedComponent>()) {
                                costCanBePaid = false
                                break
                            }
                            if (projected.isCreature(entityId) &&
                                SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, projected)
                            ) {
                                costCanBePaid = false
                                break
                            }
                        }
                        // `{Q}` as one sub-cost, the mirror of the bare `Untap` branch
                        // above: CR 302.6 gates the untap symbol exactly as it gates the
                        // tap symbol, and the permanent must be tapped to untap it. Without
                        // this the enumerator would offer an activation that
                        // `ActivateAbilityHandler`'s authoritative re-check then rejects.
                        is AbilityCost.Untap -> {
                            if (!container.has<TappedComponent>()) {
                                costCanBePaid = false
                                break
                            }
                            if (projected.isCreature(entityId) &&
                                SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, projected)
                            ) {
                                costCanBePaid = false
                                break
                            }
                        }
                        is AbilityCost.Atom -> when (val atom = subCost.atom) {
                            is CostAtom.Mana -> {
                                if (!context.manaSolver.canPay(state, playerId, atom.cost, excludeSources = excludeFromMana, precomputedSources = context.availableManaSources, spellContext = abilityContext)) {
                                    // If the ability has convoke or waterbend, check with the tap-to-pay helpers.
                                    val affordableViaConvoke = ability.hasConvoke &&
                                        context.costUtils.canAffordWithConvoke(
                                            state, playerId, atom.cost,
                                            context.costUtils.findConvokeCreatures(state, playerId),
                                            precomputedSources = context.availableManaSources,
                                            spellContext = abilityContext
                                        )
                                    val affordableViaWaterbend = ability.hasWaterbend &&
                                        context.costUtils.canAffordWithTapForGeneric(
                                            state, playerId, atom.cost,
                                            context.costUtils.findTapForGenericPermanents(state, playerId, TapForGeneric.WATERBEND),
                                            precomputedSources = context.availableManaSources,
                                            spellContext = abilityContext
                                        )
                                    if (!affordableViaConvoke && !affordableViaWaterbend) {
                                        costCanBePaid = false
                                        break
                                    }
                                }
                            }
                            is CostAtom.Sacrifice -> {
                                sacrificeCost = atom
                                sacrificeTargets = context.costUtils.findAbilitySacrificeTargets(
                                    state, playerId, atom.filter, if (atom.excludeSelf) entityId else null, sourceId = entityId
                                )
                                if (sacrificeTargets.size < atom.count) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            is CostAtom.VariablePermanents -> {
                                // "Exile one or more other [filter] you control …" as one leg
                                // of a composite cost (Fabrication Foundry's {2}{W}, {T},
                                // Exile …). Affordable when at least minCount eligible
                                // permanents exist; the player picks which during activation.
                                val eligible = context.costUtils.findVariablePermanentCostTargets(
                                    state, playerId, atom, if (atom.excludeSelf) entityId else null, sourceId = entityId
                                )
                                if (eligible.size < atom.minCount ||
                                    (atom.minMeasure > 0 &&
                                        !VariablePermanentsCost.canPay(state, playerId, atom, entityId, predicateEvaluator))
                                ) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            is CostAtom.TapPermanents -> {
                                tapCost = atom
                                tapTargets = SharedCreatureTypeTapCost.eligible(
                                    state, atom,
                                    context.costUtils.findTapCostTargets(
                                        state, playerId, atom,
                                        // Paying {T} taps the source, so it can't also be one
                                        // of the "untapped" permanents (cohort, Loam Dryad).
                                        if (atom.excludeSelf || hasTapCost) entityId else null
                                    )
                                )
                                if (tapTargets.size < atom.count) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            is CostAtom.ReturnToHand -> {
                                bounceCost = atom
                                bounceTargets = context.costUtils.findAbilityBounceTargets(state, playerId, atom.filter, atom.youControl)
                                if (bounceTargets.size < atom.count) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            // CR 701.59b — see the top-level branch.
                            is CostAtom.CollectEvidence -> {
                                prebuiltCostInfo = com.wingedsheep.engine.handlers.costs
                                    .CollectEvidenceResolver
                                    .costInfo(
                                        state, playerId,
                                        com.wingedsheep.engine.handlers.costs
                                            .CostAtomAmounts.evaluate(state, atom.amount),
                                        predicateEvaluator = context.predicateEvaluator,
                                    )
                                if (prebuiltCostInfo == null) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            // See the top-level branch.
                            is CostAtom.ExileFromGraveyardForTotal -> {
                                prebuiltCostInfo = com.wingedsheep.engine.handlers.costs
                                    .GraveyardTotalExileResolver
                                    .costInfo(state, playerId, atom, excludeCardId = entityId.takeIf { atom.excludeSelf }, predicateEvaluator = context.predicateEvaluator)
                                if (prebuiltCostInfo == null) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            is CostAtom.ExileFrom -> {
                                // Filter the source zone by the cost's GameObjectFilter so the
                                // payability check matches what CostHandler will see, and so
                                // we can surface the matching cards to the UI via
                                // AdditionalCostData.validExileTargets (the picker prompt
                                // for Rust Harvester's "Exile an artifact card from your
                                // graveyard" cost).
                                // The atom's own pool flags have to ride along: Night Soil
                                // pays "{1}, Exile two creature cards from a single
                                // graveyard" as a *composite* cost, and dropping
                                // `anyPlayersZone` here narrowed the picker to the
                                // activating player's graveyard — an opponent's cards were
                                // legal payment the UI never offered.
                                val targets = context.costUtils.findExileTargets(
                                    state, playerId, atom,
                                    excludeSelfId = if (atom.excludeSelf) entityId else null
                                )
                                if (targets.size < atom.count || (atom.distinctNames &&
                                        CostPaymentService.distinctNameCount(state, targets) < atom.count)
                                ) {
                                    costCanBePaid = false
                                    break
                                }
                                exileCost = atom
                                exileTargets = targets
                            }
                            is CostAtom.PutOnLibrary -> {
                                if (PutOnLibraryCost.candidates(state, playerId, entityId, atom, context.predicateEvaluator).size < atom.count) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            is CostAtom.Discard -> {
                                val targets = SameNameDiscardCost.eligible(
                                    state, atom, context.costUtils.findDiscardTargets(state, playerId, atom.filter)
                                )
                                if (targets.size < atom.count) {
                                    costCanBePaid = false
                                    break
                                }
                                // Random discard is paid automatically at cost time — no player selection.
                                if (!atom.random) {
                                    discardCost = atom
                                    discardTargets = targets
                                }
                            }
                            // See the top-level branch: life gates on payability.
                            is CostAtom.PayLife -> {
                                if (!com.wingedsheep.engine.handlers.costs.CostAtomAmounts.canPayLife(state, playerId, com.wingedsheep.engine.handlers.costs.CostAtomAmounts.life(state, atom, playerId, predicateEvaluator, entityId), LifePaymentPurpose.ACTIVATE_ABILITY)) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            // See the top-level branch: a source that can't have counters put on it.
                            is CostAtom.PutCountersOnSelf -> {
                                if (!state.projectedState.canReceiveCounters(entityId, atom.counterType)) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            // See the top-level branch: a hand gate, choice via pause.
                            is CostAtom.RevealFromHand -> {
                                if (SharedColorRevealCost.eligible(
                                        state, atom, context.costUtils.findDiscardTargets(state, playerId, atom.filter)
                                    ).size < atom.count
                                ) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            is CostAtom.PutCountersOnPermanent,
                            // See the top-level branch: always payable, nothing to select.
                            is CostAtom.DiscardHand -> {}
                            is CostAtom.SacrificeAll -> {
                                if (!context.costUtils.canPaySacrificeAll(state, playerId, atom, entityId)) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            // See the top-level branch: gated before the `when`.
                            is CostAtom.RevealChosenOpponent, is CostAtom.RevealNotedCreatureType -> {}
                            // See the top-level branch: unpayable while unattached.
                            is CostAtom.Unattach -> {
                                if (!unattachSubjectIsAttached(state, atom, entityId, granterId)) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            // CR 701.17b — a mill cost is unpayable when the library holds
                            // fewer cards. No selection: the milled cards are the top.
                            is CostAtom.Mill -> {
                                if (state.getZone(ZoneKey(playerId, Zone.LIBRARY)).size < atom.count) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            // CR 118.3 — same gate for exiling the top N.
                            is CostAtom.ExileTopOfLibrary -> {
                                if (state.getZone(ZoneKey(playerId, Zone.LIBRARY)).size < atom.count) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            is CostAtom.PayPlayerCounters -> {
                                val needed = CostAtomAmounts.evaluate(state, atom.amount)
                                if (PlayerCounterPayment.available(
                                        state, playerId, atom.counterType) < needed) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                            is CostAtom.RemoveCounters -> {
                                val needed = when (val count = atom.count) {
                                    is com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed -> count.amount
                                    else -> 0
                                }
                                val available = if (atom.self) {
                                    com.wingedsheep.engine.mechanics.cost.CounterRemovalPool.countersOn(state, entityId, atom.counterType)
                                } else {
                                    context.costUtils.buildRemoveCountersPermanents(
                                        state, playerId, atom, entityId
                                    ).sumOf { it.availableCounters }
                                }
                                if (needed > 0 && available < needed) {
                                    costCanBePaid = false
                                    break
                                }
                            }
                        }
                        is AbilityCost.SacrificeChosenCreatureType -> {
                            val chosenType = container.chosenCreatureType()
                            if (chosenType == null) {
                                costCanBePaid = false
                                break
                            }
                            val dynamicFilter = GameObjectFilter.Creature.withSubtype(chosenType)
                            sacrificeCost = CostAtom.Sacrifice(dynamicFilter)
                            sacrificeTargets = context.costUtils.findAbilitySacrificeTargets(state, playerId, dynamicFilter, sourceId = entityId)
                            if (sacrificeTargets.isEmpty()) {
                                costCanBePaid = false
                                break
                            }
                        }
                        is AbilityCost.SacrificeSelf -> {
                            // Source must be on battlefield (always true when iterating battlefield)
                            if (!com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, entityId)) {
                                costCanBePaid = false
                                break
                            }
                            sacrificeTargets = listOf(entityId)
                        }
                        is AbilityCost.TapAttachedCreature -> {
                            val attachedId = container.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId
                            if (attachedId == null) {
                                costCanBePaid = false
                                break
                            }
                            val attachedEntity = state.getEntity(attachedId)
                            if (attachedEntity == null || attachedEntity.has<TappedComponent>()) {
                                costCanBePaid = false
                                break
                            }
                        }
                        // "Tap <the granting Equipment>" as one sub-cost of a composite —
                        // "{1}, {T}, Tap Fishing Pole:".
                        is AbilityCost.TapGrantingPermanent -> {
                            if (!granterIsUntapped(state, granterId)) {
                                costCanBePaid = false
                                break
                            }
                        }
                        is AbilityCost.SacrificeGrantingPermanent -> {
                            if (!granterIsSacrificeable(state, granterId)) {
                                costCanBePaid = false
                                break
                            }
                        }
                        // "{T}, Remove all aim counters from Hankyu:" — the granter must
                        // still be on the battlefield to have its counters removed.
                        is AbilityCost.RemoveAllCounters -> {
                            if (subCost.fromGrantingPermanent &&
                                granterId?.let { it in state.getBattlefield() } != true
                            ) {
                                costCanBePaid = false
                                break
                            }
                        }
                        is AbilityCost.Forage -> {
                            // Forage: can exile 3 from graveyard OR sacrifice a Food
                            val graveyardZone = ZoneKey(playerId, Zone.GRAVEYARD)
                            val graveyardCards = state.getZone(graveyardZone)
                            val projected = state.projectedState
                            val foods = state.getBattlefield().filter { permId ->
                                state.getEntity(permId) ?: return@filter false
                                projected.getController(permId) == playerId &&
                                    projected.hasSubtype(permId, com.wingedsheep.sdk.core.Subtype.FOOD.value)
                            }
                            if (graveyardCards.size < 3 && foods.isEmpty()) {
                                costCanBePaid = false
                                break
                            }
                            hasForageCost = true
                            forageGraveyardCards = graveyardCards
                            forageFoodTargets = foods
                        }
                        is AbilityCost.Blight -> {
                            blightCost = subCost
                            blightCreatures = projected.getBattlefieldControlledBy(playerId)
                                .filter { projected.isCreature(it) && projected.canReceiveCounters(it, CounterType.MINUS_ONE_MINUS_ONE) }
                            if (blightCreatures.isEmpty()) {
                                costCanBePaid = false
                                break
                            }
                        }
                        is AbilityCost.DiscardLastDrawnThisTurn -> {
                            val tracked = state.lastCardDrawnThisTurnByPlayer[playerId]
                            if (tracked == null || tracked !in state.getZone(ZoneKey(playerId, Zone.HAND))) {
                                costCanBePaid = false
                                break
                            }
                        }
                        is AbilityCost.ExileXFromGraveyard -> {
                            // The upper bound is the maxAffordableX cap below. An ability
                            // whose X can't be 0 ("Exile one or more creature cards from
                            // your graveyard", Corpseweft) also needs that many to exist.
                            if (ability.minimumXValue > 0 && context.costUtils.exileXCandidateCount(
                                    state, playerId, subCost, entityId
                                ) < ability.minimumXValue
                            ) {
                                costCanBePaid = false
                                break
                            }
                        }
                        is AbilityCost.TapXPermanents -> {
                            // TapXPermanents: validated via maxAffordableX cap below
                            // Also provide tap targets for the UI
                            tapTargets = context.costUtils.findAbilityTapTargets(
                                state, playerId, subCost.filter,
                                excludeEntityId = ability.cost.tapXExcludedSource(entityId), sourceId = entityId
                            )
                        }
                        is AbilityCost.Craft -> {
                            // Combined BF+GY material pool (CR 702.167a-b). Records the cost
                            // and full candidate list so the UI can render BF + GY side-by-side.
                            val battlefieldMaterials = projected.getBattlefieldControlledBy(playerId)
                                .filter { it != entityId }
                                .filter { context.predicateEvaluator.matches(state, projected, it, subCost.filter, com.wingedsheep.engine.handlers.PredicateContext(controllerId = playerId)) }
                            val graveyardMaterials = state.getZone(ZoneKey(playerId, Zone.GRAVEYARD))
                                .filter { context.predicateEvaluator.matches(state, state.projectedState, it, subCost.filter, com.wingedsheep.engine.handlers.PredicateContext(controllerId = playerId)) }
                            val allMaterials = battlefieldMaterials + graveyardMaterials
                            if (allMaterials.size < subCost.minCount ||
                                (subCost.sharedCardType && com.wingedsheep.engine.handlers.costs.CraftSlotMatching
                                    .sharedTypes(state, allMaterials, subCost.minCount).isEmpty())
                            ) {
                                costCanBePaid = false
                                break
                            }
                            // Heterogeneous per-slot craft (Throne of the Grim Captain): only
                            // offer the ability when the candidate pool can actually cover every
                            // slot (four Vampires don't satisfy Dinosaur/Merfolk/Pirate/Vampire).
                            if (subCost.slots.isNotEmpty() &&
                                !com.wingedsheep.engine.handlers.costs.CraftSlotMatching.canSatisfyAllSlots(
                                    subCost.slots, allMaterials
                                ) { materialId, slotFilter ->
                                    context.predicateEvaluator.matches(
                                        state, projected, materialId, slotFilter,
                                        com.wingedsheep.engine.handlers.PredicateContext(controllerId = playerId)
                                    )
                                }
                            ) {
                                costCanBePaid = false
                                break
                            }
                            craftCost = subCost
                            craftMaterials = allMaterials
                        }
                        else -> {}
                    }
                }
                // "Exile a card … and pay its mana cost" (Back from the Brink): the card
                // picked sets the price, so the picker offers only the cards whose cost is
                // affordable, and with none the activation is unaffordable.
                if (costCanBePaid && exileTargets != null &&
                    ExiledCardManaCostPricing.pricesByExiledCard(compositeCost)
                ) {
                    exileTargets = ExiledCardManaCostPricing.affordable(
                        state, playerId, compositeCost, exileTargets, context.manaSolver,
                        excludeSources = excludeFromMana, spellContext = abilityContext,
                        precomputedSources = context.availableManaSources,
                    )
                    if (exileTargets.size < (exileCost?.count ?: 1)) costCanBePaid = false
                }
                if (!costCanBePaid) costAffordable = false
            }
            else -> {}
        }
        return CostSelection(
            sacrificeTargets,
            sacrificeCost,
            tapTargets,
            tapCost,
            bounceTargets,
            bounceCost,
            hasForageCost,
            forageGraveyardCards,
            forageFoodTargets,
            blightCost,
            blightCreatures,
            discardCost,
            discardTargets,
            craftCost,
            craftMaterials,
            exileCost,
            exileTargets,
            prebuiltCostInfo,
            costAffordable,
            jointSacrifice,
        )
    }

    /**
     * Check for "any player may activate" abilities on opponent's permanents (e.g., Lethal Vapors).
     */
    private fun enumerateAnyPlayerMayAbilities(context: EnumerationContext, result: MutableList<LegalAction>) {
        val state = context.state
        val playerId = context.playerId
        val projected = context.projected

        val opponentPermanents = state.getOpponents(playerId)
            .flatMap { projected.getBattlefieldControlledBy(it) }

        for (entityId in opponentPermanents) {
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue
            if (container.has<FaceDownComponent>()) continue
            if (projected.hasLostAllAbilities(entityId)) continue
            if (context.castPermissionUtils.isActivationPrevented(state, entityId, playerId)) continue
            if (context.castPermissionUtils.isActivationPreventedForPlayer(state, entityId, playerId)) continue

            // By definition id, not name — see enumerateOwnPermanents. An opponent's renamed copy
            // of a "any player may activate" permanent must still offer its ability.
            // Null for an inline token, whose own abilities are its CardComponent's copiable text.
            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)
            val anyPlayerAbilities = com.wingedsheep.engine.state.components.identity.ownActivatedAbilities(cardComponent, cardDef, classLevel = null).filter { ability ->
                !ability.isManaAbility && ability.activateFromZone == Zone.BATTLEFIELD &&
                    LegalityKernel.anyPlayerMay(ability)
            }
            if (anyPlayerAbilities.isEmpty()) continue

            val textReplacement = TextChanges.merge(context.globalTextChanges, container.get<TextReplacementComponent>())

            val tapAbilitiesPrevented by lazy(LazyThreadSafetyMode.NONE) {
                context.castPermissionUtils.isActivationPrevented(state, entityId, playerId, hasTapSymbol = true)
            }
            for (ability in anyPlayerAbilities) {
                if (ability.cost.hasTapCost() && tapAbilitiesPrevented) continue
                if (ability.effect is ModalEffect) {
                    val picker = com.wingedsheep.engine.handlers.actions.ability.ActivationModalChoices(
                        com.wingedsheep.engine.handlers.TargetFinder(context.predicateEvaluator), context.conditionEvaluator)
                    if (picker.validate(state, ActivateAbility(playerId, entityId, ability.id), ability.effect) != null) continue
                }

                // "Only as a sorcery" is timed for the activating player — their turn, their main
                // phase (Detention Vortex) — mirroring ActivationValidator.checkSorcerySpeedTiming.
                if (ability.timing == TimingRule.SorcerySpeed && !context.canPlaySorcerySpeed) continue

                // Kang the Conqueror's turn-scoped power-up lockout applies to every player, so it
                // also covers an "any player may activate" power-up on an opponent's permanent.
                if (context.castPermissionUtils.isPowerUpActivationRestricted(state, ability)) continue

                // A cost naming a mana cost (Merseine's "enchanted creature's mana cost", payable by
                // the opponent whose creature is trapped) is priced before the shape check below,
                // which only recognises plain atoms — as enumerateOwnPermanents does.
                val effectiveCost = context.castPermissionUtils.lowerReferencedManaCost(
                    state, entityId,
                    if (textReplacement != null) ability.cost.applyTextReplacement(textReplacement) else ability.cost
                )

                // Check cost payability (Free cost always passes)
                val anyPlayerAbilityContext = com.wingedsheep.engine.mechanics.mana.buildAbilityPaymentContext(cardComponent, projected, entityId, ability, playerId)
                var discardCost: CostAtom.Discard? = null
                var discardTargets: List<EntityId>? = null
                var sacrificeCost: CostAtom.Sacrifice? = null
                var sacrificeTargets: List<EntityId>? = null
                val anyPlayerManaCostString = when (effectiveCost) {
                    is AbilityCost.Free -> null
                    is AbilityCost.Atom -> {
                        when (val atom = effectiveCost.atom) {
                            is CostAtom.Discard -> {
                                val targets = SameNameDiscardCost.eligible(
                                    state, atom, context.costUtils.findDiscardTargets(state, playerId, atom.filter)
                                )
                                if (targets.size < atom.count) continue
                                if (!atom.random) {
                                    discardCost = atom
                                    discardTargets = targets
                                }
                                null
                            }
                            is CostAtom.PayLife -> {
                                val life = com.wingedsheep.engine.handlers.costs.CostAtomAmounts.life(
                                    state, atom, playerId, context.predicateEvaluator, entityId
                                )
                                if (!com.wingedsheep.engine.handlers.costs.CostAtomAmounts.canPayLife(
                                        state, playerId, life, LifePaymentPurpose.ACTIVATE_ABILITY
                                    )
                                ) continue
                                null
                            }
                            else -> {
                                val mana = com.wingedsheep.engine.mechanics.mana.LifePayableMana.apply(
                                    state, context.cardRegistry, playerId, effectiveCost.manaCostOrNull ?: continue
                                )
                                if (!context.manaSolver.canPay(state, playerId, mana, precomputedSources = context.availableManaSources, spellContext = anyPlayerAbilityContext)) continue
                                mana.toString()
                            }
                        }
                    }
                    is AbilityCost.Composite -> {
                        // The activating player pays both parts from their own resources.
                        if (effectiveCost.costs.size != 2) continue
                        val mana = effectiveCost.costs.firstNotNullOfOrNull { it.manaCostOrNull } ?: continue
                        val selection = selectCosts(
                            context, container, projected, entityId, ability, effectiveCost,
                            anyPlayerAbilityContext, granterId = null
                        ) ?: continue
                        if (!selection.costAffordable) continue
                        sacrificeCost = selection.sacrificeCost ?: continue
                        sacrificeTargets = selection.sacrificeTargets ?: continue
                        mana.toString()
                    }
                    else -> continue // Other costs on opponent's permanents not yet supported
                }

                val costInfo = buildAdditionalCostInfo(
                    ability, null, null, false, sacrificeTargets, sacrificeCost, null, null, emptyList(),
                    discardCost = discardCost, discardTargets = discardTargets
                )?.let { SameNameDiscardCost.withNameGroups(state, it) }

                // Check activation restrictions
                if (!context.legality.activationRestrictionsMet(state, playerId, entityId, ability)) continue

                // Check target requirements
                val targetReqs = ability.targetRequirements.applyTextReplacement(textReplacement)
                if (targetReqs.isNotEmpty()) {
                    val targetReqInfos = context.targetUtils.buildTargetInfos(state, playerId, targetReqs, sourceId = entityId, targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY)

                    if (!context.targetUtils.allRequirementsSatisfied(targetReqInfos)) continue

                    val firstReq = targetReqs.first()
                    val firstReqInfo = targetReqInfos.first()
                    result.add(LegalAction(
                        actionType = "ActivateAbility",
                        description = ability.description,
                        action = ActivateAbility(playerId, entityId, ability.id),
                        validTargets = firstReqInfo.validTargets,
                        requiresTargets = true,
                        targetCount = firstReqInfo.maxTargets,
                        minTargets = firstReqInfo.minTargets,
                        targetDescription = firstReq.description,
                        targetRequirements = targetReqInfos.surfacedRequirements(),
                        manaCostString = anyPlayerManaCostString,
                        additionalCostInfo = costInfo
                    ))
                } else {
                    result.add(LegalAction(
                        actionType = "ActivateAbility",
                        description = ability.description,
                        action = ActivateAbility(playerId, entityId, ability.id),
                        manaCostString = anyPlayerManaCostString,
                        additionalCostInfo = costInfo
                    ))
                }
            }
        }
    }

    /**
     * Generate sorcery-speed level-up activated abilities for Class enchantments.
     * Only generates the ability for the next level (current + 1) if it exists.
     */
    private fun generateClassLevelUpAbilities(
        cardDef: com.wingedsheep.sdk.model.CardDefinition,
        classLevelComponent: ClassLevelComponent
    ): List<ActivatedAbility> {
        val nextLevel = classLevelComponent.currentLevel + 1
        val nextLevelAbility = cardDef.classLevels.find { it.level == nextLevel } ?: return emptyList()
        return listOf(
            ActivatedAbility(
                id = AbilityId.classLevelUp(nextLevel),
                cost = AbilityCost.Atom(CostAtom.Mana(nextLevelAbility.cost)),
                effect = LevelUpClassEffect(nextLevel),
                timing = TimingRule.SorcerySpeed,
                descriptionOverride = "Level up to level $nextLevel"
            )
        )
    }

    /**
     * Stamp a fixed "remove N counters from among …" cost's N onto the payload, whichever cost
     * kind owns it. The client opens its counter-distribution picker only for an X cost or a
     * positive [AdditionalCostData.distributedCounterRemovalTotal]; without it Lieutenant
     * Commander Data's "Remove three counters from among creatures you control" skipped the
     * picker and was refused with "Counter removal total (0) does not match required count (3)".
     */
    private fun AdditionalCostData?.withCounterRemovalRules(atom: CostAtom.RemoveCounters?): AdditionalCostData? {
        if (this == null || atom == null || counterRemovalCreatures.isEmpty()) return this
        val fixed = (atom.count as? DynamicAmount.Fixed)?.amount ?: 0
        if (fixed <= 0 && !atom.singleObject) return this
        return copy(distributedCounterRemovalTotal = fixed, counterRemovalSingleObject = atom.singleObject)
    }

    /**
     * Build additional cost info for sacrifice, tap, bounce, sacrifice-self, or counter removal costs.
     */
    private fun buildAdditionalCostInfo(
        ability: ActivatedAbility,
        tapTargets: List<EntityId>?,
        tapCost: CostAtom.TapPermanents?,
        hasTapXPermanentsCost: Boolean,
        sacrificeTargets: List<EntityId>?,
        sacrificeCost: CostAtom.Sacrifice?,
        bounceTargets: List<EntityId>?,
        bounceCost: CostAtom.ReturnToHand?,
        counterRemovalCreatures: List<CounterRemovalCreatureData>,
        hasForageCost: Boolean = false,
        forageGraveyardCards: List<EntityId> = emptyList(),
        forageFoodTargets: List<EntityId> = emptyList(),
        blightCost: AbilityCost.Blight? = null,
        blightCreatures: List<EntityId> = emptyList(),
        discardCost: CostAtom.Discard? = null,
        discardTargets: List<EntityId>? = null,
        craftCost: AbilityCost.Craft? = null,
        craftMaterials: List<EntityId> = emptyList(),
        exileCost: CostAtom.ExileFrom? = null,
        exileTargets: List<EntityId>? = null,
        prebuiltCostInfo: AdditionalCostData? = null,
        tapBatchMaxActivations: Int = 1,
        removeCountersAtom: CostAtom.RemoveCounters? = null
    ): AdditionalCostData? {
        // A cost whose resolver builds its own complete payload owns the whole thing when present:
        // the sum-gated graveyard exiles (collect evidence, CR 701.59; and the filtered
        // `ExileFromGraveyardForTotal`) put a *measure* floor on a variable-size selection, which
        // none of the counted payloads below can express. Built by the caller, which has the state
        // and player in scope; a null there means the threshold was unreachable and the action was
        // already dropped, so nothing unpayable ever reaches this point.
        if (prebuiltCostInfo != null) return prebuiltCostInfo
        if (craftCost != null) {
            // Craft (CR 702.167) is handled exclusively: when a Composite cost contains a
            // [AbilityCost.Craft] sub-cost, we surface only the Craft payload, dropping any
            // sibling AdditionalCost data (tap, sacrifice, discard, etc.). The DSL helper
            // `card { craft(...) }` always pairs Craft with `Mana` only — mana is handled
            // separately via [costPayment.manaPayment] — so this is exhaustive in practice.
            // Composing Craft with another AdditionalCost-bearing sub-cost (e.g.
            // `Composite(Tap, Craft(...))`) would need this branch generalized to merge the
            // two payloads; flag any such authoring upstream until that's added.
            return AdditionalCostData(
                description = craftCost.description,
                costType = "Craft",
                validCraftMaterials = craftMaterials,
                craftMinCount = craftCost.minCount,
                craftMaxCount = craftCost.maxCount,
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (tapTargets != null && tapCost != null) {
            return AdditionalCostData(
                description = tapCost.description.replaceFirstChar { it.uppercase() },
                costType = "TapPermanents",
                validTapTargets = tapTargets,
                tapCount = tapCost.count,
                tapBatchMaxActivations = tapBatchMaxActivations,
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (tapTargets != null && hasTapXPermanentsCost) {
            // TapXPermanents: tap count is variable (chosen by player as X value)
            val tapXDesc = when (ability.cost) {
                is AbilityCost.TapXPermanents -> (ability.cost as AbilityCost.TapXPermanents).description
                is AbilityCost.Composite -> (ability.cost as AbilityCost.Composite).costs
                    .filterIsInstance<AbilityCost.TapXPermanents>().firstOrNull()?.description
                    ?: "Tap X permanents you control"
                else -> "Tap X permanents you control"
            }
            return AdditionalCostData(
                description = tapXDesc,
                costType = "TapPermanents",
                validTapTargets = tapTargets,
                tapCount = 0, // Variable — UI uses X value selector instead
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (sacrificeTargets != null && sacrificeCost != null) {
            return AdditionalCostData(
                description = sacrificeCost.description.replaceFirstChar { it.uppercase() },
                costType = "SacrificePermanent",
                validSacrificeTargets = sacrificeTargets,
                sacrificeCount = sacrificeCost.count,
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (blightCost != null && blightCreatures.isNotEmpty()) {
            return AdditionalCostData(
                description = "creature to blight",
                costType = "Blight",
                validBlightTargets = blightCreatures,
                blightAmount = blightCost.amount,
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (discardCost != null && discardTargets != null && discardTargets.isNotEmpty()) {
            return AdditionalCostData(
                description = discardCost.description.replaceFirstChar { it.uppercase() },
                costType = "DiscardCard",
                validDiscardTargets = discardTargets,
                discardCount = discardCost.count,
                discardSameName = discardCost.sameName,
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (bounceTargets != null && bounceCost != null) {
            return AdditionalCostData(
                description = bounceCost.description.replaceFirstChar { it.uppercase() },
                costType = "BouncePermanent",
                validBounceTargets = bounceTargets,
                bounceCount = bounceCost.count,
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (sacrificeTargets != null) {
            // SacrificeSelf cost — sacrifice target is the source itself
            return AdditionalCostData(
                description = "Sacrifice this permanent",
                costType = "SacrificeSelf",
                validSacrificeTargets = sacrificeTargets,
                sacrificeCount = 1,
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (counterRemovalCreatures.isNotEmpty()) {
            return AdditionalCostData(
                description = removeCountersAtom?.description?.replaceFirstChar { it.uppercase() }
                    ?: "Remove counters from permanents you control",
                costType = "RemoveCounters",
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (exileCost != null && exileTargets != null) {
            // ExileFromGraveyard cost (e.g. Rust Harvester's "Exile an artifact card from your
            // graveyard"). Surface the filtered candidate list and exact count so the client
            // renders a card-picker; ActivateAbilityHandler's matching fast-path pauses for a
            // SelectCardsDecision when candidate count > required count.
            return AdditionalCostData(
                description = exileCost.description.replaceFirstChar { it.uppercase() },
                // A spell exiled off the stack is clicked there, not picked from a graveyard pile.
                costType = if (exileCost.zone == Zone.STACK) "ExileFromStack" else "ExileFromGraveyard",
                validExileTargets = exileTargets,
                exileMinCount = exileCost.count,
                exileMaxCount = exileCost.count,
                counterRemovalCreatures = counterRemovalCreatures
            )
        }
        if (hasForageCost) {
            // The full per-mode list is emitted as separate legal actions by the caller; this is
            // just the primary (first available) mode for the single-costInfo slot.
            return com.wingedsheep.engine.handlers.costs.ForageCostResolver.costInfos(
                com.wingedsheep.engine.handlers.costs.ForageCostResolver.Candidates(forageGraveyardCards, forageFoodTargets)
            ).firstOrNull()
        }
        return null
    }

    /**
     * True when activating this effect N times produces a different result than activating it once.
     *
     * Repeat-mode is only meaningful for additive abilities (e.g., +1/+0 pump, add a counter, draw a card).
     * Effects that REPLACE base characteristics — BecomeCreature, SetBasePowerToughness, SetCreatureSubtypes,
     * AnimateLand, BecomeCreatureType — produce the same end state regardless of how many times you activate
     * them, so offering "Activate How Many Times?" for those is just clutter.
     *
     * Regenerate is also excluded: a single shield is enough to survive a destruction, so stacking
     * redundant shields has no practical payoff and the prompt would only be clutter.
     *
     * Walks through CompositeEffect / Effects.If / ModalEffect wrappers so an ability whose
     * "real" effect is hidden inside (e.g., Figure of Fable's `Effects.If(... BecomeCreature)`) is
     * also excluded.
     */
    /**
     * Whether [cost] includes "Reveal the creature type you chose" — the cost only the player who
     * made the source's secret note can pay. Mirrors `ActivateAbilityHandler`'s helper of the same
     * name, which decides when to capture the note as last-known information.
     */
    private fun costRevealsNotedCreatureType(cost: AbilityCost): Boolean = when (cost) {
        is AbilityCost.Atom -> cost.atom is CostAtom.RevealNotedCreatureType
        is AbilityCost.Composite -> cost.costs.any { costRevealsNotedCreatureType(it) }
        else -> false
    }

    /**
     * Why activating an ability with [effect] right now would do nothing. Null when it can matter.
     * - Its resolution-time choice has no eligible option: Forcefield's "unblocked creature of your
     *   choice" has none until blockers are declared.
     * - The whole effect is gated on a subtype the source lacks: Figure of Fable's "If this creature
     *   is a Scout, it becomes ..." before it is one.
     */
    private fun inertReason(context: EnumerationContext, effect: Effect, sourceId: EntityId): String? = when (effect) {
        is PreventNextDamageLeavingAmountEffect ->
            if (eligibleLeavingAmountSources(
                    context.state, effect, context.playerId, sourceId, context.predicateEvaluator
                ).isEmpty()
            ) {
                "No ${effect.eligibleSource.description.lowercase()} to choose yet"
            } else null
        else -> effect.asConditional()
            ?.takeIf { it.otherwise == null }
            ?.let { missingSourceSubtype(context, it.condition, sourceId) }
    }

    /**
     * The "this isn't a Scout" text when [condition] asks only for a subtype of the source and the
     * source lacks it. Other conditions are left alone on purpose: they may read what the activation
     * itself changes (its targets, its cost, how often it has resolved), so being false now doesn't
     * mean the ability does nothing.
     */
    private fun missingSourceSubtype(context: EnumerationContext, condition: Condition, sourceId: EntityId): String? {
        if (condition !is EntityMatches || condition.entity != EffectTarget.Self) return null
        val filter = condition.filter
        if (filter.statePredicates.isNotEmpty() || filter.controllerPredicate != null || filter.anyOf.isNotEmpty()) return null
        if (!filter.cardPredicates.all { it is CardPredicate.HasSubtype || it is CardPredicate.IsCreature }) return null
        val subtype = filter.cardPredicates.filterIsInstance<CardPredicate.HasSubtype>().singleOrNull()?.subtype?.value
            ?: return null
        val effectContext = EffectContext(sourceId = sourceId, controllerId = context.playerId)
        if (context.conditionEvaluator.evaluate(context.state, condition, effectContext)) return null
        val article = if (subtype.first().lowercaseChar() in "aeiou") "an" else "a"
        return "Does nothing right now: this isn't $article $subtype"
    }

    private fun effectStacksOnRepeat(effect: Effect): Boolean {
        effect.asConditional()?.let { conditional ->
            return effectStacksOnRepeat(conditional.then) &&
                (conditional.otherwise?.let { effectStacksOnRepeat(it) } ?: true)
        }
        return when (effect) {
            is BecomeCreatureEffect,
            is BecomeCreatureTypeEffect,
            is SetBaseStatsEffect,
            is SetCreatureSubtypesEffect,
            is AnimateLandEffect,
            is RegenerateEffect,
            // Unattaching is idempotent: a second activation finds it already unattached (reconfigure).
            is UnattachEquipmentEffect -> false
            is CompositeEffect -> effect.effects.all { effectStacksOnRepeat(it) }
            is ModalEffect -> effect.modes.all { effectStacksOnRepeat(it.effect) }
            else -> true
        }
    }

    /**
     * The Unattach cost's payability gate (Sunforger's ruling): the permanent it detaches — the
     * source, or with [CostAtom.Unattach.ofGrantingPermanent] the granter — must be attached to
     * something. An unresolvable granter can't be unattached.
     */
    private fun unattachSubjectIsAttached(
        state: com.wingedsheep.engine.state.GameState,
        atom: CostAtom.Unattach,
        sourceId: EntityId,
        granterId: EntityId?,
    ): Boolean {
        val subjectId = if (atom.ofGrantingPermanent) granterId ?: return false else sourceId
        return state.getEntity(subjectId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
            ?.targetId != null
    }

    /**
     * Is [granterId] a permanent that is on the battlefield and untapped? The payability gate for
     * [AbilityCost.TapGrantingPermanent]; an unresolved granter (null) is treated as unpayable,
     * since the cost names a specific permanent that must still be there to tap (CR 201.5a).
     */
    /**
     * Can [granterId] pay an [AbilityCost.SacrificeGrantingPermanent]? An unresolved granter defers
     * to activation time, as [com.wingedsheep.engine.handlers.CostHandler] does; a known one must be
     * a permanent a cost may sacrifice.
     */
    private fun granterIsSacrificeable(state: com.wingedsheep.engine.state.GameState, granterId: EntityId?): Boolean =
        granterId == null || com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, granterId)

    private fun granterIsUntapped(state: com.wingedsheep.engine.state.GameState, granterId: EntityId?): Boolean {
        if (granterId == null) return false
        val granter = state.getEntity(granterId) ?: return false
        if (granterId !in state.getBattlefield()) return false
        return !granter.has<TappedComponent>()
    }

}
