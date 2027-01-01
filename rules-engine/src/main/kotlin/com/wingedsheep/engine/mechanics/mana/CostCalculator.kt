package com.wingedsheep.engine.mechanics.mana
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.mechanics.forEachStackStatic
import com.wingedsheep.engine.state.components.battlefield.chosenCreatureOf
import com.wingedsheep.engine.state.components.battlefield.chosenSubtype
import com.wingedsheep.engine.state.components.battlefield.chosenColors
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.state.components.battlefield.chosenPlayer
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue

import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.permissions.gateOpen
import com.wingedsheep.engine.handlers.effects.linkedexile.LinkedExileLookup
import com.wingedsheep.engine.handlers.predicates.matchesFilterTree
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.combat.PlayerAttackersThisTurnComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.EmblemStaticAbilityComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.CreaturesDiedThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.engine.mechanics.targeting.DynamicTargetCount
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.engine.mechanics.ObjectNames
import com.wingedsheep.sdk.model.CardFace
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost
import com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.ZoneScopedStaticAbility
import com.wingedsheep.engine.mechanics.layers.ZoneStaticEffectsComponent
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.engine.mechanics.FaceDownSpell
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Calculates effective spell costs after applying cost reductions.
 *
 * All cost modifiers go through the unified [ModifySpellCost] static ability:
 * generic/colored reductions, dynamic reductions sourced from game state, global
 * tax effects, face-down (morph) cast cost adjustments, and morph (turn face-up)
 * activation cost adjustments.
 *
 * Cost reductions only reduce generic mana costs by default; colored modifications
 * are explicit (`CostModification.ReduceColored*`).
 * A spell's cost can never be reduced below its colored mana requirements.
 */
