package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Minions' Murmurs — Cards and life both scale with your own creatures only. */
class MinionsMurmursScenarioTest : ScenarioTestBase() {

    private fun ScenarioBuilder.withCardsInLibraries(n: Int): ScenarioBuilder {
        repeat(n) { withCardInLibrary(1, "Island").withCardInLibrary(2, "Island") }
        return this
    }

    init {
        test("two creatures draw two cards and cost two life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Wind Drake")
                .withCardInHand(1, "Minions' Murmurs")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardsInLibraries(5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Minions' Murmurs").error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
            game.getLifeTotal(1) shouldBe 18
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
