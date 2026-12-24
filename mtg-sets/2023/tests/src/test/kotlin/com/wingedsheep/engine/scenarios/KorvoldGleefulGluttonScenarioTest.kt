package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KorvoldGleefulGluttonScenarioTest : ScenarioTestBase() {

    init {
        test("one sacrificed artifact creature saves two mana and counts twice on combat damage") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Korvold, Gleeful Glutton")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardInHand(1, "Village Rites")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardOnBattlefield(1, "Mountain")
                .withCardOnBattlefield(1, "Forest")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellWithAdditionalSacrifice(1, "Village Rites", "Ornithopter").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Korvold, Gleeful Glutton").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Korvold, Gleeful Glutton" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.state.projectedState.getPower(game.findPermanent("Korvold, Gleeful Glutton")!!) shouldBe 6
            game.handSize(1) shouldBe 4
        }
    }
}