class CostCalculator(
    private val cardRegistry: CardRegistry,
    private val predicateEvaluator: PredicateEvaluator,
    val optionalCostPayments: List<com.wingedsheep.engine.core.CostModifierPayment> = emptyList(),
    /**
     * Which of a spell's [CostLegs][com.wingedsheep.engine.mechanics.cost.spell.CostLegs] is priced:
     * the mana it pays instead of a declined cost ("… or pay {3}{B}") is then part of every price.
     * Null prices the spell without it.
     */
    val costLeg: Int? = null,
    /** The declared optional cost (kicker, buyback, etc.) included before spell-wide reductions. */
    private val declaredMana: ManaCost? = null,
    /** A cast with further costs to price applies the minimum itself when the total is known. */
    private val deferMinimum: ((Int) -> Unit)? = null,
    internal val stickerKicks: Int = 0,
) {
    /** Immutable pricing context, used by both declaration variants and the cast totaller. */
    fun withOptionalPayments(payments: List<com.wingedsheep.engine.core.CostModifierPayment>): CostCalculator =
        if (payments == optionalCostPayments) this else CostCalculator(cardRegistry, predicateEvaluator, payments, costLeg, declaredMana, deferMinimum, stickerKicks)

    /** The same pricing for one way of paying a spell's either/or additional costs ([costLeg]). */
    fun withCostLeg(leg: Int?): CostCalculator =
        if (leg == costLeg) this else CostCalculator(cardRegistry, predicateEvaluator, optionalCostPayments, leg, declaredMana, deferMinimum, stickerKicks)

    internal fun withStickerKicks(count: Int): CostCalculator =
        if (count == stickerKicks) this
        else CostCalculator(cardRegistry, predicateEvaluator, optionalCostPayments, costLeg, declaredMana, deferMinimum, count)

    internal fun withDeclaredMana(mana: ManaCost?, deferMinimum: ((Int) -> Unit)? = null): CostCalculator =
        if (mana == declaredMana && deferMinimum == this.deferMinimum) this
        else CostCalculator(cardRegistry, predicateEvaluator, optionalCostPayments, costLeg, mana, deferMinimum, stickerKicks)

    /**
     * [price] left open for the costs and discounts a cast announces later. A minimum on the total
     * ([CostModification.MinimumMana]) applies only once those are in, so an offer changes this
     * price through [TargetPricedCost.adjusted] and never adds to an already raised one.
     */
    internal fun openPrice(
        state: GameState, casterId: EntityId, spellId: EntityId?, price: (CostCalculator) -> ManaCost,
    ): TargetPricedCost {
        var minimum = 0
        val open = price(withDeclaredMana(declaredMana) { minimum = maxOf(minimum, it) })
        return TargetPricedCost(open, null, raiseTo(state, casterId, spellId, minimum))
    }

    private fun raiseTo(
        state: GameState, casterId: EntityId, spellId: EntityId?, minimum: Int, announcedX: Int? = null,
    ): ((ManaCost) -> ManaCost)? =
        if (minimum == 0) null else { cost -> applyMinimum(state, casterId, spellId, cost, minimum, announcedX) }

    private fun legSurcharge(cardDef: CardDefinition): ManaCost = costLeg?.let {
        com.wingedsheep.engine.mechanics.cost.spell.CostLegs.of(cardDef.script.additionalCosts).getOrNull(it)?.surcharge
    } ?: ManaCost.ZERO

    fun optionalModifier(state: GameState, payment: com.wingedsheep.engine.core.CostModifierPayment): ModifySpellCost? =
        (state.projectedState.getStaticAbilities(payment.sourceId).getOrNull(payment.abilityIndex) as? ModifySpellCost)
            ?.takeIf { it.optionalLifePayment != null }

    fun optionalPayments(state: GameState, casterId: EntityId): List<com.wingedsheep.engine.core.CostModifierPayment> = buildList {
        for (id in state.projectedState.getBattlefieldControlledBy(casterId)) {
            state.projectedState.getStaticAbilities(id).forEachIndexed { index, ability ->
                if (ability is ModifySpellCost && ability.optionalLifePayment != null) {
                    add(com.wingedsheep.engine.core.CostModifierPayment(id, index))
                }
            }
        }
    }

    /** Characteristics of the face actually announced, rather than the printed front. */
    internal fun optionalPaymentDefinition(state: GameState, action: com.wingedsheep.engine.core.CastSpell, printed: CardDefinition): CardDefinition {
        action.faceIndex?.let { index -> printed.cardFaces.getOrNull(index)?.let { return faceCharacteristics(printed, it) } }
        val backSelected = action.useAlternativeCost &&
            (action.alternativeCostType == com.wingedsheep.engine.core.AlternativeCostType.MODAL_BACK_FACE ||
                action.alternativeCostType == com.wingedsheep.engine.core.AlternativeCostType.DISTURB)
        val transformedPermission = state.mayPlayPermissions.any {
            it.castTransformed && it.controllerId == action.playerId && action.cardId in it.cardIds
        }
        if (backSelected || transformedPermission) printed.backFace?.let { return it }
        return com.wingedsheep.engine.mechanics.CastCharacteristics.definitionForCast(printed, action)!!
    }

    fun optionalPaymentApplies(
        state: GameState, payment: com.wingedsheep.engine.core.CostModifierPayment,
        cardDef: CardDefinition, casterId: EntityId, fromZone: Zone?,
        targets: List<EntityId> = emptyList(), declaredCostSlot: ChoiceSlot? = null, announcedX: Int? = null,
    ): Boolean {
        val ability = optionalModifier(state, payment) ?: return false
        return targetMatchesSpell(
            ability.target, cardDef, casterId, payment.sourceId, state, targets, fromZone, spellManaValue(cardDef, announcedX),
        ) &&
            gatingApplies(state, casterId, ability, declaredCostSlot, payment.sourceId)
    }

    private val conditionEvaluator = predicateEvaluator.conditions
    private val dynamicAmountEvaluator = predicateEvaluator.amounts
    private val targetFinder by lazy { com.wingedsheep.engine.handlers.TargetFinder(predicateEvaluator) }

    /**
     * Calculate the effective cost of casting a spell after applying all cost reductions.
     *
     * @param state The current game state
     * @param cardDef The card definition being cast
     * @param casterId The player casting the spell
     * @param card The card being cast, when [cardDef] is only one face of it — commander tax is
     *   owed by the card, whichever face is cast
     * @param announcedX The X announced for the cast, when known: spell filters that read mana value
     *   ("spells with mana value 5 or greater cost {1} less") then count it (CR 202.3e)
     * @return The effective mana cost after reductions
     */
    fun calculateEffectiveCost(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        chosenTargets: List<EntityId> = emptyList(),
        fromZone: Zone? = null,
        declaredCostSlot: ChoiceSlot? = null,
        baseCost: ManaCost = cardDef.manaCost,
        card: CardDefinition = cardDef,
        // The card being cast, when known. It is on the stack as its cost is determined
        // (CR 601.2a, 601.2f), so its own command-zone static ("other Dragon spells you cast cost
        // {1} less", The Ur-Dragon) never discounts it — see [scanModifySpellCost].
        spellId: EntityId? = null,
        // Pre-scanned modifiers, so a caller that already scanned doesn't twice.
        modifiers: List<Pair<EntityId, ModifySpellCost>> = scanModifySpellCost(state, spellId),
        announcedX: Int? = null,
        // The alternative cost the cast pays, named by its keyword (null: the mana cost or an
        // alternative cost with no keyword) — "dash costs you pay cost {2} less" modifies only a
        // dash cast ([ModifySpellCost.castUsing]).
        castUsing: Keyword? = null,
        // The cost change of the card's own cast-from-zone permission this cast goes through
        // (`MayCastSelfFromZones.costModification`, Risen Executioner's "if you pay {1} more …"),
        // or null. Only the caller knows the cast's route, so it hands the change in.
        zonePermissionModification: CostModification? = null,
    ): ManaCost {
        val manaValue = spellManaValue(cardDef, announcedX)
        val spell = spellTraitsFor(state, cardDef, casterId, spellId, fromZone)
        var totalReduction = 0
        var totalIncrease = 0
        var minimumMana = 0
        val coloredReductionSymbols = mutableListOf<ManaSymbol>()
        val coloredReductionWithOverflow = mutableListOf<ManaSymbol>()
        val coloredIncreaseSymbols = mutableListOf<ManaSymbol>()

        // Self-reductions read from the spell card's own static abilities.
        for (ability in castStatics(state, cardDef)) {
            if (ability !is ModifySpellCost) continue
            if (ability.optionalLifePayment != null) continue
            if (ability.target != SpellCostTarget.SelfCast) continue
            if (!modifiesCastCost(ability, castUsing)) continue
            if (!gatingApplies(state, casterId, ability, declaredCostSlot, sourceId = null)) continue
            applyToSpellCast(
                // A self-cast modifier has no source *permanent*: the card is the spell being cast,
                // so source-relative reduction sources read nothing and "you" is the caster.
                state, cardDef, casterId, ability.modification, chosenTargets, sourceId = null,
                setMinimum = { minimumMana = maxOf(minimumMana, it) },
                addGenericReduction = { totalReduction += it },
                addGenericIncrease = { totalIncrease += it },
                addColoredReduction = { coloredReductionSymbols += it },
                addColoredReductionWithOverflow = { coloredReductionWithOverflow += it },
                addColoredIncrease = { coloredIncreaseSymbols += it },
                spellId = spellId,
            )
        }

        // The cast-from-zone permission's own price change. Its amount reads the card as its
        // source, so "each *other* creature card in your graveyard" (`notSourceItself()`) skips the
        // card while it still sits there being priced.
        if (zonePermissionModification != null) {
            applyToSpellCast(
                state, cardDef, casterId, zonePermissionModification, chosenTargets, sourceId = spellId,
                setMinimum = { minimumMana = maxOf(minimumMana, it) },
                addGenericReduction = { totalReduction += it },
                addGenericIncrease = { totalIncrease += it },
                addColoredReduction = { coloredReductionSymbols += it },
                addColoredReductionWithOverflow = { coloredReductionWithOverflow += it },
                addColoredIncrease = { coloredIncreaseSymbols += it },
                abilitySourceId = spellId,
                spellId = spellId,
            )
        }

        // Affinity keyword abilities (handled separately from ModifySpellCost).
        for (keywordAbility in cardDef.keywordAbilities) {
            if (keywordAbility is KeywordAbility.Affinity) {
                totalReduction += countPermanentsOfType(state, casterId, keywordAbility.forType)
            }
            if (keywordAbility is KeywordAbility.AffinityForSubtype) {
                totalReduction += countPermanentsWithSubtype(state, casterId, keywordAbility.forSubtype)
            }
        }

        // A capped exile grant discounts only its own cards. The normal permission-consumption
        // path retires the whole group after the permitted number of casts.
        if (spellId != null && fromZone == Zone.EXILE) {
            for (grant in state.mayPlayPermissions) {
                val affinity = grant.affinityFor
                if (affinity == null && grant.genericCostReduction <= 0 && !grant.grantsUndaunted) continue
                if (grant.controllerId == casterId && spellId in grant.cardIds &&
                    grant.authorizesSpell(spell.colors, cardDef.typeLine.cardTypes) &&
                    grant.gateOpen(state, spellId, conditionEvaluator)
                ) {
                    totalReduction += grant.genericCostReduction
                    if (grant.grantsUndaunted) totalReduction += state.getOpponents(casterId).size
                    if (affinity != null) totalReduction += countPermanentsOfType(state, casterId, affinity)
                    break
                }
            }
        }

        // Granted "your next spell this turn has affinity for X" riders (Don & Raph). Each matching
        // rider reduces this spell by the caster's count of its card type at cast time; the rider is
        // consumed by CastSpellHandler when the spell is actually cast.
        for (rider in state.pendingNextSpellAffinities) {
            if (rider.controllerId != casterId) continue
            if (!matchesCardDefinition(cardDef, rider.spellFilter, null, state, state.projectedState, manaValue, spell)) continue
            totalReduction += countPermanentsOfType(state, casterId, rider.forType)
        }

        // Duration-bounded "spells you cast this turn / until your next turn that match … cost {N}
        // less (or more)" modifiers (Will / Rowan, Scion of …; Ral, Leyline Prodigy; Academy
        // Loremaster's tax). The amount was fixed when the granting ability resolved, so unlike
        // the affinity riders above nothing is recomputed here — and unlike them, a matching cast
        // does not consume the entry, except a `nextSpellOnly` one (Peerless Samurai), which
        // CastTriggers.consumeNextSpellRiders spends.
        for (modifier in state.spellCostModifiers) {
            if (modifier.controllerId != casterId) continue
            if (!matchesCardDefinition(cardDef, modifier.spellFilter, null, state, state.projectedState, manaValue, spell)) continue
            if (modifier.increase) totalIncrease += modifier.amount else totalReduction += modifier.amount
        }

        // ModifySpellCost abilities on battlefield permanents, emblems, and cards whose statics
        // function from their zone (eminence).
        for ((sourceId, ability) in modifiers) {
            if (ability.optionalLifePayment != null) continue
            if (!modifiesCastCost(ability, castUsing)) continue
            if (!targetMatchesSpell(ability.target, cardDef, casterId, sourceId, state, chosenTargets, fromZone, manaValue, spell, spellId)) continue
            if (!gatingApplies(state, casterId, ability, declaredCostSlot, sourceId)) continue
            applyToSpellCast(
                state, cardDef, casterId, ability.modification, chosenTargets, sourceId = sourceId,
                setMinimum = { minimumMana = maxOf(minimumMana, it) },
                addGenericReduction = { totalReduction += it },
                addGenericIncrease = { totalIncrease += it },
                addColoredReduction = { coloredReductionSymbols += it },
                addColoredReductionWithOverflow = { coloredReductionWithOverflow += it },
                addColoredIncrease = { coloredIncreaseSymbols += it },
                abilitySourceId = sourceId,
                spellId = spellId,
            )
        }

        // Commander tax (CR 903.8).
        totalIncrease += calculateCommanderTax(state, card, casterId, fromZone)

        // CR 601.2f: the total cost is the base cost plus all cost increases, then minus all cost
        // reductions; the mana component is floored at {0} (it can't be reduced below {0}). Apply
        // increases first so a reduction that overshoots {0} doesn't leave a stale increase behind
        // (e.g. {U} +{1} −{2} → {U}, not {1}{U}).
        // The mana of the either/or half this pricing pays ("… or pay {3}{B}") is an additional
        // cost, so it is part of the total the reductions take generic mana off (CR 601.2f).
        val withLeg = if (costLeg == null) baseCost else baseCost + legSurcharge(cardDef)
        val withDeclaration = if (declaredMana == null) withLeg else withLeg + declaredMana
        var effectiveCost = increaseGenericCost(withDeclaration, totalIncrease + stickerKicks)
        if (coloredIncreaseSymbols.isNotEmpty()) {
            effectiveCost = increaseColoredCost(effectiveCost, coloredIncreaseSymbols)
        }
        effectiveCost = reduceGenericCost(effectiveCost, totalReduction)
        if (coloredReductionSymbols.isNotEmpty()) {
            effectiveCost = reduceColoredCost(effectiveCost, coloredReductionSymbols)
        }
        if (coloredReductionWithOverflow.isNotEmpty()) {
            effectiveCost = reduceColoredCostWithOverflow(effectiveCost, coloredReductionWithOverflow)
        }
        // Last, once the cost is final: symbols the caster may pay with life (K'rrik) become
        // Phyrexian. This changes how the cost may be paid, not the cost, so it follows every
        // increase and reduction.
        val priced = LifePayableMana.apply(state, cardRegistry, casterId, applyOptionalPayments(
            state, cardDef, casterId, effectiveCost, chosenTargets, fromZone, declaredCostSlot, announcedX = announcedX))
        return applyMinimum(state, casterId, spellId, priced, minimumMana, announcedX)
    }

    /**
     * A minimum applies to the final mana component, before convoke, delve and similar payments.
     * Offers apply it through [TargetPricedCost]; the cast totaller defers it until the announced
     * costs and any remaining reductions (splice, emerge, etc.) have been included.
     *
     * [payment] is how the caster pays, once known: it settles which hybrid halves and life
     * payments they chose, which come before determining the total cost (CR 601.2b).
     */
    internal fun applyMinimum(
        state: GameState, casterId: EntityId, spellId: EntityId?, cost: ManaCost, minimum: Int,
        announcedX: Int? = null, payment: PaymentStrategy = PaymentStrategy.AutoPay,
    ): ManaCost {
        if (minimum == 0) return cost
        if (deferMinimum != null) {
            deferMinimum.invoke(minimum)
            return cost
        }
        // X is still symbolic when only some mana may be spent on it.
        val x = if (cost.hasX) announcedX ?: 0 else 0
        fun ManaSymbol.isTwobrid() = this is ManaSymbol.MonocolorHybrid && !colorlessAlternative
        // The pips paid with 2 life each contribute no mana. Null while an auto-payer still picks them.
        val lifePips = when (payment) {
            is PaymentStrategy.Explicit -> payment.phyrexianLifePayments.size
            is PaymentStrategy.FromPool -> 0
            is PaymentStrategy.AutoPay -> if (cost.phyrexianSymbols.isEmpty()) 0 else null
        }
        // Nothing to choose when even the least mana this cost can take meets the minimum.
        val leastMana = cost.withXAs(x).cmc - (lifePips ?: cost.phyrexianSymbols.size) -
            cost.symbols.filter { it.isTwobrid() }.sumOf { (it as ManaSymbol.MonocolorHybrid).generic - 1 }
        if (leastMana >= minimum) return cost
        fun raised(price: ManaCost, paidWithLife: Int) =
            price.increaseGeneric(minimum - (price.withXAs(x).cmc - paidWithLife))
        val twobrid = cost.symbols.any { it.isTwobrid() }
        if (!twobrid && lifePips != null) return raised(cost, lifePips)

        val solver = ManaSolver(cardRegistry, predicateEvaluator)
        val context = spellId?.let { id -> state.getEntity(id)?.get<CardComponent>()?.let { card ->
            spellPaymentContextFor(card, caster = casterId, colors = state.projectedState.colorSetOf(id),
                subtypes = spellSubtypesOf(state, casterId, card))
        } }
        val unusedSources = when (payment) {
            is PaymentStrategy.AutoPay -> emptySet()
            is PaymentStrategy.Explicit -> state.getBattlefield() - payment.manaAbilitiesToActivate.toSet()
            is PaymentStrategy.FromPool -> state.getBattlefield()
        }.toSet()
        // Every pip paid with life makes the raise bigger, so the fewest that pay the price they
        // lead to are what the payer will pick again from the raised price.
        fun price(resolved: ManaCost): ManaCost {
            if (lifePips != null) return raised(resolved, lifePips)
            val pips = resolved.phyrexianSymbols.size
            for (paid in 0..pips) {
                val candidate = raised(resolved, paid)
                val chosen = solver.choosePhyrexianLifePayments(state, casterId, candidate, x, spellContext = context)
                if (chosen != null && chosen.size == paid) return candidate
            }
            return raised(resolved, pips)
        }
        // A twobrid symbol's colored half contributes one mana, its generic half two.
        fun chooseHalf(symbols: List<ManaSymbol>): ManaCost {
            val i = symbols.indexOfFirst { it.isTwobrid() }
            if (i < 0) return price(ManaCost(symbols))
            val hybrid = symbols[i] as ManaSymbol.MonocolorHybrid
            val colored = chooseHalf(symbols.toMutableList().also { it[i] = ManaSymbol.Colored(hybrid.color) })
            if (solver.canPay(state, casterId, colored, x, excludeSources = unusedSources, spellContext = context)) return colored
            return chooseHalf(symbols.toMutableList().also { it[i] = ManaSymbol.Generic(hybrid.generic) })
        }
        return chooseHalf(cost.symbols)
    }

    /**
     * [cardDef]'s mana value as a spell cast with [announcedX] (CR 202.3e: on the stack an {X}
     * counts as the number chosen for it). Its printed mana value when no X is announced.
     */
    fun spellManaValue(cardDef: CardDefinition, announcedX: Int?): Int =
        cardDef.manaCost.cmc + (announcedX ?: 0).coerceAtLeast(0) * cardDef.manaCost.xCount

    /** Apply elected modifiers after every additional mana cost has been included. */
    fun applyOptionalPayments(
        state: GameState, cardDef: CardDefinition, casterId: EntityId, cost: ManaCost,
        chosenTargets: List<EntityId> = emptyList(), fromZone: Zone? = null, declaredCostSlot: ChoiceSlot? = null,
        phyrexianPaidWithLife: List<Color> = emptyList(),
        announcedX: Int? = null,
    ): ManaCost {
        if (optionalCostPayments.isEmpty()) return cost
        val manaValue = spellManaValue(cardDef, announcedX)
        val spell = spellTraitsFor(state, cardDef, casterId)
        var genericReduction = 0
        var genericIncrease = 0
        val coloredReductionSymbols = mutableListOf<ManaSymbol>()
        val coloredReductionWithOverflow = mutableListOf<ManaSymbol>()
        val coloredIncreaseSymbols = mutableListOf<ManaSymbol>()
        for (payment in optionalCostPayments) {
            val ability = optionalModifier(state, payment) ?: continue
            if (!targetMatchesSpell(ability.target, cardDef, casterId, payment.sourceId, state, chosenTargets, fromZone, manaValue, spell)) continue
            if (!gatingApplies(state, casterId, ability, declaredCostSlot, payment.sourceId)) continue
            applyToSpellCast(
                state, cardDef, casterId, ability.modification, chosenTargets, sourceId = payment.sourceId,
                addGenericReduction = { genericReduction += it }, addGenericIncrease = { genericIncrease += it },
                addColoredReduction = { coloredReductionSymbols += it },
                addColoredReductionWithOverflow = { coloredReductionWithOverflow += it },
                addColoredIncrease = { coloredIncreaseSymbols += it }, abilitySourceId = payment.sourceId,
            )
        }

        var result = increaseGenericCost(cost, genericIncrease)
        result = increaseColoredCost(result, coloredIncreaseSymbols)
        result = reduceGenericCost(result, genericReduction)
        result = reduceOptionalColored(result, coloredReductionSymbols, phyrexianPaidWithLife)
        return reduceColoredCostWithOverflow(result, coloredReductionWithOverflow)
    }

    /**
     * The effective cost of casting [face] of [cardDef] instead of its primary characteristics —
     * a split half (CR 709.3b), an Adventure or Omen (CR 715.3b), a modal DFC's spell back
     * (CR 712.11c) or a prepare-spell copy (CR 722.3c).
     *
     * On the stack such a spell has only the face's characteristics, so every cost modifier is
     * judged against the face, and the face is priced exactly like a normal cast with its own mana
     * cost as the base. "Noncreature spells you cast cost {1} less" (Geist of Saint Thalia)
     * discounts a creature card's Adventure or prepare spell, and a noncreature tax applies to
     * it — reading the card's creature type line instead got both wrong.
     */
    fun calculateFaceCastCost(
        state: GameState,
        cardDef: CardDefinition,
        face: CardFace,
        casterId: EntityId,
        chosenTargets: List<EntityId> = emptyList(),
        fromZone: Zone? = null,
        declaredCostSlot: ChoiceSlot? = null,
        announcedX: Int? = null,
        spellId: EntityId? = null,
    ): ManaCost = calculateEffectiveCost(
        state, faceCharacteristics(cardDef, face), casterId, chosenTargets, fromZone, declaredCostSlot,
        card = cardDef, spellId = spellId, announcedX = announcedX,
    )

    /** [cardDef] seen with only [face]'s characteristics, as the spell is while on the stack. */
    internal fun faceCharacteristics(cardDef: CardDefinition, face: CardFace): CardDefinition = cardDef.copy(
        name = face.name,
        manaCost = face.manaCost,
        typeLine = face.typeLine,
        oracleText = face.oracleText,
        creatureStats = null,
        keywords = face.keywords,
        keywordAbilities = emptyList(),
        script = face.script,
        colorIndicator = null,
        layout = CardLayout.NORMAL,
        cardFaces = emptyList(),
    )

    /**
     * Compute commander tax for [cardDef] when cast from [fromZone].
     *
     * Returns 0 unless [fromZone] is `Zone.COMMAND` and the corresponding entity carries a
     * `CommanderComponent`. The tax is `2 * castsFromCommandZone` generic mana, applied alongside
     * other generic-cost increases. Locating the entity uses the deck-time `cardDefinitionId`
     * suffix (`Name#Set-CN`) plus the bare name, mirroring how `GameInitializer` builds the id.
     */
    private fun calculateCommanderTax(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        fromZone: Zone?,
    ): Int {
        if (fromZone != Zone.COMMAND) return 0
        val commandZone = state.zones[
            com.wingedsheep.engine.state.ZoneKey(casterId, Zone.COMMAND),
        ] ?: return 0
        val match = commandZone.firstNotNullOfOrNull { entityId ->
            val container = state.getEntity(entityId) ?: return@firstNotNullOfOrNull null
            val card = container.get<CardComponent>() ?: return@firstNotNullOfOrNull null
            val commander = container.get<CommanderComponent>() ?: return@firstNotNullOfOrNull null
            if (commander.ownerId != casterId) return@firstNotNullOfOrNull null
            if (card.name != cardDef.name) return@firstNotNullOfOrNull null
            commander
        } ?: return 0
        if (cardDef.script.commanderTaxLife != null) return 0
        return 2 * match.castsFromCommandZone
    }

    /**
     * Scan battlefield permanents, emblems, and the zones zone-scoped statics function from for
     * [ModifySpellCost] static abilities, returning each (sourceEntityId, ability) pair.
     * Class-level filtering via [ClassLevelComponent] is honored.
     *
     * [castCardId] is the card being cast, excluded as a source: by the time its cost is determined
     * it has moved to the stack (CR 601.2a, 601.2f), where none of its statics function — so The
     * Ur-Dragon cast from the command zone doesn't discount itself. (A battlefield source can never
     * be the spell, so this only ever drops a command-zone or graveyard source.)
     */
    private fun scanModifySpellCost(state: GameState, castCardId: EntityId? = null): List<Pair<EntityId, ModifySpellCost>> {
        val results = mutableListOf<Pair<EntityId, ModifySpellCost>>()
        val holders = state.projectedState.staticAbilityHolders(state, cardRegistry)
        if (holders.isNotEmpty()) for (entityId in state.getBattlefield()) {
            if (entityId !in holders) continue
            for (ability in state.functioningPrintedStatics(entityId, cardRegistry)) {
                if (ability is ModifySpellCost) results += entityId to ability
            }
        }
        // Planes and ongoing schemes have statics but never appear in a player's battlefield.
        for (source in state.faceUpVariants) {
            if (source !in holders) continue
            for (ability in state.functioningPrintedStatics(source, cardRegistry)) {
                if (ability is ModifySpellCost) results += source to ability
            }
        }
        // Granted ones (a GrantStaticAbility — Jubilant Skybonder's flyers) exist only in
        // projection, paired with their holder so "this creature" reads relative to it. A printed
        // instance projects only when it carries an optional life payment, which is read through
        // [optionalPayments] instead, so skipping those here never double-counts a printed one.
        val projected = state.projectedState
        for (entityId in holders) {
            for (ability in projected.getStaticAbilities(entityId)) {
                if (ability is ModifySpellCost && ability.optionalLifePayment == null) results += entityId to ability
            }
        }
        // Emblems are synthetic, non-battlefield sources. Their owned statics remain active
        // after the permanent that created them leaves, and each emblem contributes separately.
        for (entityId in state.emblems) {
            val container = state.getEntity(entityId) ?: continue
            val statics = container.get<EmblemStaticAbilityComponent>() ?: continue
            for (ability in statics.abilities) {
                if (ability is ModifySpellCost) results += entityId to ability
            }
        }
        // Statics that function from outside the battlefield (CR 113.6b — eminence: "as long as
        // The Ur-Dragon is in the command zone or on the battlefield, …"), pre-lowered onto the card
        // at creation, so this is one component read per card in those zones — the command zone
        // holds a commander or two. Only the entry for the zone the card is actually in counts.
        for (zone in ZoneScopedStaticAbility.PLAYER_ZONES) for (playerId in state.turnOrder) {
            for (entityId in state.getZone(playerId, zone)) {
                if (entityId == castCardId) continue
                val zoneStatics = state.getEntity(entityId)?.get<ZoneStaticEffectsComponent>() ?: continue
                if (state.projectedState.hasLostAbilitiesInGraveyard(entityId)) continue
                zoneStatics.costModifiersByZone[zone]?.forEach { results += entityId to it }
            }
        }
        state.forEachStackStatic<ModifySpellCost>(cardRegistry) { id, _, modifier ->
            if (id != castCardId) results += id to modifier
        }
        return results
    }

    /**
     * Permanents use projected control; emblems read their fixed controller directly. A card whose
     * static functions from a graveyard or the command zone has no controller there, so "you" is
     * its owner (CR 108.4a / 109.5) — but only while it actually sits in one of those zones of its
     * owner's. A phased-out permanent is still in the battlefield list with no projected
     * controller; it must stay controller-less (so its statics don't apply), not fall back to its
     * owner.
     */
    private fun modifierController(state: GameState, sourceId: EntityId): EntityId? {
        state.projectedState.getController(sourceId)?.let { return it }
        val source = state.getEntity(sourceId) ?: return null
        if (source.has<EmblemStaticAbilityComponent>()) return source.get<ControllerComponent>()?.playerId
        if (sourceId in state.stack) {
            return source.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()?.casterId
        }
        if (!source.has<ZoneStaticEffectsComponent>()) return null
        val ownerId = source.get<CardComponent>()?.ownerId ?: return null
        val inScopedZone = ZoneScopedStaticAbility.PLAYER_ZONES.any { zone ->
            sourceId in state.getZone(com.wingedsheep.engine.state.ZoneKey(ownerId, zone))
        }
        return if (inScopedZone) ownerId else null
    }

    /**
     * Whether [cardDef] (cast by [casterId]) is a target of [target] for the given
     * [sourceId] permanent on the battlefield (or null for self-cast).
     */
    private fun targetMatchesSpell(
        target: SpellCostTarget,
        cardDef: CardDefinition,
        casterId: EntityId,
        sourceId: EntityId,
        state: GameState,
        chosenTargets: List<EntityId> = emptyList(),
        fromZone: Zone? = null,
        manaValue: Int = cardDef.manaCost.cmc,
        spell: SpellTraits = printedTraits(cardDef),
        spellId: EntityId? = null,
    ): Boolean {
        return when (target) {
            SpellCostTarget.SelfCast -> false
            is SpellCostTarget.YouCast -> {
                val controller = modifierController(state, sourceId)
                // Ownership belongs to a specific object, not its card definition. Keep the
                // announced characteristics (including X and the cast face) for card predicates.
                val scope = target.filter.controllerPredicate
                controller == casterId &&
                    (scope == null || spellId != null && predicateEvaluator.matches(
                        state, state.projectedState, spellId, GameObjectFilter(controllerPredicate = scope),
                        PredicateContext(controllerId = casterId, sourceId = sourceId)
                    )) &&
                    matchesCardDefinition(cardDef, target.filter, sourceId, state, state.projectedState, manaValue, spell)
            }
            is SpellCostTarget.AnyCaster -> matchesCardDefinition(cardDef, target.filter, sourceId, state, state.projectedState, manaValue, spell)
            is SpellCostTarget.OpponentsCast -> opponentsCastMatches(target, cardDef, casterId, sourceId, state, manaValue, spell)
            is SpellCostTarget.PlayerCasts ->
                namedPlayerOf(state, sourceId, target.player) == casterId &&
                    matchesCardDefinition(cardDef, target.filter, sourceId, state, state.projectedState, manaValue, spell)
            is SpellCostTarget.OpponentsCastTargeting ->
                opponentsCastTargetingMatches(state, casterId, sourceId, target, chosenTargets)
            is SpellCostTarget.OpponentsCastFromZones -> {
                // Source must be controlled by an opponent of the caster, the spell must be cast
                // from one of the named zones, and the card must match the filter.
                if (fromZone == null || fromZone !in target.zones) return false
                val sourceController = modifierController(state, sourceId) ?: return false
                if (!state.areOpponents(sourceController, casterId)) return false
                matchesCardDefinition(cardDef, target.filter, sourceId, state, state.projectedState, manaValue, spell)
            }
            is SpellCostTarget.YouCastFromZones -> {
                // Source must be controlled by the caster, the spell must be cast from one of the
                // named zones, and the card must match the filter (Doc Aurlock).
                if (fromZone == null || fromZone !in target.zones) return false
                val sourceController = modifierController(state, sourceId) ?: return false
                if (sourceController != casterId) return false
                matchesCardDefinition(cardDef, target.filter, sourceId, state, state.projectedState, manaValue, spell)
            }
            SpellCostTarget.FaceDownYouCast -> spell.faceDown && modifierController(state, sourceId) == casterId
            // Turning a permanent face up is not casting a spell: see [calculateMorphCostIncrease].
            SpellCostTarget.MorphActivation -> false
        }
    }

    /**
     * The single player [player] names on the cost modifier's source, for
     * [SpellCostTarget.PlayerCasts]: the player an "enchant player" Aura is attached to, or the
     * opponent / player recorded as the source entered. Null — no caster is taxed — when the
     * source names nobody right now.
     */
    private fun namedPlayerOf(state: GameState, sourceId: EntityId, player: Player): EntityId? {
        val source = state.getEntity(sourceId) ?: return null
        return when (player) {
            Player.EnchantedPlayer ->
                com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.enchantedPlayer(sourceId, state)
            Player.ChosenOpponent -> source.chosenOpponent()
            Player.ChosenPlayer -> source.chosenPlayer()
            else -> null
        }
    }

    /**
     * [SpellCostTarget.OpponentsCast]: the source is controlled by an opponent of the caster and
     * the card matches the filter. Shared by the ordinary and the alternative-base cost paths.
     */
    private fun opponentsCastMatches(
        target: SpellCostTarget.OpponentsCast,
        cardDef: CardDefinition,
        casterId: EntityId,
        sourceId: EntityId,
        state: GameState,
        manaValue: Int = cardDef.manaCost.cmc,
        spell: SpellTraits = printedTraits(cardDef),
    ): Boolean {
        val sourceController = modifierController(state, sourceId) ?: return false
        if (!state.areOpponents(sourceController, casterId)) return false
        return matchesCardDefinition(cardDef, target.filter, sourceId, state, state.projectedState, manaValue, spell)
    }

    /**
     * True iff the source is controlled by an opponent of the caster, and at least
     * one of the caster's chosen targets matches [target]'s group relative to the
     * source — or is the player its `targetPlayer` names. Implements the matching half of
     * [SpellCostTarget.OpponentsCastTargeting] (e.g. Terror of the Peaks' "this creature",
     * Kopala's "Merfolk you control", Monastery Siege's "you or a permanent you control").
     */
    private fun opponentsCastTargetingMatches(
        state: GameState,
        casterId: EntityId,
        sourceId: EntityId,
        target: SpellCostTarget.OpponentsCastTargeting,
        chosenTargets: List<EntityId>,
    ): Boolean {
        if (chosenTargets.isEmpty()) return false
        val sourceController = modifierController(state, sourceId) ?: return false
        if (!state.areOpponents(sourceController, casterId)) return false
        val protectedPlayer = when (val player = target.targetPlayer) {
            null -> null
            Player.You -> sourceController
            else -> namedPlayerOf(state, sourceId, player)
        }
        if (protectedPlayer != null && protectedPlayer in chosenTargets) return true
        return anyTargetInGroup(state, predicateEvaluator, sourceId, sourceController, target.targetFilter, chosenTargets)
    }

    /**
     * Whether the [ability]'s gating allows it to apply to a cast by [casterId].
     *
     * [sourceId] is the permanent or emblem the modifier is printed on, or null for a self-cast
     * modifier printed on the spell itself.
     */
    private fun gatingApplies(
        state: GameState,
        casterId: EntityId,
        ability: ModifySpellCost,
        declaredCostSlot: ChoiceSlot?,
        sourceId: EntityId?,
    ): Boolean {
        return when (val gating = ability.gating) {
            CostGating.None -> true
            is CostGating.NthOfTypePerTurn -> {
                val filter = filterForGating(ability.target) ?: return false
                // "The first kicked spell ..." — the priced cast must declare the optional cost,
                // and only earlier casts that declared it count (CR 601.2b announces it).
                val declared = gating.declaredCost
                if (declared != null && declaredCostSlot != declared &&
                    !(declared == ChoiceSlot.KICKED && stickerKicks > 0)
                ) return false
                val records = state.spellsCastThisTurnByPlayer[casterId] ?: emptyList()
                val priorMatching = records.count {
                    (declared == null || it.declaredCostSlot == declared) && predicateEvaluator.matchesFilter(it, filter)
                }
                priorMatching == gating.n - 1
            }
            is CostGating.OnlyIf -> {
                // "You" in a static ability is its controller, so player-scoped conditions
                // ("during your turn", "you've gained life this turn", ...) evaluate against the
                // modifier's controller: Paladin Class taxes opponents' spells during *its
                // controller's* turn, not the caster's. A self-cast modifier has no source
                // permanent; the card is the spell, so "you" is the caster.
                // The optional additional cost this cast declares is part of the branch being
                // priced, not of the game state — a "costs {2} less to cast if it's bargained"
                // reduction (CR 702.166, Hamlet Glutton) applies only to the bargained variant, and
                // the spell has no durable choice bag yet, so the declaration rides the context.
                val ctx = EffectContext(
                    sourceId = sourceId,
                    controllerId = if (gating.conditionFromCaster) casterId
                        else sourceId?.let { modifierController(state, it) } ?: casterId,
                    declaredCostSlot = declaredCostSlot,
                )
                conditionEvaluator.evaluate(state, gating.condition, ctx)
            }
        }
    }

    /**
     * Whether [ability] modifies the cost this cast pays: a [ModifySpellCost.castUsing] modifier
     * ("dash costs you pay cost {2} less") touches only a cast paying that keyword's alternative
     * cost (CR 118.9), never the mana cost or another alternative cost of the same spell.
     */
    private fun modifiesCastCost(ability: ModifySpellCost, castUsing: Keyword?): Boolean =
        ability.optionalCost == null && (ability.castUsing == null || ability.castUsing == castUsing)

    /**
     * [cost] as [casterId] would pay it for the spell [spellId]: its mana less every
     * [ModifySpellCost.optionalCost] reduction naming its slot ("buyback costs cost {2} less",
     * Memory Crystal). Only that cost's own generic mana shrinks (CR 601.2f), so an excess never
     * reaches the rest of the spell's price. [cardDef] is the spell with the characteristics it is
     * cast with.
     */
    fun effectiveOptionalCost(
        state: GameState,
        cost: KeywordAbility.OptionalAdditionalCost,
        cardDef: CardDefinition,
        casterId: EntityId,
        spellId: EntityId,
    ): KeywordAbility.OptionalAdditionalCost {
        val mana = cost.manaCost ?: return cost
        if (cost.declaredSlot !in ModifySpellCost.OPTIONAL_COST_NAMES) return cost
        val modifiers = scanModifySpellCost(state, spellId).filter { (_, ability) -> ability.optionalCost == cost.declaredSlot }
        if (modifiers.isEmpty()) return cost
        val spell = spellTraitsFor(state, cardDef, casterId, spellId)
        val reduction = modifiers.sumOf { (sourceId, ability) ->
            val amount = (ability.modification as? CostModification.ReduceGeneric)?.amount ?: 0
            if (targetMatchesSpell(ability.target, cardDef, casterId, sourceId, state, spell = spell, spellId = spellId)) amount else 0
        }
        return if (reduction == 0) cost else cost.copy(manaCost = reduceGenericCost(mana, reduction))
    }

    private fun filterForGating(target: SpellCostTarget) = when (target) {
        SpellCostTarget.FaceDownYouCast -> GameObjectFilter.Creature.faceDown()
        is SpellCostTarget.YouCast -> target.filter
        is SpellCostTarget.AnyCaster -> target.filter
        is SpellCostTarget.OpponentsCast -> target.filter
        is SpellCostTarget.PlayerCasts -> target.filter
        else -> null  // Gating requires a filter to know what "of type" means.
    }

    /**
     * Apply a single cost modification to the running totals for a spell cast.
     *
     * [sourceId] is the battlefield permanent whose [ModifySpellCost] this is, or null for a
     * self-cast modifier printed on the spell itself. Source-relative reduction sources
     * ([CostReductionSource.Dynamic]) read it; every other source ignores it.
     */
    private fun applyToSpellCast(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        modification: CostModification,
        chosenTargets: List<EntityId>,
        sourceId: EntityId?,
        addGenericReduction: (Int) -> Unit,
        addGenericIncrease: (Int) -> Unit,
        addColoredReduction: (ManaSymbol) -> Unit,
        addColoredReductionWithOverflow: (ManaSymbol) -> Unit,
        addColoredIncrease: (ManaSymbol) -> Unit,
        setMinimum: (Int) -> Unit = {},
        abilitySourceId: EntityId? = null,
        // The card being cast, when known — the spell-relative sources must not count it where
        // it still sits while priced (a flashback card in the graveyard, CR 601.2a).
        spellId: EntityId? = null,
    ) {
        when (modification) {
            is CostModification.ReduceGeneric -> addGenericReduction(modification.amount)
            is CostModification.ReduceGenericBy ->
                addGenericReduction(
                    evaluateReduction(state, modification.source, casterId, chosenTargets, abilitySourceId, cardDef, spellId)
                )
            is CostModification.ReduceColored -> {
                ManaCost.parse(modification.symbols).symbols
                    .filterIsInstance<ManaSymbol.Colored>()
                    .forEach(addColoredReduction)
            }
            is CostModification.ReduceColoredPerUnit -> {
                val units =
                    evaluateReduction(state, modification.countSource, casterId, chosenTargets, abilitySourceId, cardDef, spellId)
                val coloredSymbols = ManaCost.parse(modification.symbols).symbols
                    .filterIsInstance<ManaSymbol.Colored>()
                repeat(units) { coloredSymbols.forEach(addColoredReductionWithOverflow) }
            }
            is CostModification.ReduceColoredIfAnyTargetMatches -> {
                if (chosenTargets.isNotEmpty() &&
                    anyTargetMatchesFilter(state, casterId, chosenTargets, modification.filter, abilitySourceId)
                ) {
                    ManaCost.parse(modification.symbols).symbols
                        .filterIsInstance<ManaSymbol.Colored>()
                        .forEach(addColoredReduction)
                }
            }
            is CostModification.MinimumMana -> setMinimum(modification.amount)
            is CostModification.IncreaseGeneric -> addGenericIncrease(modification.amount)
            is CostModification.IncreaseGenericBy ->
                addGenericIncrease(
                    evaluateReduction(state, modification.source, casterId, chosenTargets, abilitySourceId, cardDef, spellId)
                )
            is CostModification.IncreaseColored -> {
                ManaCost.parse(modification.symbols).symbols
                    .filterIsInstance<ManaSymbol.Colored>()
                    .forEach(addColoredIncrease)
            }
            is CostModification.IncreaseManaPerUnit -> {
                val units =
                    evaluateReduction(state, modification.countSource, casterId, chosenTargets, abilitySourceId, cardDef, spellId)
                val perUnit = ManaCost.parse(modification.symbols)
                val coloredSymbols = perUnit.symbols.filterIsInstance<ManaSymbol.Colored>()
                if (units > 0 && perUnit.genericAmount > 0) addGenericIncrease(units * perUnit.genericAmount)
                repeat(units) { coloredSymbols.forEach(addColoredIncrease) }
            }
            is CostModification.IncreaseGenericPerOtherSpellThisTurn -> {
                val spellsCast = state.playerSpellsCastThisTurn[casterId] ?: 0
                addGenericIncrease(spellsCast * modification.amountPerSpell)
            }
            is CostModification.IncreaseGenericIfAnyTargetMatches -> {
                if (chosenTargets.isNotEmpty() &&
                    anyTargetMatchesFilter(state, casterId, chosenTargets, modification.filter, abilitySourceId)
                ) {
                    addGenericIncrease(modification.amount)
                }
            }
            is CostModification.IncreaseLife -> {
                // Life is not part of the mana cost — collected separately via
                // [calculateAdditionalLifeCost] and paid alongside mana in CastSpellHandler.
            }
        }
    }

    /**
     * Evaluate the reduction amount from a CostReductionSource.
     *
     * [abilitySourceId] is the battlefield permanent the reducing [ModifySpellCost] is printed on,
     * or null when the reduction comes from the spell's own script (a `SelfCast` reduction, where
     * there is no permanent to read). Only the source-reading sources need it — the
     * attachment-reading [CostReductionSource.AttachedPermanentProperty] and the general
     * [CostReductionSource.Dynamic], which reads the source permanent's own characteristics rather
     * than those of whatever it is attached to. Everything else aggregates over what [playerId]
     * controls.
     */
    private fun evaluateReduction(
        state: GameState,
        source: CostReductionSource,
        playerId: EntityId,
        chosenTargets: List<EntityId> = emptyList(),
        abilitySourceId: EntityId? = null,
        spellCard: CardDefinition? = null,
        spellId: EntityId? = null,
    ): Int {
        return when (source) {
            is CostReductionSource.Fixed -> source.amount
            // CR 702.179f — "no speed" is 0, which GameState.speed already returns, so no has-speed
            // branch is needed. playerId is the casting player, and speed is never team-pooled.
            is CostReductionSource.YourSpeed -> state.speed(playerId)
            CostReductionSource.CommanderSpellCasts -> {
                val controller = abilitySourceId?.let { modifierController(state, it) } ?: return 0
                val commander = spellId?.let { state.getEntity(it)?.get<CommanderComponent>() }
                commander?.takeIf { it.ownerId == controller }?.castsFromCommandZone ?: 0
            }
            is CostReductionSource.CreaturesYouControl -> countCreatures(state, playerId)
            is CostReductionSource.TotalPowerYouControl -> sumPower(state, playerId)
            is CostReductionSource.ArtifactsYouControl -> countArtifacts(state, playerId)
            is CostReductionSource.ColorsAmongPermanentsYouControl -> countColors(state, playerId)
            CostReductionSource.ChosenColorsOfSpell -> {
                if (abilitySourceId == null || spellCard == null) return 0
                val colors = spellColorsFor(state, spellCard, playerId)
                state.getEntity(abilitySourceId)?.chosenColors().orEmpty().count { it in colors }
            }
            is CostReductionSource.FixedIfControlFilter -> {
                val controls = controlsMatchingPermanent(state, playerId, source.filter)
                if (controls) source.amount else 0
            }
            is CostReductionSource.CardsInGraveyardMatchingFilter -> {
                countCards(state, playerId, Zone.GRAVEYARD, source.filter) * source.amountPerCard
            }
            is CostReductionSource.CardsInGraveyardAndExileMatchingFilter -> {
                val graveyardCount = countCards(state, playerId, Zone.GRAVEYARD, source.filter)
                val exileCount = countCards(state, playerId, Zone.EXILE, source.filter)
                (graveyardCount + exileCount) * source.amountPerCard
            }
            is CostReductionSource.PermanentsWithCounterYouControl -> {
                countPermanentsWithCounter(state, playerId, source.filter, source.counterType)
            }
            is CostReductionSource.FixedIfAnyTargetMatches -> {
                if (chosenTargets.isEmpty()) 0
                else if (anyTargetMatchesFilter(state, playerId, chosenTargets, source.filter, abilitySourceId)) source.amount
                else 0
            }
            // "for each target [beyond the first]" — different players and objects, not uses of
            // the word "target" (Hinata's ruling). 0 while targets are still unchosen;
            // [calculateMinPossibleCost] prices the cheapest reachable count for affordability.
            // With a filter only the matching targets count — "for each creature it targets"
            // (Battlefield Thaumaturge), read relative to the modifier's permanent.
            is CostReductionSource.ChosenTargets -> {
                val counted = source.filter?.let { filter ->
                    countTargetsMatchingFilter(state, playerId, chosenTargets.distinct(), filter, abilitySourceId)
                } ?: chosenTargets.distinct().size
                (counted - source.beyond).coerceAtLeast(0)
            }
            is CostReductionSource.FixedIfCreatureAttackingYou -> {
                if (isAnyCreatureAttacking(state, playerId)) source.amount else 0
            }
            is CostReductionSource.GreatestPropertyAmongPermanentsYouControl -> {
                greatestPropertyAmongMatching(state, playerId, source.filter, source.property)
            }
            is CostReductionSource.TotalPropertyAmongPermanentsYouControl -> {
                totalPropertyAmongMatching(state, playerId, source.filter, source.property)
            }
            is CostReductionSource.AttachedPermanentProperty -> {
                attachedPermanentProperty(state, abilitySourceId, source.property)
            }
            is CostReductionSource.Dynamic -> {
                dynamicReductionValue(state, abilitySourceId, playerId, source.amount)
            }
            is CostReductionSource.FixedIfCreatureDiedThisTurn -> {
                if (anyCreatureDiedThisTurn(state)) source.amount else 0
            }
            is CostReductionSource.FixedIfVoid -> {
                if (state.nonlandPermanentLeftBattlefieldThisTurn || state.spellWarpedThisTurn)
                    source.amount
                else 0
            }
            is CostReductionSource.PermanentsYouControlMatching ->
                countControlledPermanentsMatching(state, playerId, source.filter)
            is CostReductionSource.DifferentlyNamedPermanentsYouControl ->
                countDifferentlyNamedPermanents(state, playerId, source.filter)
            is CostReductionSource.PermanentsOnBattlefieldMatching ->
                countBattlefieldPermanentsMatching(state, playerId, source.filter)
            is CostReductionSource.PermanentsSacrificedThisTurn ->
                state.permanentsSacrificedThisTurn * source.amountPerPermanent
            is CostReductionSource.CreaturesThatAttackedThisTurn ->
                countCreaturesThatAttackedThisTurn(state, if (source.yoursOnly) playerId else null) *
                    source.amountPerCreature
            is CostReductionSource.CardTypesInYourGraveyard ->
                countGraveyardCardTypes(state, playerId) * source.amountPerType
            is CostReductionSource.SharedCardTypesWithLinkedExile ->
                sharedCardTypesWithLinkedExile(state, abilitySourceId, spellCard) * source.amountPerType
            is CostReductionSource.CardsInGraveyardSharingNameWithSpell ->
                countGraveyardCardsSharingName(state, playerId, spellCard, spellId) * source.amountPerCard
        }
    }

    /**
     * The number of cards in [playerId]'s graveyard with the same name as the spell being cast —
     * Locket of Yesterdays. CR 201.2a: one name in common is enough, so a split card in the
     * graveyard (both names, CR 709.4a) counts toward either half; [spellCard] carries only the cast
     * face's name. A face-down spell is nameless (CR 708.2a), and a null or blank [spellCard]
     * reduces by 0. Graveyard cards have no projection, so the printed name is authoritative.
     */
    private fun countGraveyardCardsSharingName(
        state: GameState,
        playerId: EntityId,
        spellCard: CardDefinition?,
        spellId: EntityId?,
    ): Int {
        val spellName = spellCard?.name?.takeIf { it.isNotBlank() } ?: return 0
        return state.getGraveyard(playerId).count { entityId ->
            // The spell is on the stack as its cost is determined (CR 601.2a, 601.2f), so a card
            // priced from the graveyard (flashback) is not "in your graveyard" for its own count.
            if (entityId == spellId) return@count false
            val container = state.getEntity(entityId) ?: return@count false
            ObjectNames.share(ObjectNames.of(container), spellName)
        }
    }

    /**
     * The number of card types (CR 205.2a) the spell being cast shares with the cards exiled with
     * [abilitySourceId] — Cemetery Prowler. Distinct types on both sides, so two exiled creature
     * cards share one type with a creature spell, not two (the card's own ruling).
     *
     * Reads printed type lines: the spell is on the stack and the exiled cards are in exile, and
     * neither is a battlefield permanent whose types a continuous effect could have changed. A
     * spell with no visible card types (a face-down morph, which reaches here with a null
     * [spellCard]) shares nothing and reduces by 0.
     */
    private fun sharedCardTypesWithLinkedExile(
        state: GameState,
        abilitySourceId: EntityId?,
        spellCard: CardDefinition?
    ): Int {
        val spellTypes = spellCard?.typeLine?.cardTypes?.toSet().orEmpty()
        if (spellTypes.isEmpty()) return 0
        val exiledTypes = linkedExileCardTypes(state, abilitySourceId)
        return spellTypes.count { it in exiledTypes }
    }

    /**
     * The distinct card types among the cards exiled with [sourceId] (its linked-exile pile),
     * read off their printed type lines — exiled cards have no battlefield projection. Shared by
     * the per-type reduction above and the [CardPredicate.SharesCardTypeWithLinkedExile] spell
     * filter (Semblance Anvil's flat "{2} less" for spells sharing a type with the imprinted card).
     */
    private fun linkedExileCardTypes(state: GameState, sourceId: EntityId?): Set<CardType> =
        LinkedExileLookup.exiledCards(state, sourceId)
            .mapNotNull { state.getEntity(it)?.get<CardComponent>()?.typeLine?.cardTypes }
            .flatMapTo(mutableSetOf()) { it }

    /**
     * The number of distinct card types (CR 205.2a) among the cards in [playerId]'s graveyard —
     * Emrakul, the Promised End. Supertypes and subtypes never count, and a type shared by several
     * cards counts once, so this is bounded by the number of card types rather than the graveyard's
     * size.
     *
     * The graveyard is not the battlefield, so the printed type line is authoritative and no
     * projection is needed (continuous effects don't change the types of cards in a graveyard).
     * Mirrors `Aggregation.DISTINCT_TYPES` in `DynamicAmountEvaluator`, which backs
     * `Conditions.Delirium` over the same zone.
     */
    private fun countGraveyardCardTypes(state: GameState, playerId: EntityId): Int =
        state.getGraveyard(playerId)
            .mapNotNull { state.getEntity(it)?.get<CardComponent>()?.typeLine?.cardTypes }
            .flatMapTo(mutableSetOf()) { it }
            .size

    /**
     * The number of creatures declared as attackers this turn by any player — or only by
     * [onlyPlayer] ("creatures you attacked with"), when given — across every combat
     * phase. Reads the per-player `PlayerAttackersThisTurnComponent` sets that
     * `AttackPhaseManager` unions at each declare-attackers step, so an attacker that has since
     * died, been exiled, or been bounced still counts — the count is turn history, not a
     * battlefield scan. Cleared with the components at end-of-turn cleanup.
     *
     * Counts creatures, not cards or declarations: one that attacked in two combats counts once,
     * even if two players declared it, and one that left and came back in between counts twice.
     */
    private fun countCreaturesThatAttackedThisTurn(state: GameState, onlyPlayer: EntityId?): Int =
        (onlyPlayer?.let(::listOf) ?: state.turnOrder).flatMapTo(mutableSetOf()) { playerId ->
            state.getEntity(playerId)
                ?.get<PlayerAttackersThisTurnComponent>()
                ?.distinctAttackers()
                .orEmpty()
        }.size

    /**
     * Whether a creature died this turn under any player's control. Reads the same per-player
     * `CreaturesDiedThisTurnComponent` tallies that back
     * [com.wingedsheep.sdk.scripting.conditions.CreatureDiedThisTurnCondition] — turn history that
     * `ZoneTransitionService` increments on death and `CleanupPhaseManager` clears at end of turn,
     * so a creature that died and then left the graveyard still counts.
     */
    private fun anyCreatureDiedThisTurn(state: GameState): Boolean =
        state.turnOrder.any { playerId ->
            (state.getEntity(playerId)?.get<CreaturesDiedThisTurnComponent>()?.count ?: 0) > 0
        }

    /**
     * Count permanents the player controls matching the filter. Iterates the projected-control
     * view (`controlledBattlefield`) so control-changing effects are honored, and evaluates the
     * filter through [PredicateEvaluator] against projected state so type/power/subtype checks
     * see buffs, counters, and lords (CR 613). The "you control" analogue of
     * [countBattlefieldPermanentsMatching].
     */
    private fun countControlledPermanentsMatching(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter
    ): Int {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        return state.controlledBattlefield(playerId).count { entityId ->
            predicateEvaluator.matches(state, projected, entityId, filter, context)
        }
    }

    /**
     * Count permanents on the battlefield (across all players) matching the filter.
     * Uses projected state for type/subtype checks to honor continuous effects.
     */
    private fun countBattlefieldPermanentsMatching(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter
    ): Int {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        return state.getBattlefield().count { entityId ->
            predicateEvaluator.matches(state, projected, entityId, filter, context)
        }
    }

    /**
     * Find the greatest value of [property] among permanents the player controls matching a filter.
     * Returns 0 if none match. Power/toughness are read from projected state (CR 613) so counters
     * and continuous buffs count, falling back to the printed base when a permanent has no projected
     * P/T; base power/toughness read the printed base directly; mana value is the permanent's own
     * [CardComponent.manaValue] (X-costs contribute X = 0 per Rule 202.3e on the battlefield).
     * Everything is read off the entity, never the card registry, so tokens count too.
     */
    private fun greatestPropertyAmongMatching(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        property: EntityNumericProperty
    ): Int {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        var maxValue = 0
        for (entityId in state.controlledBattlefield(playerId)) {
            if (!predicateEvaluator.matches(state, projected, entityId, filter, context)) continue
            val card = state.getEntity(entityId)?.get<CardComponent>() ?: continue
            val value = numericProperty(projected, entityId, card, property)
            if (value > maxValue) maxValue = value
        }
        return maxValue
    }

    /**
     * Sum [property] over the permanents the player controls matching a filter — the sum twin of
     * [greatestPropertyAmongMatching] (The Lord of the Eagles: "the total power of creatures you
     * control with flying"). Returns 0 if none match.
     *
     * Iterates the projected-control view and evaluates the filter through [PredicateEvaluator]
     * against projected state, exactly like [countControlledPermanentsMatching], so stolen
     * permanents, granted keywords, and type-changing effects are all honored. Negative power
     * subtracts from the total (Ghalta's 2018-01-19 ruling on the same "total power" wording), and
     * only the finished sum is floored at 0 — a net-negative board reduces nothing rather than
     * taxing the spell.
     */
    private fun totalPropertyAmongMatching(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        property: EntityNumericProperty
    ): Int {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        var total = 0
        for (entityId in state.controlledBattlefield(playerId)) {
            if (!predicateEvaluator.matches(state, projected, entityId, filter, context)) continue
            val card = state.getEntity(entityId)?.get<CardComponent>() ?: continue
            total += numericProperty(projected, entityId, card, property)
        }
        return total.coerceAtLeast(0)
    }

    /**
     * The [property] of the permanent [abilitySourceId] is attached to — "equipped creature's
     * power" (Glamdring, Foe-hammer).
     *
     * Returns 0 whenever there is nothing to read: no source permanent (a `SelfCast` reduction
     * printed on the spell itself), a source that isn't attached to anything, or an attachment
     * target that has since left the battlefield. An unequipped Equipment reducing costs by 0 is
     * the correct reading of the oracle text, so failing to 0 here is faithful rather than merely
     * defensive.
     *
     * The attachment is read from the source's `AttachedToComponent` — the same seam
     * `Scope.AttachedTo` uses — and the value from projected state, so the equipped creature's
     * counters, anthems, and the Equipment's own P/T bonus are all included.
     */
    private fun attachedPermanentProperty(
        state: GameState,
        abilitySourceId: EntityId?,
        property: EntityNumericProperty
    ): Int {
        val sourceId = abilitySourceId ?: return 0
        val attachedTo = state.getEntity(sourceId)
            ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()
            ?.targetId
            ?: return 0
        val card = state.getEntity(attachedTo)?.get<CardComponent>() ?: return 0
        return numericProperty(state.projectedState, attachedTo, card, property)
            .coerceAtLeast(0)
    }

    /**
     * The value of a [CostReductionSource.Dynamic] amount, evaluated against the permanent that
     * carries the cost modifier (The Scarlet Witch's "where X is The Scarlet Witch's power").
     *
     * Delegates to [DynamicAmountEvaluator] rather than re-deriving the reads here, so
     * `EffectTarget.Self` and the rest of the [DynamicAmount] vocabulary behave exactly as they
     * do everywhere else — power/toughness come from projected state (CR 613: counters, Auras, and
     * anthems on the source count), base P/T and mana value come from the printed card, and counter
     * counts read the source's [CountersComponent].
     *
     * "You" for the amount is the **source's** controller, not the caster: the amount is a property
     * of the permanent the static lives on, and under [SpellCostTarget.AnyCaster] those are
     * different players. Same choice `CastPermissionUtils` makes for `ReduceActivatedAbilityCost`,
     * except that the controller is read from projected state here so a control-change effect is
     * respected. [casterId] is only a fallback for the unreachable case of a source with no
     * projected controller.
     *
     * The result is floored at 0 per CR 107.1b — "if a calculation that would determine the result
     * of an effect yields a negative number, zero is used instead" — so a source shrunk below 0
     * power reduces nothing rather than taxing the spell. Flooring happens *per source*, which is
     * what CR 107.1b describes: each modifier is its own calculation, so one shrunk source can never
     * eat another source's discount.
     *
     * [sourceId] is null for a self-cast modifier, where there is no source permanent at all (the
     * card is the spell being cast). "You" is then the caster — Deem Inferior's "for each card
     * you've drawn this turn", Bloodsoaked Insight's "each 1 life your opponents have lost this
     * turn" — and source-relative reads (`EffectTarget.Self`'s power) find no source and yield 0.
     */
    private fun dynamicReductionValue(
        state: GameState,
        sourceId: EntityId?,
        casterId: EntityId,
        amount: DynamicAmount
    ): Int {
        val controllerId = sourceId?.let { modifierController(state, it) } ?: casterId
        return dynamicAmountEvaluator.evaluate(
            state,
            amount,
            EffectContext(sourceId = sourceId, controllerId = controllerId),
        ).coerceAtLeast(0)
    }

    /**
     * One battlefield permanent's value for [property]. Power/toughness read projected state
     * (CR 613) and fall back to the printed base when a permanent has no projected P/T; base
     * power/toughness read the printed base directly; mana value is the permanent's own
     * [CardComponent.manaValue], so copy and prototype values count.
     */
    private fun numericProperty(
        projectedState: ProjectedState,
        entityId: EntityId,
        card: CardComponent,
        property: EntityNumericProperty
    ): Int = when (property) {
        EntityNumericProperty.Power ->
            projectedState.getPower(entityId) ?: baseCharacteristic(card.baseStats?.power)
        EntityNumericProperty.Toughness ->
            projectedState.getToughness(entityId) ?: baseCharacteristic(card.baseStats?.toughness)
        EntityNumericProperty.BasePower ->
            projectedState.getBasePower(entityId) ?: baseCharacteristic(card.baseStats?.power)
        EntityNumericProperty.BaseToughness ->
            projectedState.getBaseToughness(entityId) ?: baseCharacteristic(card.baseStats?.toughness)
        EntityNumericProperty.ManaValue -> card.manaValue
        else -> 0
    }

    /** Printed base P/T from a [CharacteristicValue] — the fixed value, a CDA's offset, or 0. */
    private fun baseCharacteristic(value: CharacteristicValue?): Int = when (value) {
        is CharacteristicValue.Fixed -> value.value
        is CharacteristicValue.DynamicWithOffset -> value.offset
        else -> 0
    }

    /**
     * Returns true if any creature on the battlefield is currently attacking [playerId]
     * or a planeswalker they control. Reads [AttackingComponent.defenderId] against the
     * caster and their controlled planeswalkers.
     */
    private fun isAnyCreatureAttacking(state: GameState, playerId: EntityId): Boolean {
        val projected = state.projectedState
        val planeswalkersControlled = state.getBattlefield()
            .filter { id ->
                projected.isPlaneswalker(id) && projected.getController(id) == playerId
            }.toSet()
        for (entityId in state.getBattlefield()) {
            val attacking = state.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.combat.AttackingComponent>()
                ?: continue
            if (attacking.defenderId == playerId || attacking.defenderId in planeswalkersControlled) {
                return true
            }
        }
        return false
    }

    /**
     * Calculate the minimum possible cost for affordability gating during legal-action
     * enumeration. For target-conditional reductions, this assumes the reduction WILL apply
     * iff at least one of the spell's legal targets currently matches the filter — wherever
     * the spell targets, so a graveyard-targeting spell (No One Left Behind) finds its
     * discounted target in the graveyard. A modal spell is priced at its cheapest mode selection,
     * and a spell with no targets earns no such reduction.
     *
     * A modifier counted per target ([CostReductionSource.ChosenTargets] — Hinata, Dawn-Crowned,
     * Fireball) is priced at whichever end of the spell's reachable target counts is cheaper: the
     * most different legal targets under a reduction, the fewest the spell requires under an
     * increase.
     *
     * Used by CastSpellEnumerator so spells like Dire Downdraft show as castable when a
     * discounted target exists, even though the actual cost is locked from chosen targets
     * at cast time. [spellId] is the card being cast, so targeting restrictions that read the
     * source (hexproof, "another") are honoured.
     */
    fun calculateMinPossibleCost(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        spellId: EntityId,
        baseCost: ManaCost = cardDef.manaCost,
        announcedX: Int? = null,
    ): ManaCost = priceByTargets(state, cardDef, casterId, spellId, baseCost, withTable = false, announcedX = announcedX).min

    /**
     * Whether what [cardDef] targets changes its price when [casterId] casts it: a modifier counted
     * per target (Hinata) or a "costs less if it targets …" discount (Killian, Spellwild Ouphe). Each
     * mode of a choose-one spell is then priced by its own targets.
     */
    fun pricedByTargets(state: GameState, cardDef: CardDefinition, casterId: EntityId): Boolean {
        val modifiers = scanModifySpellCost(state)
        return targetCountDirections(state, cardDef, casterId, modifiers).isNotEmpty() ||
            targetDiscounts(state, cardDef, casterId, modifiers).isNotEmpty()
    }

    /**
     * The spell's own static abilities, as they read while it is cast. It is a spell by the time its
     * cost is determined (CR 601.2a, 601.2f), so a change to every spell's text reaches it. A card
     * not yet cast has no text change of its own.
     */
    private fun castStatics(state: GameState, cardDef: CardDefinition): List<StaticAbility> =
        cardDef.script.staticAbilities.applyTextReplacement(TextChanges.merge(state.globalTextChanges, null))

    /** What each "costs less if it targets …" reduction that applies to this cast asks for, with the permanent it is on. */
    private fun targetDiscounts(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        modifiers: List<Pair<EntityId, ModifySpellCost>>,
        announcedX: Int? = null,
    ): List<Pair<GameObjectFilter, EntityId?>> = buildList {
        for (ability in castStatics(state, cardDef)) {
            if (ability !is ModifySpellCost) continue
            if (ability.target != SpellCostTarget.SelfCast) continue
            targetDiscountFilter(ability.modification)?.let { add(it to null) }
        }
        // A permanent's target-conditional discount (Strong Back: "Aura spells you cast that target
        // enchanted creature cost {3} less") is just as unknowable before targets are chosen.
        for ((sourceId, ability) in modifiers) {
            val filter = targetDiscountFilter(ability.modification) ?: continue
            if (!targetMatchesSpell(ability.target, cardDef, casterId, sourceId, state, manaValue = spellManaValue(cardDef, announcedX), spell = spellTraitsFor(state, cardDef, casterId))) continue
            add(filter to sourceId)
        }
    }

    /** What a spell has to target to earn [modification]'s "costs less if it targets …" discount, generic or colored. */
    private fun targetDiscountFilter(modification: CostModification): GameObjectFilter? =
        (modification as? CostModification.ReduceColoredIfAnyTargetMatches)?.filter
            ?: (sourceFromModification(modification) as? CostReductionSource.FixedIfAnyTargetMatches)?.filter

    /**
     * A spell's pre-target price: [min] is [calculateMinPossibleCost]'s cheapest reachable cost,
     * and [byCount] — only when an applicable modifier prices the spell per target
     * ([CostReductionSource.ChosenTargets]) — what it costs for each number of different targets
     * it can be cast with. The client charges a manual mana-source pick from [byCount] once
     * targets are chosen, because [min] is only the cheapest count.
     *
     * Both include a minimum on the total ([CostModification.MinimumMana]), which comes after every
     * cost and discount (CR 601.2f). So change a price with [adjusted], not by editing [min].
     */
    class TargetPricedCost(
        /** The cheapest price before a minimum on the total applies. */
        val open: ManaCost,
        private val openByCount: Map<Int, ManaCost>?,
        private val raise: ((ManaCost) -> ManaCost)? = null,
    ) {
        val min: ManaCost by lazy(LazyThreadSafetyMode.NONE) { raise?.invoke(open) ?: open }
        val byCount: Map<Int, ManaCost>? by lazy(LazyThreadSafetyMode.NONE) {
            if (raise == null) openByCount else openByCount?.mapValues { raise.invoke(it.value) }
        }

        /** The mana a minimum adds to [open]. */
        val shortfall: Int get() = min.cmc - open.cmc

        /** [byCount] as the `LegalAction.manaCostByTargetCount` payload. */
        fun byCountStrings(): Map<Int, String>? = byCount?.mapValues { it.value.toString() }

        /** Every price with [change] made to it, before a minimum on the total applies. */
        fun adjusted(change: (ManaCost) -> ManaCost): TargetPricedCost =
            TargetPricedCost(change(open), openByCount?.mapValues { change(it.value) }, raise)

        /** Every price with [generic] less generic mana, for a discount the caster picks while casting. */
        fun reducedBy(generic: Int): TargetPricedCost =
            if (generic == 0) this else adjusted { it.reduceGeneric(generic) }

        internal fun raisedBy(raise: ((ManaCost) -> ManaCost)?) = TargetPricedCost(open, openByCount, raise)
    }

    /**
     * Price [cardDef] before its targets are chosen, against [baseCost] (its mana cost or an
     * alternative cost) and the target [requirements] the cast announces — the script's own by
     * default, or one mode's for a modal cast. A modal spell priced without a mode is priced at
     * its cheapest mode selection — one mode for a choose-one, the cheapest reachable combination
     * for a choose-N — and carries no per-count table (each choose-one mode's offer carries its
     * own; a choose-N cast's targets and mana are taken server-side once the modes are submitted).
     *
     * [fromZone] is the zone the cast is from (commander tax, "spells cast from exile" modifiers);
     * [card] is the whole card when [cardDef] is only the face being cast
     * ([faceCharacteristics] — an Adventure, a split half, a modal DFC back), so the face is
     * judged by its own characteristics while the card still owes its commander tax.
     * [declaredCostSlot] is the optional cost the cast declares (a kicked or bargained variant),
     * for reductions gated on that declaration.
     */
    fun priceByTargets(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        spellId: EntityId,
        baseCost: ManaCost = cardDef.manaCost,
        requirements: List<TargetRequirement>? = null,
        withTable: Boolean = true,
        fromZone: Zone? = null,
        card: CardDefinition = cardDef,
        declaredCostSlot: ChoiceSlot? = null,
        announcedX: Int? = null,
        castUsing: Keyword? = null,
        zonePermissionModification: CostModification? = null,
    ): TargetPricedCost {
        val modifiers = scanModifySpellCost(state, spellId)
        if (deferMinimum == null && modifiers.any { it.second.modification is CostModification.MinimumMana }) {
            var minimum = 0
            return withDeclaredMana(declaredMana) { minimum = maxOf(minimum, it) }.priceByTargets(
                state, cardDef, casterId, spellId, baseCost, requirements, withTable, fromZone, card, declaredCostSlot,
                announcedX, castUsing, zonePermissionModification,
            ).let { it.raisedBy(raiseTo(state, casterId, spellId, minimum, announcedX)) }
        }
        val countsTargets = targetCountDirections(
            state, cardDef, casterId, modifiers, fromZone, spellManaValue(cardDef, announcedX),
        ).isNotEmpty()
        val declared = requirements ?: castRequirements(cardDef)
        val modal = cardDef.script.spellEffect as? ModalEffect
        val pricedByMode = requirements == null && declared.isEmpty() && modal != null && modal.modes.isNotEmpty()
        fun cheapestModeSelection() = TargetPricedCost(
            modeSelections(modal!!).map { selection ->
                priceByTargets(
                    state, cardDef, casterId, spellId, baseCost, selection.flatMap { modal.modes[it].targetRequirements },
                    withTable = false, fromZone = fromZone, card = card, declaredCostSlot = declaredCostSlot,
                    announcedX = announcedX, castUsing = castUsing, zonePermissionModification = zonePermissionModification,
                ).min
            }.minBy { it.cmc },
            null,
        )
        if (countsTargets && pricedByMode) return cheapestModeSelection()
        val pricing = TargetPricing(
            state, cardDef, casterId, spellId, baseCost,
            declared.applyTextReplacement(TextChanges.forSpell(state, spellId)), modifiers, fromZone, card, declaredCostSlot, announcedX,
            castUsing, zonePermissionModification,
        )
        if (!countsTargets) {
            if (pricedByMode && pricing.targetDiscounts.isNotEmpty()) return cheapestModeSelection()
            return TargetPricedCost(pricing.pricedAtBestDiscounts(), null)
        }
        val key = perTargetCountKey(state, cardDef, modifiers)
        if (key != null) {
            val table = pricing.pricedByDistinctAndMatching(key)
            return TargetPricedCost(table.values.minBy { it.cmc }, if (withTable) table else null)
        }
        val range = pricing.countRange()
        val min = listOf(range.first, range.last).map(pricing::pricedAt).minBy { it.cmc }
        return TargetPricedCost(min, if (withTable) range.associateWith(pricing::pricedAt) else null)
    }

    /**
     * The filter the filtered per-target modifiers in play count by ("for each creature it
     * targets" — Battlefield Thaumaturge) — the spell's own and the battlefield's, whether or not
     * they apply to this cast, so [targetPriceCountedIds] reaches the same answer from the state
     * alone. With one, a spell's price depends on how many different targets it has (for any
     * modifier counting every target — Hinata, Fireball) *and* how many of them match, so
     * [priceByTargets] keys its table by both ([targetPriceKey]). Null when no per-target modifier
     * in play has a filter — or two have different ones, which no card prints yet: the table is
     * then keyed by different targets alone.
     */
    private fun perTargetCountKey(
        state: GameState,
        cardDef: CardDefinition,
        modifiers: List<Pair<EntityId, ModifySpellCost>>,
    ): PerTargetKey? {
        val keyed = buildList {
            for (ability in castStatics(state, cardDef)) {
                if (ability is ModifySpellCost && ability.target == SpellCostTarget.SelfCast) {
                    chosenTargetsSource(ability.modification)?.let { add(null to it) }
                }
            }
            for ((sourceId, ability) in modifiers) chosenTargetsSource(ability.modification)?.let { add(sourceId to it) }
        }
        val filtered = keyed.filter { it.second.filter != null }
        val (sourceId, first) = filtered.firstOrNull() ?: return null
        if (filtered.any { it.second.filter != first.filter }) return null
        return PerTargetKey(first.filter!!, sourceId)
    }

    private class PerTargetKey(val filter: GameObjectFilter, val sourceId: EntityId?)

    private fun chosenTargetsSource(modification: CostModification): CostReductionSource.ChosenTargets? =
        (sourceFromModification(modification) ?: when (modification) {
            is CostModification.IncreaseGenericBy -> modification.source
            is CostModification.IncreaseManaPerUnit -> modification.countSource
            else -> null
        }) as? CostReductionSource.ChosenTargets

    /**
     * The objects that count as matching targets when [cardDef]'s `manaCostByTargetCount` table is
     * keyed by [targetPriceKey] ([perTargetCountKey]) — every object in play matching the filter,
     * so the client can count the chosen targets among them. Null when the table is keyed by
     * different targets alone.
     */
    fun targetPriceCountedIds(state: GameState, cardDef: CardDefinition, casterId: EntityId): List<EntityId>? {
        val key = perTargetCountKey(state, cardDef, scanModifySpellCost(state)) ?: return null
        val candidates = buildList {
            addAll(state.getBattlefield())
            addAll(state.stack)
            for (playerId in state.turnOrder) {
                addAll(state.getZone(playerId, Zone.GRAVEYARD))
                addAll(state.getZone(playerId, Zone.EXILE))
            }
        }
        val projected = state.projectedState
        val context = PredicateContext(controllerId = casterId, sourceId = key.sourceId)
        return candidates.filter { predicateEvaluator.matches(state, projected, it, key.filter, context) }
    }

    /**
     * Every mode selection [modal] allows — each choosable number of modes, as index lists
     * (non-decreasing with repeats when a mode may be chosen more than once, CR 700.2d). Only
     * walked when the spell's targets move its price (a per-target modifier or a target-conditional
     * discount), where a choose-N spell's targets — and so its price — are those of the whole
     * combination it is cast with.
     */
    private fun modeSelections(modal: ModalEffect): List<List<Int>> {
        val modeCount = modal.modes.size
        val most = if (modal.allowRepeat) modal.chooseCount else minOf(modal.chooseCount, modeCount)
        val fewest = modal.minChooseCount.coerceIn(1, most.coerceAtLeast(1))
        val selections = mutableListOf<List<Int>>()
        fun extend(prefix: List<Int>, size: Int) {
            if (prefix.size == size) { selections += prefix; return }
            val from = prefix.lastOrNull()?.let { if (modal.allowRepeat) it else it + 1 } ?: 0
            for (index in from until modeCount) extend(prefix + index, size)
        }
        for (size in fewest..most.coerceAtLeast(1)) extend(emptyList(), size)
        return selections
    }

    /**
     * The optimistic, pre-target pricing of one spell against one set of target [requirements]:
     * the discount-earning target the target-conditional reductions assume, and the range of
     * different-target counts a per-target modifier is priced over, padded from the legal targets.
     */
    private inner class TargetPricing(
        private val state: GameState,
        private val cardDef: CardDefinition,
        private val casterId: EntityId,
        private val spellId: EntityId,
        private val baseCost: ManaCost,
        private val requirements: List<TargetRequirement>,
        private val modifiers: List<Pair<EntityId, ModifySpellCost>>,
        private val fromZone: Zone?,
        private val card: CardDefinition,
        private val declaredCostSlot: ChoiceSlot?,
        private val announcedX: Int?,
        private val castUsing: Keyword?,
        private val zonePermissionModification: CostModification?,
    ) {
        private val legalByRequirement: List<List<EntityId>> by lazy {
            requirements.map { targetFinder.findLegalTargets(state, it, casterId, sourceId = spellId).distinct() }
        }
        private val legalTargets: List<EntityId> by lazy { legalByRequirement.flatten().distinct() }

        /** The [targetDiscounts][CostCalculator.targetDiscounts] this cast could earn. */
        val targetDiscounts = targetDiscounts(state, cardDef, casterId, modifiers, announcedX)

        /** A legal target earning each of [targetDiscounts]. A spell with no targets earns none. */
        val optimisticTargets: List<EntityId> = targetDiscounts
            .mapNotNull { (filter, sourceId) -> findAnyMatch(state, casterId, legalTargets, filter, sourceId) }
            .distinct()

        /**
         * The cheapest price the discount-earning targets can reach together. Two Spellwild Ouphes
         * discount a spell by {2} each only if it targets both, so a spell with a single target
         * earns one discount: targets are added while they lower the price and the spell still has
         * room for them.
         */
        fun pricedAtBestDiscounts(): ManaCost {
            if (optimisticTargets.size <= 1) return priced(optimisticTargets)
            var chosen = emptyList<EntityId>()
            var best = priced(chosen)
            while (true) {
                val (next, price) = (optimisticTargets - chosen.toSet()).map { chosen + it }.filter { canTargetTogether(it) }
                    .map { it to priced(it) }.minByOrNull { it.second.cmc } ?: return best
                if (price.cmc >= best.cmc) return best
                chosen = next
                best = price
            }
        }

        /** Whether the requirements have a slot for each of [targets] at once. */
        private fun canTargetTogether(targets: List<EntityId>, used: Map<Int, Int> = emptyMap()): Boolean {
            val target = targets.firstOrNull() ?: return true
            return requirements.indices.any { index ->
                val taken = used[index] ?: 0
                taken < slotSizes[index] && target in legalByRequirement[index] &&
                    canTargetTogether(targets.drop(1), used + (index to taken + 1))
            }
        }

        /** How many targets each requirement takes at most; a count set by an X not yet announced is open. */
        private val slotSizes: List<Int> by lazy {
            val context = EffectContext(sourceId = spellId, controllerId = casterId, xValue = announcedX)
            requirements.map { requirement ->
                val dynamicMax = DynamicTargetCount.bounds(requirement, announcedX) {
                    dynamicAmountEvaluator.evaluate(state, it, context)
                }.max
                val unboundX = requirement.dynamicMaxCount == DynamicAmount.XValue && announcedX == null
                dynamicMax ?: if (requirement.unlimited || unboundX) Int.MAX_VALUE else requirement.count
            }
        }

        /**
         * The numbers of different targets this cast can announce. The most: every requirement
         * filled as far as its own legal targets allow, capped by how many different targets exist
         * between them. The fewest: each requirement's own targets are different objects, but
         * requirements whose legal targets overlap may share them, so each overlapping group needs
         * only its largest minimum (a fight spell's "creature you control" and "creature you
         * don't control" never overlap, so it needs two).
         */
        fun countRange(): IntRange {
            val caps = requirements.zip(legalByRequirement) { req, legal ->
                if (req.unlimited) legal.size else minOf(req.count, legal.size)
            }
            val most = minOf(caps.sum(), legalTargets.size)
            val groups = mutableListOf<Pair<MutableSet<EntityId>, Int>>()
            requirements.zip(legalByRequirement).forEach { (req, legal) ->
                val joined = groups.filter { (pool, _) -> legal.any(pool::contains) }
                groups.removeAll(joined)
                groups += (joined.flatMapTo(legal.toMutableSet()) { it.first }) to
                    (joined.maxOfOrNull { it.second } ?: 0).coerceAtLeast(req.effectiveMinCount)
            }
            val fewest = groups.sumOf { it.second }
            return fewest.coerceAtMost(most)..most
        }

        fun priced(targets: List<EntityId>): ManaCost =
            calculateEffectiveCost(
                state, cardDef, casterId, targets, fromZone, declaredCostSlot, baseCost = baseCost, card = card,
                spellId = spellId, modifiers = modifiers, announcedX = announcedX, castUsing = castUsing,
                zonePermissionModification = zonePermissionModification,
            )

        /** Priced with [count] different targets, the discount-earning ones first. */
        fun pricedAt(count: Int): ManaCost = priced((optimisticTargets + legalTargets).distinct().take(count))

        /**
         * Every reachable pair of different-target count ([countRange]) and how many of those
         * match [key]'s filter, priced and keyed by [targetPriceKey] — the discount-earning
         * targets first within each side.
         */
        fun pricedByDistinctAndMatching(key: PerTargetKey): Map<Int, ManaCost> {
            val projected = state.projectedState
            val context = PredicateContext(controllerId = casterId, sourceId = key.sourceId)
            val (matching, others) = (optimisticTargets + legalTargets).distinct()
                .partition { predicateEvaluator.matches(state, projected, it, key.filter, context) }
            return buildMap {
                for (distinct in countRange()) {
                    for (matched in maxOf(0, distinct - others.size)..minOf(distinct, matching.size)) {
                        put(targetPriceKey(distinct, matched), priced(matching.take(matched) + others.take(distinct - matched)))
                    }
                }
            }
        }
    }

    /**
     * How much of an announced X the spell's generic reductions would pay (CR 601.2f): the
     * reduction left over once [minCost] — this spell's [calculateMinPossibleCost], {X} still
     * symbolic — has no generic left to take it. "Costs {1} less for each …" on `{X}{U}` with
     * three discounts and no printed generic credits 3, so the affordable-X ceiling rises by 3.
     * Measured by pricing a probe X, which catches every reduction shape (overflowing coloured
     * reductions, mana-value floors) the way the cast itself prices it. Zero when the X must stay
     * apart ("spend only black mana on X"), matching `CastCostTotaller`, except for what a minimum
     * on the total added.
     */
    fun minPossibleXCredit(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        spellId: EntityId,
        minCost: ManaCost,
    ): Int {
        val printed = cardDef.manaCost
        if (!printed.hasX || !minCost.hasX) return 0
        // No reduction reaches an X that must stay apart, but it still counts toward a minimum.
        if (cardDef.script.xManaRestriction.isNotEmpty()) {
            return priceByTargets(state, cardDef, casterId, spellId, withTable = false).shortfall
        }
        return xCredit(minCost) { x ->
            calculateMinPossibleCost(state, cardDef, casterId, spellId, printed.withXAs(x))
        }
    }

    /** The probe must include the same alternative and additional costs as the offer. */
    internal fun xCredit(minCost: ManaCost, priceAt: (Int) -> ManaCost): Int {
        if (!minCost.hasX) return 0
        // A final minimum can add generic at X=0 that the first few points of X replace.
        // Only the increase over the zero-X price has to be paid again.
        val increase = priceAt(X_CREDIT_PROBE).genericAmount - minCost.genericAmount
        return (X_CREDIT_PROBE * minCost.xCount - increase).coerceAtLeast(0)
    }

    /**
     * The mana a cost modifier keyed to [cardDef]'s mana value ("instant and sorcery spells with
     * mana value 5 or greater cost {1} less", Spectacle Mage) can move its price by once the
     * announced X counts toward that mana value (CR 202.3e) — the most the X ceiling can sit above
     * the one read off the X-blind price. Null when no modifier that could apply reads mana value,
     * which keeps [announcedXPriceShift]'s per-X pricing off the hot path.
     */
    fun manaValueSensitiveBound(state: GameState, cardDef: CardDefinition, casterId: EntityId): Int? {
        if (!cardDef.manaCost.hasX) return null
        var bound = 0
        var sensitive = false
        for ((sourceId, ability) in scanModifySpellCost(state)) {
            if (ability.optionalLifePayment != null) continue
            val filter = spellFilterOf(ability.target) ?: continue
            if (!readsManaValue(filter)) continue
            sensitive = true
            applyToSpellCast(
                state, cardDef, casterId, ability.modification, emptyList(), sourceId = sourceId,
                addGenericReduction = { bound += it }, addGenericIncrease = { bound += it },
                addColoredReduction = { bound += 1 }, addColoredReductionWithOverflow = { bound += 1 },
                addColoredIncrease = { bound += 1 }, abilitySourceId = sourceId,
            )
        }
        for (modifier in state.spellCostModifiers) {
            if (modifier.controllerId != casterId || !readsManaValue(modifier.spellFilter)) continue
            sensitive = true
            bound += modifier.amount
        }
        for (rider in state.pendingNextSpellAffinities) {
            if (rider.controllerId != casterId || !readsManaValue(rider.spellFilter)) continue
            sensitive = true
            bound += countPermanentsOfType(state, casterId, rider.forType)
        }
        return if (sensitive) bound else null
    }

    /**
     * How much more (negative: less) the cheapest cast of [cardDef] with X = [x] costs once [x]
     * counts toward its mana value (CR 202.3e) than its X-blind price — the correction to the
     * linear X ceiling a [manaValueSensitiveBound] modifier needs. The X is materialized into both
     * prices like the cast itself does (kept symbolic for "spend only <colour> mana on X"), so the
     * difference is only the modifiers that start or stop matching.
     */
    fun announcedXPriceShift(
        state: GameState, cardDef: CardDefinition, casterId: EntityId, spellId: EntityId, x: Int, fromZone: Zone? = null,
    ): Int {
        val printed = cardDef.manaCost
        val base = if (cardDef.script.xManaRestriction.isEmpty()) printed.withXAs(x) else printed
        fun priced(announcedX: Int?) = priceByTargets(
            state, cardDef, casterId, spellId, base, withTable = false, fromZone = fromZone, announcedX = announcedX,
        ).min.cmc
        return priced(x) - priced(null)
    }

    /**
     * The largest X [casterId] can announce for [cardDef] with [payable] mana left once the
     * X-blind price's fixed part is paid: `payable / xCount`, unless a modifier keyed to mana
     * value ([manaValueSensitiveBound]) moves the price as the X grows (CR 202.3e) — then each X
     * it could reach is priced from the furthest downward. Every offer priced from the printed
     * mana cost — hand, face, kicked, command zone, may-play and top-of-library casts — takes its
     * X ceiling from here; an alternative cost's own {X} (warp {X}{G}) is not the mana cost's X.
     */
    fun maxAffordableX(
        state: GameState, cardDef: CardDefinition, casterId: EntityId, spellId: EntityId,
        payable: Int, xCount: Int, fromZone: Zone? = null,
    ): Int {
        val perX = xCount.coerceAtLeast(1)
        val linear = (payable / perX).coerceAtLeast(0)
        val bound = manaValueSensitiveBound(state, cardDef, casterId) ?: return linear
        return (linear + bound / perX + 1 downTo 0).firstOrNull { x ->
            perX * x + announcedXPriceShift(state, cardDef, casterId, spellId, x, fromZone) <= payable
        } ?: 0
    }

    private fun spellFilterOf(target: SpellCostTarget): GameObjectFilter? = when (target) {
        is SpellCostTarget.YouCast -> target.filter
        is SpellCostTarget.AnyCaster -> target.filter
        is SpellCostTarget.OpponentsCast -> target.filter
        is SpellCostTarget.PlayerCasts -> target.filter
        is SpellCostTarget.OpponentsCastFromZones -> target.filter
        is SpellCostTarget.YouCastFromZones -> target.filter
        else -> null
    }

    private fun readsManaValue(filter: GameObjectFilter): Boolean =
        filter.cardPredicates.any(::readsManaValue) || filter.anyOf.any(::readsManaValue)

    // Every predicate [matchesCardPredicate] answers from `manaValue` — keep the two in step, or
    // a new one falls back to the X-blind ceiling.
    private fun readsManaValue(predicate: CardPredicate): Boolean = when (predicate) {
        is CardPredicate.ManaValueEquals, is CardPredicate.ManaValueAtMost, is CardPredicate.ManaValueAtLeast,
        is CardPredicate.ManaValueAtMostDynamic, is CardPredicate.ManaValueEqualsDynamic,
        CardPredicate.ManaValueIsEven, CardPredicate.ManaValueIsOdd -> true
        is CardPredicate.And -> predicate.predicates.any(::readsManaValue)
        is CardPredicate.Or -> predicate.predicates.any(::readsManaValue)
        is CardPredicate.Not -> readsManaValue(predicate.predicate)
        else -> false
    }

    /** The script's target requirements plus an Aura's enchant target, which is declared apart. */
    /**
     * Whether some legal target of [cardDef] — of any of its modes, for a modal spell — matches
     * [filter]: the cheapest-cast check for a tax waived "unless it targets …" before the targets
     * are chosen. False for a spell with no targets.
     */
    fun anyLegalTargetMatches(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        spellId: EntityId,
        filter: GameObjectFilter,
    ): Boolean {
        val modal = cardDef.script.spellEffect as? ModalEffect
        val requirements = castRequirements(cardDef) + modal?.modes.orEmpty().flatMap { it.targetRequirements }
        return requirements.applyTextReplacement(TextChanges.forSpell(state, spellId)).any { requirement ->
            val legal = targetFinder.findLegalTargets(state, requirement, casterId, sourceId = spellId)
            findAnyMatch(state, casterId, legal, filter) != null
        }
    }

    private fun castRequirements(cardDef: CardDefinition): List<TargetRequirement> =
        cardDef.script.targetRequirements + listOfNotNull(cardDef.script.castAuraTarget)

    private fun sourceFromModification(modification: CostModification): CostReductionSource? = when (modification) {
        is CostModification.ReduceGenericBy -> modification.source
        is CostModification.ReduceColoredPerUnit -> modification.countSource
        else -> null
    }

    /**
     * Whether [modification] is priced by the spell's target count ([CostReductionSource.ChosenTargets]),
     * and in which direction: true for a reduction, false for an increase, null when it doesn't count
     * targets.
     */
    private fun targetCountDirection(modification: CostModification): Boolean? {
        val source = sourceFromModification(modification) ?: when (modification) {
            is CostModification.IncreaseGenericBy -> modification.source
            is CostModification.IncreaseManaPerUnit -> modification.countSource
            else -> null
        }
        if (source !is CostReductionSource.ChosenTargets) return null
        return modification is CostModification.ReduceGenericBy || modification is CostModification.ReduceColoredPerUnit
    }

    /**
     * Every target-count-priced modifier that would apply to [cardDef] cast by [casterId] — its own
     * self-cast ones and the battlefield's — as reduction (true) / increase (false) flags. Empty for
     * nearly every spell, which is what keeps the per-count pricing below off the hot path.
     */
    private fun targetCountDirections(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        modifiers: List<Pair<EntityId, ModifySpellCost>>,
        fromZone: Zone? = null,
        manaValue: Int = cardDef.manaCost.cmc,
        spell: SpellTraits = printedTraits(cardDef),
    ): List<Boolean> = buildList {
        for (ability in cardDef.script.staticAbilities) {
            if (ability !is ModifySpellCost || ability.target != SpellCostTarget.SelfCast) continue
            targetCountDirection(ability.modification)?.let(::add)
        }
        for ((sourceId, ability) in modifiers) {
            val direction = targetCountDirection(ability.modification) ?: continue
            if (targetMatchesSpell(ability.target, cardDef, casterId, sourceId, state, fromZone = fromZone, manaValue = manaValue, spell = spell)) add(direction)
        }
    }


    /**
     * Check whether any of the given targets (which may be in any zone, but typically
     * battlefield permanents) satisfies the filter. Uses projected state.
     */
    private fun anyTargetMatchesFilter(
        state: GameState,
        playerId: EntityId,
        targets: List<EntityId>,
        filter: GameObjectFilter,
        sourceId: EntityId? = null,
    ): Boolean {
        val projected = state.projectedState
        // The modifier's permanent, so source-relative filters ("enchanted creature") resolve.
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return targets.any { entityId ->
            predicateEvaluator.matches(state, projected, entityId, filter, context)
        }
    }

    /** How many of [targets] match the filter, read like [anyTargetMatchesFilter]. */
    private fun countTargetsMatchingFilter(
        state: GameState,
        playerId: EntityId,
        targets: List<EntityId>,
        filter: GameObjectFilter,
        sourceId: EntityId? = null,
    ): Int {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return targets.count { predicateEvaluator.matches(state, projected, it, filter, context) }
    }

    /** The first of [candidates] matching the filter. */
    private fun findAnyMatch(
        state: GameState,
        playerId: EntityId,
        candidates: List<EntityId>,
        filter: GameObjectFilter,
        sourceId: EntityId? = null,
    ): EntityId? {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return candidates.firstOrNull { predicateEvaluator.matches(state, projected, it, filter, context) }
    }

    /**
     * Count creatures controlled by a player.
     */
    private fun countCreatures(state: GameState, playerId: EntityId): Int {
        val projected = state.projectedState
        return state.controlledBattlefield(playerId).count { entityId -> projected.isCreature(entityId) }
    }

    /**
     * Sum the power of all creatures controlled by a player.
     * Uses projected state if available to account for continuous effects. A creature with
     * negative power subtracts from the total; only the total is floored at 0 (Volcanic Salvo's
     * ruling — the same arithmetic as Ghalta's).
     */
    private fun sumPower(state: GameState, playerId: EntityId): Int {
        val projectedState = state.projectedState

        var totalPower = 0
        for (entityId in state.controlledBattlefield(playerId)) {
            val container = state.getEntity(entityId) ?: continue
            val card = container.get<CardComponent>() ?: continue

            if (!projectedState.isCreature(entityId)) continue

            val basePower: Int = when (val p = card.baseStats?.power) {
                is CharacteristicValue.Fixed -> p.value
                is CharacteristicValue.Dynamic -> 0
                is CharacteristicValue.DynamicWithOffset -> p.offset
                null -> 0
            }
            val projectedPower: Int? = projectedState.getPower(entityId)
            totalPower += projectedPower ?: basePower
        }
        return totalPower.coerceAtLeast(0)
    }

    /**
     * Count artifacts controlled by a player.
     */
    private fun countArtifacts(state: GameState, playerId: EntityId): Int =
        countPermanentsOfType(state, playerId, CardType.ARTIFACT)

    /**
     * Check if a player controls any permanent matching a GameObjectFilter.
     * Uses projected state for type/subtype matching to account for continuous effects.
     */
    private fun controlsMatchingPermanent(state: GameState, playerId: EntityId, filter: GameObjectFilter): Boolean {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        return state.controlledBattlefield(playerId).any { entityId ->
            predicateEvaluator.matches(state, projected, entityId, filter, context)
        }
    }

    /** How many cards of [playerId]'s graveyard or exile match [filter]. */
    private fun countCards(state: GameState, playerId: EntityId, zone: Zone, filter: GameObjectFilter): Int {
        val context = PredicateContext(controllerId = playerId)
        return state.getZone(playerId, zone).count {
            predicateEvaluator.matches(state, state.projectedState, it, filter, context)
        }
    }

    /**
     * Count permanents matching a filter that have a specific counter type.
     * Uses projected state for type/subtype checks.
     */
    private fun countPermanentsWithCounter(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter,
        counterType: CounterType
    ): Int {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        return state.controlledBattlefield(playerId).count { entityId ->
            val counters = state.getEntity(entityId)?.get<CountersComponent>()
            if ((counters?.getCount(counterType) ?: 0) <= 0) return@count false
            predicateEvaluator.matches(state, projected, entityId, filter, context)
        }
    }

    /**
     * Count unique colors among permanents controlled by a player.
     * Used for Vivid cost reduction.
     *
     * Uses projected state for both controller and color so that:
     * - Control-changing effects (Mind Control, Threaten) are honored — the rule reads
     *   "permanents you control", which is the projected controller (CR 613.1c).
     * - Color-changing effects (Foraging Wickermaw's "becomes that color until end of turn",
     *   Painter's Servant, Moonlace, etc.) contribute their granted colors, since the rule
     *   reads "colors among permanents".
     */
    private fun countColors(state: GameState, playerId: EntityId): Int {
        val projected = state.projectedState
        val colors = mutableSetOf<String>()

        state.controlledBattlefield(playerId).forEach { entityId ->
            colors.addAll(projected.getColors(entityId))
        }

        return colors.size
    }

    private fun countDifferentlyNamedPermanents(
        state: GameState,
        playerId: EntityId,
        filter: GameObjectFilter
    ): Int {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = playerId)
        val names = mutableSetOf<String>()
        for (entityId in state.controlledBattlefield(playerId)) {
            if (!predicateEvaluator.matches(state, projected, entityId, filter, context)) continue
            val card = state.getEntity(entityId)?.get<CardComponent>() ?: continue
            names.add(card.name)
        }
        return names.size
    }

    /**
     * Count permanents of a specific card type controlled by a player.
     * Used for Affinity keyword.
     * Uses projected state for both controller and type (respects control-changing and type-changing effects).
     */
    private fun countPermanentsOfType(state: GameState, playerId: EntityId, cardType: CardType): Int {
        val projected = state.projectedState
        return state.controlledBattlefield(playerId).count { entityId ->
            projected.hasType(entityId, cardType.name)
        }
    }

    /**
     * Count permanents with a specific subtype controlled by a player.
     * Used for Affinity for subtypes (e.g., "Affinity for Lizards").
     * Uses projected state for both controller and subtype (respects control-changing and type-changing effects).
     */
    private fun countPermanentsWithSubtype(state: GameState, playerId: EntityId, subtype: Subtype): Int {
        val projected = state.projectedState
        return state.controlledBattlefield(playerId).count { entityId ->
            projected.hasSubtype(entityId, subtype.value)
        }
    }

    /**
     * Add specific colored mana symbols to a mana cost (colored tax effect).
     * Each symbol in [symbolsToAdd] appends one matching colored pip. Does not affect generic mana.
     */
    private fun increaseColoredCost(cost: ManaCost, symbolsToAdd: List<ManaSymbol>): ManaCost {
        if (symbolsToAdd.isEmpty()) return cost
        return ManaCost(cost.symbols + symbolsToAdd)
    }

    /** Match announced colored payments, including hybrid halves, without spilling into generic. */
    private fun reduceOptionalColored(cost: ManaCost, reductions: List<ManaSymbol>, lifePips: List<Color>): ManaCost =
        matchColoredReductions(cost, reductions, lifePips).first

    /**
     * Remove colored mana symbols from a cost. Each reduction removes at most one pip it can pay
     * for: an exact pip, or a hybrid or Phyrexian pip with that color as an option (Morophon's
     * ruling: "{2}{W/U}{W/U}" may be reduced as "{2}{W}{U}"; CR 601.2b, 107.4e-f). Unmatched
     * reductions are dropped — they never touch generic mana.
     */
    private fun reduceColoredCost(cost: ManaCost, symbolsToRemove: List<ManaSymbol>): ManaCost =
        matchColoredReductions(cost, symbolsToRemove, emptyList()).first

    /**
     * Remove colored mana symbols from a cost, with overflow to generic reduction (CR 118.7b-c).
     * Pips are matched as in [reduceColoredCost]; excess that can't match reduces generic mana.
     * Used for Eluge: "{U} less for each flood-counter land" — if more {U} reductions
     * than blue pips, excess reduces generic cost.
     */
    private fun reduceColoredCostWithOverflow(cost: ManaCost, symbolsToRemove: List<ManaSymbol>): ManaCost {
        val (result, unmatched) = matchColoredReductions(cost, symbolsToRemove, emptyList())
        return if (unmatched > 0) reduceGenericCost(result, unmatched) else result
    }

    /**
     * Assign each colored reduction to a distinct pip of [cost] it can pay for — an exact pip first,
     * else a hybrid or Phyrexian pip offering its color (the payer announces paying that half,
     * CR 601.2b, 107.4e-f) — maximising how many reductions land. Among non-exact pips the first
     * in cost order wins, and the overflow path takes such a pip before spilling into generic:
     * a fixed tie-break where CR 601.2b would let the payer choose. Pips in [lifePips] are reserved: the
     * caster pays those Phyrexian symbols with life. Returns the reduced cost and how many
     * reductions found no pip.
     */
    private fun matchColoredReductions(
        cost: ManaCost, reductions: List<ManaSymbol>, lifePips: List<Color>,
    ): Pair<ManaCost, Int> {
        if (reductions.isEmpty()) return cost to 0
        val reserved = mutableSetOf<Int>()
        for (color in lifePips) {
            val index = cost.symbols.indices.firstOrNull { it !in reserved && cost.symbols[it] == ManaSymbol.Phyrexian(color) }
                ?: cost.symbols.indices.firstOrNull {
                    it !in reserved && (cost.symbols[it] as? ManaSymbol.HybridPhyrexian)?.color1 == color
                }
            if (index != null) reserved.add(index)
        }
        fun matches(reduction: ManaSymbol, symbol: ManaSymbol): Boolean {
            if (reduction == symbol) return true
            val color = (reduction as? ManaSymbol.Colored)?.color ?: return false
            return when (symbol) {
                is ManaSymbol.HybridPair -> color == symbol.color1 || color == symbol.color2
                is ManaSymbol.HybridPhyrexian -> color == symbol.color1 || color == symbol.color2
                is ManaSymbol.Phyrexian -> color == symbol.color
                is ManaSymbol.MonocolorHybrid -> color == symbol.color
                else -> false
            }
        }
        val assignments = mutableMapOf<Int, Int>()
        fun assign(reduction: Int, visited: MutableSet<Int>): Boolean {
            val candidates = cost.symbols.indices.filter { it !in reserved && matches(reductions[reduction], cost.symbols[it]) }
                .sortedBy { if (cost.symbols[it] == reductions[reduction]) 0 else 1 }
            for (index in candidates) {
                if (!visited.add(index)) continue
                val previous = assignments[index]
                if (previous == null || assign(previous, visited)) {
                    assignments[index] = reduction
                    return true
                }
            }
            return false
        }
        reductions.indices.forEach { assign(it, mutableSetOf()) }
        return ManaCost(cost.symbols.filterIndexed { index, _ -> index !in assignments }) to
            (reductions.size - assignments.size)
    }

    /**
     * The colors [cardDef] has as a spell [casterId] casts: its printed colors, unless an
     * off-battlefield `SetColors` reaching that player's spells sets them (Mycosynth Lattice makes
     * every spell colorless, so a Medallion stops discounting it). Spell-cost filters only see the
     * definition, so this is their stand-in for `ProjectedState.colorSetOf` on the spell.
     */
    private fun spellColorsFor(state: GameState, cardDef: CardDefinition, casterId: EntityId): Set<Color> {
        val projected = state.projectedState
        var colors = cardDef.colors
        for (rule in projected.offBattlefieldColorRules) {
            if (casterId !in rule.players) continue
            if (!matchesCardDefinition(cardDef, rule.eligibility, rule.sourceId, state, projected)) continue
            colors = rule.applyTo(colors.mapTo(linkedSetOf()) { it.name })
                .mapNotNullTo(linkedSetOf()) { name -> Color.entries.firstOrNull { it.name == name } }
        }
        return colors
    }

    /** What a spell has beyond its printed definition, for the cost filters that only hold the definition. */
    private data class SpellTraits(
        val colors: Set<Color>,
        val grantedKeywords: Set<String> = emptySet(),
        /** The spell's subtypes after cross-zone type grants (Conspiracy), or null when none are active. */
        val subtypes: Set<String>? = null,
        /** Card types an effect gives cards outside the battlefield (Encroaching Mycosynth). */
        val grantedCardTypes: Set<CardType> = emptySet(),
        /** The spell's power and toughness, null when it has none (any spell that isn't a creature or Vehicle). */
        val power: Int? = null,
        val toughness: Int? = null,
        /** The card being cast, when the caller has it. */
        val id: EntityId? = null,
        val casterId: EntityId? = null,
        /** Where it is cast from, when the caller knows. */
        val fromZone: Zone? = null,
        /** Cast face down, as [FaceDownSpell.definition]. */
        val faceDown: Boolean = false,
    )

    private fun printedTraits(cardDef: CardDefinition) = SpellTraits(
        cardDef.colors,
        power = cardDef.creatureStats?.basePower,
        toughness = cardDef.creatureStats?.baseToughness,
    )

    /** [spellId] is the card being cast when the caller has it; without it the caster is taken for its owner. */
    private fun spellTraitsFor(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        spellId: EntityId? = null,
        fromZone: Zone? = null,
    ): SpellTraits = SpellTraits(
        spellColorsFor(state, cardDef, casterId),
        grantedKeywordsFor(state, cardDef, casterId, spellId),
        state.projectedState.takeIf { it.crossZoneSubtypeGrants.isNotEmpty() }
            ?.spellSubtypes(casterId, cardDef.characteristicTypeLine.isCreature, ownSubtypes(cardDef)),
        spellId?.let(state.projectedState::crossZoneGrantedCardTypes).orEmpty()
            .mapNotNullTo(mutableSetOf()) { name -> CardType.entries.firstOrNull { it.name == name } },
        spellStat(state, cardDef.creatureStats?.power, casterId, spellId, power = true),
        spellStat(state, cardDef.creatureStats?.toughness, casterId, spellId, power = false),
        spellId,
        casterId,
        fromZone,
        faceDown = cardDef === FaceDownSpell.definition,
    )

    /**
     * A `*` is worked out for a spell as for a permanent: its defining ability works in every zone
     * (CR 604.3). Bonuses that reach the caster's creature spells count too (The Muckslinger Gang).
     */
    private fun spellStat(
        state: GameState, stat: CharacteristicValue?, casterId: EntityId, spellId: EntityId?, power: Boolean
    ): Int? {
        fun counted(amount: DynamicAmount) =
            dynamicAmountEvaluator.evaluate(state, amount, EffectContext(sourceId = spellId, controllerId = casterId))
        val own = when (stat) {
            null -> return null
            is CharacteristicValue.Fixed -> stat.value
            is CharacteristicValue.Dynamic -> counted(stat.source)
            is CharacteristicValue.DynamicWithOffset -> counted(stat.source) + stat.offset
        }
        return own + (spellId?.let { state.projectedState.spellStatBonus(casterId, it, power) } ?: 0)
    }

    /** Printed subtypes, and every creature type when the card has Changeling (CR 702.73a). */
    private fun ownSubtypes(cardDef: CardDefinition): Set<String> {
        val printed = cardDef.characteristicTypeLine.subtypes.mapTo(linkedSetOf()) { it.value }
        return if (Keyword.CHANGELING in cardDef.keywords) printed + Subtype.ALL_CREATURE_TYPES else printed
    }

    /**
     * The keywords an off-battlefield `GrantKeyword` gives the card cast as [cardDef] (Teferi, Mage
     * of Zhalfir: "Creature cards you own that aren't on the battlefield have flash"), judged on the
     * definition like [spellColorsFor] because that is the face being cast.
     */
    private fun grantedKeywordsFor(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        spellId: EntityId?,
    ): Set<String> {
        val projected = state.projectedState
        if (projected.offBattlefieldKeywordRules.isEmpty()) return emptySet()
        val ownerId = spellId?.let { state.getEntity(it)?.get<CardComponent>()?.ownerId } ?: casterId
        return projected.offBattlefieldKeywordRules.filter { rule ->
            rule.ownerId == ownerId &&
                matchesCardDefinition(cardDef, rule.eligibility, rule.sourceId, state, projected) &&
                (spellId == null || !projected.graveyardGrantFromLost(spellId, rule.sourceId))
        }.mapTo(linkedSetOf()) { it.keyword }
    }

    /**
     * Match a CardDefinition against a GameObjectFilter's card predicates (type, subtype, color,
     * mana value, etc.) and the state ones a spell being cast can answer ([matchesSpellState]).
     * Controller predicates are the caller's: who casts the spell is part of a [SpellCostTarget].
     *
     * @param sourceEntityId The entity providing the cost reduction (for source-relative predicates)
     * @param state The current game state (for source-relative predicates)
     * @param projectedState The projected state (for source-relative predicates using projected types)
     * @param manaValue The spell's mana value — its printed one unless an announced X counts
     *   (CR 202.3e, see [spellManaValue])
     */
    private fun matchesCardDefinition(
        cardDef: CardDefinition,
        filter: GameObjectFilter,
        sourceEntityId: EntityId? = null,
        state: GameState? = null,
        projectedState: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
        manaValue: Int = cardDef.manaCost.cmc,
        spell: SpellTraits = printedTraits(cardDef),
    ): Boolean {
        return filter.matchesFilterTree { node ->
            node.cardPredicates.all {
                matchesCardPredicate(cardDef, it, sourceEntityId, state, projectedState, manaValue, spell)
            } && node.statePredicates.all { matchesSpellState(it, sourceEntityId, state, projectedState, spell) }
        }
    }

    /**
     * Whether the spell being cast is in the state [predicate] asks for. How it is cast and where
     * from are read off [spell], because it is priced before it is on the stack. Anything else is
     * asked of the card itself, and is false when the caller hasn't said which card that is.
     */
    private fun matchesSpellState(
        predicate: StatePredicate,
        sourceEntityId: EntityId?,
        state: GameState?,
        projectedState: com.wingedsheep.engine.mechanics.layers.ProjectedState?,
        spell: SpellTraits,
    ): Boolean = when (predicate) {
        StatePredicate.IsFaceDown -> spell.faceDown
        StatePredicate.IsFaceUp -> !spell.faceDown
        is StatePredicate.WasCast -> (predicate.fromZone == null || predicate.fromZone == spell.fromZone) &&
            (predicate.nthSpellThisTurn == null || state != null && predicate.nthSpellThisTurn == state.spellsCastThisTurn + 1)
        is StatePredicate.Not -> !matchesSpellState(predicate.predicate, sourceEntityId, state, projectedState, spell)
        is StatePredicate.And ->
            predicate.predicates.all { matchesSpellState(it, sourceEntityId, state, projectedState, spell) }
        is StatePredicate.Or ->
            predicate.predicates.any { matchesSpellState(it, sourceEntityId, state, projectedState, spell) }
        else -> spell.id != null && spell.casterId != null && state != null && predicateEvaluator.matches(
            state, projectedState ?: state.projectedState, spell.id, GameObjectFilter(statePredicates = listOf(predicate)),
            PredicateContext(controllerId = spell.casterId, sourceId = sourceEntityId),
        )
    }

    /**
     * Resolve [amount] for a card-definition filter owned by the permanent [sourceEntityId], with
     * "you" bound to that permanent's (projected) controller. Null when there is no source or state
     * to resolve against — callers then treat the predicate as unmatched (fail closed).
     */
    private fun sourceDynamicValue(
        state: GameState?,
        sourceEntityId: EntityId?,
        amount: DynamicAmount
    ): Int? {
        if (state == null || sourceEntityId == null) return null
        val controllerId = state.projectedState.getController(sourceEntityId)
            ?: state.getEntity(sourceEntityId)?.get<com.wingedsheep.engine.state.components.identity.ControllerComponent>()?.playerId
            ?: return null
        return dynamicAmountEvaluator.evaluate(
            state,
            amount,
            EffectContext(sourceId = sourceEntityId, controllerId = controllerId),
        )
    }

    /** Whether the spell has [subtype]: its own, or what a cross-zone type grant leaves it with. */
    private fun spellHasSubtype(cardDef: CardDefinition, subtype: Subtype, spell: SpellTraits): Boolean =
        spell.subtypes?.any { it.equals(subtype.value, ignoreCase = true) } ?: hasSubtypeOrChangeling(cardDef, subtype)

    /** Printed subtype, or any creature type when the card has Changeling (CR 702.73a). */
    private fun hasSubtypeOrChangeling(cardDef: CardDefinition, subtype: Subtype): Boolean =
        cardDef.characteristicTypeLine.hasSubtype(subtype) ||
            (Keyword.CHANGELING in cardDef.keywords && subtype.value in Subtype.ALL_CREATURE_TYPES)

    private fun matchesCardPredicate(
        cardDef: CardDefinition,
        predicate: CardPredicate,
        sourceEntityId: EntityId? = null,
        state: GameState? = null,
        projectedState: com.wingedsheep.engine.mechanics.layers.ProjectedState? = null,
        manaValue: Int = cardDef.manaCost.cmc,
        spell: SpellTraits = printedTraits(cardDef),
    ): Boolean {
        val typeLine = cardDef.characteristicTypeLine.let {
            if (spell.grantedCardTypes.isEmpty()) it else it.copy(cardTypes = it.cardTypes + spell.grantedCardTypes)
        }
        return when (predicate) {
            CardPredicate.IsCreature -> typeLine.isCreature
            CardPredicate.IsLand -> typeLine.isLand
            CardPredicate.IsArtifact -> typeLine.isArtifact
            CardPredicate.IsEnchantment -> typeLine.isEnchantment
            CardPredicate.IsPlaneswalker -> CardType.PLANESWALKER in typeLine.cardTypes
            CardPredicate.IsBattle -> typeLine.isBattle
            CardPredicate.IsKindred -> typeLine.isKindred
            CardPredicate.IsInstant -> typeLine.isInstant
            CardPredicate.IsSorcery -> typeLine.isSorcery
            CardPredicate.HasAdventure -> cardDef.isAdventure
            CardPredicate.IsDoubleFaced -> cardDef.isDoubleFaced
            CardPredicate.HasNoAbilities -> !com.wingedsheep.engine.mechanics.AbilityPresence.printsAbility(cardDef.oracleText)
            CardPredicate.IsBasicLand -> typeLine.isBasicLand
            CardPredicate.IsPermanent -> typeLine.isPermanent
            CardPredicate.IsNonland -> !typeLine.isLand
            CardPredicate.IsNoncreature -> !typeLine.isCreature
            CardPredicate.IsNonenchantment -> !typeLine.isEnchantment
            CardPredicate.IsNonartifact -> !typeLine.isArtifact
            CardPredicate.IsToken -> false
            CardPredicate.IsNontoken -> true
            CardPredicate.IsLegendary -> typeLine.isLegendary
            CardPredicate.IsSnow -> typeLine.isSnow
            CardPredicate.IsNonlegendary -> !typeLine.isLegendary
            CardPredicate.HasNonManaActivatedAbility -> cardDef.hasNonManaActivatedAbility
            CardPredicate.HasActivatedAbility -> cardDef.hasActivatedAbility
            CardPredicate.HasCycling -> cardDef.hasCycling
            CardPredicate.HasKicker -> cardDef.hasKicker

            is CardPredicate.HasColor -> predicate.color in spell.colors
            is CardPredicate.NotColor -> predicate.color !in spell.colors
            // CostCalculator has no resolution-time chosen color; no static answer here.
            is CardPredicate.InDraftRecord, CardPredicate.HasChosenColor -> false
            CardPredicate.IsColorless -> spell.colors.isEmpty()
            CardPredicate.IsColored -> spell.colors.isNotEmpty()
            CardPredicate.IsMulticolored -> spell.colors.size > 1
            CardPredicate.IsMonocolored -> spell.colors.size == 1
            is CardPredicate.HasExactlyColors -> spell.colors.size == predicate.count

            // A Changeling spell is every creature type in every zone (CR 702.73a), so a Changeling
            // spell counts for "Eldrazi spells cost {2} less" (Eye of Ugin) and is never "non-Goblin".
            is CardPredicate.HasSubtype -> spellHasSubtype(cardDef, predicate.subtype, spell)
            is CardPredicate.NotSubtype -> !spellHasSubtype(cardDef, predicate.subtype, spell)
            is CardPredicate.HasAnyOfSubtypes -> predicate.subtypes.any { spellHasSubtype(cardDef, it, spell) }
            is CardPredicate.HasBasicLandType -> typeLine.hasSubtype(Subtype(predicate.landType))
            is CardPredicate.NameEquals ->
                com.wingedsheep.engine.mechanics.ObjectNames.share(cardDef.name, predicate.name)

            is CardPredicate.OriginallyPrintedInSet ->
                cardDef.setCode?.equals(predicate.setCode, ignoreCase = true) == true

            is CardPredicate.HasKeyword -> predicate.keyword in cardDef.keywords || predicate.keyword.name in spell.grantedKeywords
            is CardPredicate.NotKeyword -> predicate.keyword !in cardDef.keywords && predicate.keyword.name !in spell.grantedKeywords

            // Each predicate read from `manaValue` is also listed in `readsManaValue`.
            is CardPredicate.ManaValueEquals -> manaValue == predicate.value
            is CardPredicate.ManaValueAtMost -> manaValue <= predicate.max
            is CardPredicate.ManaValueAtLeast -> manaValue >= predicate.min
            is CardPredicate.ManaValueAtMostEntityManaSpent -> false
            is CardPredicate.ManaValueAtMostColorsSpent -> false
            // A dynamic cap/target is resolved against the source permanent's controller at the
            // moment the filter is checked (Omnipresence: "mana value less than or equal to the
            // number of creatures you control"). With no source or state there is nothing to
            // resolve "you" against, so the predicate stays closed.
            // Resolution-only: a cost-reduction filter has no resolving payment to read.
            CardPredicate.ManaCostPayableWithManaSpent -> false
            is CardPredicate.ManaValueAtMostDynamic ->
                sourceDynamicValue(state, sourceEntityId, predicate.amount)
                    ?.let { manaValue <= it } ?: false
        is CardPredicate.ManaValueEqualsDynamic ->
            sourceDynamicValue(state, sourceEntityId, predicate.amount)
                ?.let { manaValue == it } ?: false
            is CardPredicate.HasEnchantAbility ->
                (cardDef.script.auraTarget as? TargetObject)?.filter == TargetFilter(predicate.host)
            is CardPredicate.CouldAttachTo -> false
            // A printed card's power never exceeds its own base power statically (they're equal).
            CardPredicate.PowerGreaterThanBase -> false
            CardPredicate.ManaValueIsEven -> manaValue % 2 == 0
            CardPredicate.ManaValueIsOdd -> manaValue % 2 != 0
            is CardPredicate.HasManaSymbolInCost -> cardDef.manaCost.has(predicate.kind)
            CardPredicate.HasRepeatedManaSymbol -> cardDef.manaCost.hasRepeatedSymbol
            is CardPredicate.ManaCostIs -> cardDef.manaCost == predicate.manaCost
            is CardPredicate.ColoredManaSymbolsAtLeast ->
                cardDef.manaCost.coloredSymbolCount(predicate.colors.toSet()) >= predicate.min

            // The spell's own power and toughness; a spell without them matches no such words.
            is CardPredicate.PowerEquals -> spell.power == predicate.value
            is CardPredicate.BasePowerEquals -> predicate.matches(spell.power)
            is CardPredicate.BaseToughnessEquals -> predicate.matches(spell.toughness)
            is CardPredicate.PowerAtMost -> spell.power?.let { it <= predicate.max } ?: false
            is CardPredicate.PowerAtLeast -> spell.power?.let { it >= predicate.min } ?: false
            is CardPredicate.ToughnessEquals -> spell.toughness == predicate.value
            is CardPredicate.ToughnessAtMost -> spell.toughness?.let { it <= predicate.max } ?: false
            is CardPredicate.ToughnessAtLeast -> spell.toughness?.let { it >= predicate.min } ?: false
            is CardPredicate.PowerOrToughnessAtLeast ->
                listOfNotNull(spell.power, spell.toughness).any { it >= predicate.min }
            is CardPredicate.PowerOrToughnessAtMost ->
                listOfNotNull(spell.power, spell.toughness).any { it <= predicate.max }
            is CardPredicate.TotalPowerAndToughnessAtMost ->
                spell.power != null && spell.toughness != null && spell.power + spell.toughness <= predicate.max
            CardPredicate.ToughnessGreaterThanPower ->
                spell.power != null && spell.toughness != null && spell.toughness > spell.power


            CardPredicate.SharesCreatureTypeWithSource -> {
                if (sourceEntityId == null) return true
                val spellSubtypes = spell.subtypes ?: ownSubtypes(cardDef)
                if (spellSubtypes.isEmpty()) return false
                val sourceSubtypes = if (projectedState != null) {
                    projectedState.getSubtypes(sourceEntityId)
                } else {
                    val card = state?.getEntity(sourceEntityId)?.get<CardComponent>()
                    card?.typeLine?.subtypes?.map { it.value }?.toSet() ?: emptySet()
                }
                spellSubtypes.any { spellSubtype ->
                    sourceSubtypes.any { it.equals(spellSubtype, ignoreCase = true) }
                }
            }

            // A spell being cast is never a creature that convoked the cost source — fail closed.
            CardPredicate.ConvokedSource -> false
            // A spell being cast is never the permanent the cost source chose as it entered.
            CardPredicate.ChosenBySource -> false
            CardPredicate.HasChosenSubtype -> {
                if (sourceEntityId == null || state == null) return false
                val chosenType = state.getEntity(sourceEntityId)
                    ?.chosenSubtype()
                    ?: return false
                spellHasSubtype(cardDef, Subtype(chosenType), spell)
            }
            // "spells that share a card type with the exiled card" (Semblance Anvil). The pile
            // hangs off the cost source, so it can be judged here rather than failing open; no
            // source or state in hand (a rider with no owning permanent) fails closed.
            CardPredicate.SharesCardTypeWithLinkedExile -> {
                if (sourceEntityId == null || state == null) false
                else {
                    val exiledTypes = linkedExileCardTypes(state, sourceEntityId)
                    typeLine.cardTypes.any { it in exiledTypes }
                }
            }
            CardPredicate.SharesColorWithRecipient -> false
            CardPredicate.SharesColorWithTriggeringMana -> false
            CardPredicate.SharesChosenColorWithSource -> {
                if (sourceEntityId == null || state == null) return false
                state.getEntity(sourceEntityId)?.chosenColors().orEmpty().any { it in spell.colors }
            }

            is CardPredicate.NameEqualsChosenComponent -> {
                if (sourceEntityId == null || state == null) return false
                val chosenName = (state.getEntity(sourceEntityId)
                    ?.get<CastChoicesComponent>()?.chosen?.get(predicate.slot)
                    as? ChoiceValue.TextChoice)?.text ?: return false
                com.wingedsheep.engine.mechanics.ObjectNames.share(cardDef.name, chosenName)
            }
            is CardPredicate.CardTypeEqualsChosenComponent -> {
                if (sourceEntityId == null || state == null) return false
                val chosenType = (state.getEntity(sourceEntityId)
                    ?.get<CastChoicesComponent>()?.chosen?.get(predicate.slot)
                    as? ChoiceValue.TextChoice)?.text ?: return false
                typeLine.cardTypes.any { it.displayName.equals(chosenType, ignoreCase = true) }
            }

            is CardPredicate.And -> predicate.predicates.all { matchesCardPredicate(cardDef, it, sourceEntityId, state, projectedState, manaValue, spell) }
            is CardPredicate.Or -> predicate.predicates.any { matchesCardPredicate(cardDef, it, sourceEntityId, state, projectedState, manaValue, spell) }
            is CardPredicate.Not -> !matchesCardPredicate(cardDef, predicate.predicate, sourceEntityId, state, projectedState, manaValue, spell)

                        // Compared with other objects, or with what this resolution chose: read off the spell itself.
            is CardPredicate.PowerEqualsDynamic,
            is CardPredicate.PowerAtMostDynamic,
            is CardPredicate.ToughnessEqualsDynamic,
            is CardPredicate.PowerGreaterThanEntity,
            is CardPredicate.PowerAtMostEntity,
            is CardPredicate.PowerLessThanEntity,
            is CardPredicate.CompareNumericProperty,
            is CardPredicate.ManaValueAtMostEntity,
            CardPredicate.NameNotSharedWithControlledRoom,
            CardPredicate.CouldProduceColorlessMana,
            CardPredicate.NotOfSourceChosenType,
            CardPredicate.SharesCreatureTypeWithTriggeringEntity,
            is CardPredicate.SharesCreatureTypeWith,
            is CardPredicate.SharesCardTypeWith,
            CardPredicate.SharesNameWithLinkedExile,
            is CardPredicate.SharesColorWith,
            is CardPredicate.SharesManaValueWith,
            is CardPredicate.SharesNameWith,
            is CardPredicate.SharesColorWithPermanentYouControl,
            is CardPredicate.SharesNameWithYourCard,
            is CardPredicate.SharesNameWithAttachment,
            is CardPredicate.DoesNotShareCreatureTypeWithPermanentYouControl,
            is CardPredicate.DoesNotShareLandTypeWithPermanentYouControl,
            is CardPredicate.HasSubtypeFromVariable,
            is CardPredicate.HasSubtypeInStoredList,
            is CardPredicate.HasSubtypeInEachStoredGroup,
            is CardPredicate.NameEqualsChosen,
            is CardPredicate.CardTypeEqualsChosen ->
                spell.id != null && spell.casterId != null && state != null && predicateEvaluator.matchesCardPredicate(
                    if (spell.faceDown) FaceDownSpell.proposed(state, spell.id) else state,
                    projectedState ?: state.projectedState, spell.id, predicate,
                    PredicateContext(controllerId = spell.casterId, sourceId = sourceEntityId),
                )

            CardPredicate.IsActivatedOrTriggeredAbility -> false
            CardPredicate.IsTriggeredAbility -> false
            CardPredicate.IsActivatedAbility -> false
            CardPredicate.IsLoyaltyAbility -> false
            is CardPredicate.TargetsMatching -> false
            is CardPredicate.TargetsPlayer -> false
            is CardPredicate.WouldDestroy -> false
            is CardPredicate.AbilitySourceMatches -> false
        }
    }

    /**
     * Reduce the generic mana cost by the specified amount.
     * Never reduces below 0 generic mana. Colored costs are preserved.
     */
    private fun reduceGenericCost(cost: ManaCost, reduction: Int): ManaCost {
        return cost.reduceGeneric(reduction)
    }

    /**
     * What [casterId] pays to cast [spellId] face down: {3} (CR 702.37c, 702.168b), or {0} when the
     * effect letting them cast it waives the cost ([free]), with every increase and reduction that
     * applies to a 2/2 colorless creature spell with no name and no mana cost (CR 708.4). [card] is
     * the card itself, which owes its commander tax whatever it is cast as.
     */
    fun calculateFaceDownCost(
        state: GameState,
        casterId: EntityId,
        spellId: EntityId? = null,
        fromZone: Zone? = null,
        card: CardDefinition? = null,
        free: Boolean = false,
        zonePermissionModification: CostModification? = null,
    ): ManaCost = calculateEffectiveCost(
        state, FaceDownSpell.definition, casterId,
        fromZone = fromZone,
        baseCost = if (free) ManaCost.ZERO else FaceDownSpell.COST,
        card = card ?: FaceDownSpell.definition,
        spellId = spellId,
        zonePermissionModification = zonePermissionModification,
    )

    /**
     * Calculate the total morph cost increase from all [ModifySpellCost] abilities
     * on the battlefield with target [SpellCostTarget.MorphActivation]. This affects
     * all players globally (turn-face-up activated cost).
     */
    fun calculateMorphCostIncrease(state: GameState): Int {
        var totalIncrease = 0
        for ((_, ability) in scanModifySpellCost(state)) {
            if (ability.target != SpellCostTarget.MorphActivation) continue
            when (val mod = ability.modification) {
                is CostModification.IncreaseGeneric -> totalIncrease += mod.amount
                else -> { /* morph-activation only supports generic increase */ }
            }
        }
        return totalIncrease
    }

    /**
     * The mana a player actually pays to turn a face-down permanent face up: the procedure's
     * printed cost, plus every global [SpellCostTarget.MorphActivation] increase
     * ([calculateMorphCostIncrease] — Exiled Doomsayer), minus the procedure's own self-scoped
     * reduction (Fugitive Codebreaker's "reduced by {1} for each instant and sorcery card in your
     * graveyard").
     *
     * Increases before reductions, per CR 601.2f, which the special action follows the same way a
     * spell does. Both adjustments are generic-only, so the colored pips of a disguise cost always
     * survive.
     *
     * The three sites that price a turn-up — enumeration, action validation, and payment — all go
     * through here, so an enumerated price can never disagree with the one charged.
     *
     * @param printedCost the procedure's mana cost as printed
     * @param reduction the procedure's [TurnUpProcedure.costReduction], or null for the ordinary
     *   morph/disguise/manifest shape
     * @param controllerId the player taking the special action — whose graveyard, permanents, and
     *   speed the reduction reads
     * @param permanentId the face-down permanent, passed as the reduction's ability source
     */
    fun calculateTurnFaceUpCost(
        state: GameState,
        printedCost: ManaCost,
        reduction: CostReductionSource?,
        controllerId: EntityId,
        permanentId: EntityId
    ): ManaCost {
        val increased = increaseGenericCost(printedCost, calculateMorphCostIncrease(state))
        if (reduction == null) return increased
        return reduceGenericCost(
            increased,
            evaluateReduction(state, reduction, controllerId, abilitySourceId = permanentId)
        )
    }

    /**
     * Apply a generic mana increase to an existing ManaCost.
     * Used to increase morph costs by adding generic mana.
     */
    fun increaseGenericCost(cost: ManaCost, increase: Int): ManaCost {
        if (increase <= 0) return cost

        val coloredSymbols = cost.symbols.filter { it !is ManaSymbol.Generic }
        val currentGeneric = cost.genericAmount
        val newGeneric = currentGeneric + increase

        val newSymbols = if (newGeneric > 0) {
            listOf(ManaSymbol.Generic(newGeneric)) + coloredSymbols
        } else {
            coloredSymbols
        }

        return ManaCost(newSymbols)
    }

    /**
     * One battlefield-granted alternative casting cost, both halves.
     *
     * [manaCost] is what replaces the spell's mana cost (Jodah's `{W}{U}{B}{R}{G}`); it is `{0}`
     * when the substituted cost is entirely non-mana. [additionalCosts] is the non-mana half
     * (Conspiracy Unraveler's "collect evidence 10") and is paid alongside it — the two halves are
     * one cost, so a caller must never take the mana half without the additional half.
     */
    data class AlternativeCastingCostGrant(
        val manaCost: ManaCost,
        val additionalCosts: List<AdditionalCost> = emptyList(),
        val sourceId: EntityId? = null,
        val spellFilter: GameObjectFilter = GameObjectFilter.Any,
        val asThoughFlash: Boolean = false,
        val oncePerTurn: Boolean = false,
        val asEvokeFromHand: Boolean = false,
        val payManaValue: Boolean = false,
    ) {
        /** A prescribed X (Kentaro) is fixed before reductions and is never a player choice. */
        fun forSpell(spell: CardDefinition): AlternativeCastingCostGrant =
            if (payManaValue) copy(manaCost = ManaCost.parse("{${spell.manaCost.cmc}}"), payManaValue = false)
            else this
    }

    /**
     * Whether [grant] covers a spell with definition [spellCardDef] (Primal Prayers: "creature
     * spells with mana value 3 or less"). Matched against the printed definition, like
     * [hasFreeCastPermission]'s `spellFilter`, with the granting permanent as the predicate source.
     */
    fun alternativeCastingCostCovers(
        state: GameState,
        grant: AlternativeCastingCostGrant,
        spellCardDef: CardDefinition
    ): Boolean = grant.spellFilter == GameObjectFilter.Any ||
        matchesCardDefinition(spellCardDef, grant.spellFilter, grant.sourceId, state, state.projectedState)

    /**
     * The granted alternative cost [action] is cast for: the one its
     * [com.wingedsheep.engine.core.CastSpell.alternativeCostSource] names, or the first that covers
     * the spell when it names none. Every read site that prices or pays a `GRANTED` cast goes
     * through this, so they all read the same grant.
     */
    fun chosenAlternativeCastingCost(
        state: GameState,
        action: com.wingedsheep.engine.core.CastSpell,
        spellCardDef: CardDefinition
    ): AlternativeCastingCostGrant? =
        findAlternativeCastingCosts(state, action.playerId, spellCardDef, action.cardId)
            .firstOrNull { action.alternativeCostSource == null || it.sourceId == action.alternativeCostSource }

    /** The alternative casting costs that cover [spellCardDef] specifically. */
    fun findAlternativeCastingCosts(
        state: GameState,
        casterId: EntityId,
        spellCardDef: CardDefinition,
        spellId: EntityId
    ): List<AlternativeCastingCostGrant> =
        findAlternativeCastingCosts(state, casterId).filter {
            (!it.asEvokeFromHand || spellId in state.getHand(casterId)) &&
                alternativeCastingCostCovers(state, it, spellCardDef)
        }.map { it.forSpell(spellCardDef) }

    /**
     * Find alternative casting costs available to the caster from battlefield permanents.
     * Collects grants that apply to the caster, including grants available to all players.
     * Unfiltered: callers pricing a specific spell use the overload taking its definition.
     *
     * @return List of alternative cost grants available (may be empty)
     */
    fun findAlternativeCastingCosts(state: GameState, casterId: EntityId): List<AlternativeCastingCostGrant> {
        val costs = mutableListOf<AlternativeCastingCostGrant>()
        for (grant in state.pendingFreeCastSpells) {
            val cost = grant.alternativeCost ?: continue
            if (grant.controllerId == casterId) costs.add(
                AlternativeCastingCostGrant(ManaCost.ZERO, listOf(cost), grant.sourceId, grant.spellFilter)
            )
        }
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            for (ability in state.functioningPrintedStatics(entityId, cardRegistry)) {
                if (ability is GrantAlternativeCastingCost) {
                    if (ability.controllerOnly && modifierController(state, entityId) != casterId) continue
                    if (ability.duringYourTurnOnly && !state.isActiveTurnFor(casterId)) continue
                    if (ability.oncePerTurn &&
                        container.has<com.wingedsheep.engine.state.components.battlefield.MayCastWithoutPayingCostUsedThisTurnComponent>()
                    ) continue
                    costs.add(
                        AlternativeCastingCostGrant(
                            manaCost = ManaCost.parse(ability.cost),
                            additionalCosts = ability.additionalCosts,
                            sourceId = entityId,
                            spellFilter = ability.spellFilter,
                            asThoughFlash = ability.asThoughFlash,
                            oncePerTurn = ability.oncePerTurn,
                            asEvokeFromHand = ability.asEvokeFromHand,
                            payManaValue = ability.payManaValue
                        )
                    )
                }
            }
        }
        return costs
    }

    /**
     * Whether any battlefield permanent is currently granting [casterId] a
     * [MayCastWithoutPayingManaCost] permission whose gates are all open
     * (e.g. Weftwalking's `firstSpellOfTurnOnly = true`).
     *
     * Gates honored per source:
     *  - `controllerOnly` — when true, the source's controller (read from projected state) must
     *    be [casterId].
     *  - `firstSpellOfTurnOnly` — when true, [casterId] must be the active player and must have
     *    cast no spells yet this turn.
     *  - `duringYourTurnOnly` — when true, [casterId] must be the active player.
     *  - `oncePerTurn` — when true, this source must not have granted a free cast yet this turn.
     *
     * Scans every battlefield zone (not just the caster's) so that an opponent's source can
     * still grant the caster their free cast when the source's wording doesn't require
     * controller-only.
     */
    fun hasFreeCastPermission(
        state: GameState,
        casterId: EntityId,
        spellCardDef: CardDefinition? = null,
        castFromZone: com.wingedsheep.sdk.core.Zone? = null
    ): Boolean {
        // A state-held free-cast permission (World War Hulk I's next-spell rider, Chandra, Flame's
        // Catalyst's whole turn) is checked first: it isn't tied to a battlefield source, so none
        // of the per-source gates below apply — only its own zone scope.
        if (hasFreeCastRider(state, casterId, spellCardDef, castFromZone)) return true
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val permanentDef = state.functioningCardDefinition(entityId, cardRegistry) ?: continue
            // Fold in unlocked Room-face statics (CR 709.5) so a face-level Warped Space is seen.
            for (ability in com.wingedsheep.engine.state.components.identity.RoomFaceStatics.activeStaticAbilities(state, entityId, container, permanentDef)) {
                if (ability !is MayCastWithoutPayingManaCost) continue
                // `fromZones` scopes the cast zone: Warped Space frees only exile casts, Omnipresence
                // only hand casts, One with the Multiverse hand or library-top casts. The coarse probe
                // (unknown zone) is a hand probe, so an exile-only source doesn't count toward it.
                if (!ability.allowsCastFrom(castFromZone)) continue
                if (ability.controllerOnly) {
                    val controllerId = state.projectedState.getController(entityId) ?: continue
                    if (controllerId != casterId) continue
                }
                if (ability.firstSpellOfTurnOnly) {
                    if (!state.isActiveTurnFor(casterId)) continue
                    if ((state.playerSpellsCastThisTurn[casterId] ?: 0) > 0) continue
                }
                // `duringYourTurnOnly` (Zaffai and the Tempests' "during each of your turns").
                if (ability.duringYourTurnOnly && !state.isActiveTurnFor(casterId)) continue
                // `oncePerTurn` ("Once each turn", As Foretold): only while this specific source
                // hasn't already been used this turn — on any player's turn.
                if (ability.oncePerTurn) {
                    if (container.has<com.wingedsheep.engine.state.components.battlefield.MayCastWithoutPayingCostUsedThisTurnComponent>()) continue
                }
                // The permission may be scoped to a spell type (e.g. Dracogenesis — Dragons only).
                // When the caller knows the spell being cast, enforce the filter; with no spell in
                // hand (a generic "does any free-cast source exist?" probe) a filtered source still
                // counts, since some castable spell may match.
                if (spellCardDef != null && ability.spellFilter != GameObjectFilter.Any &&
                    !matchesCardDefinition(spellCardDef, ability.spellFilter, entityId, state, state.projectedState, spell = spellTraitsFor(state, spellCardDef, casterId, fromZone = castFromZone))
                ) continue
                return true
            }
        }
        return hasEmblemFreeCastPermission(state, casterId, spellCardDef, castFromZone)
    }

    /**
     * The pending-rider half of [hasFreeCastPermission]: a
     * [com.wingedsheep.engine.state.PendingFreeCastSpell] installed by
     * [com.wingedsheep.sdk.scripting.effects.GrantAlternativeCastThisTurnEffect] (World War Hulk I,
     * Chandra, Flame's Catalyst). A rider scoped to cast zones covers only a cast from one of them;
     * the coarse probe (no [castFromZone]) reads as a hand cast, as the battlefield scan does.
     *
     * The rider's own `sourceId` goes in as the predicate source so source-relative predicates
     * ("shares a creature type with this permanent") resolve against the permanent that installed
     * it, matching how [com.wingedsheep.engine.handlers.actions.spell.CastSpellHandler] evaluates
     * the same filter when it consumes the rider. With no spell in hand (the coarse "does any
     * free-cast permission exist?" probe) a filtered rider still counts, exactly as a filtered
     * battlefield source does.
     *
     * **What "matching" means differs by characteristic source between the two sites.** Here the
     * filter is evaluated against the [CardDefinition] — *printed* types/colors/keywords, with no
     * continuous effects applied. The consumption site evaluates the same filter against the spell
     * *entity* through `PredicateEvaluator`, which prefers projected values and falls back to base
     * when the entity has no projection entry. Today they always agree, because objects on the
     * stack have no projection entry; if that ever changes (or a Painter's-Servant-style colour
     * effect reaches hand/stack), a card whose printed characteristics match but whose actual ones
     * don't would be *offered* the free cast here and would *not* spend the rider there. Widening
     * this to projected characteristics is the fix if that day comes — the asymmetry is recorded
     * rather than papered over.
     */
    private fun hasFreeCastRider(
        state: GameState,
        casterId: EntityId,
        spellCardDef: CardDefinition?,
        castFromZone: com.wingedsheep.sdk.core.Zone?
    ): Boolean = state.pendingFreeCastSpells.any { rider ->
        rider.alternativeCost == null && rider.controllerId == casterId &&
            rider.allowsCastFrom(castFromZone) &&
            (
                spellCardDef == null ||
                    rider.spellFilter == GameObjectFilter.Any ||
                    matchesCardDefinition(
                        spellCardDef,
                        rider.spellFilter,
                        rider.sourceId,
                        state,
                        state.projectedState,
                        spell = spellTraitsFor(state, spellCardDef, casterId, fromZone = castFromZone)
                    )
            )
    }

    /**
     * The emblem half of [hasFreeCastPermission] (Tamiyo, Field Researcher's −7). Emblems are
     * synthetic entities that live outside every zone, so the battlefield scan can't see them;
     * their statics are read from
     * [com.wingedsheep.engine.state.components.identity.EmblemStaticAbilityComponent] instead.
     *
     * The `firstSpellOfTurnOnly` / `oncePerTurn` gates are deliberately not honored here: those key
     * off a *battlefield source* being marked used, and no emblem prints them. An emblem carrying
     * one would silently grant an unlimited permission, so it is rejected outright rather than
     * approximated.
     */
    private fun hasEmblemFreeCastPermission(
        state: GameState,
        casterId: EntityId,
        spellCardDef: CardDefinition?,
        castFromZone: com.wingedsheep.sdk.core.Zone?
    ): Boolean {
        for (entityId in state.emblems) {
            val container = state.getEntity(entityId) ?: continue
            val statics = container
                .get<com.wingedsheep.engine.state.components.identity.EmblemStaticAbilityComponent>()
                ?: continue
            val emblemController = container
                .get<com.wingedsheep.engine.state.components.identity.ControllerComponent>()
                ?.playerId
            for (ability in statics.abilities) {
                if (ability !is MayCastWithoutPayingManaCost) continue
                if (ability.firstSpellOfTurnOnly || ability.oncePerTurn) continue
                if (ability.duringYourTurnOnly && !state.isActiveTurnFor(casterId)) continue
                if (!ability.allowsCastFrom(castFromZone)) continue
                if (ability.controllerOnly && emblemController != casterId) continue
                if (spellCardDef != null && ability.spellFilter != GameObjectFilter.Any &&
                    !matchesCardDefinition(spellCardDef, ability.spellFilter, entityId, state, state.projectedState, spell = spellTraitsFor(state, spellCardDef, casterId, fromZone = castFromZone))
                ) continue
                return true
            }
        }
        return false
    }

    /**
     * After a successful free cast via [MayCastWithoutPayingManaCost], returns the battlefield
     * source whose `oncePerTurn` permission should be marked used — or null when an unlimited
     * (non-`oncePerTurn`) source for [casterId] already grants this cast, so no once-per-turn use
     * is consumed. With several once-per-turn sources, returns the first eligible one. Errs toward
     * preserving the player's once-per-turn use whenever an unlimited source could have paid.
     */
    fun oncePerTurnFreeCastSourceToConsume(
        state: GameState,
        casterId: EntityId,
        spellCardDef: CardDefinition?,
        castFromZone: com.wingedsheep.sdk.core.Zone? = null
    ): EntityId? {
        // An emblem's permission is always unlimited, so it covers this cast on its own and no
        // battlefield once-per-turn use should be consumed.
        if (hasEmblemFreeCastPermission(state, casterId, spellCardDef, castFromZone)) return null
        // Same for a pending free-cast grant — it pays for this cast (a one-shot rider is itself
        // consumed by the cast; a whole-turn grant never is), so a Zaffai-style once-per-turn use
        // must not be burned as well.
        if (hasFreeCastRider(state, casterId, spellCardDef, castFromZone)) return null
        var oncePerTurnCandidate: EntityId? = null
        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val permanentDef = state.functioningCardDefinition(entityId, cardRegistry) ?: continue
            // Fold in unlocked Room-face statics (CR 709.5) so a face-level Warped Space is seen.
            for (ability in com.wingedsheep.engine.state.components.identity.RoomFaceStatics.activeStaticAbilities(state, entityId, container, permanentDef)) {
                if (ability !is MayCastWithoutPayingManaCost) continue
                // A zone-scoped source (Warped Space: exile only) is only a candidate for a cast from
                // one of its zones, so it isn't burned by a free cast granted by a different source.
                if (!ability.allowsCastFrom(castFromZone)) continue
                if (ability.controllerOnly) {
                    val controllerId = state.projectedState.getController(entityId) ?: continue
                    if (controllerId != casterId) continue
                }
                if (spellCardDef != null && ability.spellFilter != GameObjectFilter.Any &&
                    !matchesCardDefinition(spellCardDef, ability.spellFilter, entityId, state, state.projectedState, spell = spellTraitsFor(state, spellCardDef, casterId, fromZone = castFromZone))
                ) continue
                if (ability.duringYourTurnOnly && !state.isActiveTurnFor(casterId)) continue
                if (ability.oncePerTurn) {
                    if (container.has<com.wingedsheep.engine.state.components.battlefield.MayCastWithoutPayingCostUsedThisTurnComponent>()) continue
                    if (oncePerTurnCandidate == null) oncePerTurnCandidate = entityId
                } else {
                    // An unlimited / first-spell source already grants this free cast — don't burn
                    // a once-per-turn use.
                    return null
                }
            }
        }
        return oncePerTurnCandidate
    }

    /**
     * Price an alternative mana cost with the same increases and reductions as a normal cast —
     * including the ones that read the spell's [chosenTargets] (Hinata, Dawn-Crowned).
     */
    fun calculateEffectiveCostWithAlternativeBase(
        state: GameState,
        cardDef: CardDefinition,
        alternativeCost: ManaCost,
        casterId: EntityId,
        chosenTargets: List<EntityId> = emptyList(),
        fromZone: Zone? = null,
        announcedX: Int? = null,
        spellId: EntityId? = null,
        castUsing: Keyword? = null,
        card: CardDefinition = cardDef,
    ): ManaCost = calculateEffectiveCost(
        state, cardDef, casterId, chosenTargets, fromZone, baseCost = alternativeCost, spellId = spellId,
        announcedX = announcedX, castUsing = castUsing, card = card,
    )

    /**
     * The mana owed by a cast "without paying its mana cost" (cascade, discover, Weftwalking, a
     * free-cast permission). That wording is an alternative cost of {0} (CR 118.9): it waives only
     * the mana cost, so the cost increases still land on it and the reductions then take them off
     * again (CR 601.2f) — Thalia, a Sphere of Resistance or Hinata's per-target tax make a free
     * spell cost {1}, a commander cast for free from the command zone still owes its tax. {0} on an
     * empty board. Additional costs are still owed too, so the mana of an either/or half this
     * pricing pays ([costLeg], Eaten Alive's "or pay {3}{B}") is charged.
     */
    fun calculateFreeCastCost(
        state: GameState,
        cardDef: CardDefinition,
        casterId: EntityId,
        chosenTargets: List<EntityId> = emptyList(),
        fromZone: Zone? = null,
        declaredCostSlot: ChoiceSlot? = null,
        card: CardDefinition = cardDef,
        spellId: EntityId? = null,
    ): ManaCost = calculateEffectiveCost(
        state, cardDef, casterId, chosenTargets, fromZone, declaredCostSlot, baseCost = ManaCost.ZERO, card = card,
        spellId = spellId,
    )

    /**
     * Calculate the additional life [casterId] must pay as part of casting a spell with
     * the given [targets], summed across every battlefield [ModifySpellCost] ability
     * matching [SpellCostTarget.OpponentsCastTargeting] + [CostModification.IncreaseLife]
     * (e.g. Terror of the Peaks).
     *
     * Called from [CastSpellHandler] to validate affordability and collect payment.
     */
    fun calculateAdditionalLifeCost(
        state: GameState,
        casterId: EntityId,
        targets: List<ChosenTarget>
    ): Int {
        if (targets.isEmpty()) return 0
        // Player targets too: a `targetPlayer` life tax counts a spell that targets that player.
        val targetEntityIds = targets.map { it.toEntityId() }
        var total = 0
        for ((sourceId, ability) in scanModifySpellCost(state)) {
            val target = ability.target as? SpellCostTarget.OpponentsCastTargeting ?: continue
            val modification = ability.modification as? CostModification.IncreaseLife ?: continue
            if (!opponentsCastTargetingMatches(state, casterId, sourceId, target, targetEntityIds)) continue
            total += modification.amount
        }
        return total
    }

    companion object {
        /**
         * How a `manaCostByTargetCount` key packs two counts when the action carries
         * `targetPriceCountedIds`: `distinct + TARGET_PRICE_MATCHED_STRIDE * matched`, where
         * `distinct` is the spell's different targets and `matched` how many are counted ids. No
         * spell reaches a thousand targets.
         */
        const val TARGET_PRICE_MATCHED_STRIDE = 1000

        fun targetPriceKey(distinct: Int, matched: Int): Int = distinct + TARGET_PRICE_MATCHED_STRIDE * matched

        /** The X [minPossibleXCredit] prices at — far above any reduction a board can supply. */
        private const val X_CREDIT_PROBE = 1000

    }
}
