package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Murderous Redcap (SHM #192) — {2}{B/R}{B/R} Creature — Goblin Assassin 2/2.
 * "When this creature enters, it deals damage equal to its power to any target. Persist."
 */
class MurderousRedcapScenarioTest : ScenarioTestBase() {

    init {
        fun TestGame.targetOpponentOnEnter() {
            var guard = 0
            while (getPendingDecision() !is ChooseTargetsDecision && guard++ < 10) resolveStack()
            selectTargets(listOf(player2Id)).error shouldBe null
            resolveStack()
        }

        test("entering deals damage equal to its power; persisting returns it to deal 1 more") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Murderous Redcap")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Murderous Redcap").error shouldBe null
            game.targetOpponentOnEnter()
            withClue("a 2/2 Redcap deals 2") { game.getLifeTotal(2) shouldBe 18 }

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Murderous Redcap")!!).error shouldBe null
            game.targetOpponentOnEnter()

            withClue("it persisted with a -1/-1 counter, so its second enter deals 1") {
                game.isOnBattlefield("Murderous Redcap") shouldBe true
                val redcap = game.findPermanent("Murderous Redcap")!!
                game.state.projectedState.getPower(redcap) shouldBe 1
                game.getLifeTotal(2) shouldBe 17
            }
        }
    }
}
