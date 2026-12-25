package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DragonsSmileScenarioTest : ScenarioTestBase() {

    init {
        test("a crewed vehicle exiles four cards on contact") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dragon's Smile")
                .withCardOnBattlefield(1, "Hill Giant")
                .apply { repeat(6) { withCardInLibrary(2, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val vehicle = game.findPermanent("Dragon's Smile")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.execute(com.wingedsheep.engine.core.CrewVehicle(game.player1Id, vehicle, listOf(giant))).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Dragon's Smile" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.librarySize(2) shouldBe 2
        }
    }
}
