package com.wingedsheep.engine.handlers.actions.decision

import com.wingedsheep.engine.core.AssignDamageDecision
import com.wingedsheep.engine.core.BatchYesNoDecision
import com.wingedsheep.engine.core.BatchYesNoResponse
import com.wingedsheep.engine.core.BudgetModalDecision
import com.wingedsheep.engine.core.BudgetModalResponse
import com.wingedsheep.engine.core.FlipOntoBattlefieldDecision
import com.wingedsheep.engine.core.FlipThrowResponse
import com.wingedsheep.engine.core.CancelDecisionResponse
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ChooseModeDecision
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseReplacementDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.legalTargetsFor
import com.wingedsheep.engine.core.ReplacementChosenResponse
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.core.CombatResolutionResponse
import com.wingedsheep.engine.core.DamageEdge
import com.wingedsheep.engine.core.DamageEdgeDirection
import com.wingedsheep.engine.core.DamageAssignmentResponse
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.DistributionResponse
import com.wingedsheep.engine.core.LethalDamageTally
import com.wingedsheep.engine.core.ModesChosenResponse
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.core.PendingDecision
import com.wingedsheep.engine.core.PilesSplitResponse
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SearchLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.SplitPilesDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.model.EntityId

/**
 * Validators for different types of decision responses.
 *
 * Each decision type requires specific validation to ensure
 * the player's response is legal and complete.
 */
object DecisionValidators {

    /**
     * Validate a decision response against its pending decision.
     *
     * @param decision The pending decision requiring a response
     * @param response The player's response
     * @return An error message if invalid, null if valid
     */
    fun validate(decision: PendingDecision, response: DecisionResponse, state: GameState? = null): String? {
        return when (decision) {
            is com.wingedsheep.engine.core.PlayCardDecision ->
                if (response is com.wingedsheep.engine.core.PlayCardResponse) null else "Play the instructed card"
            is ChooseTargetsDecision -> validateTargets(decision, response, state)
            is SelectCardsDecision -> validateSelectCards(decision, response, state)
            is YesNoDecision -> validateYesNo(decision, response)
            is ChooseModeDecision -> validateModes(decision, response)
            is ChooseColorDecision -> validateColor(decision, response)
            is ChooseNumberDecision -> validateNumber(decision, response)
            is DistributeDecision -> validateDistribute(decision, response)
            is OrderObjectsDecision -> validateOrder(decision, response)
            is OrderTriggersDecision -> validateTriggerOrder(decision, response)
            is SplitPilesDecision -> validateSplitPiles(decision, response)
            is ChooseOptionDecision -> validateOption(decision, response)
            is ChooseReplacementDecision -> validateReplacement(decision, response)
            is BudgetModalDecision -> validateBudgetModal(decision, response)
            is FlipOntoBattlefieldDecision -> validateFlipThrow(response)
            is AssignDamageDecision -> validateDamageAssignment(decision, response)
            is CombatResolutionDecision -> validateCombatResolution(decision, response)
            is SearchLibraryDecision -> validateLibrarySearch(decision, response)
            is ReorderLibraryDecision -> validateLibraryReorder(decision, response)
            is SelectManaSourcesDecision -> validateManaSourcesSelection(decision, response)
            is BatchYesNoDecision -> validateBatchYesNo(response)
        }
    }

