package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.mechanics.targeting.ControllerProtection
import com.wingedsheep.engine.state.components.battlefield.NotedOpponentComponent
import com.wingedsheep.engine.state.components.player.PlayerProtectionComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class GuardianArchonScenarioTest : ScenarioTestBase() {
    init {
        test("the private entry choice is revealed as a cost and protects both recipients") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Guardian Archon")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build()
            game.castSpell(1, "Guardian Archon").error shouldBe null
            game.resolveStack()
            val source = game.findPermanent("Guardian Archon")!!
            val note = game.state.getEntity(source)!!.get<NotedOpponentComponent>()!!
            note.canReveal(game.player1Id) shouldBe true
            note.canReveal(game.player2Id) shouldBe false
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Guardian Archon")!!,
                cardRegistry.getCard("Guardian Archon")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()

            game.state.getEntity(source)!!.get<NotedOpponentComponent>()!!.revealed shouldBe true
            val protection = game.state.getEntity(game.player1Id)!!.get<PlayerProtectionComponent>()!!.grants.single()
            protection.fromPlayer shouldBe game.player2Id
            val bears = game.findPermanent("Grizzly Bears")!!
            ControllerProtection.matchedQuality(game.state, game.state.projectedState, bears, game.player2Id) shouldBe "that player"
            ControllerProtection.matchedQuality(game.state, game.state.projectedState, bears, game.player1Id) shouldBe null
        }
    }
}
