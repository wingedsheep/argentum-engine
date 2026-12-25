package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DreamThiefsBandanaScenarioTest : ScenarioTestBase() {
    init {
        test("Combat damage exiles the top card of the damaged player face down") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Dream-Thief's Bandana", "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.librarySize(1) shouldBe 1
            game.isInExile(2, "Hill Giant") shouldBe true
            val exiled = game.state.getExile(game.player2Id).single()
            game.state.getEntity(exiled)!!.has<FaceDownComponent>() shouldBe true
            game.getLegalActions(1).any { (it.action as? CastSpell)?.cardId == exiled } shouldBe true
        }
    }
}
