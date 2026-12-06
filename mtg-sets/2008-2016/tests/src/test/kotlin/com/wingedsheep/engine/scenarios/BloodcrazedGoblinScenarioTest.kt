package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Bloodcrazed Goblin (M11 #125): "This creature can't attack unless an opponent has been dealt
 * damage this turn."
 *
 * The attack restriction reads the per-turn damage tracker at declare-attackers time, so the tests
 * deal (or don't deal) damage in the main phase and then try to declare the Goblin.
 */
class BloodcrazedGoblinScenarioTest : ScenarioTestBase() {

    init {
        context("Bloodcrazed Goblin") {

            fun board() = scenario()
                .withPlayers("Berserker", "Victim")
                .withCardOnBattlefield(1, "Bloodcrazed Goblin", summoningSickness = false)
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            test("can't attack when no opponent has been dealt damage this turn") {
                val game = board()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

                withClue("no damage to an opponent yet, so the declaration is illegal") {
                    game.declareAttackers(mapOf("Bloodcrazed Goblin" to 2)).error shouldNotBe null
                }
            }

            test("can attack after an opponent was dealt damage this turn") {
                val game = board()
                game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
                game.resolveStack()
                game.getLifeTotal(2) shouldBe 17

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

                withClue("the opponent was bolted this turn, so the Goblin may attack") {
                    game.declareAttackers(mapOf("Bloodcrazed Goblin" to 2)).error shouldBe null
                }
            }

            test("damage dealt to its own controller doesn't count") {
                val game = board()
                game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
                game.resolveStack()
                game.getLifeTotal(1) shouldBe 17

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

                withClue("only damage to an opponent unlocks the attack") {
                    game.declareAttackers(mapOf("Bloodcrazed Goblin" to 2)).error shouldNotBe null
                }
            }
        }
    }
}
