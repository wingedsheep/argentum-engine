package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Malfegor (CON #117) — "When Malfegor enters, discard your hand. Each opponent sacrifices a
 * creature of their choice for each card discarded this way."
 *
 * The edict count is linked to the discard: it reads the size of the hand that was just
 * discarded, so an empty hand means no sacrifice at all.
 */
class MalfegorScenarioTest : ScenarioTestBase() {

    init {
        test("discarding two cards makes each opponent sacrifice two creatures of their choice") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Malfegor")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Swamp")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Raging Goblin")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Malfegor").error shouldBe null
            game.resolveStack()

            withClue("the controller's whole hand is discarded") {
                game.state.getHand(game.player1Id).size shouldBe 0
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.isInGraveyard(1, "Swamp") shouldBe true
            }
            withClue("the opponent chooses which creatures to sacrifice") {
                game.hasPendingDecision() shouldBe true
                game.state.pendingDecision!!.playerId shouldBe game.player2Id
            }
            game.selectCards(
                listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Hill Giant")!!)
            ).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            withClue("two cards discarded, so two creatures sacrificed; only opponents sacrifice") {
                game.isOnBattlefield("Raging Goblin") shouldBe true
                game.isOnBattlefield("Savannah Lions") shouldBe true
                game.isOnBattlefield("Malfegor") shouldBe true
            }
        }

        test("with an empty hand nothing is discarded and no opponent sacrifices") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Malfegor")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Malfegor").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}
