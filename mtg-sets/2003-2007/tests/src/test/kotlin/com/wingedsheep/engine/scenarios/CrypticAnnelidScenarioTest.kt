package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Cryptic Annelid — Three separate scries, not one scry 6. */
class CrypticAnnelidScenarioTest : ScenarioTestBase() {

    private fun ScenarioBuilder.withCardsInLibraries(n: Int): ScenarioBuilder {
        repeat(n) { withCardInLibrary(1, "Island").withCardInLibrary(2, "Island") }
        return this
    }

    init {
        test("entering scries 1, then 2, then 3") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Cryptic Annelid")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardsInLibraries(6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Cryptic Annelid").error shouldBe null
            game.resolveStack()
            val looks = mutableListOf<Int>()
            while (true) {
                when (val decision = game.state.pendingDecision ?: break) {
                    is SelectCardsDecision -> {
                        looks += decision.options.size
                        game.skipSelection().error shouldBe null
                    }
                    is ReorderLibraryDecision -> game.keepLibraryOrder().error shouldBe null
                    else -> error("unexpected decision $decision")
                }
            }
            looks shouldBe listOf(1, 2, 3)
            game.librarySize(1) shouldBe 6
        }
    }
}
