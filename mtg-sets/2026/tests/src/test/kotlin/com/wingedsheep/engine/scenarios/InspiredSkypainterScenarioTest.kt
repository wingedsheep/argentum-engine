package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.PreparedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class InspiredSkypainterScenarioTest : ScenarioTestBase() {
    init {
        test("An enters trigger prepares a castable copy of the spell face") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Inspired Skypainter")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withLandsOnBattlefield(1, "Island", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Inspired Skypainter").error shouldBe null
            game.resolveStack()
            val painter = game.findPermanent("Inspired Skypainter")!!
            game.state.getEntity(painter)!!.has<PreparedComponent>() shouldBe true
            val copy = game.state.getExile(game.player1Id).single()
            val action = game.getLegalActions(1).first { (it.action as? CastSpell)?.cardId == copy }
            (action.action as CastSpell).faceIndex shouldBe 0
            action.isAffordable shouldBe true
        }
    }
}
