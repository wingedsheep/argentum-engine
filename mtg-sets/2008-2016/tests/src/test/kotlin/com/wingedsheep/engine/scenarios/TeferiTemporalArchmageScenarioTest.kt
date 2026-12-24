package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class TeferiTemporalArchmageScenarioTest : ScenarioTestBase() {
    init {
        test("the emblem lets another planeswalker activate during opposing upkeep only once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Teferi, Temporal Archmage")
                .withCardOnBattlefield(1, "Freyalise, Llanowar's Fury")
                .build()
            val teferi = game.findPermanent("Teferi, Temporal Archmage")!!
            val walker = game.findPermanent("Freyalise, Llanowar's Fury")!!
            game.state = game.state.updateEntity(teferi) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 10)) }
            game.state = game.state.updateEntity(walker) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 3)) }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Teferi, Temporal Archmage")!!,
                cardRegistry.getCard("Teferi, Temporal Archmage")!!.activatedAbilities[2].id
            )).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Teferi, Temporal Archmage") shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.state = game.state.copy(priorityPlayerId = game.player1Id)
            val action = ActivateAbility(game.player1Id, walker, cardRegistry.getCard("Freyalise, Llanowar's Fury")!!.activatedAbilities[0].id)
            game.getLegalActions(1).any { (it.action as? ActivateAbility)?.abilityId == action.abilityId } shouldBe true
            game.execute(action).error shouldBe null
            game.resolveStack()
            game.state.getBattlefield(game.player1Id).count { game.state.projectedState.hasSubtype(it, "Elf") } shouldBe 1
            game.state = game.state.copy(priorityPlayerId = game.player1Id)
            game.execute(action).error shouldNotBe null
        }
    }
}
