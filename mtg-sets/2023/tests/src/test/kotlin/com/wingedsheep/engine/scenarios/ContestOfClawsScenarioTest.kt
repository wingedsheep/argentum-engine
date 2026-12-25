package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ContestOfClawsScenarioTest : ScenarioTestBase() {

    init {
        test("no excess damage means no discovery") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Contest of Claws")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 2)
                .apply { repeat(3) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val spell = game.findCardsInHand(1, "Contest of Claws").single()
            game.execute(CastSpell(
                game.player1Id, spell,
                listOf("Grizzly Bears", "Hill Giant").map { ChosenTarget.Permanent(game.findPermanent(it)!!) }
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.findCardsInLibrary(1, "Forest").size shouldBe 3
        }
    }
}
