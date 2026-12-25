package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChissGoriaForgeTyrantScenarioTest : ScenarioTestBase() {

    init {
        test("the attack grants affinity for exactly one artifact cast from exile") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Chiss-Goria, Forge Tyrant")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Memnite")
                .withCardInLibrary(1, "Arcane Signet")
                .withCardInLibrary(1, "Sol Ring")
                .withCardInLibrary(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

            game.declareAttackers(mapOf("Chiss-Goria, Forge Tyrant" to 2)).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.castSpellFromExile(1, "Arcane Signet").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Arcane Signet") shouldBe true
            (game.castSpellFromExile(1, "Sol Ring").error != null) shouldBe true
        }
    }
}
