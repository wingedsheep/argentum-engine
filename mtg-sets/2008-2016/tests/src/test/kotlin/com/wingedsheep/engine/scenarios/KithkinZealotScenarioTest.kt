package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Kithkin Zealot (EVE #9) — {1}{W} Creature — Kithkin Cleric 1/3.
 *
 *   When this creature enters, you gain 1 life for each black and/or red permanent target
 *   opponent controls.
 */
class KithkinZealotScenarioTest : ScenarioTestBase() {

    init {
        test("gains 1 life per black or red permanent the targeted opponent controls") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Kithkin Zealot")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(1, "Gray Ogre") // red, but ours — doesn't count
                .withCardOnBattlefield(2, "Walking Corpse") // black
                .withCardOnBattlefield(2, "Hill Giant") // red
                .withCardOnBattlefield(2, "Grizzly Bears") // green — doesn't count
                .withLandsOnBattlefield(2, "Swamp", 2) // colourless — don't count
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Kithkin Zealot").error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
            }
            game.resolveStack()

            withClue("Walking Corpse and Hill Giant count; Bears, lands and our Ogre don't") {
                game.getLifeTotal(1) shouldBe 22
            }
        }
    }
}
