package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Thought Gorger (ROE #129) — enters with a +1/+1 counter per card in hand and discards the hand
 * if it did; leaving the battlefield draws a card per +1/+1 counter it last had.
 */
class ThoughtGorgerScenarioTest : ScenarioTestBase() {
    init {
        fun game() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Thought Gorger")
            .withCardInHand(1, "Grizzly Bears")
            .withCardInHand(1, "Forest")
            .withCardInHand(2, "Unsummon")
            .withLandsOnBattlefield(1, "Swamp", 4)
            .withLandsOnBattlefield(2, "Island", 1)
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(2, "Island")
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.plusCounters(): Int {
            val gorger = findPermanent("Thought Gorger")!!
            return state.getEntity(gorger)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0
        }

        test("enters with a counter per card in hand, then discards the counted hand") {
            val game = game()
            game.castSpell(1, "Thought Gorger").error shouldBe null
            game.resolveStack()

            withClue("two cards were in hand as the trigger resolved") { game.plusCounters() shouldBe 2 }
            game.handSize(1) shouldBe 0
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Forest") shouldBe true
            val gorger = game.findPermanent("Thought Gorger")!!
            game.state.projectedState.getPower(gorger) shouldBe 4
        }

        test("leaving the battlefield draws a card for each +1/+1 counter it had") {
            val game = game()
            game.castSpell(1, "Thought Gorger").error shouldBe null
            game.resolveStack()
            val gorger = game.findPermanent("Thought Gorger")!!

            game.passPriority().error shouldBe null
            game.castSpell(2, "Unsummon", gorger).error shouldBe null
            game.resolveStack()

            withClue("Gorger back in hand plus two cards drawn from its last-known two counters") {
                game.isInHand(1, "Thought Gorger") shouldBe true
                game.handSize(1) shouldBe 3
            }
        }

        test("if it leaves before the enters trigger resolves, no counters and the hand is kept") {
            val game = game()
            game.castSpell(1, "Thought Gorger").error shouldBe null
            // Both players pass: the creature spell resolves and its enters trigger goes on the stack.
            game.passPriority().error shouldBe null
            game.passPriority().error shouldBe null
            val gorger = game.findPermanent("Thought Gorger")!!
            withClue("the enters trigger is waiting on the stack") { game.state.stack.size shouldBe 1 }

            game.passPriority().error shouldBe null
            game.castSpell(2, "Unsummon", gorger).error shouldBe null
            game.resolveStack()

            withClue("no counters were placed, so nothing was discarded and nothing was drawn") {
                game.isInHand(1, "Grizzly Bears") shouldBe true
                game.isInHand(1, "Forest") shouldBe true
                game.isInHand(1, "Thought Gorger") shouldBe true
                game.handSize(1) shouldBe 3
                game.graveyardSize(1) shouldBe 0
            }
        }
    }
}
