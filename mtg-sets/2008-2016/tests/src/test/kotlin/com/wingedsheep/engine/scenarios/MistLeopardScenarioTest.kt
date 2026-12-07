package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Mist Leopard (M10) — shroud. */
class MistLeopardScenarioTest : ScenarioTestBase() {
    init {
        test("shroud: an opponent's Shock can't target it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Mist Leopard")
                .withCardInHand(2, "Shock")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val creature = game.findPermanent("Mist Leopard")!!

            withClue("a creature with shroud can't be the target of a spell") {
                game.castSpell(2, "Shock", creature).error shouldNotBe null
            }
            game.findPermanent("Mist Leopard") shouldNotBe null
            game.isInHand(2, "Shock") shouldBe true
        }
    }
}