    /**
     * Validate a [CombatResolutionResponse] against its [CombatResolutionDecision].
     *
     * Checked on what the resumer will keep: the chooser's own edges ([DamageEdge.editableBy]) as
     * submitted, and every other edge, or one left out, at the amount already on the board.
     * - Each submitted amount lies in `[0, maximum]` for its edge.
     * - Each source the chooser assigns for assigns all its damage (CR 510.1a, c–e): the total
     *   across its edges is its `maximum`. Every edge leads to something it can be assigned to, and a
     *   source with nothing left to assign to, or no damage to assign, has none.
     * - No damage-assignment order: CR 510.1c/d let a creature blocked by (or blocking) two or more
     *   creatures divide its combat damage "as its controller chooses among them" — the old
     *   lethal-in-order requirement was removed from the rules, so leaving several blockers below
     *   lethal is legal (e.g. 1 + 1 from a 2/2 onto two 3/3s).
     * - CR 702.19b trample lethal-first: the chooser's trample drain may carry damage only once every
     *   blocker the trampling attacker assigns to is assigned lethal damage, counting what the step's
     *   other sources assign to it, one with deathtouch included ([LethalDamageTally]), but
     *   not what a later chooser has yet to divide ([CombatResolutionDecision.undecidedSourceIds]). Another player's drain was, or will be,
     *   judged on their own answer. Banding never relaxes it.
     */
    private fun validateCombatResolution(
        decision: CombatResolutionDecision,
        response: DecisionResponse,
    ): String? {
        if (response !is CombatResolutionResponse) {
            return "Expected combat resolution response"
        }

        val edgesById = decision.edges.associateBy { it.id }
        val submitted = response.edges.associateBy { it.edgeId }

        for ((edgeId, entry) in submitted) {
            val edge = edgesById[edgeId] ?: return "Unknown edge id: $edgeId"
            if (entry.amount < 0) return "Edge $edgeId: amount ${entry.amount} below 0"
            if (entry.amount > edge.maximum) return "Edge $edgeId: amount ${entry.amount} exceeds maximum ${edge.maximum}"
        }

        fun amountOf(edge: DamageEdge): Int =
            submitted[edge.id]?.amount?.takeIf { edge.editableBy == decision.playerId } ?: edge.amount

        // Per-source budget — every edge from a source caps at the damage it assigns (its `maximum`).
        val totals = decision.edges.filter { it.editableBy == decision.playerId }.groupBy { it.sourceId }
            .mapValues { (_, sourceEdges) -> sourceEdges.sumOf { amountOf(it) } to sourceEdges.maxOf { it.maximum } }
        for ((sourceId, budget) in totals) {
            val (total, power) = budget
            if (total > power) return "Source $sourceId: damage total $total exceeds available power $power"
        }

        // CR 702.19b trample lethal-first.
        val tally = decision.lethalTally()
        for (edge in decision.edges) {
            if (edge.direction != DamageEdgeDirection.ATTACKER_TO_BLOCKER || edge.sourceId in decision.undecidedSourceIds) continue
            tally.assign(edge.sourceId, edge.targetId, amountOf(edge))
        }
        for (drain in decision.edges) {
            if (!drain.isTrampleDrain || drain.editableBy != decision.playerId) continue
            if (amountOf(drain) <= 0) continue
            // CR 702.19c counts damage assigned simultaneously by other attackers too.
            if (drain.direction == DamageEdgeDirection.ATTACKER_TO_PLAYER) {
                val walker = decision.attackers.find { it.id == drain.sourceId }?.attackedDefenderId
                    ?.takeIf { id -> decision.defenders.any {
                        it.id == id && it.kind == com.wingedsheep.engine.core.ResolutionTargetKind.PLANESWALKER
                    } }
                if (walker != null) {
                    val loyalty = decision.defenders.find { it.id == walker }?.lifeOrLoyaltyOrDefense ?: 0
                    val assigned = decision.edges.filter {
                        it.targetId == walker && it.sourceId !in decision.undecidedSourceIds
                    }.sumOf { amountOf(it) }
                    if (assigned < loyalty) return "Assign at least $loyalty damage to the planeswalker first"
                }
            }
            for (blockerEdge in decision.edges) {
                if (blockerEdge.sourceId != drain.sourceId) continue
                if (blockerEdge.direction != DamageEdgeDirection.ATTACKER_TO_BLOCKER) continue
                if (!tally.isLethal(blockerEdge.targetId)) {
                    return "Trample drain ${drain.id}: preceding blocker not at lethal"
                }
            }
        }

        for ((sourceId, budget) in totals) {
            val (total, power) = budget
            if (total < power) return "Source $sourceId: assigns $total of its $power combat damage"
        }

        return null
    }

