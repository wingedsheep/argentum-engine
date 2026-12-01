package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mortis Dogs (NPH #66) — {3}{B} Creature — Phyrexian Dog, 2/2.
 *
 *   Whenever this creature attacks, it gets +2/+0 until end of turn.
 *   When this creature dies, target player loses life equal to its power.
 */
class MortisDogsScenarioTest : ScenarioTestBase() {

    private fun TestGame.boltDogsAndTargetOpponent() {
        val dogs = findPermanent("Mortis Dogs")!!
        val cast = castSpell(1, "Lightning Bolt", dogs)
        withClue("Bolt should cast: ${cast.error}") { cast.error shouldBe null }
        resolveStack()
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
        submitDecision(TargetsResponse(decision.id, mapOf(0 to listOf(player2Id)))).error shouldBe null
        resolveStack()
    }

    init {
        context("Mortis Dogs") {
            test("dying outside combat makes the target player lose 2") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Mortis Dogs")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.boltDogsAndTargetOpponent()

                game.isInGraveyard(1, "Mortis Dogs") shouldBe true
                game.getLifeTotal(2) shouldBe 18
            }

            test("dying after attacking uses its pumped power of 4") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Mortis Dogs", summoningSickness = false)
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    .build()
                val dogs = game.findPermanent("Mortis Dogs")!!

                game.declareAttackers(mapOf("Mortis Dogs" to 2)).error shouldBe null
                game.resolveStack()
                withClue("the attack trigger makes it a 4/2") {
                    game.state.projectedState.getPower(dogs) shouldBe 4
                }

                game.boltDogsAndTargetOpponent()

                game.isInGraveyard(1, "Mortis Dogs") shouldBe true
                game.getLifeTotal(2) shouldBe 16
            }
        }
    }
}
