package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.fut.cards.CharRumbler
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Char-Rumbler (FUT #96) — {2}{R}{R} Creature — Elemental, -1/3.
 *   Double strike
 *   {R}: This creature gets +1/+0 until end of turn.
 *
 * Pins the printed negative base power: one pump only brings it to 0 (still no damage), and
 * power read separately in each combat damage step (pumping after first-strike damage changes
 * the regular hit).
 */
class CharRumblerScenarioTest : ScenarioTestBase() {

    private val pump = CharRumbler.activatedAbilities.single().id

    init {
        fun board() = scenario().withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Char-Rumbler")
            .withLandsOnBattlefield(1, "Mountain", 5)
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.pumpTimes(n: Int) = repeat(n) {
            execute(ActivateAbility(player1Id, findPermanent("Char-Rumbler")!!, pump)).error shouldBe null
            resolveStack()
        }

        fun TestGame.attackUnblocked() {
            passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            declareAttackers(mapOf("Char-Rumbler" to 2)).error shouldBe null
            passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            declareNoBlockers().error shouldBe null
        }

        test("printed power is -1 and an unpumped attack deals no damage") {
            val game = board()
            game.state.projectedState.getPower(game.findPermanent("Char-Rumbler")!!) shouldBe -1
            game.attackUnblocked()
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 20
        }

        test("one pump makes it 0/3, still no damage; two pumps hit for 1 twice") {
            val game = board()
            game.pumpTimes(1)
            game.state.projectedState.getPower(game.findPermanent("Char-Rumbler")!!) shouldBe 0
            game.pumpTimes(1)
            game.state.projectedState.getPower(game.findPermanent("Char-Rumbler")!!) shouldBe 1
            game.attackUnblocked()
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.getLifeTotal(2) shouldBe 18
        }

        test("pumping after first-strike damage changes only the regular hit") {
            val game = board()
            game.pumpTimes(2)
            game.attackUnblocked()
            game.passUntilPhase(Phase.COMBAT, Step.FIRST_STRIKE_COMBAT_DAMAGE)
            withClue("first-strike step deals damage at power 1") { game.getLifeTotal(2) shouldBe 19 }
            game.pumpTimes(2)
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            withClue("regular step deals damage at power 3") { game.getLifeTotal(2) shouldBe 16 }
        }
    }
}