    private fun validateTargets(
        decision: ChooseTargetsDecision,
        response: DecisionResponse,
        state: GameState? = null
    ): String? {
        if (response is CancelDecisionResponse) {
            return if (decision.canCancel) null else "This decision cannot be cancelled"
        }
        if (response !is TargetsResponse) {
            return "Expected target selection response"
        }

        // Legality and per-requirement duplicates are checked against what was actually submitted.
        // A group keyed to a requirement the decision never declared is the mirror of an omitted
        // one: the counts below iterate the *declared* requirements, so an undeclared group is
        // never reached by them and an empty one would slip through unexamined.
        for ((reqIndex, selectedIds) in response.selectedTargets) {
            if (decision.targetRequirements.none { it.index == reqIndex }) {
                return "Unknown target requirement $reqIndex"
            }
            // A slot that reads an earlier target is checked against the picks actually made for it.
            val legalForReq = decision.legalTargetsFor(reqIndex, response.selectedTargets)
            for (id in selectedIds) {
                if (id !in legalForReq) {
                    return "Invalid target: $id is not a legal choice for requirement $reqIndex"
                }
            }

            // The same object/player can't be chosen more than once for a single targeting
            // requirement (CR 601.2c — "two target creatures" needs two different creatures).
            if (selectedIds.size != selectedIds.toSet().size) {
                return "The same target can't be chosen more than once for requirement $reqIndex"
            }

            // Separate requirements are separate "target" words, so they may share a pick (Seeds
            // of Strength) — except an "another target" requirement, which must avoid every
            // earlier requirement's picks.
            if (decision.targetRequirements.first { it.index == reqIndex }.mustDifferFromEarlier) {
                val earlier = response.selectedTargets
                    .filterKeys { it < reqIndex }
                    .values.flatten().toSet()
                if (selectedIds.any { it in earlier }) {
                    return "Target for requirement $reqIndex must differ from the other chosen targets"
                }
            }
        }

        // Every *declared* requirement is then checked against the group that answered it, so the
        // counts and the aggregate restrictions are driven by the decision rather than by whatever
        // the response happened to contain. An omitted group is an empty selection for its
        // requirement, not a way to bypass its minimum — which is what lets an optional group
        // (`minTargets == 0`) stay absent while a mandatory one can't.
        for (req in decision.targetRequirements) {
            val selectedIds = response.selectedTargets[req.index] ?: emptyList()
            val reqIndex = req.index
            if (selectedIds.size < req.minTargets) {
                return "Not enough targets for requirement $reqIndex: need at least ${req.minTargets}"
            }
            if (selectedIds.size > req.maxTargets) {
                return "Too many targets for requirement $reqIndex: maximum is ${req.maxTargets}"
            }
            if (req.sameNumericProperty != null && state != null &&
                !com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.isSatisfied(state, selectedIds, req.sameNumericProperty)
            ) return "Targets for requirement $reqIndex must have equal ${req.sameNumericProperty.description}"
            if (req.selectionGroups != null && selectedIds.isNotEmpty() &&
                req.selectionGroups.none { group -> selectedIds.all { it in group } }
            ) return "Targets for requirement $reqIndex must be selected from one compatible group"
            if (req.exclusiveGroups != null && selectedIds.any { id ->
                req.exclusiveGroups.any { group -> id in group && selectedIds.count { it in group } > 1 }
            }) return "Targets for requirement $reqIndex must each come from a different group, as the ability says"
            // "... from a single graveyard" — every chosen card target must share an owner.
            if (req.sameOwner && selectedIds.size > 1 && state != null) {
                val owners = selectedIds.mapNotNull { id ->
                    state.getEntity(id)?.get<OwnerComponent>()?.playerId
                }
                if (owners.toSet().size > 1) {
                    return "Targets for requirement $reqIndex must be from a single graveyard"
                }
            }
            // "... with total mana value / power N or less" — the summed value of the chosen targets
            // may not exceed the cap; cap and per-candidate values were baked at decision-build time
            // (`withTotalCap`). CR 601.2c.
            val totalCap = req.totalCap
            if (totalCap != null) {
                val total = selectedIds.sumOf { id -> req.targetValues?.get(id) ?: 0 }
                if (total > totalCap) {
                    return "Targets for requirement $reqIndex exceed total ${req.totalCapLabel} $totalCap"
                }
            }
            // "... with different names" — no two chosen targets may share a name (Behold the
            // Sinister Six!). TargetValidator is authoritative; this rejects it interactively too.
            if (req.differentNames && selectedIds.size > 1 && state != null) {
                val names = selectedIds.map { id ->
                    state.projectedState.getName(id) ?: state.getEntity(id)?.get<CardComponent>()?.name
                }
                if (names.size != names.toSet().size) {
                    return "Targets for requirement $reqIndex must have different names"
                }
            }
            // "For each other player, ... up to one target creature that player controls" — no
            // two chosen targets may share a controller (Kaya, Spirits' Justice). TargetValidator
            // is authoritative; this rejects it interactively too.
            if (req.differentControllers && selectedIds.size > 1 && state != null) {
                val controllers = selectedIds.map { id ->
                    state.projectedState.getController(id)
                        ?: state.getEntity(id)?.get<ControllerComponent>()?.playerId
                }
                if (controllers.size != controllers.toSet().size) {
                    return "Targets for requirement $reqIndex must be controlled by different players"
                }
            }
            // "Up to one target ... of each card type / color" (Uldaros Theorix, Rogues' Gallery).
            // TargetValidator is authoritative; this rejects it interactively too.
            val categories = req.distinctCategories
            if (categories != null && selectedIds.isNotEmpty() &&
                !com.wingedsheep.engine.mechanics.targeting.OnePerCardType.canAssignDistinct(
                    selectedIds.map { categories[it].orEmpty().toSet() }
                )
            ) {
                return "Targets for requirement $reqIndex must each be of a different color or card type, as the ability says"
            }
        }
        return null
    }

