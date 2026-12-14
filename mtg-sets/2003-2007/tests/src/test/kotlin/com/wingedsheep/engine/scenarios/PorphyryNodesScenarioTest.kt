package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Porphyry Nodes (PLC) — two rulings: an indestructible creature still counts for the least power but
 * can't be the one destroyed, and blinking the only creature triggers the sacrifice. The rest of the
 * script is shared with Drop of Honey and covered by its test.
 */
class PorphyryNodesScenarioTest : ScenarioTestBase() {

    /** Porphyry Nodes plus [mine] and [theirs], advanced to its controller's upkeep and resolved. */
    private fun resolveUpkeep(mine: List<String>, theirs: List<String>): TestGame {
        var builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Porphyry Nodes")
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        mine.forEach { builder = builder.withCardOnBattlefield(1, it) }
        theirs.forEach { builder = builder.withCardOnBattlefield(2, it) }
        repeat(5) { builder = builder.withCardInLibrary(1, "Forest").withCardInLibrary(2, "Forest") }
        val game = builder.build()

        game.passUntilPhase(Phase.ENDING, Step.END)
        game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        game.resolveStack()
        return game
    }

    init {
        context("Porphyry Nodes and indestructible creatures") {
            test("a tie offers only the creatures without indestructible") {
                val game = resolveUpkeep(
                    mine = listOf("Darksteel Myr", "Ornithopter"),
                    theirs = listOf("Wall of Wood", "Grizzly Bears")
                )

                val ornithopter = game.findPermanent("Ornithopter")!!
                val wall = game.findPermanent("Wall of Wood")!!
                val decision = game.getPendingDecision() as SelectCardsDecision
                decision.playerId shouldBe game.player1Id
                decision.options shouldContainExactlyInAnyOrder listOf(ornithopter, wall)
                decision.minSelections shouldBe 1
                decision.maxSelections shouldBe 1

                game.selectCards(listOf(wall)).error shouldBe null

                game.isInGraveyard(2, "Wall of Wood") shouldBe true
                game.isOnBattlefield("Ornithopter") shouldBe true
                game.isOnBattlefield("Darksteel Myr") shouldBe true
                game.isOnBattlefield("Grizzly Bears") shouldBe true
            }

            test("tied with one indestructible creature, the other is destroyed without a choice") {
                val game = resolveUpkeep(
                    mine = listOf("Ornithopter"),
                    theirs = listOf("Darksteel Myr", "Grizzly Bears")
                )

                game.hasPendingDecision() shouldBe false
                game.isInGraveyard(1, "Ornithopter") shouldBe true
                game.isOnBattlefield("Darksteel Myr") shouldBe true
                game.isOnBattlefield("Grizzly Bears") shouldBe true
            }

            test("if every least-power creature is indestructible, nothing is destroyed") {
                val game = resolveUpkeep(
                    mine = listOf("Grizzly Bears"),
                    theirs = listOf("Darksteel Myr")
                )

                game.hasPendingDecision() shouldBe false
                game.isOnBattlefield("Darksteel Myr") shouldBe true
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.isOnBattlefield("Porphyry Nodes") shouldBe true
            }
        }

        context("Porphyry Nodes and a board that is empty only for a moment") {
            fun blinkBoard(vararg others: String): TestGame {
                var builder = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Porphyry Nodes")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInHand(1, "Momentary Blink")
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                others.forEach { builder = builder.withCardOnBattlefield(2, it) }
                val game = builder.build()
                game.castSpell(1, "Momentary Blink", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.resolveStack()
                return game
            }

            test("blinking the only creature sacrifices it, though the creature is back") {
                val game = blinkBoard()
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.isInGraveyard(1, "Porphyry Nodes") shouldBe true
            }

            test("blinking one of two creatures doesn't") {
                val game = blinkBoard("Wall of Wood")
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.isOnBattlefield("Porphyry Nodes") shouldBe true
            }
        }
    }
}
