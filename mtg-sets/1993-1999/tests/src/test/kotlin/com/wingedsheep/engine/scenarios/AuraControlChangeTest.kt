package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

/** Control taken by an Aura's static ability is announced like any other control change. */
class AuraControlChangeTest : ScenarioTestBase() {

    private fun TestGame.resolveAndCollect(): List<Pair<String, String>> = resolveStack()
        .flatMap { it.events }.filterIsInstance<ControlChangedEvent>()
        .map { it.oldControllerId.value to it.newControllerId.value }

    init {
        test("gaining control through an Aura and losing it with the Aura each announce one change") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Control Magic").withLandsOnBattlefield(1, "Island", 4)
                .withCardInHand(1, "Disenchant").withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val me = game.player1Id
            val opponent = game.player2Id

            game.castSpell(1, "Control Magic", bears).error shouldBe null
            game.resolveAndCollect() shouldBe listOf(opponent.value to me.value)
            game.state.projectedState.getController(bears) shouldBe me
            // It came under its new controller's control this turn (CR 302.6).
            game.state.getEntity(bears)!!.has<SummoningSicknessComponent>() shouldBe true

            game.castSpell(1, "Disenchant", game.findPermanent("Control Magic")!!).error shouldBe null
            game.resolveAndCollect() shouldBe listOf(me.value to opponent.value)
            game.state.projectedState.getController(bears) shouldBe opponent
        }
    }
}