    private fun validateSelectCards(
        decision: SelectCardsDecision,
        response: DecisionResponse,
        state: GameState?
    ): String? {
        if (response !is CardsSelectedResponse) {
            return "Expected card selection response"
        }

        for (cardId in response.selectedCards) {
            if (cardId !in decision.options) {
                return "Invalid selection: $cardId is not a valid option"
            }
        }
        // An ordinary selection names each card once; only an allocation (selectionLimits) may
        // repeat one.
        if (decision.selectionLimits == null &&
            response.selectedCards.distinct().size != response.selectedCards.size
        ) {
            return "Invalid selection: a card may be selected only once"
        }
        if (decision.selectionLimits != null) {
            for ((cardId, count) in response.selectedCards.groupingBy { it }.eachCount()) {
                if (count > (decision.selectionLimits[cardId] ?: 0)) {
                    return "Too many units selected from $cardId"
                }
            }
            // Empty means decline. A nonempty allocation must pay the whole cost.
            if (response.selectedCards.isNotEmpty() && response.selectedCards.size != decision.maxSelections) {
                return "Allocate exactly ${decision.maxSelections} units or decline"
            }
        }
        if (response.selectedCards.size < decision.minSelections) {
            return "Not enough cards selected: need at least ${decision.minSelections}"
        }
        if (response.selectedCards.size > decision.maxSelections) {
            return "Too many cards selected: maximum is ${decision.maxSelections}"
        }
        // Selection groups ("reveal two cards that share a color"): some one group must hold every
        // pick. A multicolored card sits in several groups, so every group is checked.
        val groups = decision.selectionGroups
        if (groups != null && response.selectedCards.isNotEmpty() &&
            groups.none { group -> response.selectedCards.all { it in group } }
        ) {
            return "Invalid selection: the chosen cards must all come from one group"
        }
        // "... with total mana value N or greater" — collect evidence N (CR 701.59a). Unlike the
        // `maxTotalManaValue` cap, an under-total selection can't be trimmed into legality, so it
        // is rejected outright: there is no correct way to complete an insufficient payment, and
        // CR 701.59b means the player was only offered this decision because a legal one exists.
        // An *empty* selection is governed by `minSelections` alone, not by the floor: where the
        // collection is optional (a ward cost the player may simply not pay) the decision is raised
        // with `minSelections = 0` and selecting nothing is how you decline. Enforcing the floor
        // there would make declining impossible.
        val manaFloor = decision.minTotalManaValue?.takeIf { response.selectedCards.isNotEmpty() }
        if (manaFloor != null && state != null) {
            val totalManaValue = response.selectedCards.distinct().sumOf { id ->
                state.getEntity(id)?.get<CardComponent>()?.manaValue ?: 0
            }
            if (totalManaValue < manaFloor) {
                return "Selected cards total mana value $totalManaValue, need at least $manaFloor"
            }
        }
        // A mandatory pick for each distinct power cannot lose a duplicate during normalization.
        if (decision.onePerPower && decision.minSelections > 0 && state != null &&
            !com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.isDistinct(
                state, response.selectedCards, com.wingedsheep.sdk.scripting.values.CardNumericProperty.POWER
            )
        ) return "Choose creatures with different powers"
        val typeFloor = decision.minDistinctCardTypes?.takeIf { response.selectedCards.isNotEmpty() }
        if (typeFloor != null && state != null) {
            val types = response.selectedCards.flatMapTo(mutableSetOf()) {
                state.getEntity(it)?.get<CardComponent>()?.typeLine?.cardTypes.orEmpty()
            }
            if (types.size < typeFloor) return "Choose cards with at least $typeFloor card types among them"
        }
        val powerFloor = decision.minTotalPower?.takeIf { response.selectedCards.isNotEmpty() }
        if (powerFloor != null && state != null) {
            val totalPower = response.selectedCards.distinct().sumOf { state.projectedState.getPower(it) ?: 0 }
            if (totalPower < powerFloor) return "Selected creatures total power $totalPower, need at least $powerFloor"
        }
        val unmetConditionalMinimums = decision.conditionalMinimums.filter {
            response.selectedCards.size < it.requiredSelections
        }
        if (unmetConditionalMinimums.isNotEmpty()) {
            val satisfiesAlternative = unmetConditionalMinimums.any { minimum ->
                val matchingCount = response.selectedCards.count { it in minimum.matchingOptions }
                response.selectedCards.size >= minimum.minimumSelections && matchingCount >= minimum.requiredMatches
            }
            if (!satisfiesAlternative) {
                return unmetConditionalMinimums.first().description ?: "Selection does not satisfy the conditional minimum"
            }
        }
        return null
    }

