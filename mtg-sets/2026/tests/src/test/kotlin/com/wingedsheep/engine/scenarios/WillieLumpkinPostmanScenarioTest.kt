package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WillieLumpkinPostmanScenarioTest : ScenarioTestBase() {

    init {
        test("accepting the draw prevents attacking the Postman’s controller next turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Willie Lumpkin, Postman")
                .withCardOnBattlefield(2, "Hill Giant")
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .apply { repeat(5) { withCardInLibrary(2, "Island") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Willie Lumpkin, Postman" to 2)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            val decision = game.getPendingDecision() as YesNoDecision
            decision.playerId shouldBe game.player2Id
            game.handSize(1) shouldBe 1
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.handSize(2) shouldBe 1
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.state.activePlayerId shouldBe game.player2Id
            val attack = game.declareAttackers(mapOf("Hill Giant" to 1))
            (attack.error != null) shouldBe true
        }

        test("declining the draw leaves attacks unrestricted") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Willie Lumpkin, Postman")
                .withCardOnBattlefield(2, "Hill Giant")
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .apply { repeat(5) { withCardInLibrary(2, "Island") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Willie Lumpkin, Postman" to 2)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            val decision = game.getPendingDecision() as YesNoDecision
            decision.playerId shouldBe game.player2Id
            game.handSize(1) shouldBe 1
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.handSize(2) shouldBe 0
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.state.activePlayerId shouldBe game.player2Id
            val attack = game.declareAttackers(mapOf("Hill Giant" to 1))
            (attack.error != null) shouldBe false
        }
    }
}
