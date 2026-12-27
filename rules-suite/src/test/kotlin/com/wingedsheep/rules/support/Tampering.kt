package com.wingedsheep.rules.support

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.CantCastSpellsComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AlternativePaymentChoice
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

/*
 * Moves come from clients, and a client can send anything. Each move a test makes is therefore also tried in forms
 * that no player may make, and in situations where the answer to "is this allowed" is different.
 */

private val json = Json { serializersModule = engineSerializersModule; encodeDefaults = true; allowStructuredMapKeys = true }

/** The game goes on from what a saved game holds. */
fun Game.saveAndLoad() = driver.replaceState(json.decodeFromString(GameState.serializer(), json.encodeToString(GameState.serializer(), state)))

private fun GameAction.by(player: EntityId): GameAction {
    val fields = json.encodeToJsonElement(GameAction.serializer(), this).jsonObject
    return json.decodeFromJsonElement(GameAction.serializer(), JsonObject(fields + ("playerId" to JsonPrimitive(player.value))))
}

private fun DecisionResponse.toAnother(): DecisionResponse {
    val fields = json.encodeToJsonElement(DecisionResponse.serializer(), this).jsonObject
    return json.decodeFromJsonElement(DecisionResponse.serializer(), JsonObject(fields + ("decisionId" to JsonPrimitive("another"))))
}

