package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Aether Web — enchanted creature gets +1/+1, has reach, and can block creatures with shadow as
 * though they didn't have shadow. The block permission must reach the *enchanted creature*, not the
 * Aura.
 */
class AetherWebScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted creature is 3/3 with reach and blocks a shadow creature") {
            val game = scenario()
                .withPlayers("Defender", "Attacker")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Aether Web", "Grizzly Bears")
                .withCardOnBattlefield(2, "Dauthi Slayer")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Swamp")
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            val projected = game.state.projectedState
            projected.getPower(bears) shouldBe 3
            projected.getToughness(bears) shouldBe 3
            projected.hasKeyword(bears, Keyword.REACH) shouldBe true
            projected.hasKeyword(bears, Keyword.SHADOW) shouldBe false

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Dauthi Slayer" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Dauthi Slayer"))).error shouldBe null
        }
    }
}
