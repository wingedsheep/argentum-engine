package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GollumObsessedStalkerScenarioTest : ScenarioTestBase() {

    init {
        test("combat history survives a turn boundary and scales the later end step loss") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gollum, Obsessed Stalker")
                .withCardInHand(1, "Chaplain's Blessing")
                .withLandsOnBattlefield(1, "Plains", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .apply { repeat(10) { withCardInLibrary(2, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Gollum, Obsessed Stalker" to 2)).error shouldBe null

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 19
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.castSpell(1, "Chaplain's Blessing").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 14
        }
    }
}
