package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Grave Peril (FUT #67) — "When a nonblack creature enters, sacrifice this enchantment. If you do,
 * destroy that creature."
 *
 * The sacrifice is part of the resolving trigger, and the destroy is gated on it: a Grave Peril
 * that has already left the battlefield destroys nothing.
 */
class GravePerilScenarioTest : ScenarioTestBase() {

    init {
        context("Grave Peril") {

            test("an opponent's nonblack creature entering costs Grave Peril and the creature") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Grave Peril")
                    .withCardInHand(2, "Grizzly Bears")
                    .withLandsOnBattlefield(2, "Forest", 2)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(2, "Grizzly Bears").error shouldBe null
                game.resolveStack()

                withClue("Grave Peril is sacrificed") {
                    game.isOnBattlefield("Grave Peril") shouldBe false
                    game.isInGraveyard(1, "Grave Peril") shouldBe true
                }
                withClue("the entering creature is destroyed") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe false
                    game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                }
            }

            test("a black creature entering does not trigger it") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Grave Peril")
                    .withCardInHand(1, "Typhoid Rats")
                    .withLandsOnBattlefield(1, "Swamp", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Typhoid Rats").error shouldBe null
                game.resolveStack()

                game.state.stack.size shouldBe 0
                game.isOnBattlefield("Grave Peril") shouldBe true
                game.isOnBattlefield("Typhoid Rats") shouldBe true
            }

            test("if Grave Peril is gone before the trigger resolves, the creature survives") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Grave Peril")
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardInHand(1, "Disenchant")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Grizzly Bears").error shouldBe null
                // Both players pass: the Bears resolve and Grave Peril's trigger goes on the stack.
                game.passPriority().error shouldBe null
                game.passPriority().error shouldBe null
                withClue("the trigger is waiting on the stack") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                    game.state.stack.size shouldBe 1
                }

                val peril = game.findPermanent("Grave Peril")!!
                game.castSpell(1, "Disenchant", peril).error shouldBe null
                game.resolveStack()

                game.state.stack.size shouldBe 0
                game.isInGraveyard(1, "Grave Peril") shouldBe true
                withClue("no sacrifice happened, so nothing is destroyed") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                }
            }
        }
    }
}
