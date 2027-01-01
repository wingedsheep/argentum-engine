package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.mechanics.BeamMeUp
import com.wingedsheep.engine.mechanics.cost.spell.AnyNumberForCostReductionCostKind
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.mechanics.CastCharacteristics
import com.wingedsheep.engine.mechanics.DisturbCasts
import com.wingedsheep.engine.mechanics.EmergeCasts
import com.wingedsheep.engine.mechanics.FlashbackGrants
import com.wingedsheep.engine.mechanics.HarmonizeGrants
import com.wingedsheep.engine.mechanics.MayhemGrants
import com.wingedsheep.engine.mechanics.EscapeCasts
import com.wingedsheep.engine.mechanics.MiracleGrants
import com.wingedsheep.engine.mechanics.SneakWindow
import com.wingedsheep.engine.mechanics.SpliceCasts
import com.wingedsheep.engine.mechanics.WarpGrants
import com.wingedsheep.engine.mechanics.WebSlinging
import com.wingedsheep.engine.mechanics.cost.spell.CostLegs
import com.wingedsheep.engine.mechanics.mana.AlternativePaymentHandler
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.PlayWithCostIncreaseComponent
import com.wingedsheep.engine.state.components.identity.PlayWithCostReductionComponent
import com.wingedsheep.engine.state.components.identity.PlayWithFixedAlternativeManaCostComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.ModalEffect

/** The mana a cast charges and the X actually paid as mana at payment time. */
internal data class ComputedCastCost(
    val cost: ManaCost,
    val paymentXValue: Int,
    /** The locked-in total, before any taps or exiles pay for it. */
    val totalCost: ManaCost,
)

/**
 * The "determine total cost" stage of casting a spell (CR 601.2f): the cost the caster locks in once
 * the spell, its modes, targets and additional costs have been announced.
 *
 * One implementation for every caller. Before it existed `validate` and `execute` each carried their
 * own copy of this pipeline, and they had drifted: validation priced splice costs that execution
 * never charged, and execution charged per-mode mana that validation never checked.
 *
 * The order is the rule's: the base (the mana cost, or the alternative cost that replaces it),
 * then additions (kicker, per-target tax, mode costs, declined or-pay legs, waterbend, cost
 * increases, splice), then reductions known from the declared payment. Reductions that are *paid*
 * by tapping or exiling (delve, convoke, improvise, waterbend taps, harmonize) are applied by the
 * payer — [validationCost] prices them for the affordability check.
 */
