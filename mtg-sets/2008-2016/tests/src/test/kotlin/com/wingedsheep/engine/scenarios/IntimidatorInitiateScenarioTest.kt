package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Intimidator Initiate (SHM #96) — {R} Creature — Goblin Shaman 1/1.
 * "Whenever a player casts a red spell, you may pay {1}. If you do, target creature can't block
 * this turn."
 */
class IntimidatorInitiateScenarioTest : ScenarioTestBase() {

    init {
        fun game() = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Intimidator Initiate")
            .withLandsOnBattlefield(1, "Mountain", 2)
            .withCardInHand(1, "Raging Goblin")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.castGoblinTargetingBears() {
            castSpell(1, "Raging Goblin").error shouldBe null
            (getPendingDecision() is ChooseTargetsDecision) shouldBe true
            selectTargets(listOf(findPermanent("Grizzly Bears")!!)).error shouldBe null
            resolveStack()
            (getPendingDecision() is YesNoDecision) shouldBe true
        }

        fun TestGame.attackWithGoblin() {
            passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            declareAttackers(mapOf("Raging Goblin" to 2)).error shouldBe null
            passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        }

        test("paying {1} after a red spell stops the target creature from blocking") {
            val game = game()
            game.castGoblinTargetingBears()
            game.answerYesNo(true)
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.attackWithGoblin()
            withClue("Grizzly Bears can't block this turn") {
                game.declareBlockers(mapOf("Grizzly Bears" to listOf("Raging Goblin"))).error shouldNotBe null
            }
        }

        test("declining the payment leaves the creature able to block") {
            val game = game()
            game.castGoblinTargetingBears()
            game.answerYesNo(false)
            game.resolveStack()

            game.attackWithGoblin()
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Raging Goblin"))).error shouldBe null
        }
    }
}
