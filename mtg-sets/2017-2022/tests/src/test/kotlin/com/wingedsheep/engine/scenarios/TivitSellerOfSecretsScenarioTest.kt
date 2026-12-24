package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TivitSellerOfSecretsScenarioTest : ScenarioTestBase() {

    init {
        test("the extra vote belongs to the controller and counts before the next voter") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tivit, Seller of Secrets")
                .withLandsOnBattlefield(1, "Island", 4)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Tivit, Seller of Secrets").error shouldBe null
            game.resolveStack()

            fun vote(player: Int, index: Int) {
                val ballot = game.getPendingDecision() as ChooseOptionDecision
                ballot.playerId shouldBe if (player == 1) game.player1Id else game.player2Id
                game.submitDecision(OptionChosenResponse(ballot.id, index)).error shouldBe null
            }
            vote(1, 0)

            vote(1, 1)
            vote(2, 0)
            game.resolveStack()
            game.findPermanents("Clue").size shouldBe 2
            game.findPermanents("Treasure").size shouldBe 1
        }

        test("the controller can pass the additional vote") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tivit, Seller of Secrets")
                .withLandsOnBattlefield(1, "Island", 4)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Tivit, Seller of Secrets").error shouldBe null
            game.resolveStack()

            fun vote(player: Int, index: Int) {
                val ballot = game.getPendingDecision() as ChooseOptionDecision
                ballot.playerId shouldBe if (player == 1) game.player1Id else game.player2Id
                game.submitDecision(OptionChosenResponse(ballot.id, index)).error shouldBe null
            }
            vote(1, 0)

            vote(1, 2)
            vote(2, 1)
            game.resolveStack()
            game.findPermanents("Clue").size shouldBe 1
            game.findPermanents("Treasure").size shouldBe 1
        }
    }
}