    private fun validateYesNo(decision: YesNoDecision, response: DecisionResponse): String? {
        if (response !is YesNoResponse) {
            return "Expected yes/no response"
        }
        if (response.choice && !decision.yesAvailable) {
            return "\"${decision.yesText}\" isn't possible here"
        }
        return null
    }

    private fun validateBatchYesNo(response: DecisionResponse): String? {
        if (response !is BatchYesNoResponse) {
            return "Expected batch yes/no response"
        }
        return null
    }

    private fun validateModes(decision: ChooseModeDecision, response: DecisionResponse): String? {
        if (response !is ModesChosenResponse) {
            return "Expected mode selection response"
        }

        for (modeIndex in response.selectedModes) {
            val mode = decision.modes.find { it.index == modeIndex }
            if (mode == null) {
                return "Invalid mode index: $modeIndex"
            }
            if (!mode.available) {
                return "Mode $modeIndex is not available"
            }
        }
        if (response.selectedModes.size < decision.minModes) {
            return "Not enough modes selected: need at least ${decision.minModes}"
        }
        if (response.selectedModes.size > decision.maxModes) {
            return "Too many modes selected: maximum is ${decision.maxModes}"
        }
        return null
    }

    private fun validateColor(decision: ChooseColorDecision, response: DecisionResponse): String? {
        if (response !is ColorChosenResponse) {
            return "Expected color choice response"
        }
        if (response.color !in decision.availableColors) {
            return "Invalid color: ${response.color} is not available"
        }
        val named = if (response.colors.isEmpty()) 1 else response.colors.size
        if (named < decision.minColors) {
            return "Too few colors: at least ${decision.minColors} must be chosen"
        }
        if (response.colors.isNotEmpty()) {
            // Multi-color answer ("the color or colors of your choice"): a nonempty set of
            // distinct, offered colors, no larger than the decision allows, naming `color` too.
            if (response.colors.size > decision.maxColors) {
                return "Too many colors: at most ${decision.maxColors} may be chosen"
            }
            if (response.colors.toSet().size != response.colors.size) {
                return "Duplicate colors in response"
            }
            response.colors.firstOrNull { it !in decision.availableColors }?.let {
                return "Invalid color: $it is not available"
            }
            if (response.color !in response.colors) {
                return "The primary color must be one of the chosen colors"
            }
        }
        return null
    }

