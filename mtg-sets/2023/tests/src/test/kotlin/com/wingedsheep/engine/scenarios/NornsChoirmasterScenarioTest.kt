package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NornsChoirmasterScenarioTest : ScenarioTestBase() {

    init {
        test("a commander attack proliferates an opposing poison counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Norn's Choirmaster")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val commander = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(commander) { it.with(CommanderComponent(game.player1Id)) }
            game.state = game.state.updateEntity(game.player2Id) {
                it.with(CountersComponent(mapOf(CounterType.POISON to 3)))
            }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.player2Id)!!.get<CountersComponent>()!!.getCount(CounterType.POISON) shouldBe 4
        }
    }
}
