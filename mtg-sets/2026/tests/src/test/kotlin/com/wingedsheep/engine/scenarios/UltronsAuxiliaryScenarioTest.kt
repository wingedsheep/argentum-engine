package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UltronsAuxiliaryScenarioTest : ScenarioTestBase() {

    init {
        test("destroying another artifact triggers exactly once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ultron's Auxiliary")
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardInHand(1, "Shatter")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val auxiliary = game.findPermanent("Ultron's Auxiliary")!!
            game.castSpell(1, "Shatter", game.findPermanent("Sol Ring")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(auxiliary) shouldBe 2
        }

        test("artifact cards from the library trigger separately") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ultron's Auxiliary")
                .withCardInHand(1, "Tome Scour")
                .withLandsOnBattlefield(1, "Island", 1)
                .apply { repeat(3) { withCardInLibrary(1, "Forest") } }
                .withCardInLibrary(1, "Sol Ring")
                .withCardInLibrary(1, "Arcane Signet")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val auxiliary = game.findPermanent("Ultron's Auxiliary")!!
            game.castSpellTargetingPlayer(1, "Tome Scour", 1).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(auxiliary) shouldBe 3
        }
    }
}