/** Ways to say [action] that the engine has to refuse, each with what is wrong with it. */
internal fun Game.forgeries(action: GameAction): List<Pair<String, GameAction>> = buildList {
    val nobody = EntityId("nobody")
    // Mulligans are everybody's at once, teammates have priority together, and anyone may concede at any time (CR 104.3a).
    val everybodys = action is TakeMulligan || action is KeepHand || action is Concede || (action is PassPriority && state.format.sharesTeamLife)
    // Under shared turns the team declares one attack or block, using either teammate's creatures.
    val declarers = when (action) {
        is DeclareAttackers, is DeclareBlockers -> state.sharedTurnTeam(action.playerId)
        else -> listOf(action.playerId)
    }
    if (!everybodys) seats.filter { it.id !in declarers }.forEach { add("another player's move" to action.by(it.id)) }
    fun permanents(what: String, holds: (Obj) -> Boolean) = battlefield.firstOrNull(holds)?.let { what to it.id }
    val wrongCreatures = listOfNotNull(
        permanents("an opponent's creature") { it.controller?.id !in declarers && it.isCreature && !it.isTapped },
        permanents("a tapped creature") { it.controller?.id == action.playerId && it.isCreature && it.isTapped },
        permanents("a noncreature") { it.controller?.id == action.playerId && !it.isCreature },
        seat(action.playerId).run { hand + graveyard + library }.firstOrNull { it.isCreature || zoneOf(it.id)?.zoneType == Zone.LIBRARY }?.let { "a card that isn't on the battlefield" to it.id },
        "something that isn't there" to nobody,
    )
    fun creatures(all: List<EntityId>, vehicle: EntityId, with: (List<EntityId>) -> GameAction) {
        add("no creatures" to with(emptyList()))
        add("the same creature twice" to with(all + all.first()))
        add("itself" to with(all + vehicle))
        wrongCreatures.forEach { (what, id) -> add(what to with(all + id)) }
    }
    val alternative = when (action) { is CastSpell -> action.alternativePayment; is ActivateAbility -> action.alternativePayment; else -> null }
    fun paid(what: String, change: AlternativePaymentChoice.() -> AlternativePaymentChoice) = add("$what in payment" to when (action) {
        is CastSpell -> action.copy(alternativePayment = alternative!!.change())
        is ActivateAbility -> action.copy(alternativePayment = alternative!!.change())
        else -> action
    })
    alternative?.delvedCards?.firstOrNull()?.let { card ->
        paid("a card delved twice") { copy(delvedCards = delvedCards + card) }
        paid("a card that isn't there") { copy(delvedCards = delvedCards.drop(1) + nobody) }
        seats.first { it.id != action.playerId }.graveyard.firstOrNull()?.let { theirs -> paid("an opponent's card") { copy(delvedCards = delvedCards.drop(1) + theirs.id) } }
    }
    alternative?.convokedCreatures?.entries?.firstOrNull()?.let { (creature, payment) ->
        wrongCreatures.forEach { (what, id) -> paid(what) { copy(convokedCreatures = convokedCreatures - creature + (id to payment)) } }
    }
    when (action) {
        is DeclareAttackers -> if (action.attackers.isNotEmpty()) {
            val (attacker, defender) = action.attackers.entries.first()
            wrongCreatures.forEach { (what, id) -> if (id !in action.attackers) add("$what attacking" to action.copy(attackers = action.attackers + (id to defender))) }
            add("an attack on itself" to action.copy(attackers = action.attackers + (attacker to action.playerId)))
            add("an attack on nobody" to action.copy(attackers = action.attackers + (attacker to nobody)))
        }
        is DeclareBlockers -> if (action.blockers.isNotEmpty()) {
            val (blocker, attackers) = action.blockers.entries.first()
            wrongCreatures.forEach { (what, id) -> if (id !in action.blockers) add("$what blocking" to action.copy(blockers = action.blockers + (id to attackers))) }
            add("a creature blocked twice by the same" to action.copy(blockers = action.blockers + (blocker to attackers + attackers.first())))
            add("a block of nothing" to action.copy(blockers = action.blockers + (blocker to attackers + nobody)))
            add("a block of itself" to action.copy(blockers = action.blockers + (blocker to attackers + blocker)))
        }
        is CrewVehicle -> if (action.crewCreatures.isNotEmpty()) creatures(action.crewCreatures, action.vehicleId) { action.copy(crewCreatures = it) }
        is SaddleMount -> creatures(action.saddleCreatures, action.mountId) { action.copy(saddleCreatures = it) }
        is SubmitDecision -> {
            add("an answer to another question" to action.copy(response = action.response.toAnother()))
            val asked = decision
            fun answer(what: String, response: DecisionResponse) = add(what to action.copy(response = response))
            when (val given = action.response) {
                is OptionChosenResponse -> {
                    answer("a negative option", given.copy(optionIndex = -1))
                    answer("an option past the last", given.copy(optionIndex = (asked as ChooseOptionDecision).options.size))
                }
                is NumberChosenResponse -> (asked as ChooseNumberDecision).let {
                    answer("a number too low", given.copy(number = it.minValue - 1))
                    answer("a number too high", given.copy(number = it.maxValue + 1))
                }
                is ModesChosenResponse -> {
                    answer("a mode that isn't there", given.copy(selectedModes = given.selectedModes + -1))
                    given.selectedModes.firstOrNull()?.let { mode -> answer("too many modes", given.copy(selectedModes = List((asked as ChooseModeDecision).maxModes + 1) { mode })) }
                }
                is TargetsResponse -> {
                    answer("a target that isn't there", given.copy(selectedTargets = given.selectedTargets + (0 to listOf(nobody))))
                    (asked as ChooseTargetsDecision).targetRequirements.forEach { wanted ->
                        fun targets(what: String, ids: List<EntityId>) = answer(what, given.copy(selectedTargets = given.selectedTargets + (wanted.index to ids)))
                        val chosen = given.selectedTargets[wanted.index].orEmpty()
                        val legal = asked.legalTargetsFor(wanted.index, given.selectedTargets)
                        if (chosen.isNotEmpty() && chosen.size < wanted.maxTargets) targets("the same target twice", chosen + chosen.first())
                        if (wanted.minTargets > 0) targets("too few targets", chosen.take(wanted.minTargets - 1))
                        if (legal.size > wanted.maxTargets) targets("too many targets", legal.take(wanted.maxTargets + 1))
                    }
                }
                is ColorChosenResponse -> (asked as ChooseColorDecision).let {
                    (Color.entries - it.availableColors).firstOrNull()?.let { color -> answer("a color that isn't offered", given.copy(color = color, colors = if (given.colors.isEmpty()) given.colors else listOf(color))) }
                    if (it.minColors > 1) answer("too few colors", given.copy(colors = given.colors.take(it.minColors - 1)))
                }
                is YesNoResponse -> if (!(asked as YesNoDecision).yesAvailable) answer("yes to what can't be done", given.copy(choice = true))
                is CardsSelectedResponse -> {
                    answer("a card that isn't there", given.copy(selectedCards = given.selectedCards + nobody))
                    given.selectedCards.firstOrNull()?.let { answer("the same card twice", given.copy(selectedCards = given.selectedCards + it)) }
                    if (asked is SelectCardsDecision) {
                        if (asked.minSelections > 0) answer("too few cards", given.copy(selectedCards = asked.options.take(asked.minSelections - 1)))
                        if (asked.maxSelections < asked.options.size) answer("too many cards", given.copy(selectedCards = asked.options.take(asked.maxSelections + 1)))
                    }
                }
                is OrderedResponse -> {
                    answer("nothing in order", given.copy(orderedObjects = given.orderedObjects.drop(1)))
                    answer("the same object twice", given.copy(orderedObjects = given.orderedObjects + given.orderedObjects.take(1)))
                }
                is DistributionResponse -> answer("a share for nobody", given.copy(distribution = given.distribution + (nobody to 1)))
                else -> {}
            }
        }
        else -> {}
    }
}

