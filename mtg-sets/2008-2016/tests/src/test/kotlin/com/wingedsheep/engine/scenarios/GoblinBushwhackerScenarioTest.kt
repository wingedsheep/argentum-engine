package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

/**
 * Goblin Bushwhacker (ZEN #125) — {R} 1/1, Kicker {R}. "When this creature enters, if it was kicked, creatures you control get +1/+0 and gain haste until end of turn."
 */
class GoblinBushwhackerScenarioTest : ScenarioTestBase() {
    init {
        test("kicked, every creature you control gets +1/+0 and haste") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Goblin Bushwhacker")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = true)
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val card = game.findCardsInHand(1, "Goblin Bushwhacker").single()
            game.execute(CastSpell(game.player1Id, card, declaredCostSlot = ChoiceSlot.KICKED)).error shouldBe null
            game.resolveStack()
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            val goblin = game.findPermanent("Goblin Bushwhacker")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 2
            game.state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe true
            game.state.projectedState.getPower(goblin) shouldBe 2
            game.state.projectedState.hasKeyword(goblin, Keyword.HASTE) shouldBe true
            game.state.projectedState.getPower(giant) shouldBe 3
        }

        test("unkicked, nothing changes") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Goblin Bushwhacker")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Goblin Bushwhacker").error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 2
            game.state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe false
        }
    }
}
