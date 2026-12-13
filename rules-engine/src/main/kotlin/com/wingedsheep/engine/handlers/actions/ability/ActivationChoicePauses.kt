package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.FACE_DOWN_DISPLAY_NAME
import com.wingedsheep.engine.mechanics.targeting.ControllingOpponentTargets
import com.wingedsheep.engine.mechanics.targeting.withTargetConstraints

import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ActivateAbilityChooseManaXContinuation
import com.wingedsheep.engine.core.ActivateAbilityChooseXContinuation
import com.wingedsheep.engine.core.ActivateAbilityControllerTargetContinuation
import com.wingedsheep.engine.core.ActivateAbilityDiscardXContinuation
import com.wingedsheep.engine.core.ActivateAbilityExileFromGraveyardContinuation
import com.wingedsheep.engine.core.ActivateAbilityExileXFromGraveyardContinuation
import com.wingedsheep.engine.core.ActivateAbilityOpponentChooserContinuation
import com.wingedsheep.engine.core.ActivateAbilityOpponentTargetContinuation
import com.wingedsheep.engine.core.ActivateAbilitySacrificeContinuation
import com.wingedsheep.engine.core.ActivateAbilityVariablePermanentsContinuation
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TargetRequirementInfo
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.CostHandler
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.mechanics.cost.ExiledCardManaCostPricing
import com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment
import com.wingedsheep.engine.mechanics.cost.SacrificeCostAssignment
import com.wingedsheep.engine.mechanics.cost.VariablePermanentsCost
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.buildAbilityPaymentContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.util.quantify

/**
 * The announcement-time choices an activation may have to stop and ask for before any cost is paid
 * (CR 601.2b–c via CR 602.2b): an opponent's choice of target, X, which objects pay a cost that
 * names a choice, and a target whose legality depends on that choice.
 *
 * The legal-actions submission path sends a bare [ActivateAbility] and relies on the engine to ask;
 * the engine-direct path pre-fills the answers on the action and skips every pause. Each pause's
 * continuation re-enters `ActivateAbilityHandler.execute` with the answer merged into the action.
 */
