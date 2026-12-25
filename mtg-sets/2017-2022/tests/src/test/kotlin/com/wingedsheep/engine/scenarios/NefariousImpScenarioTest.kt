package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NefariousImpScenarioTest : ScenarioTestBase() {
    init {
        test("a single scry triggers when the Imp dies alongside two other creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nefarious Imp")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Swamp")
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Wrath of God").error shouldBe null
            game.passPriority()
            game.passPriority()
            game.findPermanent("Nefarious Imp") shouldBe null
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.hasPendingDecision() shouldBe true
        }
    }
}
