package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class InfiniteHourglassScenarioTest : ScenarioTestBase() {
    init {
        test("both sides benefit and an opponent can remove a time counter during upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Infinite Hourglass")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()
            val glass = game.findPermanent("Infinite Hourglass")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            val activate = ActivateAbility(
                game.player1Id, glass, cardRegistry.getCard("Infinite Hourglass")!!.script.activatedAbilities.single().id
            )
            (game.execute(activate).error != null) shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 4
            game.state.projectedState.getPower(bears) shouldBe 3
            game.passPriority()
            game.execute(activate).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 2
            game.state.projectedState.getPower(giant) shouldBe 3
        }
    }
}
