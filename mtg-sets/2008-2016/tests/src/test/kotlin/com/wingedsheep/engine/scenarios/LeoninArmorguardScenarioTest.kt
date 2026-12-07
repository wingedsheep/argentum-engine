package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Leonin Armorguard (Alara Reborn #72) — {2}{G}{W} Creature — Cat Soldier 3/3.
 *
 * "When this creature enters, creatures you control get +1/+1 until end of turn."
 */
class LeoninArmorguardScenarioTest : ScenarioTestBase() {
    init {
        test("entering pumps every creature you control, itself included, but not the opponent's") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Leonin Armorguard")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Leonin Armorguard").error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            val armorguard = game.findPermanent("Leonin Armorguard")!!
            val giant = game.findPermanent("Hill Giant")!!
            val projected = game.state.projectedState
            withClue("Grizzly Bears is 3/3") {
                projected.getPower(bears) shouldBe 3
                projected.getToughness(bears) shouldBe 3
            }
            withClue("Leonin Armorguard pumps itself to 4/4") {
                projected.getPower(armorguard) shouldBe 4
                projected.getToughness(armorguard) shouldBe 4
            }
            withClue("the opponent's Hill Giant is untouched") {
                projected.getPower(giant) shouldBe 3
                projected.getToughness(giant) shouldBe 3
            }
        }
    }
}
