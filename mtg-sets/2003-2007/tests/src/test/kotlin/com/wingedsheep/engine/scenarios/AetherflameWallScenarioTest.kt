package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Aetherflame Wall — "This creature can block creatures with shadow as though they didn't have
 * shadow." Shadow creatures can't be blocked by creatures without shadow (CR 702.28b); the Wall
 * blocks one anyway, while an ordinary creature still can't.
 */
class AetherflameWallScenarioTest : ScenarioTestBase() {
    init {
        fun game(blocker: String) = scenario()
            .withPlayers("Defender", "Attacker")
            .withCardOnBattlefield(1, blocker)
            .withCardOnBattlefield(2, "Dauthi Slayer")
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Swamp")
            .build()

        test("it blocks a creature with shadow") {
            val game = game("Aetherflame Wall")
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Dauthi Slayer" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Aetherflame Wall" to listOf("Dauthi Slayer"))).error shouldBe null
        }

        test("a creature without the ability can't block the shadow creature") {
            val game = game("Grizzly Bears")
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Dauthi Slayer" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Dauthi Slayer"))).error shouldNotBe null
        }
    }
}
