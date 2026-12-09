package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Ashling, the Extinguisher (EVE #33) — {2}{B}{B} Legendary Creature — Elemental Shaman, 4/4.
 *
 *   Whenever Ashling deals combat damage to a player, choose target creature that player controls.
 *   The player sacrifices that creature.
 *
 * The damaged player sacrifices a creature they control — the sacrifice must not be gated on
 * Ashling's controller controlling it, and indestructible doesn't stop it.
 */
class AshlingTheExtinguisherScenarioTest : ScenarioTestBase() {
    init {
        /** Ashling has connected and its trigger is waiting for a target. */
        fun ashlingConnects(): TestGame {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Ashling, the Extinguisher")
                .withCardOnBattlefield(1, "Centaur Courser")
                .withCardOnBattlefield(2, "Darksteel Myr")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Ashling, the Extinguisher" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.getLifeTotal(2) shouldBe 16
            return game
        }

        test("only creatures the damaged player controls can be targeted") {
            val game = ashlingConnects()
            val decision = game.getPendingDecision() as ChooseTargetsDecision
            decision.legalTargets[0]!!.toSet() shouldBe
                setOf(game.findPermanent("Darksteel Myr")!!, game.findPermanent("Hill Giant")!!)
        }

        test("the damaged player sacrifices the chosen creature") {
            val game = ashlingConnects()
            game.selectTargets(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isOnBattlefield("Darksteel Myr") shouldBe true
            game.isOnBattlefield("Ashling, the Extinguisher") shouldBe true
            game.isOnBattlefield("Centaur Courser") shouldBe true
        }

        test("indestructible doesn't save a creature from being sacrificed") {
            val game = ashlingConnects()
            game.selectTargets(listOf(game.findPermanent("Darksteel Myr")!!)).error shouldBe null
            game.resolveStack()

            withClue("sacrifice ignores indestructible") {
                game.isInGraveyard(2, "Darksteel Myr") shouldBe true
            }
            game.isOnBattlefield("Hill Giant") shouldBe true
        }
    }
}
