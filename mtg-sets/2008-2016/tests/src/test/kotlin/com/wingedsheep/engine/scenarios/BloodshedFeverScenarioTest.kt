package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Bloodshed Fever (SHM #84): "Enchant creature. Enchanted creature attacks each combat if able."
 *
 * Pins that the attack requirement lands on the enchanted creature (here an opponent's), not on
 * the Aura or its controller's creatures.
 */
class BloodshedFeverScenarioTest : ScenarioTestBase() {

    init {
        test("the enchanted creature must attack") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Bloodshed Fever", "Hill Giant")
                .withCardInLibrary(1, "Mountain").withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Forest").withCardInLibrary(2, "Forest")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            withClue("declaring no attackers breaks the enchanted creature's requirement") {
                game.execute(DeclareAttackers(game.player2Id, emptyMap())).error shouldNotBe null
            }
            game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldBe null
        }
    }
}
