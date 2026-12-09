package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Tattermunge Maniac (SHM #219, {R/G}, 2/1): "This creature attacks each combat if able."
 */
class TattermungeManiacScenarioTest : ScenarioTestBase() {

    init {
        test("it must attack each combat") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Tattermunge Maniac")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            withClue("declaring no attackers is rejected") {
                game.execute(DeclareAttackers(game.player1Id, emptyMap())).error shouldNotBe null
            }
            game.declareAttackers(mapOf("Tattermunge Maniac" to 2)).error shouldBe null
        }
    }
}