/** Situations that change whether a player may make a move. What is offered has to change along with what is accepted. */
internal fun Game.situations(action: GameAction): List<Pair<String, (GameState) -> GameState>> = when (action) {
    is CastSpell -> listOf(
        "in an upkeep" to ::upkeep,
        "with something on the stack" to ::busy,
        "under \"you can't cast spells\"" to { it.updateEntity(action.playerId) { player -> player.with(CantCastSpellsComponent()) } },
    )
    is PlayLand, is ForetellCard, is PlotCard, is SuspendCardFromHand, is UnlockRoomDoor, is SaddleMount, is PutCompanionIntoHand -> listOf("in an upkeep" to ::upkeep, "with something on the stack" to ::busy)
    is ActivateAbility, is CrewVehicle, is CycleCard, is TypecycleCard -> listOf(
        "in an upkeep" to ::upkeep,
        "with something on the stack" to ::busy,
        "under \"abilities can't be activated\"" to {
            driver.replaceState(it)
            val lock = static(PreventActivatedAbilities(GameObjectFilter.Any, anyZone = true))
            register(lock)
            driver.putPermanentOnBattlefield(seats.last().id, lock.name)
            state
        },
    )
    else -> emptyList()
}

/** With an opponent's spell on the stack. */
private fun Game.busy(before: GameState): GameState {
    driver.replaceState(before)
    val spell = instant { effect = Effects.Nothing }
    register(spell)
    val (you, opponent) = before.priorityPlayerId!! to seats.first { it.id != before.priorityPlayerId }.id
    driver.replaceState(before.copy(priorityPlayerId = opponent))
    driver.submit(CastSpell(opponent, driver.putCardInHand(opponent, spell.name)))
    return state.copy(priorityPlayerId = you, priorityPassedBy = emptySet())
}

private fun upkeep(state: GameState) = state.copy(phase = Phase.BEGINNING, step = Step.UPKEEP)

/** Something from the turn that ended [before] that only lasts a turn, but is still there [after] it. */
internal fun leftOver(before: GameState, after: GameState): String? {
    val marker = after.entities.entries.firstNotNullOfOrNull { (id, now) ->
        val then = before.entities[id]?.all().orEmpty()
        now.all().firstOrNull { ONE_TURN.containsMatchIn(it::class.simpleName!!) && it in then && !RESET.matches(it.toString()) && "turnNumber=" !in it.toString() }?.let { "$it on $id" }
    }
    val granted = with(after) {
        (grantedTriggeredAbilities.map { it to it.duration } + grantedStateTriggeredAbilities.map { it to it.duration } + grantedActivatedAbilities.map { it to it.duration } +
            grantedStaticAbilities.map { it to it.duration } + grantedReplacementEffects.map { it to it.duration } + grantedKeywordAbilities.map { it to it.duration } +
            globalGrantedTriggeredAbilities.map { it to it.duration } + activeCounterPlacementModifiers.map { it to it.duration } +
            floatingEffects.map { it to it.duration } + playerActionPermissions.map { it to it.action.duration }).firstOrNull { it.second == Duration.EndOfTurn }?.first
    }
    return marker ?: granted?.toString()
}

private val ONE_TURN = Regex("ThisTurn|^InAdditional|^AdditionalEndSteps|^IgnoresStatic|^SkippedTurnParts|^GraveyardPlayPermissionUsed|^Saddled|^CrewSaddle")

/** A count that starts again at nothing. One that records its turn number can stay: it no longer counts. */
private val RESET = Regex("""\w+\((\w+=(0|\[]|\{}|false|null)(, )?)+\)""")

/**
 * Things a client could claim about [action] that aren't so, each with what is wrong with it. The engine has to refuse
 * them, or take no notice: whatever is left out of the honest action was left out because it doesn't apply.
 */
