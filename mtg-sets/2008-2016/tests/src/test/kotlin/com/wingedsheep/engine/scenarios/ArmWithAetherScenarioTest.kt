package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Arm with Aether (NPH #28) — "Until end of turn, creatures you control gain 'Whenever this creature
 * deals damage to an opponent, you may return target creature that player controls to its owner's
 * hand.'"
 *
 * Covers the granted trigger firing on combat damage and binding its target to the damaged player,
 * the "may", and the group being locked in when the spell resolves.
 */
class ArmWithAetherScenarioTest : ScenarioTestBase() {
    init {
        fun armedBearsAttack(): TestGame {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Centaur Courser")
                .withCardInHand(1, "Arm with Aether")
                .withLandsOnBattlefield(1, "Island", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Arm with Aether").error shouldBe null
            game.resolveStack()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            return game
        }

        test("combat damage to the opponent lets you bounce a creature that player controls") {
            val game = armedBearsAttack()
            val courser = game.findPermanent("Centaur Courser")!!

            if (game.getPendingDecision() is com.wingedsheep.engine.core.ChooseTargetsDecision) {
                game.selectTargets(listOf(courser)).error shouldBe null
            }
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.isOnBattlefield("Centaur Courser") shouldBe false
            game.isInHand(2, "Centaur Courser") shouldBe true
        }

        test("declining the may leaves the creature on the battlefield") {
            val game = armedBearsAttack()
            val courser = game.findPermanent("Centaur Courser")!!

            if (game.getPendingDecision() is com.wingedsheep.engine.core.ChooseTargetsDecision) {
                game.selectTargets(listOf(courser)).error shouldBe null
            }
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.isOnBattlefield("Centaur Courser") shouldBe true
            game.hasPendingDecision() shouldBe false
        }

        test("a creature that comes under your control after it resolved does not gain the ability") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Centaur Courser")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withCardInHand(1, "Arm with Aether")
                .withCardInHand(1, "Threaten")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Arm with Aether").error shouldBe null
            game.resolveStack()
            val courser = game.findPermanent("Centaur Courser")!!
            game.castSpell(1, "Threaten", courser).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(courser) shouldBe game.player1Id

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Centaur Courser" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)

            game.getLifeTotal(2) shouldBe 17
            game.hasPendingDecision() shouldBe false
            game.state.stack.isEmpty() shouldBe true
            game.isOnBattlefield("Savannah Lions") shouldBe true
        }
    }
}
