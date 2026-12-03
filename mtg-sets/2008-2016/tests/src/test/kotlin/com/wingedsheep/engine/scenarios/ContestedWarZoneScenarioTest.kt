package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Contested War Zone (MBS #144).
 *
 * "Whenever a creature deals combat damage to you, that creature's controller gains control of
 * this land. {T}: Add {C}. {1}, {T}: Attacking creatures get +1/+0 until end of turn."
 *
 * Under test: the attacking creature's controller takes the land, a blocked attacker takes nothing,
 * and the pump reaches every attacking creature — including an opponent's.
 */
class ContestedWarZoneScenarioTest : ScenarioTestBase() {

    private fun board(withBlocker: Boolean = false) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Contested War Zone")
        .withLandsOnBattlefield(1, "Plains", 1)
        .apply { if (withBlocker) withCardOnBattlefield(1, "Grizzly Bears") }
        .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(2)
        .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        .build()

    init {
        test("a creature that deals you combat damage hands its controller the land") {
            val game = board()
            game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 17
            val zone = game.findPermanent("Contested War Zone")!!
            withClue("the Giant's controller now controls the land") {
                game.state.projectedState.getController(zone) shouldBe game.player2Id
            }
        }

        test("a blocked attacker deals you no damage, so the land stays") {
            val game = board(withBlocker = true)
            game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 20
            val zone = game.findPermanent("Contested War Zone")!!
            game.state.projectedState.getController(zone) shouldBe game.player1Id
        }

        test("the pump reaches every attacking creature, not only yours") {
            val game = board()
            game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldBe null
            game.passPriority() // the attacker passes; the defender gets priority

            val zone = game.findPermanent("Contested War Zone")!!
            val pumpId = cardRegistry.getCard("Contested War Zone")!!.script.activatedAbilities[1].id
            val result = game.execute(ActivateAbility(game.player1Id, zone, pumpId))
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            val giant = game.findPermanent("Hill Giant")!!
            game.state.projectedState.getPower(giant) shouldBe 4
        }
    }
}
