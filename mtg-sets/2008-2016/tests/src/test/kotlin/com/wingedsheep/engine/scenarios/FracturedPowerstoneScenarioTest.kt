package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.DieRolledEvent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FracturedPowerstoneScenarioTest : ScenarioTestBase() {

    init {
        test("the planar ability taps and resolves without rolling ordinary dice outside Planechase") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Fractured Powerstone")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val stone = game.findPermanent("Fractured Powerstone")!!
            val roll = cardRegistry.getCard("Fractured Powerstone")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, stone, roll.id)).error shouldBe null
            game.state.getEntity(stone)!!.has<TappedComponent>() shouldBe true
            game.resolveStack().flatMap { it.events }.filterIsInstance<DieRolledEvent>().size shouldBe 0
            game.state.stack.isEmpty() shouldBe true
        }
    }
}
