package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Blind Zealot (NPH #52) — {1}{B}{B} Creature — Phyrexian Human Cleric, 2/2.
 *
 *   Intimidate
 *   Whenever this creature deals combat damage to a player, you may sacrifice it. If you do, destroy
 *   target creature that player controls.
 */
class BlindZealotScenarioTest : ScenarioTestBase() {
    init {
        /** The Zealot has connected and its trigger is waiting for a target. */
        fun zealotConnects(): TestGame {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Blind Zealot")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Centaur Courser")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Blind Zealot" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.getLifeTotal(2) shouldBe 18
            return game
        }

        test("sacrificing it destroys the chosen creature") {
            val game = zealotConnects()
            game.selectTargets(listOf(game.findPermanent("Centaur Courser")!!)).error shouldBe null
            withClue("the sacrifice is chosen on resolution, not when the target is") {
                game.isOnBattlefield("Blind Zealot") shouldBe true
            }
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Blind Zealot") shouldBe true
            game.isInGraveyard(2, "Centaur Courser") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }

        test("declining keeps both creatures") {
            val game = zealotConnects()
            game.selectTargets(listOf(game.findPermanent("Centaur Courser")!!)).error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Blind Zealot") shouldBe true
            game.isOnBattlefield("Centaur Courser") shouldBe true
        }

        test("only a creature the damaged player controls can be targeted") {
            val game = zealotConnects()
            val decision = game.getPendingDecision() as ChooseTargetsDecision
            decision.legalTargets[0]!!.toSet() shouldBe
                setOf(game.findPermanent("Centaur Courser")!!, game.findPermanent("Hill Giant")!!)
        }

        test("if the Zealot leaves before the trigger resolves, nothing is destroyed") {
            val game = zealotConnects()
            game.selectTargets(listOf(game.findPermanent("Centaur Courser")!!)).error shouldBe null
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Blind Zealot")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Blind Zealot") shouldBe true

            if (game.hasPendingDecision()) {
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Centaur Courser") shouldBe true
        }
    }
}
