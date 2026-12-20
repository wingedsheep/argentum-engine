package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Sulfurous Blast — 2 damage to each creature and each player, or 3 instead if you cast it during
 * your main phase. Grizzly Bears (2/2) dies either way; Hill Giant (3/3) tells 2 from 3.
 */
class SulfurousBlastScenarioTest : ScenarioTestBase() {
    init {
        fun board(activePlayer: Int, phase: Phase, step: Step) = scenario()
            .withPlayers("Caster", "Opponent")
            .withActivePlayer(activePlayer)
            .inPhase(phase, step)
            .withCardInHand(1, "Sulfurous Blast")
            .withLandsOnBattlefield(1, "Mountain", 6)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Hill Giant")

        test("cast during your main phase, it deals 3 to each creature and each player") {
            val game = board(1, Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN).build()
            game.castSpell(1, "Sulfurous Blast").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe false
            game.getLifeTotal(1) shouldBe 17
            game.getLifeTotal(2) shouldBe 17
        }

        test("cast on your turn outside a main phase, it deals 2") {
            val game = board(1, Phase.COMBAT, Step.BEGIN_COMBAT).build()
            game.castSpell(1, "Sulfurous Blast").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.getLifeTotal(1) shouldBe 18
            game.getLifeTotal(2) shouldBe 18
        }

        test("cast during an opponent's main phase, it deals 2 to everyone, that opponent included") {
            val game = board(2, Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            game.passPriority()
            game.castSpell(1, "Sulfurous Blast").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Hill Giant") shouldBe true
            game.getLifeTotal(1) shouldBe 18
            game.getLifeTotal(2) shouldBe 18
        }

        test("a copy wasn't cast, so it deals 2 even during your main phase") {
            val game = board(1, Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInHand(1, "Reverberate")
                .build()
            game.castSpell(1, "Sulfurous Blast").error shouldBe null
            game.castSpellTargetingStackSpell(1, "Reverberate", "Sulfurous Blast").error shouldBe null
            game.resolveStack()

            // The copy's 2, then the original's 3.
            game.getLifeTotal(1) shouldBe 15
            game.getLifeTotal(2) shouldBe 15
        }
    }
}
