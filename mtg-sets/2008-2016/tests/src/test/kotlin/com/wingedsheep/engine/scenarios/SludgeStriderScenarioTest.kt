package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sludge Strider (CON #126) — "Whenever another artifact you control enters or leaves the
 * battlefield, you may pay {1}. If you do, target player loses 1 life and you gain 1 life."
 */
class SludgeStriderScenarioTest : ScenarioTestBase() {

    /** Point the trigger at the opponent, then answer the optional {1} payment. */
    private fun TestGame.answerTrigger(pay: Boolean) {
        resolveStack()
        if (getPendingDecision() is ChooseTargetsDecision) selectTargets(listOf(player2Id)).error shouldBe null
        resolveStack()
        withClue("the {1} payment is optional, asked on resolution") {
            getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
        }
        answerYesNo(pay).error shouldBe null
        if (getPendingDecision() is SelectManaSourcesDecision) submitManaSourcesAutoPay().error shouldBe null
        resolveStack()
    }

    init {
        test("another artifact you control entering drains the target player when you pay {1}") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Sludge Strider")
                .withCardInHand(1, "Ornithopter")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ornithopter").error shouldBe null
            game.answerTrigger(pay = true)

            game.isOnBattlefield("Ornithopter") shouldBe true
            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 21
        }

        test("another artifact you control leaving the battlefield also triggers") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Sludge Strider")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardInHand(1, "Shatter")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Shatter", game.findPermanent("Ornithopter")!!).error shouldBe null
            game.answerTrigger(pay = true)

            game.isInGraveyard(1, "Ornithopter") shouldBe true
            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 21
        }

        test("declining to pay {1} does nothing") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Sludge Strider")
                .withCardInHand(1, "Ornithopter")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ornithopter").error shouldBe null
            game.answerTrigger(pay = false)

            game.getLifeTotal(2) shouldBe 20
            game.getLifeTotal(1) shouldBe 20
        }

        test("an opponent's artifact entering does not trigger") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Sludge Strider")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInHand(2, "Ornithopter")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(2, "Ornithopter").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Ornithopter") shouldBe true
            game.hasPendingDecision() shouldBe false
            game.state.stack.isEmpty() shouldBe true
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
