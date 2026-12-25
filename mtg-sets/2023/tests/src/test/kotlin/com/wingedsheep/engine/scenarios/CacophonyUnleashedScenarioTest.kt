package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CacophonyUnleashedScenarioTest : ScenarioTestBase() {

    init {
        test("the cast trigger destroys ordinary creatures and constellation animates the enchantment") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Cacophony Unleashed")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Cacophony Unleashed").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            val nightmare = game.findPermanent("Cacophony Unleashed")!!
            val projected = game.state.projectedState
            projected.getPower(nightmare) shouldBe 6
            projected.hasKeyword(nightmare, Keyword.MENACE) shouldBe true
            projected.hasKeyword(nightmare, Keyword.DEATHTOUCH) shouldBe true
        }
    }
}
