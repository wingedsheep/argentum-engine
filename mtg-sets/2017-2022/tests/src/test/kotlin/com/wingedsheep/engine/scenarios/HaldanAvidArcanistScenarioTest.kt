package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HaldanAvidArcanistScenarioTest : ScenarioTestBase() {
    init {
        test("Pako's fetch counter lets Haldan cast an opponent's instant using off-color mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Pako, Arcane Retriever")
                .withCardOnBattlefield(1, "Haldan, Avid Arcanist")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(2, "Lightning Bolt")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Pako, Arcane Retriever" to 2)).error shouldBe null
            game.resolveStack()
            val bolt = game.state.getExile(game.player2Id).single()
            val target = ChosenTarget.Player(game.player2Id)
            game.execute(CastSpell(game.player1Id, bolt, listOf(target))).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Lightning Bolt") shouldBe true
        }
    }
}
