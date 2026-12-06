package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Goblin Ruinblaster (ZEN #127) — {2}{R} 2/1 haste, Kicker {R}. "When this creature enters, if it was kicked, destroy target nonbasic land."
 */
class GoblinRuinblasterScenarioTest : ScenarioTestBase() {
    init {
        test("kicked, its enters trigger hits the target") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Goblin Ruinblaster")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(2, "Kabira Crossroads")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val victim = game.findPermanent("Kabira Crossroads")!!
            val card = game.findCardsInHand(1, "Goblin Ruinblaster").single()
            game.execute(CastSpell(game.player1Id, card, declaredCostSlot = ChoiceSlot.KICKED)).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(victim)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Kabira Crossroads") shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Goblin Ruinblaster")!!, Keyword.HASTE) shouldBe true
        }

        test("unkicked, the trigger doesn't happen") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Goblin Ruinblaster")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(2, "Kabira Crossroads")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Goblin Ruinblaster").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Kabira Crossroads") shouldBe true
        }
    }
}
