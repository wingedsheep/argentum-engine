package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Deus of Calamity (SHM #204) — 6/6 trample.
 *   Whenever this creature deals 6 or more damage to an opponent, destroy target land that player controls.
 *
 * The "6 or more" is per damage event: 4 trampling over a chump blocker doesn't trigger.
 */
class DeusOfCalamityScenarioTest : ScenarioTestBase() {
    init {
        fun board(): TestGame = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Deus of Calamity")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withLandsOnBattlefield(2, "Forest", 1)
            .withLandsOnBattlefield(2, "Island", 1)
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("6 unblocked damage destroys a target land the damaged opponent controls") {
            val game = board()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Deus of Calamity" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.getLifeTotal(2) shouldBe 14

            val decision = game.getPendingDecision() as ChooseTargetsDecision
            decision.legalTargets[0]!!.toSet() shouldBe
                setOf(game.findPermanent("Forest")!!, game.findPermanent("Island")!!)

            game.selectTargets(listOf(game.findPermanent("Forest")!!)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Forest") shouldBe true
            game.isOnBattlefield("Island") shouldBe true
            game.isOnBattlefield("Mountain") shouldBe true
        }

        test("only 4 trampling over a chump blocker doesn't trigger") {
            val game = board()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Deus of Calamity" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Deus of Calamity"))).error shouldBe null
            repeat(6) {
                if (game.getPendingDecision() is CombatResolutionDecision) {
                    game.submitDefaultCombatDamage().error shouldBe null
                } else if (!game.hasPendingDecision() && game.state.step != Step.END_COMBAT) {
                    game.passPriority().error shouldBe null
                }
            }

            game.getLifeTotal(2) shouldBe 16
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            (game.getPendingDecision() is ChooseTargetsDecision) shouldBe false
            game.isOnBattlefield("Forest") shouldBe true
            game.isOnBattlefield("Island") shouldBe true
        }
    }
}