    private fun validateNumber(decision: ChooseNumberDecision, response: DecisionResponse): String? {
        if (response !is NumberChosenResponse) {
            return "Expected number choice response"
        }
        if (response.number < decision.minValue || response.number > decision.maxValue) {
            return "Invalid number: must be between ${decision.minValue} and ${decision.maxValue}"
        }
        return null
    }

    private fun validateDistribute(decision: DistributeDecision, response: DecisionResponse): String? {
        if (response !is DistributionResponse) {
            return "Expected distribution response"
        }

        val total = response.distribution.values.sum()
        if (decision.allowPartial) {
            if (total > decision.totalAmount) {
                return "Distribution must not exceed ${decision.totalAmount}, got $total"
            }
        } else {
            if (total != decision.totalAmount) {
                return "Distribution must total ${decision.totalAmount}, got $total"
            }
        }

        for ((targetId, amount) in response.distribution) {
            if (targetId !in decision.targets) {
                return "Invalid target for distribution: $targetId"
            }
            if (amount < decision.minPerTarget) {
                return "Each target must receive at least ${decision.minPerTarget}"
            }
            val maxForTarget = decision.maxPerTarget[targetId]
            if (maxForTarget != null && amount > maxForTarget) {
                return "Target $targetId cannot receive more than $maxForTarget"
            }
        }
        // A target left out of the map would receive nothing, so a minimum covers every target.
        if (decision.minPerTarget > 0 && decision.targets.any { it !in response.distribution }) {
            return "Each target must receive at least ${decision.minPerTarget}"
        }
        return null
    }

    private fun validateOrder(decision: OrderObjectsDecision, response: DecisionResponse): String? {
        if (response !is OrderedResponse) {
            return "Expected ordering response"
        }
        if (!isSameCollection(response.orderedObjects, decision.objects)) {
            return "Ordered objects must contain exactly the same objects as the decision"
        }
        return null
    }

    private fun validateTriggerOrder(decision: OrderTriggersDecision, response: DecisionResponse): String? {
        if (response !is TriggerOrderResponse) {
            return "Expected trigger ordering response"
        }
        if (response.resolutionOrder.sorted() != decision.triggers.indices.toList()) {
            return "Order each triggered ability exactly once"
        }
        return null
    }

    /**
     * True when [submitted] holds exactly the objects in [expected] — same count, same contents.
     *
     * Both conditions are load-bearing, and set equality alone is not enough: it discards
     * multiplicity, so a one-object ordering answered with `[first, first]` has the same set as
     * `[first]`. Comparing sizes as well makes an ordering response a permutation of the decision's
     * objects — every object, exactly once — while still allowing any legal reordering.
     */
    private fun isSameCollection(submitted: List<EntityId>, expected: List<EntityId>): Boolean =
        submitted.size == expected.size && submitted.toSet() == expected.toSet()

