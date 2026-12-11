package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Stomping Slabs (MOR #107) — reveal the top seven, put them on the bottom in any order, and deal
 * 7 damage to the chosen target only if a card named Stomping Slabs was among the seven.
 */
class StompingSlabsScenarioTest : ScenarioTestBase() {

    init {
        context("Stomping Slabs") {

            fun build(slabsDepth: Int): TestGame {
                val builder = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Stomping Slabs")
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                // Eight library cards, top first: a second Stomping Slabs at [slabsDepth], Forests elsewhere.
                for (i in 1..8) {
                    builder.withCardInLibrary(1, if (i == slabsDepth) "Stomping Slabs" else "Forest")
                }
                return builder.build()
            }

            fun castAtBobAndResolve(game: TestGame) {
                game.castSpellTargetingPlayer(1, "Stomping Slabs", 2).error shouldBe null
                game.resolveStack()
                // "in any order" — the caster orders the seven; keep the revealed order.
                if (game.getPendingDecision() is ReorderLibraryDecision) game.keepLibraryOrder()
                game.getPendingDecision() shouldBe null
            }

            test("a Stomping Slabs among the top seven deals 7 damage to the target") {
                val game = build(slabsDepth = 7)
                val library = game.state.getLibrary(game.player1Id)
                val topSeven = library.take(7)
                val eighth = library[7]

                castAtBobAndResolve(game)

                game.getLifeTotal(2) shouldBe 13
                val after = game.state.getLibrary(game.player1Id)
                withClue("the unrevealed eighth card is now on top; the seven went to the bottom") {
                    after.first() shouldBe eighth
                    after.drop(1) shouldContainExactlyInAnyOrder topSeven
                }
                game.isInGraveyard(1, "Stomping Slabs") shouldBe true
            }

            test("a Stomping Slabs eighth from the top isn't revealed — no damage") {
                val game = build(slabsDepth = 8)
                val library = game.state.getLibrary(game.player1Id)
                val topSeven = library.take(7)
                val slabs = library[7]

                castAtBobAndResolve(game)

                game.getLifeTotal(2) shouldBe 20
                val after = game.state.getLibrary(game.player1Id)
                after.first() shouldBe slabs
                after.drop(1) shouldContainExactlyInAnyOrder topSeven
            }
        }
    }
}
