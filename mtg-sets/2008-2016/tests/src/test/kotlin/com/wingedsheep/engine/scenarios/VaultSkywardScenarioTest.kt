package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Vault Skyward (SOM #51) — {U} Instant.
 *
 *   Target creature gains flying until end of turn. Untap it.
 */
class VaultSkywardScenarioTest : ScenarioTestBase() {

    init {
        context("Vault Skyward") {
            test("the target gains flying and untaps") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Vault Skyward")
                    .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                    .withLandsOnBattlefield(1, "Island", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Vault Skyward", bears).error shouldBe null
                game.resolveStack()

                game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe false
                game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
            }
        }
    }
}
