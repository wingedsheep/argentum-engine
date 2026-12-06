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
 * Oran-Rief Recluse (ZEN #173) — {2}{G} 1/3 reach, Kicker {2}{G}. "When this creature enters, if it was kicked, destroy target creature with flying."
 */
class OranRiefRecluseScenarioTest : ScenarioTestBase() {
    init {
        test("kicked, its enters trigger hits the target") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Oran-Rief Recluse")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardOnBattlefield(2, "Wind Drake")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val victim = game.findPermanent("Wind Drake")!!
            val card = game.findCardsInHand(1, "Oran-Rief Recluse").single()
            game.execute(CastSpell(game.player1Id, card, declaredCostSlot = ChoiceSlot.KICKED)).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(victim)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Wind Drake") shouldBe true
        }

        test("unkicked, the trigger doesn't happen") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Oran-Rief Recluse")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardOnBattlefield(2, "Wind Drake")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Oran-Rief Recluse").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Wind Drake") shouldBe true
        }
    }
}
