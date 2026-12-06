package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mold Shambler (ZEN #169) — {3}{G} 3/3, Kicker {1}{G}. "When this creature enters, if it was kicked, destroy target noncreature permanent."
 */
class MoldShamblerScenarioTest : ScenarioTestBase() {
    init {
        test("kicked, its enters trigger hits the target") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Mold Shambler")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardOnBattlefield(2, "Glorious Anthem")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val victim = game.findPermanent("Glorious Anthem")!!
            val card = game.findCardsInHand(1, "Mold Shambler").single()
            game.execute(CastSpell(game.player1Id, card, declaredCostSlot = ChoiceSlot.KICKED)).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(victim)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Glorious Anthem") shouldBe true
        }

        test("unkicked, the trigger doesn't happen") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Mold Shambler")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardOnBattlefield(2, "Glorious Anthem")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Mold Shambler").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Glorious Anthem") shouldBe true
        }
    }
}
