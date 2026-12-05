package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Caustic Crawler (WWK #54) — {3}{B}{B} Creature — Insect, 4/3.
 *
 * "Landfall — Whenever a land you control enters, you may have target creature get -1/-1 until end
 *  of turn."
 *
 * Proves: a land drop puts the trigger on the stack with a creature target; accepting the "may"
 * shrinks the target, declining leaves it untouched.
 */
class CausticCrawlerScenarioTest : ScenarioTestBase() {

    init {
        fun game() = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Caustic Crawler")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardInHand(1, "Swamp")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun ScenarioTestBase.TestGame.landfallTargeting(name: String) {
            val swamp = findCardsInHand(1, "Swamp").first()
            execute(PlayLand(player1Id, swamp)).error shouldBe null
            val target = findPermanent(name)!!
            val decision = getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            decision.legalTargets[0]!! shouldContain target
            selectTargets(listOf(target)).error shouldBe null
            resolveStack()
            getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
        }

        context("Caustic Crawler landfall") {

            test("accepting gives the target creature -1/-1 until end of turn") {
                val game = game()
                game.landfallTargeting("Grizzly Bears")
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getPower(bears) shouldBe 1
                game.state.projectedState.getToughness(bears) shouldBe 1
            }

            test("declining leaves the target creature unchanged") {
                val game = game()
                game.landfallTargeting("Grizzly Bears")
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getPower(bears) shouldBe 2
                game.state.projectedState.getToughness(bears) shouldBe 2
            }
        }
    }
}
