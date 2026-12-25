package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheBeastDeathlessPrinceScenarioTest : ScenarioTestBase() {

    init {
        test("the cast trigger steals a creature and the Beast enters stunned") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "The Beast, Deathless Prince")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "The Beast, Deathless Prince").error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.selectTargets(listOf(game.findPermanent("Hill Giant")!!))
                game.resolveStack()
            }
            game.state.projectedState.getController(game.findPermanent("Hill Giant")!!) shouldBe game.player1Id
            game.state.getEntity(game.findPermanent("The Beast, Deathless Prince")!!)?.get<CountersComponent>()?.getCount(CounterType.STUN) shouldBe 6
        }
    }
}