    private fun validateSplitPiles(decision: SplitPilesDecision, response: DecisionResponse): String? {
        if (response !is PilesSplitResponse) {
            return "Expected pile split response"
        }

        if (decision.allowUnassigned || decision.maxPileMemberships.isNotEmpty() || decision.pileOptions.isNotEmpty() || decision.requiredAssignments != null) {
            if (response.piles.size != decision.numberOfPiles) return "Incorrect number of piles"
            if (response.piles.any { it.size != it.distinct().size }) return "A pile contains duplicate cards"
            for ((index, pile) in response.piles.withIndex()) {
                val options = decision.pileOptions[index]
                if (options != null && pile.any { it !in options }) return "Invalid card for pile"
            }
            if (decision.requiredAssignments != null && response.piles.sumOf { it.size } != decision.requiredAssignments)
                return "Incorrect number of assignments"
            val counts = response.piles.flatten().groupingBy { it }.eachCount()
            if (counts.keys.any { it !in decision.cards }) return "Invalid card in pile"
            for (card in decision.cards) {
                val count = counts[card] ?: 0
                if (!decision.allowUnassigned && count == 0) return "Every card must be assigned"
                if (count > (decision.maxPileMemberships[card] ?: 1)) return "Too many piles for a card"
            }
            return null
        }
        // Flattened rather than set-compared: a card can't be in two piles at once, so a split that
        // duplicates one card and drops another has the same set as a legal one (the multiplicity
        // hole [isSameCollection] closes for orderings).
        if (!isSameCollection(response.piles.flatten(), decision.cards)) {
            return "Piles must contain exactly the same cards as the decision"
        }
        if (response.piles.size != decision.numberOfPiles) {
            return "Must split into exactly ${decision.numberOfPiles} piles"
        }
        return null
    }

    private fun validateOption(decision: ChooseOptionDecision, response: DecisionResponse): String? {
        if (response is CancelDecisionResponse) {
            return if (decision.canCancel) null else "This decision cannot be cancelled"
        }
        if (response !is OptionChosenResponse) {
            return "Expected option choice response"
        }
        if (response.optionIndex < 0 || response.optionIndex >= decision.options.size) {
            return "Invalid option index: ${response.optionIndex}"
        }
        return null
    }

    private fun validateReplacement(decision: ChooseReplacementDecision, response: DecisionResponse): String? {
        if (response !is ReplacementChosenResponse) {
            return "Expected replacement choice response"
        }
        if (response.fromIndex < 0 || response.fromIndex >= decision.fromOptions.size) {
            return "Invalid from index: ${response.fromIndex}"
        }
        if (response.toIndex < 0 || response.toIndex >= decision.toOptions.size) {
            return "Invalid to index: ${response.toIndex}"
        }
        // If the FROM constrains its allowed TO set, enforce it (Crystal Spray: same category).
        val allowed = decision.allowedToByFrom.getOrNull(response.fromIndex)
        if (allowed != null && !allowed.contains(response.toIndex)) {
            return "Replacement ${decision.toOptions[response.toIndex]} not allowed for ${decision.fromOptions[response.fromIndex]}"
        }
        return null
    }

    /** A flick's numbers only need to be numbers; the engine clamps speed and spin itself. */
    private fun validateFlipThrow(response: DecisionResponse): String? {
        if (response !is FlipThrowResponse) return "Expected flip throw response"
        if (!response.velocityX.isFinite() || !response.velocityY.isFinite() || !response.spin.isFinite()) {
            return "Flip throw values must be finite numbers"
        }
        return null
    }

    private fun validateBudgetModal(decision: BudgetModalDecision, response: DecisionResponse): String? {
        if (response !is BudgetModalResponse) {
            return "Expected budget modal response"
        }
        for (idx in response.selectedModeIndices) {
            if (idx < 0 || idx >= decision.modes.size) {
                return "Invalid mode index: $idx"
            }
        }
        val totalCost = response.selectedModeIndices.sumOf { decision.modes[it].cost }
        if (totalCost > decision.budget) {
            return "Total cost ($totalCost) exceeds budget (${decision.budget})"
        }
        return null
    }

