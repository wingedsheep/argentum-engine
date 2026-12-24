package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.mechanics.targeting.ControllerProtection
import com.wingedsheep.engine.state.components.player.PlayerProtectionComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class EonFrolickerScenarioTest : ScenarioTestBase() {
    init {
        test("protection covers the player and the planeswalkers present at resolution") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Teferi, Master of Time")
                .withCardInHand(1, "Eon Frolicker")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            game.castSpell(1, "Eon Frolicker").error shouldBe null
            game.resolveStack()
            if (game.state.pendingDecision is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
                game.resolveStack()
            }
            val teferi = game.findPermanent("Teferi, Master of Time")!!
            val protection = game.state.getEntity(game.player1Id)!!.get<PlayerProtectionComponent>()!!.grants.single()
            protection.fromPlayer shouldBe game.player2Id
            ControllerProtection.matchedQuality(game.state, game.state.projectedState, teferi, game.player2Id) shouldNotBe null
            ControllerProtection.matchedQuality(game.state, game.state.projectedState, teferi, game.player1Id) shouldBe null
        }
    }
}
