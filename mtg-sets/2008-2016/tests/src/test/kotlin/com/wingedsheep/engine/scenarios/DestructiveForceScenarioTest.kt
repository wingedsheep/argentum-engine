package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Destructive Force (M11) — each player sacrifices five lands of their choice, then 5 damage to each
 * creature.
 */
class DestructiveForceScenarioTest : ScenarioTestBase() {
    init {
        test("each player sacrifices five lands and every creature takes 5") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Destructive Force")
                .withLandsOnBattlefield(1, "Mountain", 8)
                .withLandsOnBattlefield(2, "Forest", 6)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Destructive Force").error shouldBe null
            game.resolveStack()
            while (game.hasPendingDecision()) {
                val choice = game.getPendingDecision() as SelectCardsDecision
                choice.minSelections shouldBe 5
                game.selectCards(choice.options.take(choice.minSelections))
                game.resolveStack()
            }

            game.findPermanents("Mountain").size shouldBe 3
            game.findPermanents("Forest").size shouldBe 1
            game.isOnBattlefield("Grizzly Bears") shouldBe false
            // Craw Wurm is 6/4: 5 damage kills it too.
            game.isOnBattlefield("Craw Wurm") shouldBe false
        }
    }
}
