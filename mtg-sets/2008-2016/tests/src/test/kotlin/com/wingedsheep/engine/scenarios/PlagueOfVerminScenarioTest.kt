package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Plague of Vermin (SHM) — "Starting with you, each player may pay any amount of life. Repeat this
 * process until no one pays life. Each player creates a 1/1 black Rat creature token for each 1 life
 * they paid this way." Proves the per-player tally (`storePlayer(times = X)` read back by
 * `tallyIn`) across repeated rounds, and that the process ends only after a full round of declines.
 */
class PlagueOfVerminScenarioTest : ScenarioTestBase() {

    private fun plagueGame() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Plague of Vermin")
        .withLandsOnBattlefield(1, "Swamp", 7)
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.pay(expectedPayer: EntityId, life: Int) {
        val decision = getPendingDecision()
        decision.shouldBeInstanceOf<ChooseNumberDecision>()
        withClue("the next payer in the round") { decision.playerId shouldBe expectedPayer }
        chooseNumber(life).error shouldBe null
    }

    private fun TestGame.ratsOf(playerId: EntityId): Int =
        findAllPermanents("Rat Token").count { state.projectedState.getController(it) == playerId }

    init {
        context("Plague of Vermin") {

            test("rounds repeat until everyone declines; each player gets a Rat per life paid in total") {
                val game = plagueGame()
                game.castSpell(1, "Plague of Vermin").error shouldBe null
                game.resolveStack()

                // Round 1: caster pays 2, opponent declines.
                game.pay(game.player1Id, 2)
                game.pay(game.player2Id, 0)
                withClue("someone paid, so a second round starts with the caster") {
                    game.ratsOf(game.player1Id) shouldBe 0
                }
                // Round 2: caster declines, opponent (who declined before) now pays 3.
                game.pay(game.player1Id, 0)
                game.pay(game.player2Id, 3)
                // Round 3: caster pays 1 more, opponent declines.
                game.pay(game.player1Id, 1)
                game.pay(game.player2Id, 0)
                // Round 4: nobody pays — the process ends.
                game.pay(game.player1Id, 0)
                game.pay(game.player2Id, 0)

                game.getPendingDecision() shouldBe null
                game.getLifeTotal(1) shouldBe 17
                game.getLifeTotal(2) shouldBe 17
                withClue("tokens are counted per player across every round") {
                    game.ratsOf(game.player1Id) shouldBe 3
                    game.ratsOf(game.player2Id) shouldBe 3
                }
            }

            test("the ceiling of each payment is the payer's current life total") {
                val game = plagueGame()
                game.castSpell(1, "Plague of Vermin").error shouldBe null
                game.resolveStack()

                game.pay(game.player1Id, 15)
                game.pay(game.player2Id, 0)
                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<ChooseNumberDecision>()
                decision.maxValue shouldBe 5
            }

            test("if nobody pays in the first round, nothing happens") {
                val game = plagueGame()
                game.castSpell(1, "Plague of Vermin").error shouldBe null
                game.resolveStack()

                game.pay(game.player1Id, 0)
                game.pay(game.player2Id, 0)

                game.getPendingDecision() shouldBe null
                game.findAllPermanents("Rat Token").size shouldBe 0
                game.getLifeTotal(1) shouldBe 20
            }
        }
    }
}
