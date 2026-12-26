package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.handlers.actions.ability.hasTapCost
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.mechanics.cost.SameNameDiscardCost
import com.wingedsheep.engine.mechanics.cost.SharedCreatureTypeTapCost
import com.wingedsheep.engine.handlers.costs.CostAtomAmounts
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.mechanics.cost.CounterRemovalPool
import com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureType
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.ActionEnumerator
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.mechanics.SummoningSicknessRules
import com.wingedsheep.engine.mechanics.mana.BorrowedManaAbilities
import com.wingedsheep.engine.mechanics.mana.IntrinsicManaAbilities
import com.wingedsheep.engine.mechanics.mana.LandManaColorInspector
import com.wingedsheep.engine.mechanics.mana.ManaColorSetResolver
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.manaCostOrNull
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaColorSet

/**
 * Enumerates mana abilities the player can activate on battlefield permanents.
 *
 * Mana abilities are special actions that don't use the stack (CR 605).
 * This handles Tap, TapAttachedCreature, TapPermanents, Sacrifice,
 * SacrificeChosenCreatureType, and Composite mana ability costs.
 */
class ManaAbilityEnumerator(
    private val predicateEvaluator: PredicateEvaluator
) : ActionEnumerator {

    override fun enumerate(context: EnumerationContext): List<LegalAction> {
        val result = mutableListOf<LegalAction>()
        val state = context.state
        val playerId = context.playerId
        val projected = context.projected

        // Permanents the player doesn't control but may tap for mana under a grant (Piracy) —
        // only their {T} mana abilities are offered (CR 106.12). Empty without a grant.
        val borrowed = BorrowedManaAbilities.borrowable(state, playerId, predicateEvaluator)

        // One scan for a static that could re-price a mana ability (nearly every board has none).
        val manaCostsMayChange by lazy(LazyThreadSafetyMode.NONE) {
            com.wingedsheep.engine.mechanics.mana.ManaAbilityActivationGate.mayChangeManaAbilityCosts(state, context.cardRegistry)
        }

        val shared = context.otherPlayersSharedAbilities.filterValues { abilities -> abilities.any { it.isManaAbility } }
        val others = if (shared.isEmpty()) borrowed.keys else borrowed.keys + shared.keys
        for (entityId in context.battlefieldPermanents + others) {
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue

            // A face-down permanent has no characteristics beyond those the rules that made it
            // face down list (CR 708.2), so none of its *card's* mana abilities are offered — but
            // a mana ability another effect grants it applies in Layer 6 to the object on the
            // battlefield, not to the hidden card, and stays activatable. Folded into
            // `ownManaAbilities` below rather than skipping the permanent outright, so this
            // enumerator and `ActivatedAbilityEnumerator` answer the same rule the same way.
            val isFaceDown = container.has<FaceDownComponent>()

            // PreventActivatedAbilities (Cursed Totem etc.) blocks mana abilities too —
            // per ruling, "Cursed Totem stops players from activating mana abilities of
            // creatures." A `NON_MANA` lock (Sharkey) exempts mana abilities,
            // so pass abilityIsManaAbility = true here.
            if (context.castPermissionUtils.isActivationPrevented(state, entityId, playerId, abilityIsManaAbility = true)) continue

            // PlayersCantActivateAbilities (Grand Abolisher) likewise blocks mana abilities of
            // matching permanents for the affected player — "can't activate abilities of …".
            if (context.castPermissionUtils.isActivationPreventedForPlayer(state, entityId, playerId, abilityIsManaAbility = true)) continue

            // By definition id, not name: a renamed copy (CR 707.9 — Absorbing Man copying a mana
            // rock "except his name is Absorbing Man") keeps its printed name but presents the
            // copied definition. `ActivateAbilityHandler` resolves by id, so a name lookup here
            // would hide a mana ability the engine would still let the player activate.
            val cardDef = context.cardRegistry.getCard(cardComponent.cardDefinitionId)

            // Include granted activated abilities that are mana abilities (both temporary and static)
            val grantedManaAbilities = state.grantedActivatedAbilities
                .filter { it.entityId == entityId && !GrantDurationGate.activatedGrantLost(projected, it) }
                .map { it.ability }
                .filter { it.isManaAbility && it.activateFromZone == Zone.BATTLEFIELD }
            // …including those an emblem grants (Liliana of the Dark Realms' Swamps), the same
            // grants `ManaStaticsIndex` hands the auto-payer.
            val staticManaAbilities = (
                context.castPermissionUtils.getStaticGrantedActivatedAbilities(entityId, state) +
                    context.castPermissionUtils.getEmblemGrantedActivatedAbilities(entityId, state)
                ).filter { it.isManaAbility && it.activateFromZone == Zone.BATTLEFIELD }

            val classLevel = container.get<com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent>()?.currentLevel
            val intrinsic = if (IntrinsicManaAbilities.retainsIntrinsic(projected, entityId))
                IntrinsicManaAbilities.forEntity(state, projected, entityId) else emptyList()
            val printed = if (isFaceDown) emptyList() else
                com.wingedsheep.engine.state.components.identity.ownActivatedAbilities(cardComponent, cardDef, classLevel).filter {
                    IntrinsicManaAbilities.printedManaAbility(it, projected, entityId)
                }
            if (intrinsic.isEmpty() && printed.isEmpty() && grantedManaAbilities.isEmpty() && staticManaAbilities.isEmpty()) continue
            val ownManaAbilities = intrinsic + printed
            val manaAbilities = (ownManaAbilities + grantedManaAbilities + staticManaAbilities).let { all ->
                if (entityId !in others) all else all.filter {
                    LegalityKernel.anyPlayerMay(it) ||
                        (entityId in borrowed && BorrowedManaAbilities.isTapManaAbility(it))
                }
            }.let { all ->
                // Thran Portal: every mana ability of this permanent costs additional life.
                com.wingedsheep.engine.mechanics.mana.ManaAbilityLifeCost.withTax(state, entityId, all)
            }

            // Apply text-changing effects to mana ability costs
            val manaTextReplacement = TextChanges.merge(context.globalTextChanges, container.get<TextReplacementComponent>())

            // "Activated abilities with {T} in their costs can't be activated" (Katabatic Winds).
            val tapAbilitiesPrevented by lazy(LazyThreadSafetyMode.NONE) {
                context.castPermissionUtils.isActivationPrevented(state, entityId, playerId, abilityIsManaAbility = true, hasTapSymbol = true)
            }
            for (ability in manaAbilities) {
                if (ability.cost.hasTapCost() && tapAbilitiesPrevented) continue
                // Kang the Conqueror's turn-scoped power-up lockout says "power-up abilities can't
                // be activated", with no carve-out for mana abilities. No printed power-up ability
                // is a mana ability today; the guard is here so a future one can't be offered as a
                // mana source that `ActivateAbilityHandler.validate` would then reject.
                if (context.castPermissionUtils.isPowerUpActivationRestricted(state, ability)) continue

                if (ability.requiresPriority && (!state.hasPriority(playerId) || state.pendingDecision != null)) continue

                // "Activate only as a sorcery" on a mana ability (Grinning Ignus, CR 602.5d) — still a
                // mana ability, but offered only when its controller could cast a sorcery. Asks the
                // same TurnManager check as ActivationValidator.checkSorcerySpeedTiming, whose
                // priority gate also keeps it out of a mana payment window.
                if (ability.timing == TimingRule.SorcerySpeed &&
                    !context.turnManager.canPlaySorcerySpeed(state, playerId)
                ) continue

                // Apply text replacement to cost filters
                val printedCost = if (manaTextReplacement != null) {
                    ability.cost.applyTextReplacement(manaTextReplacement)
                } else {
                    ability.cost
                }
                // A mana ability is an activated ability (CR 605.1a), so a cost static that
                // reaches it is part of its total cost — Oppressive Rays' "{3} more" makes a
                // Llanowar Elves' {T} cost {3}, {T}. The same totalling ActivateAbilityHandler
                // charges, so the offer and the payment agree.
                val effectiveCost = if (manaCostsMayChange) {
                    context.castPermissionUtils.applyActivatedAbilityCostReduction(
                        printedCost, state, entityId, playerId, ability.onceOnlyKind,
                        isManaAbility = true,
                        abilityKeyword = ability.keyword,
                        isLoyaltyAbility = ability.isPlaneswalkerAbility,
                    )
                } else {
                    printedCost
                }

                // A copied mana ability can itself have a colored cost and a spending permission.
                fun manaAbilityContext() =
                    com.wingedsheep.engine.mechanics.mana.buildAbilityPaymentContext(
                        cardComponent, projected, entityId, ability, playerId
                    )

                // The activation asks which cards to exile if there is a real choice.
                fun canExile(atom: CostAtom.ExileFrom): Boolean {
                    val candidates = context.costUtils.findExileTargets(
                        state, playerId, atom, excludeSelfId = entityId.takeIf { atom.excludeSelf }, sourceId = entityId
                    )
                    return candidates.size >= atom.count &&
                        (!atom.distinctNames || CostPaymentService.distinctNameCount(state, candidates) >= atom.count)
                }

                // Check if the ability can be activated and gather cost info
                var tapTargets: List<EntityId>? = null
                var tapCost: CostAtom.TapPermanents? = null
                var sacrificeTargets: List<EntityId>? = null
                var sacrificeCost: CostAtom.Sacrifice? = null
                var affordable = true
                var discardInfo: AdditionalCostData? = null

                fun canDiscard(atom: CostAtom.Discard): Boolean {
                    val targets = SameNameDiscardCost.eligible(
                        state, atom, context.costUtils.findDiscardTargets(state, playerId, atom.filter, entityId)
                    )
                    if (targets.size < atom.count) return false
                    if (!atom.random) {
                        discardInfo = SameNameDiscardCost.withNameGroups(
                            state, AdditionalCostData(
                                description = atom.description.replaceFirstChar { it.uppercase() },
                                costType = "DiscardCard",
                                validDiscardTargets = targets,
                                discardCount = atom.count,
                                discardSameName = atom.sameName
                            )
                        )
                    }
                    return true
                }

                if (!com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment.canAffordAbility(state, playerId, effectiveCost)) continue

                when (effectiveCost) {
                    is AbilityCost.Tap -> {
                        if (!context.costUtils.canPayTapCost(state, entityId)) affordable = false
                    }
                    // "Sacrifice this: Add …" — unpayable while no cost may sacrifice the source.
                    is AbilityCost.SacrificeSelf -> {
                        if (!com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, entityId)) affordable = false
                    }
                    is AbilityCost.TapAttachedCreature -> {
                        if (!context.costUtils.canPayTapAttachedCreatureCost(state, entityId)) affordable = false
                    }
                    is AbilityCost.Atom -> when (val atom = effectiveCost.atom) {
                        is CostAtom.TapPermanents -> {
                            tapCost = atom
                            tapTargets = SharedCreatureTypeTapCost.eligible(
                                state, atom,
                                context.costUtils.findTapCostTargets(
                                    state, playerId, atom,
                                    if (atom.excludeSelf) entityId else null, sourceId = entityId
                                )
                            )
                            if (tapTargets.size < atom.count) affordable = false
                        }
                        is CostAtom.Sacrifice -> {
                            sacrificeCost = atom
                            sacrificeTargets = context.costUtils.findAbilitySacrificeTargets(
                                state, playerId, atom.filter,
                                if (atom.excludeSelf) entityId else null, sourceId = entityId
                            )
                            if (sacrificeTargets.size < atom.count) affordable = false
                        }
                        // CR 701.17b — a mill cost is unpayable when the library holds fewer cards,
                        // so the mana ability isn't legal at all (Deranged Assistant on an empty
                        // library).
                        is CostAtom.Mill -> {
                            if (state.getZone(ZoneKey(playerId, Zone.LIBRARY)).size < atom.count) affordable = false
                        }
                        is CostAtom.Discard -> if (!canDiscard(atom)) affordable = false
                        is CostAtom.ExileFrom -> if (!canExile(atom)) affordable = false
                        // CR 118.3 — same shallow-library gate for exiling the top N.
                        is CostAtom.ExileTopOfLibrary -> {
                            if (state.getZone(ZoneKey(playerId, Zone.LIBRARY)).size < atom.count) affordable = false
                        }
                        // "Remove a charge counter from this land: Add one mana of any color" (the
                        // vivid lands) — unpayable once the counters are gone, and the same gate the
                        // non-mana enumerator applies.
                        is CostAtom.PayPlayerCounters -> {
                            val needed = CostAtomAmounts.evaluate(state, atom.amount)
                            if (PlayerCounterPayment.available(
                                    state, playerId, atom.counterType) < needed) affordable = false
                        }
                        is CostAtom.RemoveCounters -> {
                            if (!canPayRemoveCounters(state, playerId, entityId, atom, context)) affordable = false
                        }
                        // A bare mana cost (Three Tree Mascot's "{1}: Add one mana of any color") —
                        // the same solver question ActivateAbilityHandler.validate asks, or the
                        // ability is offered with nothing to pay for it and then refused.
                        is CostAtom.Mana -> {
                            if (!context.manaSolver.canPay(state, playerId, atom.cost, precomputedSources = context.availableManaSources, spellContext = manaAbilityContext())) affordable = false
                        }
                        // Other atoms (life, …) — engine validates at payment.
                        else -> {}
                    }
                    is AbilityCost.SacrificeChosenCreatureType -> {
                        val chosenType = container.chosenCreatureType()
                        if (chosenType == null) {
                            affordable = false
                        } else {
                            val dynamicFilter = GameObjectFilter.Creature.withSubtype(chosenType)
                            sacrificeCost = CostAtom.Sacrifice(dynamicFilter)
                            sacrificeTargets = context.costUtils.findAbilitySacrificeTargets(state, playerId, dynamicFilter, sourceId = entityId)
                            if (sacrificeTargets.isEmpty()) affordable = false
                        }
                    }
                    is AbilityCost.Composite -> {
                        val compositeCost = effectiveCost
                        // If composite cost includes Tap, exclude the source from mana solving
                        val hasTapCost = compositeCost.costs.any { it is AbilityCost.Tap }
                        val excludeFromMana = if (hasTapCost) setOf(entityId) else emptySet()
                        for (subCost in compositeCost.costs) {
                            when (subCost) {
                                is AbilityCost.Tap -> {
                                    if (container.has<TappedComponent>()) {
                                        affordable = false; break
                                    }
                                    if (projected.isCreature(entityId) &&
                                        SummoningSicknessRules.blocksTapOrUntapCost(entityId, container, projected)
                                    ) {
                                        affordable = false; break
                                    }
                                }
                                is AbilityCost.Atom -> when (val atom = subCost.atom) {
                                    is CostAtom.Mana -> {
                                        if (!context.manaSolver.canPay(state, playerId, atom.cost, excludeSources = excludeFromMana, precomputedSources = context.availableManaSources, spellContext = manaAbilityContext())) {
                                            affordable = false; break
                                        }
                                    }
                                    is CostAtom.Sacrifice -> {
                                        sacrificeCost = atom
                                        sacrificeTargets = context.costUtils.findAbilitySacrificeTargets(
                                            state, playerId, atom.filter,
                                            if (atom.excludeSelf) entityId else null, sourceId = entityId
                                        )
                                        if (sacrificeTargets.size < atom.count) {
                                            affordable = false; break
                                        }
                                    }
                                    is CostAtom.TapPermanents -> {
                                        tapCost = atom
                                        tapTargets = SharedCreatureTypeTapCost.eligible(
                                            state, atom,
                                            context.costUtils.findTapCostTargets(
                                                state, playerId, atom,
                                                if (atom.excludeSelf) entityId else null, sourceId = entityId
                                            )
                                        )
                                        if (tapTargets.size < atom.count) {
                                            affordable = false; break
                                        }
                                    }
                                    is CostAtom.ReturnToHand -> {
                                        // Bounce costs not typical for mana abilities but handle for completeness
                                    }
                                    // CR 701.17b — see the single-atom branch above.
                                    is CostAtom.Mill -> {
                                        if (state.getZone(ZoneKey(playerId, Zone.LIBRARY)).size < atom.count) {
                                            affordable = false; break
                                        }
                                    }
                                    // "{T}, Remove a charge counter from this land: …" — see above.
                                    is CostAtom.PayPlayerCounters -> {
                                        val needed = CostAtomAmounts.evaluate(state, atom.amount)
                                        if (PlayerCounterPayment.available(
                                                state, playerId, atom.counterType) < needed) {
                                            affordable = false; break
                                        }
                                    }
                                    is CostAtom.RemoveCounters -> {
                                        if (!canPayRemoveCounters(state, playerId, entityId, atom, context)) {
                                            affordable = false; break
                                        }
                                    }
                                    is CostAtom.Discard -> if (!canDiscard(atom)) affordable = false
                                    is CostAtom.ExileFrom -> if (!canExile(atom)) affordable = false
                                    // Other atoms (life, reveal) — engine validates at payment.
                                    else -> {}
                                }
                                is AbilityCost.SacrificeChosenCreatureType -> {
                                    val chosenType = container.chosenCreatureType()
                                    if (chosenType == null) {
                                        affordable = false; break
                                    }
                                    val dynamicFilter = GameObjectFilter.Creature.withSubtype(chosenType)
                                    sacrificeCost = CostAtom.Sacrifice(dynamicFilter)
                                    sacrificeTargets = context.costUtils.findAbilitySacrificeTargets(state, playerId, dynamicFilter, sourceId = entityId)
                                    if (sacrificeTargets.isEmpty()) {
                                        affordable = false; break
                                    }
                                }
                                is AbilityCost.SacrificeSelf -> {
                                    if (!com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.canSacrificeForCost(state, entityId)) {
                                        affordable = false; break
                                    }
                                    sacrificeTargets = listOf(entityId)
                                }
                                is AbilityCost.TapAttachedCreature -> {
                                    if (!context.costUtils.canPayTapAttachedCreatureCost(state, entityId)) {
                                        affordable = false; break
                                    }
                                }
                                is AbilityCost.Forage -> {
                                    val graveyardSize = state.getZone(ZoneKey(playerId, Zone.GRAVEYARD)).size
                                    val projected = state.projectedState
                                    val hasFood = state.getBattlefield().any { permId ->
                                        state.getEntity(permId) ?: return@any false
                                        projected.getController(permId) == playerId &&
                                            projected.hasSubtype(permId, Subtype.FOOD.value)
                                    }
                                    if (graveyardSize < 3 && !hasFood) {
                                        affordable = false; break
                                    }
                                }
                                else -> {}
                            }
                        }
                    }
                    else -> {
                        // Other cost types — allow for now, engine will validate
                    }
                }

                // Check activation restrictions
                if (!context.legality.activationRestrictionsMet(state, playerId, entityId, ability)) continue

                val costInfo = if (tapTargets != null && tapCost != null) {
                    AdditionalCostData(
                        description = tapCost.description.replaceFirstChar { it.uppercase() },
                        costType = "TapPermanents",
                        validTapTargets = tapTargets,
                        tapCount = tapCost.count
                    )
                } else if (sacrificeTargets != null && sacrificeCost != null) {
                    AdditionalCostData(
                        description = sacrificeCost.description.replaceFirstChar { it.uppercase() },
                        costType = "SacrificePermanent",
                        validSacrificeTargets = sacrificeTargets,
                        sacrificeCount = sacrificeCost.count
                    )
                } else discardInfo

                val manaAbilityManaCostString = when (effectiveCost) {
                    is AbilityCost.Atom -> effectiveCost.manaCostOrNull?.toString()
                    is AbilityCost.Composite -> effectiveCost.costs
                        .firstNotNullOfOrNull { it.manaCostOrNull }?.toString()
                    else -> null
                }

                // Compute runtime description for abilities with dynamic mana amounts
                // A re-priced ability (Oppressive Rays' tax) names the cost the player will pay —
                // "{3}, {T}: Add {G}" — the same splice the non-mana enumerator makes.
                val description = if (effectiveCost != printedCost) {
                    com.wingedsheep.engine.legalactions.utils.AbilityCostReduction.describe(ability, effectiveCost, printedCost)
                } else {
                    runtimeDescription(ability, state, entityId, playerId, context)
                }

                val availableManaColors = constrainedColors(ability.effect, state, entityId, playerId, context)

                // A mana ability can still make the player choose an X that isn't paid in mana —
                // the storage lands' "{T}, Remove any number of storage counters: Add {B} for each"
                // (Bottomless Vault and its cycle). Without these fields the client has no X picker
                // to open, activates with X unset, and the cost dutifully removes zero counters for
                // zero mana. Same helper the non-mana enumerator uses, so the two can't drift.
                val hasNonManaX = context.costUtils.hasPlayerChosenNonManaX(effectiveCost)
                val manaAbilityMaxX: Int? = if (hasNonManaX) {
                    context.costUtils.calculateMaxAffordableX(
                        state, playerId, effectiveCost, effectiveCost.manaCostOrNull,
                        precomputedSources = context.availableManaSources, sourceId = entityId,
                        lifePurpose = LifePaymentPurpose.ACTIVATE_MANA_ABILITY
                    )
                } else null

                result.add(
                    LegalAction(
                        actionType = "ActivateAbility",
                        description = description,
                        action = ActivateAbility(playerId, entityId, ability.id),
                        affordable = affordable,
                        isManaAbility = true,
                        hasXCost = hasNonManaX,
                        maxAffordableX = manaAbilityMaxX,
                        minX = if (hasNonManaX) ability.minimumXValue else 0,
                        additionalCostInfo = costInfo,
                        requiresManaColorChoice = pickChoiceEffect(ability.effect)?.colorSet !is ManaColorSet.SacrificedLand &&
                            pickChoiceEffect(ability.effect)?.colorSet !is ManaColorSet.UntappedLand &&
                            (ability.effect is AddManaOfChoiceEffect ||
                            (ability.effect is CompositeEffect &&
                                (ability.effect as CompositeEffect).effects.any {
                                    it is AddManaOfChoiceEffect
                                })) &&
                            // Spectral Searchlight: the chosen player picks the color as the
                            // ability resolves, so the activator isn't asked up front.
                            !com.wingedsheep.engine.mechanics.mana.ManaColorChoiceTiming
                                .chosenByAnotherPlayerAtResolution(ability.effect),
                        availableManaColors = availableManaColors,
                        manaCostString = manaAbilityManaCostString
                    )
                )
            }
        }

        return result
    }

    /**
     * Computes a runtime description for mana abilities that produce a dynamic amount of mana,
     * replacing the generic text with the actual creature count and chosen type.
     *
     * Also overrides the description when an aura attached to the source forces the land
     * to produce a different color (e.g., Shimmerwilds Growth → "{T}: Add {U}").
     */
    /**
     * The combined [com.wingedsheep.sdk.scripting.MultiplyManaOnSourceTap] factor for [entityId]
     * (Virtue of Strength: 3), for labelling only — the authoritative scaling happens in
     * `ActivatedManaAbilityResolver` (manual tap) and `ManaSolver` (auto-tap). Instances multiply
     * together, matching both of those.
     */
    private fun sourceTapManaMultiplier(
        state: com.wingedsheep.engine.state.GameState,
        entityId: EntityId,
        context: EnumerationContext
    ): Int {
        if (context.manaStatics.sourceTapMultipliers.isEmpty()) return 1
        var multiplier = 1
        for (entry in context.manaStatics.sourceTapMultipliers) {
            if (entry.static.multiplier <= 1) continue
            val filterContext = PredicateContext(
                controllerId = entry.sourceControllerId,
                sourceId = entry.sourceId
            )
            if (context.predicateEvaluator.matches(
                    state, state.projectedState, entityId, entry.static.sourceFilter, filterContext
                )
            ) {
                multiplier *= entry.static.multiplier
            }
        }
        return multiplier
    }

    private fun runtimeDescription(
        ability: com.wingedsheep.sdk.scripting.ActivatedAbility,
        state: com.wingedsheep.engine.state.GameState,
        entityId: EntityId,
        playerId: EntityId,
        context: EnumerationContext
    ): String {
        val effect = ability.effect

        // Mana-color override from an attached aura (Shimmerwilds Growth etc.).
        if (effect is AddManaEffect) {
            val override = context.manaStatics.landColorOverrideByTarget[entityId]
            if (override != null) {
                val costDesc = ability.cost.description
                return "$costDesc: Add {${override.symbol}}"
            }
        }

        // Multiplied output (Virtue of Strength, Nyxbloom Ancient) — label what the tap will
        // actually produce, so the button reads "{T}: Add {G}{G}{G}" rather than the printed
        // "{T}: Add {G}". Only abilities with {T} in their cost are "tapping for mana".
        val manaMultiplier = if (ability.cost.hasTapCost()) sourceTapManaMultiplier(state, entityId, context) else 1
        if (manaMultiplier > 1) {
            val symbol = when {
                effect is AddManaEffect && effect.amount is DynamicAmount.Fixed -> "{${effect.color.symbol}}"
                effect is AddColorlessManaEffect && effect.amount is DynamicAmount.Fixed -> "{C}"
                else -> null
            }
            if (symbol != null) {
                val baseAmount = when (effect) {
                    is AddManaEffect -> (effect.amount as DynamicAmount.Fixed).amount
                    is AddColorlessManaEffect -> (effect.amount as DynamicAmount.Fixed).amount
                    else -> 0
                }
                val total = baseAmount * manaMultiplier
                if (total > 0) return "${ability.cost.description}: Add ${symbol.repeat(total)}"
            }
            // Any other shape (a choice of color, a combination, each color among …) keeps its
            // printed text and says how much more it makes.
            return "${ability.description} (×$manaMultiplier)"
        }

        val amount = when (effect) {
            is AddManaOfChoiceEffect -> effect.amount
            else -> null
        }

        // Detect AggregateBattlefield with HasChosenSubtype predicate (e.g., Three Tree City)
        val hasChosenSubtypeFilter = amount is DynamicAmount.AggregateBattlefield &&
            amount.filter.cardPredicates.any { it is CardPredicate.HasChosenSubtype }
        if (!hasChosenSubtypeFilter) {
            return ability.description
        }

        val chosenType = state.getEntity(entityId)
            ?.chosenCreatureType()
        if (chosenType == null) {
            return ability.description
        }

        val projected = state.projectedState
        val count = state.getBattlefield().count { eid ->
            val controllerId = projected.getController(eid)
                ?: state.getEntity(eid)?.get<ControllerComponent>()?.playerId
            if (controllerId != playerId) return@count false
            if ("CREATURE" !in projected.getTypes(eid)) return@count false
            chosenType in projected.getSubtypes(eid)
        }

        val costDesc = ability.cost.description
        return "$costDesc: Add $count mana of any color ($count ${chosenType}s)"
    }

    /**
     * Resolves the constrained set of producible colors for an ability whose effect
     * narrows the player's color choice (Mox Amber, Fellwar Stone, Reflecting Pool,
     * Command Tower, Uncharted Haven, ...).
     *
     * Returns `null` for [ManaColorSet.AnyColor], signalling "no constraint — render
     * the full five-color picker." Returns an explicit list for everything else,
     * resolved through [ManaColorSetResolver] so this site stays in sync with the
     * executor and solver paths. An empty list means "no producible color right now"
     * (e.g., Mox Amber with no legendary creatures in play).
     */
    private fun constrainedColors(
        effect: Effect,
        state: GameState,
        sourceId: EntityId,
        playerId: EntityId,
        context: EnumerationContext,
    ): List<Color>? {
        val choice = pickChoiceEffect(effect) ?: return null
        if (choice.colorSet is ManaColorSet.AnyColor || choice.colorSet is ManaColorSet.SacrificedLand ||
            choice.colorSet is ManaColorSet.UntappedLand) return null
        return ManaColorSetResolver.resolve(
            colorSet = choice.colorSet,
            state = state,
            projected = context.projected,
            sourceId = sourceId,
            controllerId = playerId,
            cardRegistry = context.cardRegistry,
            predicateEvaluator = predicateEvaluator
        ).toList()
    }

    /**
     * A fixed-count [CostAtom.RemoveCounters] is payable only when the counters are actually there —
     * on the source for a self-scoped cost, or across the matching permanents otherwise. Mirrors
     * the gate in [ActivatedAbilityEnumerator]; without it a mana ability whose cost eats a counter
     * was offered (and failed at payment) long after the last counter was spent.
     */
    private fun canPayRemoveCounters(
        state: GameState,
        playerId: EntityId,
        sourceId: EntityId,
        atom: CostAtom.RemoveCounters,
        context: EnumerationContext,
    ): Boolean {
        val needed = (atom.count as? DynamicAmount.Fixed)?.amount ?: return true
        if (needed <= 0) return true
        val available = if (atom.self) {
            CounterRemovalPool.countersOn(state, sourceId, atom.counterType)
        } else {
            context.costUtils.buildRemoveCountersPermanents(state, playerId, atom, sourceId)
                .sumOf { it.availableCounters }
        }
        return available >= needed
    }

    private fun pickChoiceEffect(effect: Effect): AddManaOfChoiceEffect? = when (effect) {
        is AddManaOfChoiceEffect -> effect
        is CompositeEffect -> effect.effects.firstNotNullOfOrNull { it as? AddManaOfChoiceEffect }
        else -> null
    }
}
