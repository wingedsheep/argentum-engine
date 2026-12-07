package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Viashino Spearhunter (M10) — 2/1 first strike. */
class ViashinoSpearhunterScenarioTest : ScenarioTestBase() {
    init {
        test("first strike: kills a blocking 2/2 before it can strike back") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Viashino Spearhunter")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Viashino Spearhunter" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Viashino Spearhunter"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            withClue("the Bears died to first-strike damage") {
                game.findPermanent("Grizzly Bears") shouldBe null
            }
            withClue("the 2/1 Spearhunter survived — the Bears never dealt damage") {
                game.findPermanent("Viashino Spearhunter") shouldNotBe null
            }
        }
    }
}