internal class ActivationChoicePauses(
    private val costHandler: CostHandler,
    private val manaSolver: ManaSolver,
    private val targetFinder: TargetFinder,
    private val castPermissionUtils: com.wingedsheep.engine.legalactions.utils.CastPermissionUtils,
    private val amountEvaluator: com.wingedsheep.engine.handlers.DynamicAmountEvaluator,
) {

    /**
     * The first choice [activation] still needs, as a paused [ExecutionResult] — or an error when a
     * choice can't legally be made — or `null` when every choice is already answered and the
     * activation can go on to payment. Checked in activation-procedure order.
     */
    fun firstPendingChoice(state: GameState, activation: Activation): ExecutionResult? =
        opponentChosenTargets(state, activation)
            ?: tapXPermanentsChoice(state, activation)
            ?: manaXChoice(state, activation)
            ?: exileXFromGraveyardChoice(state, activation)
            ?: discardXChoice(state, activation)
            ?: chosenCardExileChoice(state, activation)
            ?: jointSacrificeChoice(state, activation)
            ?: sacrificeChoice(state, activation)
            ?: putOnLibraryChoice(state, activation)
            ?: revealChoice(state, activation)
            ?: millOrderChoice(state, activation)
            ?: variablePermanentsChoice(state, activation)
            ?: variablePermanentsTargetChoice(state, activation)

    // -------------------------------------------------------------------
    // "… of an opponent's choice" target selection (Cuombajj Witches).
    //
    // CR 601.2c (choose targets) precedes 601.2g–h (pay costs), so this runs before any cost
    // work. The controller's own targets already ride on `action.targets`; any opponent-chosen
    // requirement is selected here by routing a ChooseTargetsDecision to an opponent. The
    // resumer merges that pick into `action.targets` and re-enters with
    // `opponentTargetsChosen = true`, so this block is skipped on the second pass.
    // -------------------------------------------------------------------
    private fun opponentChosenTargets(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        if (action.opponentTargetsChosen) return null
        val fullTargetReqs = activation.targetRequirements
        val opponentReqs = fullTargetReqs.filter(ControllingOpponentTargets::isOpponentChosen)
        if (opponentReqs.isEmpty()) return null
        return pauseForOpponentChosenTargets(
            state, action, activation.sourceName, fullTargetReqs, opponentReqs
        )
    }

    // -------------------------------------------------------------------
    // TapXPermanents two-step UI flow (legal-actions submission path).
    //
    // When the legal-actions list surfaces an X-variable tap cost (Secluded
    // Starforge: "Tap X untapped artifacts you control"), the frontend
    // submits the bare `ActivateAbility` (xValue/costPayment empty) and
    // expects the engine to pause for two follow-up decisions: pick X,
    // then pick the X permanents to tap. Without this branch the engine
    // silently treats X=0, pays no cost, and resolves a no-op activation
    // — see SecludedStarforgeTest's "UI flow: choosing X=3 …" case.
    //
    // The engine-direct path (pre-filling xValue and tappedPermanents on
    // the action — used by the prior passing test and most server-side
    // composite flows) is untouched: both `xValue != null` and a non-empty
    // `tappedPermanents` skip past this fast-path.
    // -------------------------------------------------------------------
    private fun tapXPermanentsChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val sourceName = activation.sourceName
        val tapXCost = activation.effectiveCost.extractTapXPermanentsCost()
        val alreadyTapping = (action.costPayment?.tappedPermanents?.isNotEmpty() == true)
        if (tapXCost == null || action.xValue != null || alreadyTapping) return null
        val excluded = activation.effectiveCost.tapXExcludedSource(action.sourceId)
        val tapTargets = costHandler.findUntappedMatchingPermanentsUnified(state, action.playerId, tapXCost.filter, action.sourceId)
            .filter { it != excluded }
        val maxX = tapTargets.size
        val continuation = ActivateAbilityChooseXContinuation(
            action = action,
            tapTargets = tapTargets
        )
        return state.suspendForDecision(
            question = { decisionId ->
                ChooseNumberDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = "Choose X for ${sourceName} (0-$maxX)",
                    context = castingContext(action, sourceName),
                    minValue = 0,
                    maxValue = maxX
                )
            },
            answer = continuation
        )
    }

    // -------------------------------------------------------------------
    // {X} *mana* cost pause (legal-actions submission path).
    //
    // When the cost contains `{X}` mana (Wizard's Rockets: "{X}, {T}, Sacrifice this artifact:
    // Add X mana...") the frontend submits the bare `ActivateAbility` with no xValue, expecting
    // the engine to ask which X to pay. Without this the handler defaults X to 0
    // (`action.xValue ?: 0`), pays nothing, and the ability produces no mana — the player never
    // gets to choose X. The engine-direct path (xValue pre-filled) skips this.
    // -------------------------------------------------------------------
    private fun manaXChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val sourceName = activation.sourceName
        val effectiveCost = activation.effectiveCost
        val tapXCost = effectiveCost.extractTapXPermanentsCost()
        val manaXCost = effectiveCost.extractManaCost()
        val counterMaxX = PlayerCounterPayment.abilityMaxX(state, action.playerId, effectiveCost)
        val loyaltyX = effectiveCost.extractLoyaltyCost() == AbilityCost.LoyaltyX
        if (!((manaXCost?.hasX == true || loyaltyX || counterMaxX != null) && action.xValue == null && tapXCost == null)) {
            return null
        }
        // The non-X portion ({X} alone is 0; {1}{X} is 1).
        val fixedMana = manaXCost?.let { manaSolver.leastManaOwed(state, action.playerId, it) } ?: 0
        val manaMaxX = if (manaXCost?.hasX == true) {
            (manaSolver.getAvailableManaCount(state, action.playerId, spellContext = buildAbilityPaymentContext(
                activation.cardComponent, state.projectedState, action.sourceId, activation.ability)
            ) - fixedMana).coerceAtLeast(0) /
                manaXCost.xCount.coerceAtLeast(1)
        } else null
        val loyaltyMaxX = if (loyaltyX) {
            castPermissionUtils.maxLoyaltyX(state, action.sourceId, action.playerId)
        } else null
        val maxX = listOfNotNull(manaMaxX, loyaltyMaxX, counterMaxX).minOrNull() ?: 0
        // "X can't be 0" abilities (Gogo, Master of Mimicry) set a minimum; clamp it to what the
        // player can actually pay so the decision bounds stay valid.
        val minX = activation.ability.minimumXValue.coerceAtMost(maxX)
        val continuation = ActivateAbilityChooseManaXContinuation(
            action = action
        )
        return state.suspendForDecision(
            question = { decisionId ->
                ChooseNumberDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = "Choose X for ${sourceName} ($minX-$maxX)",
                    context = castingContext(action, sourceName),
                    minValue = minX,
                    maxValue = maxX
                )
            },
            answer = continuation
        )
    }

    // -------------------------------------------------------------------
    // ExileXFromGraveyard pause (legal-actions submission path).
    //
    // "Exile X cards from your graveyard" needs exactly one decision, because X *is* the size
    // of the graveyard selection: pick the cards, and X is how many you picked. So there is no
    // number picker — the engine pauses for the cards and derives X from the count.
    //
    // Winter, Cursed Rider ("{2}{U}{B}, {T}, Exile X artifact cards from your graveyard: Each
    // other nonartifact creature gets -X/-X") has no `{X}` mana at all, so without this block
    // the handler falls through to `action.xValue ?: 0` — paying nothing and resolving a no-op.
    // Necropolis Fiend ("{X}, {T}, Exile X cards from your graveyard") pays X in mana too, so
    // the mana-X pause above has already bound `xValue`; here the selection is then pinned to
    // exactly that many rather than being free.
    //
    // Skipped when `exiledCards` is pre-filled (engine-direct path / resumed replay) or when
    // there is no real choice — X == candidates, which CostHandler pays without a prompt.
    // -------------------------------------------------------------------
    private fun exileXFromGraveyardChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val sourceName = activation.sourceName
        val tapXCost = activation.effectiveCost.extractTapXPermanentsCost()
        // Settled already when cards are pre-filled (engine-direct path, or the resume after this
        // very pause) or when X is a bound zero — a zero selection is a legal answer, and
        // re-pausing on it would spin forever.
        val exileXCost = activation.effectiveCost.extractExileXFromGraveyardCost()
        val exileXSettled = (action.costPayment?.exiledCards?.isNotEmpty() == true) || action.xValue == 0
        if (exileXCost == null || exileXSettled || tapXCost != null) return null
        val exileXCandidates = costHandler.findMatchingCardsUnified(
            state,
            state.getZone(ZoneKey(action.playerId, Zone.GRAVEYARD)),
            exileXCost.filter,
            action.playerId,
            sourceId = action.sourceId
        )
        // A mana `{X}` already fixed the count; otherwise the player is free to exile any
        // number of matching cards and that count becomes X — at least the ability's minimum X
        // ("Exile one or more creature cards", Corpseweft: `minimumXValue = 1`), else none is fine.
        val fixedCount = action.xValue
        val minimumX = activation.ability.minimumXValue
        val minSelections = fixedCount ?: minimumX
        val maxSelections = fixedCount ?: exileXCandidates.size
        // Not a real choice, so no prompt: either the graveyard has nothing matching (X = 0,
        // legal unless the ability has a minimum — ActivationValidator rejects that) or a
        // mana-fixed X consumes every candidate, which CostHandler pays as-is. A free X with a
        // minimum still pauses when the candidates exactly meet it: X is bound by the selection.
        val isRealChoice = if (fixedCount != null) exileXCandidates.size > fixedCount
        else exileXCandidates.isNotEmpty()
        if (!isRealChoice) return null
        val prompt = if (fixedCount != null) {
            "Select $fixedCount card${if (fixedCount > 1) "s" else ""} to exile from " +
                "graveyard for ${sourceName}"
        } else if (minimumX > 0) {
            "Select $minimumX or more cards to exile from graveyard for ${sourceName} " +
                "(X is the number you choose)"
        } else {
            "Select any number of cards to exile from graveyard for ${sourceName} " +
                "(X is the number you choose)"
        }
        val continuation = ActivateAbilityExileXFromGraveyardContinuation(
            action = action,
            exileCandidates = exileXCandidates,
            fixedCount = fixedCount
        )
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, sourceName),
                    options = exileXCandidates,
                    minSelections = minSelections,
                    maxSelections = maxSelections
                )
            },
            answer = continuation
        )
    }

    // -------------------------------------------------------------------
    // DiscardX pause (legal-actions submission path) — the hand-side twin of the
    // ExileXFromGraveyard pause above. "Discard X cards" with no `{X}` mana (Gix, Yawgmoth
    // Praetor) is one decision: pick the cards, and X is how many were picked. A mana `{X}`
    // alongside it fixes the count instead. Skipped when the discards are pre-filled
    // (engine-direct path, or the resume after this pause), when X is a bound zero, or when there
    // is no real choice (X equals the candidates, which CostHandler pays as-is).
    //
    // "No real choice" is judged by the hand's size, never by which of its cards match a filter
    // ("discard X creature cards"): a skip there would tell the opponent the hand held no other
    // eligible card (#3340). With a filtered pool that leaves no choice, the question is still
    // asked, offering exactly the eligible cards.
    // -------------------------------------------------------------------
    private fun discardXChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val sourceName = activation.sourceName
        val discardXCost = activation.effectiveCost.extractDiscardXCost() ?: return null
        if (discardXCost.count != null) return measuredDiscardChoice(state, activation, discardXCost)
        val settled = (action.costPayment?.discardedCards?.isNotEmpty() == true) || action.xValue == 0
        if (settled) return null
        val candidates = costHandler.discardXCandidates(state, action.playerId, action.sourceId, discardXCost)
        val fixedCount = action.xValue
        val minSelections = fixedCount ?: 0
        val maxSelections = fixedCount ?: candidates.size
        if (candidates.size < minSelections) return null
        val hand = state.getZone(com.wingedsheep.engine.state.ZoneKey(action.playerId, Zone.HAND))
        if (hand.count { it != action.sourceId } <= minSelections) return null
        val prompt = if (fixedCount != null) {
            "Select $fixedCount card${if (fixedCount > 1) "s" else ""} to discard for $sourceName"
        } else {
            "Select any number of cards to discard for $sourceName (X is the number you choose)"
        }
        val continuation = ActivateAbilityDiscardXContinuation(
            action = action,
            discardCandidates = candidates,
            fixedCount = fixedCount
        )
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, sourceName),
                    options = candidates,
                    minSelections = minSelections,
                    maxSelections = maxSelections
                )
            },
            answer = continuation
        )
    }

    // -------------------------------------------------------------------
    // Measured DiscardX pause — "Discard a card with mana value X" (Kozilek, the Great
    // Distortion; Knollspine Invocation with `{X}` mana). The pick is always asked for, even with
    // one eligible card, since skipping it would reveal the rest of the hand doesn't fit. Without
    // `{X}` mana the pick announces X, so only cards that leave every mandatory target a legal
    // choice are offered and the targets are asked for next; with `{X}` mana only cards of exactly
    // that mana value are offered.
    // -------------------------------------------------------------------
    private fun measuredDiscardChoice(
        state: GameState,
        activation: Activation,
        cost: AbilityCost.DiscardX,
    ): ExecutionResult? {
        val action = activation.action
        if (action.costPayment?.discardedCards?.isNotEmpty() == true) return null
        val count = cost.count ?: return null
        val fixedX = action.xValue
        val candidates = com.wingedsheep.engine.mechanics.cost.CostDefinedX.viableDiscards(
            state, cost, costHandler.discardXCandidates(state, action.playerId, action.sourceId, cost),
            fixedX, activation.targetRequirements, action.playerId, action.sourceId, targetFinder
        )
        if (candidates.size < count) {
            return ExecutionResult.error(
                state,
                if (fixedX != null) "No card with mana value $fixedX in hand to discard for ${activation.sourceName}"
                else "No card to discard leaves a legal target for ${activation.sourceName}"
            )
        }
        val noun = if (count == 1) "a card" else "$count cards"
        val prompt = if (fixedX != null) "Discard $noun with mana value $fixedX for ${activation.sourceName}"
            else "Discard $noun for ${activation.sourceName} (X is its mana value)"
        val continuation = ActivateAbilityDiscardXContinuation(
            action = action,
            discardCandidates = candidates,
            fixedCount = count,
            xMeasure = cost.xMeasure,
        )
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, activation.sourceName),
                    options = candidates,
                    minSelections = count,
                    maxSelections = count
                )
            },
            answer = continuation
        )
    }

    // -------------------------------------------------------------------
    // Chosen-card exile cost pause (graveyard or hand; legal-actions submission path).
    // Also asks for a hand exile cost ("Exile a card from your hand"), same shape.
    //
    // When the cost is `ExileFromGraveyard(count, filter)` (Rust Harvester:
    // "{2}, {T}, Exile an artifact card from your graveyard: ...") and the
    // player has more matching graveyard cards than the count, this is a
    // real choice — the engine must pause and ask which card(s) to exile,
    // not silently take the first N (CostHandler.exileCardsFromGraveyard
    // used to auto-pick when `exileChoices` was empty, dropping the
    // player's choice on the floor).
    //
    // Skipped when `exiledCards` is already pre-filled (engine-direct path
    // and resumed-replay case) or when candidates <= count (no real
    // choice).
    // -------------------------------------------------------------------
    private fun chosenCardExileChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val sourceName = activation.sourceName
        val exileCost = activation.effectiveCost.extractChosenCardExileCost()
        val alreadyExiling = (action.costPayment?.exiledCards?.isNotEmpty() == true)
        if (exileCost == null || alreadyExiling) return null
        // The pool follows the atom's own flags, not "the activator's graveyard": Night Soil
        // exiles "two creature cards from a single graveyard", so every player's graveyard is
        // in the pool, and a graveyard holding fewer than `count` matches is dropped because
        // it can't legally supply the whole payment on its own.
        val exileCandidatesByOwner = costHandler
            .exileCandidatesByOwner(state, exileCost, action.playerId, action.sourceId)
            .values
        val matchingCandidates =
            if (exileCost.singleZone) {
                exileCandidatesByOwner.filter { it.size >= exileCost.count }.flatten()
            } else {
                exileCandidatesByOwner.flatten()
            }
        // "… and pay its mana cost": the card picked sets the price, so only the cards the payer
        // can afford are offered, and the pick is asked even when one card qualifies — the
        // activation can't be priced until it is made.
        val pricedByCard = ExiledCardManaCostPricing.pricesByExiledCard(activation.effectiveCost)
        val exileCandidates = if (!pricedByCard) matchingCandidates else ExiledCardManaCostPricing.affordable(
            state, action.playerId, activation.effectiveCost, matchingCandidates, manaSolver,
            excludeSources = if (activation.effectiveCost.hasTapCost()) setOf(action.sourceId) else emptySet(),
            spellContext = buildAbilityPaymentContext(
                activation.cardComponent, state.projectedState, action.sourceId, activation.ability
            ),
        )
        if (pricedByCard && exileCandidates.size < exileCost.count) {
            return ExecutionResult.error(state, "No card to exile whose mana cost you can pay")
        }
        if (!pricedByCard && exileCandidates.size <= exileCost.count) return null
        val plural = if (exileCost.count > 1) "s" else ""
        val prompt = if (exileCost.zone == Zone.STACK) {
            "Select ${exileCost.count} spell$plural you control to exile for ${sourceName}"
        } else if (exileCost.exiles) {
            val zoneLabel = if (exileCost.zone == Zone.HAND) "your hand" else "graveyard"
            "Select ${exileCost.count} card$plural to exile from $zoneLabel for ${sourceName}"
        } else {
            "Select ${exileCost.count} card$plural to put from ${exileCost.zone.name.lowercase()} into " +
                "${if (exileCost.count > 1) "their owners'" else "its owner's"} " +
                "${exileCost.destination.name.lowercase()} for ${sourceName}"
        }
        val continuation = ActivateAbilityExileFromGraveyardContinuation(
            action = action,
            exileCandidates = exileCandidates,
            exileCount = exileCost.count
        )
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, sourceName),
                    options = exileCandidates,
                    minSelections = exileCost.count,
                    maxSelections = exileCost.count
                )
            },
            answer = continuation
        )
    }

    // -------------------------------------------------------------------
    // Sacrifice cost-choice pause (legal-actions submission path).
    //
    // When the cost is `Sacrifice(filter, count, excludeSelf)` (Sage of
    // Lat-Nam: "{T}, Sacrifice an artifact: Draw a card", Atog, Ashnod's
    // Altar, …) and the player controls more matching permanents than the
    // count, this is a real choice — the engine must pause and ask which
    // permanent(s) to sacrifice, not fail with "Not enough sacrifice
    // targets chosen" (an AI submitting a bare ActivateAbility with no
    // sacrifice chosen would otherwise spin forever).
    //
    // Skipped when `sacrificedPermanents` is already pre-filled
    // (engine-direct path and resumed-replay case) or when candidates <=
    // count (no real choice — Part 2 / CostHandler auto-picks). Mirrors the
    // ExileFromGraveyard pause block above.
    // -------------------------------------------------------------------
    private fun sacrificeChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val sourceName = activation.sourceName
        // Several sacrifice atoms in one cost are asked atom by atom by [jointSacrificeChoice].
        if (SacrificeCostAssignment.isJoint(activation.effectiveCost)) return null
        val sacrificeCost = activation.effectiveCost.extractSacrificeCost()
        val alreadySacrificing = (action.costPayment?.sacrificedPermanents?.isNotEmpty() == true)
        if (sacrificeCost == null || alreadySacrificing) return null
        val sacrificeCandidates = costHandler
            .findMatchingCardsUnified(
                state, state.controlledBattlefield(action.playerId), sacrificeCost.filter, action.playerId,
                // Source-relative filters ("an Equipment attached to this creature") need the
                // ability's own source to resolve; without it they match nothing.
                sourceId = action.sourceId,
            )
            .let { if (sacrificeCost.excludeSelf) it.filter { id -> id != action.sourceId } else it }
            .let { com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.sacrificeableForCost(state, it) }
        // Normally we only pause when there's a real choice (candidates > count); the forced
        // case auto-picks. But "with different names" is always a real choice — the player must
        // pick a distinctly-named set even when candidates == count — so always pause for it.
        if (!(sacrificeCandidates.size > sacrificeCost.count || sacrificeCost.distinctNames)) return null
        val prompt = "Select ${sacrificeCost.count} permanent${if (sacrificeCost.count > 1) "s" else ""} to sacrifice for ${sourceName}"
        val continuation = ActivateAbilitySacrificeContinuation(
            action = action,
            sacrificeCandidates = sacrificeCandidates,
            sacrificeCount = sacrificeCost.count,
            distinctNames = sacrificeCost.distinctNames
        )
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, sourceName),
                    options = sacrificeCandidates,
                    minSelections = sacrificeCost.count,
                    maxSelections = sacrificeCost.count
                )
            },
            answer = continuation
        )
    }

    // -------------------------------------------------------------------
    // Joint sacrifice cost (several `Sacrifice` atoms in one composite — Jarad, Golgari Lich Lord's
    // "Sacrifice a Swamp and a Forest"). Each atom is asked for in cost order, one decision per
    // permanent, and its picks are appended to `costPayment.sacrificedPermanents` as that atom's segment
    // ([SacrificeCostAssignment]). Only permanents that leave the later atoms payable are offered,
    // so the lone Forest-that-is-also-a-Swamp can't be spent on the Swamp slot. Forced atoms were
    // already filled by [withForcedSacrifices]; this pauses only on a real choice.
    // -------------------------------------------------------------------
    private fun jointSacrificeChoice(state: GameState, activation: Activation): ExecutionResult? {
        val atoms = SacrificeCostAssignment.atoms(activation.effectiveCost)
        if (atoms.size < 2) return null
        val action = activation.action
        val chosen = action.costPayment?.sacrificedPermanents ?: emptyList()
        var end = 0
        val index = atoms.indexOfFirst { atom -> end += atom.count; chosen.size < end }
        if (index < 0) return null
        val atom = atoms[index]
        val remaining = end - chosen.size
        val groups = costHandler.sacrificeAtomGroups(state, activation.effectiveCost, action.playerId, action.sourceId)
        // "With different names": a name this atom's segment already holds can't be picked again.
        val segmentNames = if (atom.distinctNames) {
            chosen.drop(end - atom.count).mapNotNull { state.getEntity(it)?.get<CardComponent>()?.name }.toSet()
        } else emptySet()
        val candidates = SacrificeCostAssignment.feasibleCandidates(groups, index, chosen.toSet(), remaining)
            .filter { segmentNames.isEmpty() || state.getEntity(it)?.get<CardComponent>()?.name !in segmentNames }
        if (candidates.isEmpty()) {
            return ExecutionResult.error(state, "Not enough permanents to ${atom.description}")
        }
        // One permanent per decision, even for an atom of count 2+: feasibility is checked per
        // candidate, so a whole set picked at once could be jointly unpayable though each pick looks
        // legal. Asking slot by slot re-checks after every pick (the resumer appends, re-entry
        // recomputes), so every offered permanent always leaves the rest of the cost payable.
        val left = if (remaining > 1) " ($remaining left)" else ""
        val prompt = "Choose ${quantify(1, atom.filter.description)} to sacrifice for ${activation.sourceName}$left"
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, activation.sourceName),
                    options = candidates,
                    minSelections = 1,
                    maxSelections = 1
                )
            },
            answer = ActivateAbilitySacrificeContinuation(
                action = action,
                sacrificeCandidates = candidates,
                sacrificeCount = 1,
                distinctNames = atom.distinctNames
            )
        )
    }

    /**
     * [activation] with the forced picks of a joint sacrifice cost filled in, in cost order: an atom
     * whose payable candidates (given the atoms after it) number exactly what it needs takes them
     * without asking. Stops at the first atom that is a real choice — [jointSacrificeChoice] asks
     * it, and the re-entry after the answer fills whatever became forced. A cost with fewer than two
     * sacrifice atoms is returned unchanged; its forced pick is made by `CostHandler` as before.
     */
    fun withForcedSacrifices(state: GameState, activation: Activation): Activation {
        val atoms = SacrificeCostAssignment.atoms(activation.effectiveCost)
        if (atoms.size < 2) return activation
        val action = activation.action
        val prior = action.costPayment?.sacrificedPermanents ?: emptyList()
        val chosen = prior.toMutableList()
        val groups = costHandler.sacrificeAtomGroups(state, activation.effectiveCost, action.playerId, action.sourceId)
        var end = 0
        for ((index, atom) in atoms.withIndex()) {
            end += atom.count
            if (chosen.size >= end) continue
            // "With different names" is always a real choice, like its single-atom form.
            if (atom.distinctNames) break
            val remaining = end - chosen.size
            val candidates = SacrificeCostAssignment.feasibleCandidates(groups, index, chosen.toSet(), remaining)
            if (candidates.size != remaining) break
            chosen += candidates
        }
        if (chosen.size == prior.size) return activation
        val payment = (action.costPayment ?: com.wingedsheep.sdk.scripting.AdditionalCostPayment())
            .copy(sacrificedPermanents = chosen)
        return activation.copy(action = action.copy(costPayment = payment))
    }

    // -------------------------------------------------------------------
    // Put-from-hand-on-library cost-choice pause (Leashling). Which card goes back is always the
    // player's choice — it decides their next draw — so pause whenever the choice isn't pre-filled
    // and there is more than one way to pay. An exactly-sized hand is forced and CostHandler pays it
    // without a prompt.
    // -------------------------------------------------------------------
    private fun putOnLibraryChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val putOnLibraryCost = activation.effectiveCost.extractPutOnLibraryCost() ?: return null
        if (!action.costPayment?.cardsPutOnLibrary.isNullOrEmpty()) return null
        val hand = state.getZone(com.wingedsheep.engine.state.ZoneKey(action.playerId, Zone.HAND))
        val candidates = costHandler.findMatchingCardsUnified(
            state,
            hand,
            putOnLibraryCost.filter,
            action.playerId
        )
        if (candidates.size < putOnLibraryCost.count) {
            return ExecutionResult.error(state, "Not enough cards in hand to pay ${putOnLibraryCost.description}")
        }
        // Forced only when the hand's size says so; a filter that leaves exactly enough matches is
        // still asked, so the skip doesn't reveal the rest of the hand (#3340).
        if (hand.size == putOnLibraryCost.count) return null
        val n = putOnLibraryCost.count
        val prompt = "Choose ${if (n == 1) "a card" else "$n cards"} to put on top of your library for ${activation.sourceName}"
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, activation.sourceName),
                    options = candidates,
                    minSelections = n,
                    maxSelections = n
                )
            },
            answer = com.wingedsheep.engine.core.ActivateAbilityPutOnLibraryContinuation(
                action = action,
                candidates = candidates,
                count = n
            )
        )
    }

    // -------------------------------------------------------------------
    // Reveal-from-hand cost-choice pause (Illuminated Folio). Which cards are revealed is the
    // player's choice — it decides what the opponents learn — so pause whenever the choice isn't
    // pre-filled and the hand isn't exactly the cost's size, as for the put-on-library pause. A
    // shared-color reveal sends its color groups, so the pick stays inside one color.
    // -------------------------------------------------------------------
    private fun revealChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val revealCost = activation.effectiveCost.extractRevealFromHandCost() ?: return null
        if (!action.costPayment?.revealedCards.isNullOrEmpty()) return null
        val hand = state.getZone(com.wingedsheep.engine.state.ZoneKey(action.playerId, Zone.HAND))
        val candidates = com.wingedsheep.engine.mechanics.cost.SharedColorRevealCost.eligible(
            state, revealCost,
            costHandler.findMatchingCardsUnified(state, hand, revealCost.filter, action.playerId)
        )
        if (candidates.size < revealCost.count) {
            return ExecutionResult.error(state, "Not enough cards in hand to pay ${revealCost.description}")
        }
        if (hand.size == revealCost.count) return null
        val n = revealCost.count
        val groups = com.wingedsheep.engine.mechanics.cost.SharedColorRevealCost.groups(state, revealCost, candidates)
        val shared = if (revealCost.sharedColor) " that share a color" else ""
        val prompt = "Choose ${if (n == 1) "a card" else "$n cards"}$shared to reveal for ${activation.sourceName}"
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, activation.sourceName),
                    options = candidates,
                    minSelections = n,
                    maxSelections = n,
                    selectionGroups = groups
                )
            },
            answer = com.wingedsheep.engine.core.ActivateAbilityRevealContinuation(
                action = action,
                candidates = candidates,
                count = n,
                selectionGroups = groups
            )
        )
    }

    // -------------------------------------------------------------------
    // Mill-cost replacement order (Millikin, Deranged Assistant). When two or more mill-amount
    // replacements apply to the payer and their order changes how many cards the cost mills (a
    // doubler next to a "+4"), the payer chooses it (CR 616.1) before anything is paid. Skipped when
    // the order can't matter or the action already carries a count (resumed replay).
    // -------------------------------------------------------------------
    private fun millOrderChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        if (action.costPayment?.millCount != null) return null
        val millCost = activation.effectiveCost.extractMillCost() ?: return null
        val outcomes = com.wingedsheep.engine.handlers.effects.library.KeywordActionAmountModifier
            .millOutcomes(state, action.playerId, millCost.count, costHandler.predicateEvaluator)
        if (outcomes.size <= 1) return null
        val action0 = com.wingedsheep.engine.handlers.effects.library.KeywordActionAmountModifier.Action.MILL
        return state.suspendForDecision(
            question = { decisionId ->
                ChooseOptionDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = com.wingedsheep.engine.handlers.effects.library.KeywordActionAmountModifier.prompt(action0),
                    context = castingContext(action, activation.sourceName),
                    options = com.wingedsheep.engine.handlers.effects.library.KeywordActionAmountModifier
                        .optionLabels(action0, outcomes),
                )
            },
            answer = com.wingedsheep.engine.core.ActivateAbilityMillOrderContinuation(
                action = action,
                counts = outcomes.map { it.count },
            )
        )
    }

    // -------------------------------------------------------------------
    // VariablePermanents cost-choice pause (legal-actions submission path).
    //
    // "Exile/sacrifice one or more [filter] you control" (Fabrication Foundry, Radiant Lotus).
    // The player picks which permanents to pay with — a variable-count choice (at least
    // minCount). The bare ActivateAbility arrives with no selection; pause and raise a
    // SelectCardsDecision over the eligible permanents. The resumer fills the selection and
    // re-enters, which computes X from it and — for an ability whose target wasn't gathered up
    // front — pauses again for that target (block below).
    //
    // Skipped when variableCostPermanents is already filled (engine-direct path / resumed replay).
    // -------------------------------------------------------------------
    private fun variablePermanentsChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val sourceName = activation.sourceName
        val variablePermanentsCost = activation.variablePermanentsCost
        if (variablePermanentsCost == null || activation.variableCostChosen) return null
        val verb = VariablePermanentsCost.verb(variablePermanentsCost.action)
        val candidates = costHandler
            .findMatchingCardsUnified(
                state, state.controlledBattlefield(action.playerId), variablePermanentsCost.filter, action.playerId,
                // Same source-relative resolution as the sacrifice pause above, so the choices
                // offered here are exactly the ones payment will accept.
                sourceId = action.sourceId,
            )
            .let { if (variablePermanentsCost.excludeSelf) it.filter { id -> id != action.sourceId } else it }
            .let {
                if (variablePermanentsCost.action == com.wingedsheep.sdk.scripting.costs.PermanentCostAction.SACRIFICE) {
                    com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality.sacrificeableForCost(state, it)
                } else it
            }
            // A single-permanent cost announces X by its pick: offer only picks that leave a target.
            .let {
                VariablePermanentsCost.viableSinglePicks(
                    state, variablePermanentsCost, it, activation.targetRequirements,
                    action.playerId, action.sourceId, targetFinder
                )
            }
        val minCount = variablePermanentsCost.minCount
        val maxCount = variablePermanentsCost.maxCount
        if (candidates.size < minCount) {
            return ExecutionResult.error(
                state,
                if (maxCount == 1) "No ${variablePermanentsCost.filter.description} to $verb leaves a legal target for ${sourceName}"
                else "Not enough permanents to $verb for ${sourceName}"
            )
        }
        val prompt = if (maxCount == 1) "Choose ${quantify(1, variablePermanentsCost.filter.description)} to $verb for ${sourceName}"
            else "Choose ${if (minCount <= 0) "any number of" else "one or more"} ${variablePermanentsCost.filter.description}s to $verb for ${sourceName}"
        val continuation = ActivateAbilityVariablePermanentsContinuation(
            action = action,
            candidates = candidates,
            minCount = minCount,
            maxCount = maxCount
        )
        return state.suspendForDecision(
            question = { decisionId ->
                SelectCardsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, sourceName),
                    options = candidates,
                    minSelections = minCount,
                    maxSelections = maxCount?.coerceAtMost(candidates.size) ?: candidates.size
                )
            },
            answer = continuation
        )
    }

    // -------------------------------------------------------------------
    // Target pause for an ability whose cost pick announces X — a VariablePermanents cost
    // (Fabrication Foundry, Radiant Lotus) or a measured discard (Kozilek, the Great Distortion).
    //
    // The enumerator deliberately surfaces these abilities with no target gathered up front,
    // because a target may be bounded by X ("mana value X or less") and X isn't known until the
    // cost choice is made. Once that selection is known (block above resumed → X computed),
    // raise the controller's target choice with X threaded through the predicate context, so an
    // over-X target can't be picked and then fizzle. The resumer fills action.targets and
    // re-enters to pay + resolve. Skipped on the engine-direct path (targets already supplied)
    // and for abilities with no controller target.
    // -------------------------------------------------------------------
    private fun variablePermanentsTargetChoice(state: GameState, activation: Activation): ExecutionResult? {
        val action = activation.action
        val sourceName = activation.sourceName
        if (!activation.targetsFollowCostChoice || !activation.xDefiningCostChosen || action.targets.isNotEmpty()) {
            return null
        }
        val controllerTargetReqsExec = activation.targetRequirements.filter { it.chooser == TargetChooser.Controller }
        val xForTargets = activation.effectiveXValue ?: 0
        // "Return X target creature cards" (Champion of Stray Souls): the count is X itself, fixed by
        // the cost pick just made, so read it through the one DynamicTargetCount reading — a static
        // effectiveMinCount is 0 for an X-counted requirement and would skip the choice entirely.
        val boundsContext = com.wingedsheep.engine.handlers.EffectContext(
            sourceId = action.sourceId, controllerId = action.playerId, xValue = xForTargets
        )
        val bounds = controllerTargetReqsExec.map { req ->
            com.wingedsheep.engine.mechanics.targeting.DynamicTargetCount.bounds(req, xForTargets) { amount ->
                amountEvaluator.evaluate(state, amount, boundsContext)
            }
        }
        if (bounds.none { it.min > 0 }) return null
        val finder = targetFinder
        val pipelineContext = PredicateContext(
            controllerId = action.playerId,
            sourceId = action.sourceId,
            xValue = xForTargets
        )
        val legalTargets = mutableMapOf<Int, List<EntityId>>()
        val requirementInfos = controllerTargetReqsExec.mapIndexed { index, req ->
            val legal = finder.findLegalTargets(
                state, req, action.playerId, action.sourceId,
                targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY, pipelineContext = pipelineContext
            )
            val reqBounds = bounds[index]
            if (com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.eligible(state, legal, req).size < reqBounds.min) {
                return ExecutionResult.error(state, "No legal target for ${sourceName}")
            }
            legalTargets[index] = com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.eligible(state, legal, req)
            TargetRequirementInfo(
                index = index,
                description = req.description,
                mustDifferFromEarlier = req is com.wingedsheep.sdk.scripting.targets.TargetOther,
                minTargets = reqBounds.min,
                maxTargets = reqBounds.max ?: if (req.unlimited) legal.size else req.count
            ).withTargetConstraints(state, req, legal)
        }
        val prompt = "Choose ${controllerTargetReqsExec.joinToString(" and ") { it.description }} for ${sourceName}"
        val continuation = ActivateAbilityControllerTargetContinuation(
            action = action,
            requirements = controllerTargetReqsExec
        )
        return state.suspendForDecision(
            question = { decisionId ->
                ChooseTargetsDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, sourceName),
                    targetRequirements = requirementInfos,
                    legalTargets = legalTargets
                )
            },
            answer = continuation
        )
    }

    /**
     * Raise a [ChooseTargetsDecision] routed to an opponent for an
     * activated ability's "… of an opponent's choice" target requirement(s) (Cuombajj Witches),
     * and push the continuation that resumes the activation once the opponent has chosen.
     *
     * Legal targets are computed relative to [action].playerId (the ability's controller), so
     * hexproof/protection/shroud are measured against the controller — exactly the printed ruling
     * ("an opponent can't target a creature they control with hexproof"). The pause happens before
     * any cost is paid; cancellation simply pops the frame.
     */
    private fun pauseForOpponentChosenTargets(
        state: GameState,
        action: ActivateAbility,
        sourceName: String,
        fullTargetReqs: List<TargetRequirement>,
        opponentReqs: List<TargetRequirement>
    ): ExecutionResult {
        // The resumer interleaves the controller's and opponent's targets back into one list by
        // consuming exactly `count` targets per requirement (the positional model
        // EffectContext.buildNamedTargets uses on resolution). That holds only for fixed-count
        // requirements; an optional/variable/unlimited one would misalign the cursors. Cuombajj is
        // the only printed use and is fixed-count — reject the unsupported shape here, before
        // bothering an opponent with a decision, rather than after the pick on the resume path.
        if (fullTargetReqs.any { it.minCount != it.count || it.optional || it.unlimited }) {
            return ExecutionResult.error(
                state,
                "Opponent-chosen targets are only supported with fixed-count requirements"
            )
        }

        // Only an opponent with something legal to name can make the choice (CR 602.3a).
        val opponentIds = opponentReqs.fold(state.getOpponents(action.playerId)) { opponents, req ->
            ControllingOpponentTargets.deciders(state, req, opponents, opponentLegalTargets(state, action, req))
        }
        if (opponentIds.isEmpty()) {
            return ExecutionResult.error(state, "No opponent available to choose a target")
        }
        if (opponentIds.size > 1) {
            return pauseForOpponentTargetChooser(
                state, action, sourceName, fullTargetReqs, opponentReqs, opponentIds
            )
        }

        return pauseForOpponentChosenTargetsForDecider(
            state = state,
            action = action,
            sourceName = sourceName,
            fullTargetReqs = fullTargetReqs,
            opponentReqs = opponentReqs,
            deciderId = opponentIds.single()
        )
    }

    private fun pauseForOpponentTargetChooser(
        state: GameState,
        action: ActivateAbility,
        sourceName: String,
        fullTargetReqs: List<TargetRequirement>,
        opponentReqs: List<TargetRequirement>,
        opponentIds: List<EntityId>
    ): ExecutionResult {
        val opponentNames = opponentIds.map { opponentId ->
            state.getEntity(opponentId)
                ?.get<PlayerComponent>()?.name
                ?: "Player ${opponentId.value}"
        }
        val prompt = "Choose an opponent to choose a target for $sourceName"
        val continuation = ActivateAbilityOpponentChooserContinuation(
            action = action,
            sourceName = sourceName,
            opponentRequirements = opponentReqs,
            fullRequirements = fullTargetReqs,
            opponentIds = opponentIds
        )
        return state.suspendForDecision(
            question = { decisionId ->
                ChooseOptionDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = prompt,
                    context = castingContext(action, sourceName),
                    options = opponentNames
                )
            },
            answer = continuation
        )
    }

    fun pauseForOpponentChosenTargetsForDecider(
        state: GameState,
        action: ActivateAbility,
        sourceName: String,
        fullTargetReqs: List<TargetRequirement>,
        opponentReqs: List<TargetRequirement>,
        deciderId: EntityId
    ): ExecutionResult {
        if (!state.getOpponents(action.playerId).contains(deciderId)) {
            return ExecutionResult.error(state, "Chosen player is not an opponent")
        }

        val boundOpponentReqs = opponentReqs.map { ControllingOpponentTargets.bind(it, deciderId) }
        val legalTargets = mutableMapOf<Int, List<EntityId>>()
        val requirementInfos = boundOpponentReqs.mapIndexed { index, req ->
            val legal = opponentLegalTargets(state, action, req)
            if (com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.eligible(state, legal, req).size < req.effectiveMinCount) {
                // A required target with no legal choice means the ability can't be activated
                // (the enumerator gates on this; guard the engine-direct path too).
                return ExecutionResult.error(state, "No legal target for opponent's choice")
            }
            legalTargets[index] = com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.eligible(state, legal, req)
            TargetRequirementInfo(
                index = index,
                description = ControllingOpponentTargets.describeTo(req, deciderId),
                mustDifferFromEarlier = req is com.wingedsheep.sdk.scripting.targets.TargetOther,
                minTargets = req.effectiveMinCount,
                maxTargets = if (req.unlimited) legal.size else req.count
            ).withTargetConstraints(state, req, legal)
        }

        // The prompt is shown to the opponent who is making the choice, so the "of an opponent's
        // choice" suffix the requirement description carries is redundant noise here — strip it.
        val prompt = "Choose ${boundOpponentReqs.joinToString(" and ") {
            ControllingOpponentTargets.describeTo(it, deciderId).removeSuffix(" of an opponent's choice")
        }} for $sourceName"
        val continuation = ActivateAbilityOpponentTargetContinuation(
            action = action,
            opponentRequirements = boundOpponentReqs,
            fullRequirements = fullTargetReqs.map { ControllingOpponentTargets.bind(it, deciderId) },
            deciderId = deciderId
        )
        return state.suspendForDecision(
            question = { decisionId ->
                ChooseTargetsDecision(
                    id = decisionId,
                    playerId = deciderId,
                    prompt = prompt,
                    context = castingContext(action, sourceName)
                        .copy(effectHint = controllerTargetsHint(state, action)),
                    targetRequirements = requirementInfos,
                    legalTargets = legalTargets
                )
            },
            answer = continuation
        )
    }

    private fun opponentLegalTargets(state: GameState, action: ActivateAbility, req: TargetRequirement): List<EntityId> =
        targetFinder.findLegalTargets(
            state, req, action.playerId, action.sourceId,
            targetingSourceType = TargetingSourceType.ACTIVATED_ABILITY
        )

    /**
     * "Alice targets Hill Giant" — the controller chose first (CR 602.3b), and what they chose is
     * what the opponent's own pick turns on (which creature theirs will fight). Nothing else shows
     * it yet: the ability isn't on the stack while its targets are being chosen.
     */
    private fun controllerTargetsHint(state: GameState, action: ActivateAbility): String? {
        val names = action.targets.mapNotNull { target ->
            val id = when (target) {
                is ChosenTarget.Player -> return@mapNotNull state.getEntity(target.playerId)?.get<PlayerComponent>()?.name
                is ChosenTarget.Permanent -> target.entityId
                is ChosenTarget.Spell -> target.spellEntityId
                is ChosenTarget.Card -> target.cardId
            }
            val entity = state.getEntity(id) ?: return@mapNotNull null
            if (entity.has<FaceDownComponent>()) FACE_DOWN_DISPLAY_NAME.lowercase() else entity.get<CardComponent>()?.name
        }
        if (names.isEmpty()) return null
        val controller = state.getEntity(action.playerId)?.get<PlayerComponent>()?.name ?: return null
        return "$controller targets ${names.joinToString(" and ")}"
    }

    private fun castingContext(action: ActivateAbility, sourceName: String) = DecisionContext(
        sourceId = action.sourceId,
        sourceName = sourceName,
        phase = DecisionPhase.CASTING
    )
}
