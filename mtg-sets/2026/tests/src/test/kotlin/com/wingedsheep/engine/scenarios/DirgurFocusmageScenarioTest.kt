package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.PreparedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DirgurFocusmageScenarioTest : ScenarioTestBase() {
    init {
        test("A five mana sorcery cast from hand prepares Braingeyser") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Dirgur Focusmage")
                .withCardInHand(1, "Exsanguinate")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Exsanguinate", 3).error shouldBe null
            game.resolveStack()
            val mage = game.findPermanent("Dirgur Focusmage")!!
            game.state.getEntity(mage)!!.has<PreparedComponent>() shouldBe true
            game.state.getExile(game.player1Id).size shouldBe 1
        }
    }
}