    private fun validateDamageAssignment(decision: AssignDamageDecision, response: DecisionResponse): String? {
        if (response !is DamageAssignmentResponse) {
            return "Expected damage assignment response"
        }

        val totalDamage = response.assignments.values.sum()
        if (totalDamage > decision.availablePower) {
            return "Total damage ($totalDamage) exceeds available power (${decision.availablePower})"
        }

        val validTargets = decision.orderedTargets.toSet() + listOfNotNull(decision.defenderId)
        for (targetId in response.assignments.keys) {
            if (targetId !in validTargets) {
                return "Invalid damage target: $targetId"
            }
        }

        // Validate damage assignment order
        var allPreviousHaveLethal = true
        for (blockerId in decision.orderedTargets) {
            val assignedDamage = response.assignments[blockerId] ?: 0
            val lethalRequired = decision.minimumAssignments[blockerId] ?: 0
            val hasLethal = assignedDamage >= lethalRequired

            if (!hasLethal && !allPreviousHaveLethal) {
                // Fine - can assign 0 to later blockers
            } else if (!hasLethal) {
                allPreviousHaveLethal = false
            }

            // Check no subsequent blocker has damage if this one doesn't have lethal
            if (!hasLethal) {
                val laterBlockers = decision.orderedTargets.dropWhile { it != blockerId }.drop(1)
                for (laterBlocker in laterBlockers) {
                    if ((response.assignments[laterBlocker] ?: 0) > 0) {
                        return "Cannot assign damage to later blocker until earlier blockers have lethal damage"
                    }
                }
            }
        }

        // Validate trample damage
        val damageToDefender = response.assignments[decision.defenderId] ?: 0
        if (damageToDefender > 0) {
            if (!decision.hasTrample) {
                return "Cannot assign damage to defending player without trample"
            }
            if (!allPreviousHaveLethal) {
                return "Cannot assign trample damage until all blockers have lethal damage"
            }
        }
        return null
    }

    private fun validateLibrarySearch(decision: SearchLibraryDecision, response: DecisionResponse): String? {
        if (response !is CardsSelectedResponse) {
            return "Expected card selection response for library search"
        }

        for (cardId in response.selectedCards) {
            if (cardId !in decision.options) {
                return "Invalid selection: $cardId is not a valid option"
            }
        }
        if (response.selectedCards.size > decision.maxSelections) {
            return "Too many cards selected: maximum is ${decision.maxSelections}"
        }
        return null
    }

    private fun validateLibraryReorder(decision: ReorderLibraryDecision, response: DecisionResponse): String? {
        if (response !is OrderedResponse) {
            return "Expected ordered response for library reorder"
        }

        if (!isSameCollection(response.orderedObjects, decision.cards)) {
            return "Invalid reorder: response must contain exactly the ${decision.cards.size} cards " +
                "of the decision, each once"
        }
        return null
    }

    private fun validateManaSourcesSelection(decision: SelectManaSourcesDecision, response: DecisionResponse): String? {
        if (response !is ManaSourcesSelectedResponse) {
            return "Expected mana sources selected response"
        }
        // Nothing can pay the cost, so only a refusal is legal. The pool can't cover it either, so
        // an empty submission is a refusal too (ManaSourcesSelectedResponse.isDecline).
        if (!decision.payAvailable &&
            (response.autoPay || response.selectedSources.isNotEmpty() || response.waterbendPermanents.isNotEmpty())
        ) {
            return "Paying ${decision.requiredCost} isn't possible here"
        }
        if (!response.autoPay && !response.declined && response.selectedSources.isNotEmpty()) {
            val offered = decision.availableSources.mapTo(mutableSetOf()) { it.entityId }
            if (response.selectedSources.any { !offered.remove(it) }) {
                return "Select each available source at most once. Activate other mana abilities directly."
            }
        }
        return null
    }
}