internal class CastCostTotaller(
    private val cardRegistry: CardRegistry,
    private val costCalculator: CostCalculator,
    private val alternativePaymentHandler: AlternativePaymentHandler,
    private val zoneResolver: CastZoneResolver,
    private val predicateEvaluator: PredicateEvaluator,
) {
    private val additionalCosts = CastAdditionalCosts(cardRegistry, costCalculator, zoneResolver, predicateEvaluator)

    /**
     * Whether a runtime cast tax owes on this cast. A tax tied to a permission ("costs {8} more to
     * cast **this way**", Mavinda) lapses with it and isn't owed by a cast that announces one of the
     * card's own graveyard routes (flashback, harmonize, mayhem, escape, disturb) — that's a
     * different way of casting it. "Unless it targets …" waives it on a matching chosen target.
     */
    private fun taxApplies(state: GameState, action: CastSpell, tax: PlayWithCostIncreaseComponent): Boolean {
        if (!tax.appliesTo(state, action.playerId)) return false
        if (tax.grantedPermissionId != null && action.useAlternativeCost &&
            action.alternativeCostType in GRAVEYARD_ROUTES
        ) return false
        val waiver = tax.unlessAnyTargetMatches ?: return true
        val battlefield = state.getBattlefield().toSet()
        val targets = (action.targets + action.modeTargetsOrdered.flatten()).map { it.toEntityId() }
            .filter { it in battlefield }
        val context = PredicateContext(controllerId = action.playerId)
        return targets.none { predicateEvaluator.matches(state, state.projectedState, it, waiver, context) }
    }

    /**
     * The total cost of casting [action] (CR 601.2f), before tap/exile payment reductions. Null when
     * the cast names an alternative cost that isn't available to it, or the card has no mana cost to
     * pay (CR 202.1b / 118.6) — `validate` rejects the cast in both cases.
     */
    fun totalCost(
        state: GameState,
        action: CastSpell,
        cardDef: CardDefinition?,
        cardComponent: CardComponent,
        playForFree: Boolean,
        castingFromCommandZone: Boolean,
    ): ManaCost? {
        // The either/or half the cast announced ("sacrifice a creature or pay {3}{B}"): its mana is an
        // additional cost, so it is priced into the base before the reductions (CR 601.2f), and a
        // free cast still owes it.
        val calc = if (cardDef == null) costCalculator else costCalculator.withCostLeg(
            CostLegs.paidBy(
                CastCharacteristics.scriptForCast(cardDef, action).additionalCosts,
                action.additionalCostPayment, action.additionalCostChoices,
                owed = additionalCosts.owedAdditionalCosts(state, action, cardDef),
                announced = action.costLeg,
            )
        )
        // Kicker, offspring, etc. are owed even on free and alternative casts (CR 118.8, 118.9d).
        // Include every declared cost before spell-wide reductions, with {X} at its announced value
        // (CR 601.2f). The amount of mana still owed doesn't change the X read by the effect.
        val declaredMana = if (action.declaredCostSlot == null) null else optionalCostsManaPaid(
            declaredOptionalCosts(
                action,
                com.wingedsheep.engine.mechanics.OffspringGrants.effectiveOptionalCosts(
                    state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator, action.faceIndex
                )
            ),
            action.declaredCostTimes, action.declaredSecondCostTimes, action.additionalCostPayment?.replicatePayments.orEmpty()
        )?.withXAs(action.xValue ?: 0)
        var minimumMana = 0
        val pricing = calc.withStickerKicks(action.stickerKicks).withDeclaredMana(declaredMana) { minimumMana = it }
        var effectiveCost = baseCost(
            state, action, cardDef, cardComponent, playForFree, castingFromCommandZone, pricing
        ) ?: return null

        // Per-mode additional mana cost (e.g., Feed the Cycle "pay {B}" mode). With choose-N
        // (rule 700.2h), the additional mana cost of every chosen mode stacks, and escalate's
        // per-extra-mode mana (CR 702.120a) is added for each mode beyond the first.
        if (cardDef != null && action.chosenModes.isNotEmpty()) {
            val modalEffect = cardDef.script.spellEffect as? ModalEffect
            if (modalEffect != null) {
                for (modeIndex in action.chosenModes) {
                    val modeManaCost = modalEffect.modes.getOrNull(modeIndex)?.additionalManaCost ?: continue
                    effectiveCost = effectiveCost + ManaCost.parse(modeManaCost)
                }
                val perExtraMode = modalEffect.additionalManaCostPerExtraMode
                if (perExtraMode != null) {
                    repeat((action.chosenModes.size - 1).coerceAtLeast(0)) {
                        effectiveCost = effectiveCost + ManaCost.parse(perExtraMode)
                    }
                }
            }
        }

        // Spell-level waterbend additional cost (Avatar: The Last Airbender). Adds the waterbend
        // amount {N} (or {X}) as generic mana; the tapped artifacts/creatures in alternativePayment
        // reduce that generic at payment, capped at N.
        if (cardDef != null && !playForFree) {
            val waterbendAmount = spellWaterbendAmount(cardDef, action)
            if (waterbendAmount > 0) {
                effectiveCost = effectiveCost + ManaCost.parse("{$waterbendAmount}")
            }
        }

        // Apply runtime mana tax from exile permissions (e.g., Soul Partition) on top of whichever
        // base applies (printed cost, a fixed alternative cost from baseCost, or a free cast's {0} — an
        // increase survives "without paying its mana cost", CR 601.2f).
        val runtimeCostIncrease = state.getEntity(action.cardId)
            ?.get<PlayWithCostIncreaseComponent>()
            ?.takeIf { taxApplies(state, action, it) }
        if (runtimeCostIncrease != null) {
            effectiveCost = effectiveCost + runtimeCostIncrease.cost
        }

        // Splice (CR 702.47a): every revealed splice card's cost is an *additional* cost, so it lands
        // on top of whatever is paying for the spell itself — a free cast and an alternative cost both
        // waive only the mana cost, never the additional costs (CR 601.2f–h).
        if (action.splicedCardIds.isNotEmpty()) {
            effectiveCost = SpliceCasts.addSpliceCosts(effectiveCost, state, action.splicedCardIds, cardRegistry)
        }

        // "You may pay any amount of mana" as an additional cost (Chorus of the Conclave) — like
        // splice, on top of whatever pays for the spell itself; a free or alternative cast still owes
        // it (CR 601.2f). Legality is checked in validation.
        if (action.additionalManaForCounters > 0) {
            effectiveCost = effectiveCost + ManaCost.parse("{${action.additionalManaForCounters}}")
        }

        // "You may sacrifice / tap / exile any number of …; this spell costs {N} less for each"
        // (Torgaar, Explosive Singularity, the Marches): the declared picks take generic mana off.
        if (cardDef != null && action.additionalCostPayment != null) {
            for (cost in CastCharacteristics.scriptForCast(cardDef, action).additionalCosts) {
                val atom = (cost as? AdditionalCost.Atom)?.atom
                if (atom is com.wingedsheep.sdk.scripting.costs.CostAtom.RemoveCounters && atom.reductionPerCounter > 0) {
                    // Validation requires the distributed removals to total the announced X.
                    val count = action.additionalCostPayment.distributedCounterRemovals.sumOf { it.count }
                    effectiveCost = effectiveCost.reduceGeneric(count * atom.reductionPerCounter)
                }
                if (cost is AdditionalCost.AnyNumberForCostReduction) {
                    val picks = AnyNumberForCostReductionCostKind.chosen(cost, action.additionalCostPayment)
                    val reduction = picks.size * cost.reductionPerUnit
                    if (reduction > 0) {
                        effectiveCost = effectiveCost.reduceGeneric(reduction)
                    }
                }
            }
        }

        if (cardDef != null && action.optionalCostPayments.isNotEmpty()) {
            val spell = costCalculator.optionalPaymentDefinition(state, action, cardDef)
            effectiveCost = costCalculator.withOptionalPayments(action.optionalCostPayments).applyOptionalPayments(
                state, spell, action.playerId, effectiveCost, action.targets.map { it.toEntityId() },
                castSourceZone(state, action.cardId), action.declaredCostSlot,
                (action.paymentStrategy as? com.wingedsheep.engine.core.PaymentStrategy.Explicit)?.phyrexianLifePayments.orEmpty(),
                announcedX = action.xValue)
        }

        // "It costs {4} less to cast this way" (Uvilda, Dean of Perfection): a one-cast reduction
        // stamped by a resolution-time cast, applied after every increase (CR 601.2f) and taking
        // only generic mana off.
        val runtimeReduction = state.getEntity(action.cardId)
            ?.get<PlayWithCostReductionComponent>()
            ?.takeIf { it.appliesTo(state, action.playerId) }
        if (runtimeReduction != null) {
            effectiveCost = effectiveCost.reduceGeneric(runtimeReduction.genericReduction)
        }
        // Minimum mana is locked in before any costs are paid, including tapping or
        // sacrificing the permanent that sets the minimum.
        return costCalculator.applyMinimum(state, action.playerId, action.cardId, effectiveCost, minimumMana,
            action.xValue, action.paymentStrategy)
    }

    /**
     * The mana validation checks the caster can pay: [totalCost] with the tap/exile payment
     * reductions (delve, convoke, waterbend, improvise) applied, plus the X actually paid as mana.
     */
    fun validationCost(
        state: GameState,
        action: CastSpell,
        cardDef: CardDefinition?,
        cardComponent: CardComponent,
        playForFree: Boolean,
        castingFromCommandZone: Boolean,
    ): ComputedCastCost? {
        val effectiveCost = totalCost(state, action, cardDef, cardComponent, playForFree, castingFromCommandZone)
            ?: return null

        // Account for Delve/Convoke reduction before validating payment
        val costAfterAltPayment = if (action.alternativePayment != null && !action.alternativePayment.isEmpty && cardDef != null) {
            alternativePaymentHandler.calculateReducedCost(
                effectiveCost,
                action.alternativePayment,
                cardDef,
                state,
                action.playerId,
                action.cardId
            )
        } else {
            effectiveCost
        }

        // Account for waterbend (Avatar): tapped artifacts/creatures reduce the waterbend generic,
        // capped at the waterbend amount. Two sources: a spell-level `waterbend {N}` additional cost
        // (capped so taps never eat the printed generic) and Hama's fixed-alternative waterbend cost
        // (the whole {mana value} is reducible). Only one is ever non-zero for a given cast.
        val validateWaterbendCap = (if (cardDef != null) spellWaterbendAmount(cardDef, action) else 0) +
            fixedAltWaterbendAmount(state, action, playForFree)
        val costAfterWaterbend = if (!playForFree && action.alternativePayment != null &&
            action.alternativePayment.tapForGenericPermanents.isNotEmpty() && validateWaterbendCap > 0
        ) {
            alternativePaymentHandler.calculateReducedCostForWaterbend(
                costAfterAltPayment, action.alternativePayment, validateWaterbendCap
            )
        } else {
            costAfterAltPayment
        }

        // Account for improvise (CR 702.126): each tapped artifact pays {1} of the generic in the
        // spell's *total* cost, with no cap beyond that generic. Shares the tap-for-generic carrier
        // with waterbend, and no card has both — the cap above being 0 is what tells them apart.
        val costAfterImprovise = if (cardDef != null && validateWaterbendCap == 0 &&
            action.alternativePayment != null && action.alternativePayment.tapForGenericPermanents.isNotEmpty()
        ) {
            alternativePaymentHandler.calculateReducedCostForImprovise(
                costAfterWaterbend, action.alternativePayment, cardDef, state, action.playerId, action.cardId
            )
        } else {
            costAfterWaterbend
        }

        return ComputedCastCost(costAfterImprovise, paymentXValue(state, action, cardDef, effectiveCost), effectiveCost)
    }

    /**
     * The X to charge as mana (≤ [CastSpell.xValue]). Convoke taps for {1}, delved cards and a
     * harmonize creature's power all pay generic mana, and the announced X is generic mana in the
     * total cost (CR 601.2f) — so the reduction left over beyond the printed generic comes off the
     * X mana paid (see [alternativePaymentXValue]). For a
     * "waterbend {X}" spell the X is already materialized as generic in the cost (and reduced by the
     * waterbend taps), so it must NOT also be charged as {X} mana. The effect's X is untouched.
     */
    fun paymentXValue(state: GameState, action: CastSpell, cardDef: CardDefinition?, totalCost: ManaCost): Int =
        if (!totalCost.hasX || cardDef?.script?.spellWaterbend?.isX == true) 0
        else alternativePaymentXValue(state, action, cardDef, totalCost)

    // ---------------------------------------------------------------------------------------------
    // The base
    // ---------------------------------------------------------------------------------------------

    /**
     * The fixed alternative mana cost stamped on the card for this caster, or null — the cast
     * face's own one when the stamp prices faces apart ([PlayWithFixedAlternativeManaCostComponent.faceCosts]).
     */
    private fun fixedAlternativeManaCost(state: GameState, action: CastSpell, cardDef: CardDefinition?): ManaCost? =
        state.getEntity(action.cardId)
            ?.get<PlayWithFixedAlternativeManaCostComponent>()
            ?.takeIf { it.appliesTo(state, action.playerId) }
            ?.costFor(castFaceName(state, action, cardDef), action.useOtherFixedCost)

    /** The name of the alternative face [action] casts — a `cardFaces` entry or a modal DFC's back — or null for the primary. */
    private fun castFaceName(state: GameState, action: CastSpell, cardDef: CardDefinition?): String? =
        action.faceIndex?.let { cardDef?.cardFaces?.getOrNull(it)?.name }
            ?: modalBackFace(state, action)?.name

    private fun modalBackFace(state: GameState, action: CastSpell): CardDefinition? =
        if (action.useAlternativeCost && action.altAllows(AlternativeCostType.MODAL_BACK_FACE)) {
            zoneResolver.modalBackCastFace(state, action.playerId, action.cardId)
        } else null

    private fun baseCost(
        state: GameState,
        action: CastSpell,
        cardDef: CardDefinition?,
        cardComponent: CardComponent,
        playForFree: Boolean,
        castingFromCommandZone: Boolean,
        calc: CostCalculator,
    ): ManaCost? {
        // CR 708.4: priced as the 2/2 creature spell it is, whatever the card would cost. Only an effect
        // that has it cast face down can waive the {3}; any other free cast is a different alternative cost.
        if (action.castFaceDown) return calc.calculateFaceDownCost(
            state, action.playerId, action.cardId,
            fromZone = if (castingFromCommandZone) Zone.COMMAND else castSourceZone(state, action.cardId),
            card = cardDef,
            free = zoneResolver.toldToCastFaceDown(state, action) &&
                zoneResolver.hasPlayWithoutPayingCost(state, action.playerId, action.cardId),
            zonePermissionModification = if (castingFromCommandZone) null else
                zoneResolver.findMayCastSelfFromZoneAbility(state, action.playerId, action.cardId, action)?.costModification,
        )
        // A face cast — split half, Adventure, Omen, modal spell back, prepare-spell copy. Only the
        // chosen face is evaluated (CR 709.3a / 715.3a / 712.11c / 722.3c), so it is priced as a
        // normal cast of that face: its own mana cost, with every modifier judged against it.
        val castFace = action.faceIndex?.let { idx -> cardDef?.cardFaces?.getOrNull(idx) }
        // The characteristics a free or fixed-cost cast is judged by: the cast face, a modal DFC's
        // permanent back (CR 712.11c), or the card.
        val castSpell = cardDef?.let { def ->
            castFace?.let { calc.faceCharacteristics(def, it) } ?: modalBackFace(state, action) ?: def
        }
        return when {
            // "Without paying its mana cost" is a {0} alternative cost (CR 118.9): increases still
            // land on it, and reductions then take them back off (CR 601.2f).
            castSpell != null && (playForFree || zoneResolver.graveyardGrantAdditionalCost(state, action)
                is AdditionalCost.PayLifeEqualToManaValueOfSpell) -> calc.calculateFreeCastCost(
                state,
                castSpell,
                action.playerId,
                action.targets.map { it.toEntityId() },
                fromZone = if (castingFromCommandZone) Zone.COMMAND else castSourceZone(state, action.cardId),
                declaredCostSlot = action.declaredCostSlot,
                card = cardDef,
                spellId = action.cardId,
            )
            playForFree -> ManaCost.ZERO
            // A fixed alternative mana cost — airbend's {2}, foretell, madness, Jadzi's {1} — is paid
            // *instead of* the printed cost (CR 118.9), so it replaces only the base: cost increases
            // and reductions are applied to it (CR 601.2f) and additional costs such as kicker still
            // land on top. Ahead of the face branch: a face chosen for such a cast (a modal DFC's
            // back) is priced at the fixed cost too.
            fixedAlternativeManaCost(state, action, cardDef) != null && castSpell != null -> calc.calculateEffectiveCost(
                state,
                castSpell,
                action.playerId,
                action.targets.map { it.toEntityId() },
                fromZone = if (castingFromCommandZone) Zone.COMMAND else castSourceZone(state, action.cardId),
                declaredCostSlot = action.declaredCostSlot,
                // An {X} in the fixed cost (Starnheim Unleashed's foretell {X}{X}{W}) takes the
                // announced X, as a printed {X} does.
                baseCost = withAnnouncedX(checkNotNull(fixedAlternativeManaCost(state, action, cardDef)), action, cardDef),
                card = cardDef,
                spellId = action.cardId,
                announcedX = action.xValue,
            )
            action.useAlternativeCost && action.alternativeCostType == AlternativeCostType.ESCAPE && cardDef != null -> {
                val escape = EscapeCasts.effectiveEscape(
                    state, action.cardId, cardDef, action.playerId, cardRegistry, predicateEvaluator, action.escapeAbility
                )?.takeIf { zoneResolver.hasEscapePermission(state, action.playerId, action.cardId) } ?: return null
                val spell = castFace?.let { calc.faceCharacteristics(cardDef, it) } ?: cardDef
                calc.calculateEffectiveCost(
                    state, spell, action.playerId, action.targets.map { it.toEntityId() },
                    fromZone = Zone.GRAVEYARD, declaredCostSlot = action.declaredCostSlot,
                    baseCost = withAnnouncedX(escape.cost, action, cardDef), card = cardDef,
                    spellId = action.cardId, announcedX = action.xValue,
                )
            }
            // A half cast for a graveyard keyword pays that keyword's cost, and is judged as that half.
            castFace != null && cardDef != null && action.useAlternativeCost && action.alternativeCostType in FACE_ALTERNATIVES ->
                alternativeBases.first { it.first == action.alternativeCostType }.second(
                    AlternativeBaseQuery(state, action, cardDef, action.alternativeCostType!!, calc, calc.faceCharacteristics(cardDef, castFace))
                )
            castFace != null && cardDef != null ->
                calc.calculateFaceCastCost(
                    state,
                    cardDef,
                    castFace,
                    action.playerId,
                    action.targets.map { it.toEntityId() },
                    fromZone = if (castingFromCommandZone) Zone.COMMAND else castSourceZone(state, action.cardId),
                    declaredCostSlot = action.declaredCostSlot,
                    announcedX = action.xValue,
                    spellId = action.cardId,
                )
            action.useAlternativeCost && cardDef != null ->
                alternativeBases.firstNotNullOfOrNull { (type, base) ->
                    if (action.altAllows(type)) base(AlternativeBaseQuery(state, action, cardDef, type, calc)) else null
                }
            cardDef != null -> {
                // CR 202.1b/118.6: a card printed with genuinely no mana cost (Ancestral Vision)
                // represents an unpayable cost and can't be cast this way — the bases above already
                // cover the alternative costs and free-cast permissions that CAN play it (Suspend
                // routes through a completely separate free-cast pipeline). `hasNoManaCost` (not
                // `manaCost` itself) is the DSL-authored signal — a printed {0} stays normally
                // castable, and test fixtures often build `ManaCost.ZERO` directly to mean "free".
                if (cardDef.hasNoManaCost) return null
                calc.calculateEffectiveCost(
                    state,
                    cardDef,
                    action.playerId,
                    action.targets.map { it.toEntityId() },
                    fromZone = if (castingFromCommandZone) Zone.COMMAND else castSourceZone(state, action.cardId),
                    // Price the branch the player actually announced — a "costs {2} less to cast if
                    // it's bargained" reduction is gated on the declaration (CR 702.166).
                    declaredCostSlot = action.declaredCostSlot,
                    baseCost = withAnnouncedX(cardDef.manaCost, action, cardDef),
                    spellId = action.cardId,
                    // CR 202.3e: the spell is on the stack as its cost is determined, so a filter on
                    // its mana value ("mana value 5 or greater", Spectacle Mage) counts the X.
                    announcedX = action.xValue,
                    // A cast its own cast-from-zone permission authorizes pays that permission's
                    // price change (Risen Executioner's "if you pay {1} more …"). A hand cast never
                    // finds one: no permission names the hand.
                    zonePermissionModification = if (castingFromCommandZone) null else
                        zoneResolver.findMayCastSelfFromZoneAbility(state, action.playerId, action.cardId, action)
                            ?.costModification,
                )
            }
            else -> cardComponent.manaCost
        }
    }

    /**
     * [cost] with the announced X folded in as generic mana. CR 601.2f locks the total cost with
     * X's value in place of the {X}, *then* applies reductions — so "costs {1} less for each …" on
     * an `{X}{U}` spell (Spectral Denial) keeps paying into the X once the printed generic is gone.
     * With the X materialized the cost has no {X} left, so [paymentXValue] charges no separate X.
     * Kept symbolic when "spend only <colour> mana on X" (Drain Life) needs the X apart from the
     * rest of the cost.
     */
    private fun withAnnouncedX(cost: ManaCost, action: CastSpell, cardDef: CardDefinition): ManaCost {
        val x = action.xValue ?: return cost
        if (!cost.hasX || cardDef.script.xManaRestriction.isNotEmpty()) return cost
        return cost.withXAs(x)
    }

    /**
     * The alternative cost this cast actually pays (CR 118.9), or null for a cast that doesn't use
     * one. An explicit [CastSpell.alternativeCostType] is that choice; an untyped
     * `useAlternativeCost` cast resolves to the first available base in [alternativeBases]' order —
     * the same base its price came from — so the spell still records which cost was paid. A free
     * cast pays no alternative cost (CR 118.9a: only one alternative cost applies), so it records none.
     */
    fun paidAlternativeCostType(state: GameState, action: CastSpell, cardDef: CardDefinition?): AlternativeCostType? {
        if (!action.useAlternativeCost) return null
        if (action.useWithoutPayingManaCost || zoneResolver.hasPlayWithoutPayingCost(state, action.playerId, action.cardId)) return null
        action.alternativeCostType?.let { return it }
        if (cardDef == null) return null
        return alternativeBases.firstOrNull { (type, base) -> base(AlternativeBaseQuery(state, action, cardDef, type, costCalculator)) != null }?.first
    }

    /**
     * Whether an alternative cost this cast names is one it can pay. A cast priced some other way (free, for a fixed
     * cost, as a face) never consults its base, but the spell would still record that cost as paid.
     */
    fun namesAvailableAlternative(state: GameState, action: CastSpell, cardDef: CardDefinition?): Boolean {
        val named = action.alternativeCostType?.takeIf { action.useAlternativeCost } ?: return true
        if (cardDef == null) return false
        return alternativeBases.first { it.first == named }.second(AlternativeBaseQuery(state, action, cardDef, named, costCalculator)) != null
    }

    private class AlternativeBaseQuery(
        val state: GameState,
        val action: CastSpell,
        val cardDef: CardDefinition,
        /** The alternative cost being priced, so a `castUsing` modifier lands on its cast only. */
        val type: AlternativeCostType,
        /** The pricing, for the either/or half the cast announced. */
        val calc: CostCalculator,
        /** The spell the cost modifiers judge: [cardDef], or the face of it being cast. */
        val spell: CardDefinition = cardDef,
    ) {
        val playerId: EntityId get() = action.playerId
        val cardId: EntityId get() = action.cardId
    }

    // Priced from the zone the card is cast from, like the plain cast, so zone-scoped modifiers
    // ("spells cast from graveyards cost {2} more") land on a flashback / mayhem / disturb cast too.
    private fun AlternativeBaseQuery.priced(base: ManaCost): ManaCost =
        calc.calculateEffectiveCost(
            state, spell, playerId, action.targets.map { it.toEntityId() },
            baseCost = base, declaredCostSlot = action.declaredCostSlot,
            fromZone = if (zoneResolver.hasCommanderCastPermission(state, playerId, cardId)) Zone.COMMAND
                else castSourceZone(state, cardId),
            announcedX = action.xValue,
            spellId = cardId,
            castUsing = type.castUsing,
            card = cardDef,
        )

    /**
     * The alternative costs that can replace a spell's mana cost (CR 118.9), in the order they are
     * tried. Each is consulted only when the cast permits its [AlternativeCostType]
     * ([CastSpell.altAllows]), so an explicit choice (e.g. evoke) isn't overridden by a
     * higher-priority cost that also happens to be legal (e.g. a granted warp); with no choice
     * recorded every gate is open and this is the priority order. Each base answers null when its
     * cost isn't available to this cast, and a cast with no available base is rejected — a specific
     * alternative cost whose own permission gate failed never falls back to an unrelated one.
     *
     * Every base runs through a cost-modifier pipeline, so battlefield cost
     * modifiers apply to it.
     */
    private val alternativeBases: List<Pair<AlternativeCostType, AlternativeBaseQuery.() -> ManaCost?>> = listOf(
        // Flashback — printed, granted per-entity by Archmage's Newt, or granted to the whole
        // graveyard by a battlefield static (Iroh, Grand Lotus).
        AlternativeCostType.FLASHBACK to {
            FlashbackGrants.effectiveFlashback(
                state, cardId, cardDef, playerId, cardRegistry, predicateEvaluator, action.flashbackAbility
            )
                ?.takeIf { zoneResolver.hasFlashbackPermission(state, playerId, cardId) }
                ?.let { priced(it.cost) }
        },
        // Beam me up — explicit choice only: its creature return is owed only on a cast that names
        // BEAM_ME_UP, so an untyped alternative cast must never be priced at the beam cost.
        AlternativeCostType.BEAM_ME_UP to {
            if (action.alternativeCostType == AlternativeCostType.BEAM_ME_UP) {
                BeamMeUp.selected(state, action, cardRegistry, predicateEvaluator)?.let { priced(it.cost) }
            } else null
        },
        // Harmonize — printed or granted at runtime (Songcrafter Mage). The per-creature power
        // reduction is applied afterward via alternativePayment.
        AlternativeCostType.HARMONIZE to {
            HarmonizeGrants.effectiveHarmonize(state, cardId, cardDef, action.harmonizeAbility)
                ?.takeIf { zoneResolver.hasHarmonizePermission(state, playerId, cardId) }
                ?.let { priced(it.cost) }
        },
        // Mayhem (CR 702.187) — cast from graveyard for its mayhem cost.
        AlternativeCostType.MAYHEM to {
            MayhemGrants.effectiveMayhem(state, cardId, cardDef, playerId, cardRegistry, predicateEvaluator)
                ?.takeIf { zoneResolver.hasMayhemPermission(state, playerId, cardId) }
                ?.let { priced(it.cost) }
        },
        // Escape (CR 702.138a) — cast from graveyard for its escape mana; the non-mana half is
        // owed as an additional cost (CastAdditionalCosts).
        AlternativeCostType.ESCAPE to {
            EscapeCasts.effectiveEscape(state, cardId, cardDef, playerId, cardRegistry, predicateEvaluator, action.escapeAbility)
                ?.takeIf { zoneResolver.hasEscapePermission(state, playerId, cardId) }
                ?.let { priced(it.cost) }
        },
        // Disturb (CR 702.146a) — printed on the front face, which is also the face the cost-modifier
        // pipeline is applied against (the spell's mana value comes from the front face, CR 712.8c).
        AlternativeCostType.DISTURB to {
            DisturbCasts.printedDisturb(cardDef)
                ?.takeIf { zoneResolver.disturbCastFace(state, playerId, cardId) != null }
                ?.let { priced(it.cost) }
        },
        // Modal DFC back face (CR 712.11b) — you pay that face's *own* printed mana cost, not an
        // alternative one; unlike disturb the base is the back face's cost, because CR 712.8f gives
        // a modal back face its own mana value. Only the back is evaluated (CR 712.11c), so it is
        // priced as a normal cast of the back, with every modifier judged against the back.
        AlternativeCostType.MODAL_BACK_FACE to {
            zoneResolver.modalBackCastFace(state, playerId, cardId)?.let { back ->
                calc.calculateEffectiveCost(
                    state, back, playerId, action.targets.map { it.toEntityId() },
                    declaredCostSlot = action.declaredCostSlot, card = cardDef, spellId = cardId,
                    announcedX = action.xValue,
                )
            }
        },
        // Warp (hand only — CR 702.185a). Re-casts from exile pay the regular mana cost. Printed warp
        // wins; a battlefield grant ([GrantWarpToCardsInHand]) supplies the cost otherwise.
        AlternativeCostType.WARP to {
            WarpGrants.effectiveWarp(state, cardId, cardDef, playerId, cardRegistry, predicateEvaluator)
                ?.takeIf { zoneResolver.hasWarpPermission(state, playerId, cardId) }
                ?.let { priced(it.cost) }
        },
        // Sneak (CR 702.190 — the mana portion; the bounce is paid separately). Printed Sneak, or a
        // granted graveyard sneak (Ninja Teen: "creature cards in your graveyard have sneak {3}{B}").
        AlternativeCostType.SNEAK to {
            SneakWindow.effectiveSneakCost(state, cardDef, cardId, playerId, cardRegistry)?.let { priced(it) }
        },
        // Web-slinging (CR 702.188 — an alternative cost bundling a return-a-tapped-creature payment,
        // cast at the spell's normal timing).
        AlternativeCostType.WEB_SLINGING to {
            WebSlinging.effectiveWebSlinging(state, cardId, cardDef, playerId, cardRegistry, predicateEvaluator)
                ?.let { priced(it.cost) }
        },
        AlternativeCostType.BESTOW to {
            if (action.alternativeCostType == AlternativeCostType.BESTOW) {
                cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Bestow>().firstOrNull()?.let {
                    calc.calculateEffectiveCost(state, cardDef, playerId,
                        chosenTargets = action.targets.map { target -> target.toEntityId() },
                        fromZone = if (zoneResolver.hasCommanderCastPermission(state, playerId, cardId)) Zone.COMMAND else castSourceZone(state, cardId),
                        declaredCostSlot = action.declaredCostSlot,
                        baseCost = action.xValue?.let { x -> it.cost.withXAs(x) } ?: it.cost,
                        spellId = cardId,
                        announcedX = action.xValue)
                }
            } else null
        },
        // Mutate (CR 702.140a) — the mutate cost instead of the mana cost.
        AlternativeCostType.MUTATE to {
            com.wingedsheep.engine.mechanics.MutateCasts.mutateOf(cardDef)?.let { priced(it.cost) }
        },
        AlternativeCostType.EVOKE to {
            cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Evoke>().firstOrNull()?.let { priced(it.cost) }
        },
        // Emerge (CR 702.119a) — the emerge cost, then reduced by an amount of *generic* mana equal
        // to the sacrificed creature's mana value. The reduction lands after the cost-modifier
        // pipeline because it is a cost reduction (CR 601.2f applies increases before reductions),
        // and the creature is still on the battlefield here: it is sacrificed only as the total cost
        // is paid (CR 601.2h), which execute() does after mana payment.
        AlternativeCostType.EMERGE to {
            EmergeCasts.effectiveEmerge(state, cardId, cardDef, playerId, cardRegistry, predicateEvaluator)?.let {
                EmergeCasts.reduceForSacrifice(
                    priced(it.cost), state, action.additionalCostPayment?.sacrificedPermanents?.firstOrNull(),
                    offering = it.offeringType != null
                )
            }
        },
        // Dash (CR 702.109 — hand only, printed only for now).
        AlternativeCostType.DASH to {
            cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Dash>().firstOrNull()
                ?.takeIf { zoneResolver.hasDashPermission(state, playerId, cardId) }
                ?.let { priced(it.cost) }
        },
        // Surge (CR 702.117a — hand, once you or a teammate has cast another spell this turn).
        AlternativeCostType.SURGE to {
            cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Surge>().firstOrNull()
                ?.takeIf { zoneResolver.hasSurgePermission(state, playerId, cardId) }
                ?.let { priced(it.cost) }
        },
        // Prowl (CR 702.76a — hand, once a source you controlled that shared a creature type with
        // the spell dealt combat damage to a player this turn).
        AlternativeCostType.PROWL to {
            cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Prowl>().firstOrNull()
                ?.takeIf { zoneResolver.hasProwlPermission(state, playerId, cardId) }
                ?.let { priced(it.cost) }
        },
        // Blitz (CR 702.152a — hand, or a graveyard cast permission restricted to blitz). The bundled
        // non-mana half (Tenacious Underdog's "Pay 2 life") is paid with the additional costs.
        AlternativeCostType.BLITZ to {
            com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver(cardRegistry).blitz(state, playerId, cardDef, cardId, action.alternativeCostSource)
                ?.takeIf { zoneResolver.hasBlitzPermission(state, playerId, cardId) }
                ?.let { priced(it.cost) }
        },
        AlternativeCostType.IMPENDING to {
            cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Impending>().firstOrNull()?.let { priced(it.cost) }
        },
        // Cleave (CR 702.148 — an alternative cost; the brackets-removed text variant is chosen
        // structurally at resolution, not here).
        AlternativeCostType.CLEAVE to {
            cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Cleave>().firstOrNull()?.let { priced(it.cost) }
        },
        // Overload (CR 702.96 — an alternative cost; the "each" variant is swapped in at resolution).
        AlternativeCostType.OVERLOAD to {
            cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Overload>().firstOrNull()?.let { priced(it.cost) }
        },
        // Awaken (CR 702.113a — an alternative cost; the awaken spell ability is appended at cast
        // and resolution, not here).
        AlternativeCostType.AWAKEN to {
            cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Awaken>().firstOrNull()?.let { priced(it.cost) }
        },
        // Miracle (CR 702.94a — printed or granted in hand). Only an explicit MIRACLE cast prices it,
        // and only the miracle trigger's resolution makes one: CastValidator refuses a player's.
        AlternativeCostType.MIRACLE to {
            if (action.alternativeCostType == AlternativeCostType.MIRACLE) {
                MiracleGrants.effectiveMiracle(state, cardId, cardDef, playerId, cardRegistry, predicateEvaluator)
                    ?.let { priced(it.cost) }
            } else null
        },
        // A card's own alternative cost (e.g., Zahid's {3}{U} + tap an artifact).
        // A card's own priced cast-from-zone permission ("You may cast this card from your
        // graveyard by paying {2}{W} rather than paying its mana cost", Raffine's Guidance).
        AlternativeCostType.SELF_ZONE to {
            zoneResolver.findMayCastSelfFromZoneAbility(state, playerId, cardId, action)
                ?.alternativeManaCost
                ?.let { priced(it) }
        },
        AlternativeCostType.SELF_ALTERNATIVE to {
            cardDef.script.selfAlternativeCost?.let { priced(it.manaCost) }
        },
        // A battlefield-granted alternative cost (e.g., Jodah's {W}{U}{B}{R}{G}). Only the mana half
        // is priced here; the grant's non-mana half (Conspiracy Unraveler's "collect evidence 10") is
        // paid with the other additional costs.
        AlternativeCostType.GRANTED to {
            calc.chosenAlternativeCastingCost(state, action, spell)?.let { priced(it.manaCost) }
        },
    )

    // ---------------------------------------------------------------------------------------------
    // Waterbend and harmonize
    // ---------------------------------------------------------------------------------------------

    /**
     * The waterbend amount this cast adds to its mana cost (Avatar: The Last Airbender), or 0 when
     * the spell has no waterbend additional cost, or its *optional* cost was declined. For
     * "waterbend {X}" the amount is the cast-time X ([CastSpell.xValue]).
     */
    fun spellWaterbendAmount(cardDef: CardDefinition, action: CastSpell): Int {
        val wb = cardDef.script.spellWaterbend ?: return 0
        val paid = !wb.optional || action.wasWaterbendPaid
        if (!paid) return 0
        return if (wb.isX) (action.xValue ?: 0) else wb.amount
    }

    /**
     * The generic amount of a waterbend-flagged *fixed alternative* cost this cast can pay by
     * tapping artifacts/creatures, or 0 when the cast has no such cost. Hama, the Bloodbender exiles
     * a card and grants a `PlayWithFixedAlternativeManaCostComponent(waterbend = true)` whose whole
     * fixed cost is `{mana value}` generic and entirely waterbend-reducible (CR 701.67). Unlike a
     * spell-level `waterbend {N}` additional cost — which is capped so taps never eat the printed
     * generic — the fixed alternative cost *replaces* the printed cost, so the cap is the whole cost.
     */
    fun fixedAltWaterbendAmount(state: GameState, action: CastSpell, playForFree: Boolean): Int {
        if (playForFree) return 0
        val comp = state.getEntity(action.cardId)
            ?.get<PlayWithFixedAlternativeManaCostComponent>()
            ?.takeIf { it.controllerId == action.playerId && it.waterbend }
            ?: return 0
        return comp.fixedCost.genericAmount
    }

    /**
     * The X still owed as mana once the tap/exile payments have paid their share of it.
     *
     * CR 601.2f: the total cost includes the announced X as generic mana, so a payment that pays
     * generic mana — a convoke tap for {1} (CR 702.51a), a delved card, harmonize's power — pays
     * the X-derived generic as well as the printed generic. The payer charges X separately from
     * [totalCost]'s symbols, and `ManaCost.reduceGeneric` only eats the generic symbols, so the
     * reduction left over after the printed generic comes off the X mana here.
     *
     * With several {X} symbols (no current convoke/delve/harmonize card) the per-symbol X rounds
     * *up*, so payment never charges less than the total cost; the rounding can only strand a tap.
     */
    private fun alternativePaymentXValue(
        state: GameState,
        action: CastSpell,
        cardDef: CardDefinition?,
        totalCost: ManaCost,
    ): Int {
        val xValue = action.xValue ?: 0
        if (xValue <= 0 || cardDef == null) return xValue
        val payment = action.alternativePayment ?: return xValue
        val reduction = alternativePaymentHandler.genericReductionForSpell(
            state, payment, action.playerId, cardDef, action.cardId,
            // Harmonize (printed or granted — the handler checks both) also needs the cast's
            // graveyard permission.
            harmonizeAllowed = payment.harmonizeCreature != null &&
                zoneResolver.hasHarmonizePermission(state, action.playerId, action.cardId),
            // Improvise taps pay the announced X too, unless a waterbend cost claims them.
            improviseAllowed = spellWaterbendAmount(cardDef, action) == 0,
        )
        val leftover = (reduction - totalCost.genericAmount).coerceAtLeast(0)
        if (leftover == 0) return xValue
        val xCount = totalCost.xCount.coerceAtLeast(1)
        val xMana = (xValue * xCount - leftover).coerceAtLeast(0)
        return (xMana + xCount - 1) / xCount
    }

    /**
     * The zone the card is being cast from, used to apply cast-from-zone cost modifiers (e.g. Aven
     * Interrupter's "spells your opponents cast from graveyards or exile cost {2} more"). A spell
     * card still occupies its source zone when the cost is computed (it hasn't moved to the stack
     * yet); null once it has. Commander casts are handled separately via `Zone.COMMAND`.
     */
    fun castSourceZone(state: GameState, cardId: EntityId): Zone? {
        for (ownerId in state.turnOrder) {
            for (zone in listOf(Zone.HAND, Zone.GRAVEYARD, Zone.EXILE, Zone.LIBRARY, Zone.SIDEBOARD)) {
                if (cardId in state.getZone(ZoneKey(ownerId, zone))) return zone
            }
        }
        return null
    }

    private companion object {
        /** The alternative costs a split half can be cast for besides escape, which prices its face itself. */
        val FACE_ALTERNATIVES = setOf(
            AlternativeCostType.GRANTED,
            AlternativeCostType.FLASHBACK, AlternativeCostType.BEAM_ME_UP, AlternativeCostType.HARMONIZE, AlternativeCostType.MAYHEM,
        )
        val GRAVEYARD_ROUTES = setOf(
            AlternativeCostType.BEAM_ME_UP, AlternativeCostType.FLASHBACK, AlternativeCostType.HARMONIZE, AlternativeCostType.MAYHEM,
            AlternativeCostType.ESCAPE, AlternativeCostType.DISTURB,
        )
    }
}
