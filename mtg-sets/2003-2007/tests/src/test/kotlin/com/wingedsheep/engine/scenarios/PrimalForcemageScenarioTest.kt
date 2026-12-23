package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Primal Forcemage (TSP #212) — "Whenever another creature you control enters, that creature gets
 * +3/+3 until end of turn."
 */
class PrimalForcemageScenarioTest : ScenarioTestBase() {

    init {
        fun board(activePlayer: Int = 1) = scenario().withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Primal Forcemage")
            .withActivePlayer(activePlayer).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.statsOf(id: EntityId) =
            state.projectedState.getPower(id) to state.projectedState.getToughness(id)

        fun TestGame.statsOf(name: String) = statsOf(findPermanent(name)!!)

        // Resolves only the creature spell, leaving the Forcemage's trigger on the stack.
        fun TestGame.castBearsUntilTrigger() {
            castSpell(1, "Grizzly Bears").error shouldBe null
            passPriority().error shouldBe null
            passPriority().error shouldBe null
            isOnBattlefield("Grizzly Bears") shouldBe true
            withClue("the trigger is waiting, with no target to choose") {
                state.pendingDecision shouldBe null
                state.stack.size shouldBe 1
            }
            statsOf("Grizzly Bears") shouldBe (2 to 2)
        }

        test("the entering creature, and only it, gets +3/+3 until end of turn") {
            val game = board()
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()

            game.castBearsUntilTrigger()
            game.resolveStack()

            game.statsOf("Grizzly Bears") shouldBe (5 to 5)
            game.statsOf("Primal Forcemage") shouldBe (2 to 2)
            game.statsOf("Hill Giant") shouldBe (3 to 3)

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.statsOf("Grizzly Bears") shouldBe (2 to 2)
        }

        test("the Forcemage does not pump itself, but a second one is pumped by the first") {
            val game = board()
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(1, "Primal Forcemage")
                .build()
            val first = game.findPermanent("Primal Forcemage")!!

            game.castSpell(1, "Primal Forcemage").error shouldBe null
            game.resolveStack()

            val second = game.findPermanents("Primal Forcemage").single { it != first }
            withClue("only the first one's ability triggers") { game.statsOf(second) shouldBe (5 to 5) }
            game.statsOf(first) shouldBe (2 to 2)
        }

        test("an opponent's creature gets nothing") {
            val game = board(activePlayer = 2)
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardInHand(2, "Grizzly Bears")
                .build()

            game.castSpell(2, "Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.statsOf("Grizzly Bears") shouldBe (2 to 2)
        }

        test("each creature token that enters is pumped") {
            val game = board()
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInHand(1, "Raise the Alarm")
                .build()

            game.castSpell(1, "Raise the Alarm").error shouldBe null
            game.resolveStack()

            game.findPermanents("Soldier Token").map { game.statsOf(it) } shouldBe listOf(4 to 4, 4 to 4)
        }

        test("a creature that dies in response leaves the trigger with nothing to do") {
            val game = board()
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Shock")
                .build()

            game.castBearsUntilTrigger()
            game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.state.stack.isEmpty() shouldBe true
            game.statsOf("Primal Forcemage") shouldBe (2 to 2)
        }

        test("a creature blinked in response is a new object and gets only its own trigger's bonus") {
            val game = board()
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Cloudshift")
                .build()

            game.castBearsUntilTrigger()
            game.castSpell(1, "Cloudshift", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.state.stack.isEmpty() shouldBe true
            game.statsOf("Grizzly Bears") shouldBe (5 to 5)
        }
    }
}
