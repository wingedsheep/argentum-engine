package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Mantle of Leadership (PLC #9): any player's creature entering gives the enchanted creature +2/+2
 * until end of turn.
 */
class MantleOfLeadershipScenarioTest : ScenarioTestBase() {

    init {
        test("flashes in, then each creature that enters pumps the enchanted creature until end of turn") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(2, "Mantle of Leadership")
                .withLandsOnBattlefield(2, "Plains", 2)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardsInHand(1, "Grizzly Bears", 2)
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            fun power() = game.state.projectedState.getPower(giant)

            game.passPriority()
            withClue("flash: castable on the opponent's turn") {
                game.castSpell(2, "Mantle of Leadership", giant).error shouldBe null
            }
            game.resolveStack()
            game.isOnBattlefield("Mantle of Leadership") shouldBe true
            power() shouldBe 3

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            withClue("an opponent's creature triggers it") { power() shouldBe 5 }

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            withClue("each entry adds another +2/+2") { power() shouldBe 7 }

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            withClue("until end of turn") { power() shouldBe 3 }
        }
    }
}
