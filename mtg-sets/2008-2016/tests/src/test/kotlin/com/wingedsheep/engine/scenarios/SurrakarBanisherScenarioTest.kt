package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Surrakar Banisher (WWK #39) — {4}{U} Creature — Surrakar, 3/3.
 *
 * "When this creature enters, you may return target tapped creature to its owner's hand."
 *
 * Proves: only tapped creatures are legal targets; accepting bounces the target to its owner's
 * hand, declining leaves it on the battlefield.
 */
class SurrakarBanisherScenarioTest : ScenarioTestBase() {

    init {
        fun game() = scenario()
            .withPlayers("Player1", "Player2")
            .withLandsOnBattlefield(1, "Island", 5)
            .withCardInHand(1, "Surrakar Banisher")
            .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
            .withCardOnBattlefield(2, "Savannah Lions")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun ScenarioTestBase.TestGame.castAndTargetBears() {
            castSpell(1, "Surrakar Banisher").error shouldBe null
            if (getPendingDecision() is SelectManaSourcesDecision) submitManaSourcesAutoPay()
            resolveStack()

            val bears = findPermanent("Grizzly Bears")!!
            val decision = getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            decision.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(bears)
            selectTargets(listOf(bears)).error shouldBe null
            resolveStack()
            getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
        }

        context("Surrakar Banisher enters trigger") {

            test("accepting returns the tapped creature to its owner's hand") {
                val game = game()
                game.castAndTargetBears()
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                game.isInHand(2, "Grizzly Bears") shouldBe true
                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isOnBattlefield("Savannah Lions") shouldBe true
            }

            test("declining leaves the tapped creature on the battlefield") {
                val game = game()
                game.castAndTargetBears()
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.isInHand(2, "Grizzly Bears") shouldBe false
            }
        }
    }
}
