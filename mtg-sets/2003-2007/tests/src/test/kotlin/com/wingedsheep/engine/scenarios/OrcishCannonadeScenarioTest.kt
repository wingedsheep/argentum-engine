package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Orcish Cannonade (TSP #172).
 *
 * "Orcish Cannonade deals 2 damage to any target and 3 damage to you. Draw a card."
 *
 * Under test: 2 to the target, 3 to the caster, and a draw; targeting yourself takes all 5; and an
 * illegal target on resolution stops the whole spell — no 3 damage to you and no draw (2021-03-19
 * ruling).
 */
class OrcishCannonadeScenarioTest : ScenarioTestBase() {

    private fun board(vararg alsoInHand: String): TestGame {
        var builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Orcish Cannonade")
            .withLandsOnBattlefield(1, "Mountain", 4)
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        alsoInHand.forEach { builder = builder.withCardInHand(1, it) }
        repeat(3) { builder = builder.withCardInLibrary(1, "Mountain") }
        repeat(3) { builder = builder.withCardInLibrary(2, "Forest") }
        return builder.build()
    }

    init {
        test("deals 2 to the target player, 3 to you, and draws a card") {
            val game = board()
            game.castSpellTargetingPlayer(1, "Orcish Cannonade", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 17
            withClue("Cannonade left the hand; the drawn card replaced it") { game.handSize(1) shouldBe 1 }
        }

        test("kills a creature target") {
            val game = board()
            game.castSpell(1, "Orcish Cannonade", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 17
            game.handSize(1) shouldBe 1
        }

        test("targeting yourself deals all 5 to you") {
            val game = board()
            game.castSpellTargetingPlayer(1, "Orcish Cannonade", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 15
            game.getLifeTotal(2) shouldBe 20
        }

        test("an illegal target on resolution means no damage to you and no draw") {
            val game = board("Shock")
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Orcish Cannonade", bears).error shouldBe null
            // Holding priority, Shock the Bears first so the Cannonade's only target is gone.
            game.castSpell(1, "Shock", bears).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            withClue("the Cannonade didn't resolve: no 3 damage to you") { game.getLifeTotal(1) shouldBe 20 }
            withClue("and no card drawn") { game.handSize(1) shouldBe 0 }
            game.isInGraveyard(1, "Orcish Cannonade") shouldBe true
        }
    }
}
