package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scalpelexis (JUD #50) — "Whenever this creature deals combat damage to a player, that player
 * exiles the top four cards of their library. If two or more of those cards have the same name,
 * repeat this process."
 *
 * The repeat condition compares each pass's distinct names against its card count, so these pin
 * that a pass of four different names stops the loop, a pass holding a matching pair repeats it,
 * and an emptied library ends it rather than looping forever.
 */
class ScalpelexisScenarioTest : ScenarioTestBase() {

    private fun connect(library: List<String>): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Scalpelexis", summoningSickness = false)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        library.forEach { builder.withCardInLibrary(2, it) }
        val game = builder.build()

        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Scalpelexis" to 2)).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareNoBlockers()
        game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        return game
    }

    private fun TestGame.exileSize(): Int = state.getExile(player2Id).size

    init {
        context("Scalpelexis") {
            test("four different names: exiles four and stops") {
                val game = connect(
                    listOf("Forest", "Island", "Mountain", "Swamp", "Forest", "Forest", "Island", "Island")
                )

                withClue("only the top four are exiled — the next four (with pairs) stay put") {
                    game.exileSize() shouldBe 4
                    game.librarySize(2) shouldBe 4
                }
            }

            test("a matching pair repeats the process until a pass has no pair") {
                val game = connect(
                    listOf(
                        "Forest", "Forest", "Island", "Mountain", // pair -> repeat
                        "Swamp", "Plains", "Island", "Mountain", // no pair -> stop
                        "Grizzly Bears", "Grizzly Bears",
                    )
                )

                withClue("two passes of four exiled; the last two cards remain") {
                    game.exileSize() shouldBe 8
                    game.librarySize(2) shouldBe 2
                }
            }

            test("the loop ends once the library runs out") {
                val game = connect(List(6) { "Forest" })

                withClue("pass one exiles four Forests, pass two the last two, pass three nothing") {
                    game.exileSize() shouldBe 6
                    game.librarySize(2) shouldBe 0
                }
            }
        }
    }
}
