package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Hand of the Praetors (SOM #66) — {3}{B} 3/2 Phyrexian Zombie with infect.
 *
 * "Other creatures you control with infect get +1/+1. Whenever you cast a creature spell with
 * infect, target player gets a poison counter."
 *
 * Covers the two filters the snapshot can't exercise: the lord pumps only *other* infect
 * creatures, and the cast trigger reads infect off a spell on the stack — firing for an infect
 * creature spell, not for a creature spell without it.
 */
class HandOfThePraetorsScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Hand of the Praetors")
        .withCardOnBattlefield(1, "Septic Rats")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardInHand(1, "Blackcleave Goblin")
        .withCardInHand(1, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Swamp", 4)
        .withLandsOnBattlefield(1, "Forest", 2)
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.poison(playerNumber: Int): Int {
        val id = if (playerNumber == 1) player1Id else player2Id
        return state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0
    }

    init {
        test("other creatures you control with infect get +1/+1; the Hand and non-infect creatures don't") {
            val game = board()
            val p = game.state.projectedState

            val hand = game.findPermanent("Hand of the Praetors")!!
            val rats = game.findPermanent("Septic Rats")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            withClue("Hand of the Praetors doesn't pump itself") {
                p.getPower(hand) shouldBe 3
                p.getToughness(hand) shouldBe 2
            }
            withClue("another infect creature gets +1/+1") {
                p.getPower(rats) shouldBe 3
                p.getToughness(rats) shouldBe 3
            }
            withClue("a creature without infect is unaffected") {
                p.getPower(bears) shouldBe 2
                p.getToughness(bears) shouldBe 2
            }
        }

        test("casting a creature spell with infect gives target player a poison counter") {
            val game = board()

            game.castSpell(1, "Blackcleave Goblin").error shouldBe null
            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(game.player2Id)).error shouldBe null

            game.state.stack.size shouldBe 2
            game.resolveStack()

            game.poison(2) shouldBe 1
            val goblin = game.findPermanent("Blackcleave Goblin")!!
            withClue("the Goblin enters as a 3/2 under the Hand") {
                game.state.projectedState.getPower(goblin) shouldBe 3
                game.state.projectedState.getToughness(goblin) shouldBe 2
            }
        }

        test("casting a creature spell without infect doesn't trigger") {
            val game = board()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            withClue("no trigger targets anything") { game.getPendingDecision() shouldBe null }
            game.state.stack.size shouldBe 1
            game.resolveStack()

            game.poison(2) shouldBe 0
        }
    }
}
