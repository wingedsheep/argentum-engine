package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BoobyTrapScenarioTest : ScenarioTestBase() {
    init {
        test("a later draw in the same turn can trigger the named card") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Booby Trap")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withLandsOnBattlefield(2, "Island", 3)
                .withCardInLibrary(2, "Swamp")
                .withCardInLibrary(2, "Grizzly Bears")
                .withCardInLibrary(2, "Forest")
                .withCardInLibrary(2, "Mountain")
                .withCardInHand(2, "Divination")
                .build()
            game.castSpell(1, "Booby Trap").error shouldBe null
            game.resolveStack()
            val opponent = game.getPendingDecision() as ChooseOptionDecision
            opponent.options.size shouldBe 1
            game.submitDecision(OptionChosenResponse(opponent.id, 0)).error shouldBe null
            game.resolveStack()
            val name = game.getPendingDecision() as ChooseOptionDecision
            name.options.contains("Island") shouldBe false
            game.submitDecision(OptionChosenResponse(name.id, name.options.indexOf("Grizzly Bears"))).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.BEGINNING, Step.DRAW)
            game.resolveStack()
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 20
            game.castSpell(2, "Divination").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Booby Trap") shouldBe true
            game.getLifeTotal(2) shouldBe 10
        }
    }
}
