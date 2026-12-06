package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

/**
 * Aether Figment (ZEN #40) — {1}{U} 1/1 Illusion, Kicker {3}, can't be blocked. "If this creature was kicked, it enters with two +1/+1 counters on it."
 */
class AetherFigmentScenarioTest : ScenarioTestBase() {
    init {
        test("kicked, it enters as a 3/3") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Aether Figment")
                .withLandsOnBattlefield(1, "Island", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val card = game.findCardsInHand(1, "Aether Figment").single()
            game.execute(CastSpell(game.player1Id, card, declaredCostSlot = ChoiceSlot.KICKED)).error shouldBe null
            game.resolveStack()

            val figment = game.findPermanent("Aether Figment")!!
            game.state.projectedState.getPower(figment) shouldBe 3
            game.state.projectedState.getToughness(figment) shouldBe 3
        }

        test("unkicked, it is a 1/1") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Aether Figment")
                .withLandsOnBattlefield(1, "Island", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Aether Figment").error shouldBe null
            game.resolveStack()

            val figment = game.findPermanent("Aether Figment")!!
            game.state.projectedState.getPower(figment) shouldBe 1
            game.state.projectedState.getToughness(figment) shouldBe 1
        }
    }
}
