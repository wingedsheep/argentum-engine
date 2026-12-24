package com.wingedsheep.rules.support

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.CantCastSpellsComponent
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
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
    // Mulligans are everybody's at once, and teammates have priority together.
    val everybodys = action is TakeMulligan || action is KeepHand || (action is PassPriority && state.format.sharesTeamLife)
    if (!everybodys) seats.filter { it.id != action.playerId }.forEach { add("another player's move" to action.by(it.id)) }
    fun creatures(all: List<EntityId>, vehicle: EntityId, with: (List<EntityId>) -> GameAction) {
        add("no creatures" to with(emptyList()))
        add("the same creature twice" to with(all + all.first()))
        add("itself" to with(all + vehicle))
        add("something that isn't there" to with(all + nobody))
        battlefield.firstOrNull { it.controller?.id != action.playerId && it.isCreature && !it.isTapped }?.let { add("an opponent's creature" to with(all + it.id)) }
        battlefield.firstOrNull { it.controller?.id == action.playerId && it.isCreature && it.isTapped }?.let { add("a tapped creature" to with(all + it.id)) }
        battlefield.firstOrNull { it.controller?.id == action.playerId && !it.isCreature && it.id != vehicle }?.let { add("a noncreature" to with(all + it.id)) }
    }
    when (action) {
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
                is ModesChosenResponse -> answer("a mode that isn't there", given.copy(selectedModes = given.selectedModes + -1))
                is TargetsResponse -> answer("a target that isn't there", given.copy(selectedTargets = given.selectedTargets + (0 to listOf(nobody))))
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
        "under \"you can't cast spells\"" to { it.updateEntity(action.playerId) { player -> player.with(CantCastSpellsComponent()) } },
    )
    is PlayLand, is ForetellCard, is PlotCard, is SuspendCardFromHand, is UnlockRoomDoor, is SaddleMount, is PutCompanionIntoHand -> listOf("in an upkeep" to ::upkeep)
    is ActivateAbility, is CrewVehicle, is CycleCard, is TypecycleCard -> listOf(
        "in an upkeep" to ::upkeep,
        "under \"abilities can't be activated\"" to {
            driver.replaceState(it)
            seats.last().controls(static(PreventActivatedAbilities(GameObjectFilter.Any, anyZone = true)))
            state
        },
    )
    else -> emptyList()
}

private fun upkeep(state: GameState) = state.copy(phase = Phase.BEGINNING, step = Step.UPKEEP)