internal fun Game.falseClaims(action: GameAction): List<Pair<String, GameAction>> = buildList {
    // "Up to" so many targets may be left out, and then a target is no false claim.
    val mayTarget = driver.legalActions(action.playerId).any { it.requiresTargets && targeted(it.action) == targeted(action) }
    val rival = seats.first { it.id != action.playerId }
    val someone = ChosenTarget.Player(rival.id)
    /** [targets] with the last one replaced by something that isn't where it is said to be. */
    fun misplaced(targets: List<ChosenTarget>) = targets.lastOrNull()?.let { last ->
        val id = last.toEntityId()
        val card = seat(action.playerId).library.firstOrNull()?.id
        listOfNotNull(
            "a player who isn't there" to ChosenTarget.Player(EntityId("nobody")),
            card?.let { "a permanent that isn't on the battlefield" to ChosenTarget.Permanent(it) },
            card?.let { "a card that isn't in the graveyard" to ChosenTarget.Card(it, action.playerId, Zone.GRAVEYARD) },
            card?.let { "a card in the library" to ChosenTarget.Card(it, action.playerId, Zone.LIBRARY) },
            (last as? ChosenTarget.Permanent)?.let { "a permanent as a spell" to ChosenTarget.Spell(id) },
            (last as? ChosenTarget.Spell)?.let { "a spell as a permanent" to ChosenTarget.Permanent(id) },
        ).map { (what, wrong) -> what to targets.dropLast(1) + wrong }
    }.orEmpty()
    when (action) {
        is ActivateAbility -> {
            if (action.targets.isEmpty() && !mayTarget) add("a target" to action.copy(targets = listOf(someone)))
            if (action.targets.isNotEmpty()) add("one target more" to action.copy(targets = action.targets + someone))
            misplaced(action.targets).forEach { (what, targets) -> add(what to action.copy(targets = targets)) }
            add("a negative X" to action.copy(xValue = -1))
            if (action.damageDistribution == null) add("divided damage" to action.copy(damageDistribution = mapOf(rival.id to 5)))
            if (action.chosenModes == null) add("a mode" to action.copy(chosenModes = listOf(0)))
        }
        is CastSpell -> {
            fun claim(what: String, change: CastSpell.() -> CastSpell) = action.change().let { if (it != action) add(what to it) }
            if (action.targets.isEmpty() && !mayTarget) claim("a target") { copy(targets = listOf(someone)) }
            if (action.targets.isNotEmpty()) claim("one target more") { copy(targets = targets + someone) }
            misplaced(action.targets).forEach { (what, targets) -> claim(what) { copy(targets = targets) } }
            claim("nothing to pay") { copy(useWithoutPayingManaCost = true) }
            claim("a negative X") { copy(xValue = -1) }
            if (!action.useAlternativeCost && !action.castFaceDown) {
                for (type in AlternativeCostType.entries) claim("the cost of $type") { copy(useAlternativeCost = true, alternativeCostType = type) }
                claim("being face down") { copy(castFaceDown = true) }
            }
            claim("being fused") { copy(castFused = true) }
            claim("being prototyped") { copy(castPrototyped = true) }
            if (action.faceIndex == null) claim("another half") { copy(faceIndex = 1) }
            if (action.declaredCostSlot == null) for (slot in ChoiceSlot.entries) claim("having paid for $slot") { copy(declaredCostSlot = slot) }
            if (action.giftRecipient == null) claim("a gift") { copy(giftRecipient = rival.id) }
            if (action.chosenModes.isEmpty()) claim("a mode") { copy(chosenModes = listOf(0)) }
            if (action.damageDistribution == null) claim("divided damage") { copy(damageDistribution = mapOf(rival.id to 5)) }
            seat(action.playerId).creatures.firstOrNull()?.let { mine ->
                if (action.casualtyCreature == null) claim("casualty") { copy(casualtyCreature = mine.id) }
                if (action.conspiredCreatures.isEmpty()) claim("conspire") { copy(conspiredCreatures = listOf(mine.id)) }
            }
            seat(action.playerId).hand.firstOrNull { it.id != action.cardId }?.let { card -> if (action.splicedCardIds.isEmpty()) claim("a splice") { copy(splicedCardIds = listOf(card.id)) } }
            claim("more mana for counters") { copy(additionalManaForCounters = additionalManaForCounters + 1) }
            if (action.declaredCostSlot != null) {
                claim("more payments than anyone could make") { copy(declaredCostTimes = Int.MAX_VALUE) }
                claim("no payments") { copy(declaredCostTimes = 0) }
            }
            action.optionalCostPayments.firstOrNull()?.let { claim("the same discount twice") { copy(optionalCostPayments = optionalCostPayments + it) } }
            if (action.chosenModes.isNotEmpty()) claim("a mode that isn't there") { copy(chosenModes = chosenModes + 100) }
            if (action.modeTargetsOrdered.isNotEmpty()) claim("other targets for its modes") { copy(targets = targets + someone) }
            claim("somebody else choosing its targets") { copy(opponentTargetChooserId = rival.id) }
            claim("somebody else choosing its modes") { copy(modeChooserId = rival.id) }
            claim("a flash sacrifice") { copy(useFlashSacrifice = true) }
            claim("another fixed cost") { copy(useOtherFixedCost = true) }
            claim("waterbending") { copy(wasWaterbendPaid = true) }
        }
        else -> {}
    }
}

/** The card or ability [action] could need targets for. */
private fun targeted(action: GameAction): Any = when (action) {
    is CastSpell -> action.cardId
    is ActivateAbility -> action.sourceId to action.abilityId
    else -> action
}
