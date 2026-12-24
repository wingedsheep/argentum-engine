package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.CrewVehicle
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MidnightCrusaderShuttleScenarioTest : ScenarioTestBase() {
    init {
        test("the defending player can choose an impossible sacrifice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Midnight Crusader Shuttle")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.execute(CrewVehicle(
                game.player1Id, game.findPermanent("Midnight Crusader Shuttle")!!, listOf(game.findPermanent("Grizzly Bears")!!)
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Midnight Crusader Shuttle" to 2)).error shouldBe null
            game.resolveStack()

            val choice = game.getPendingDecision() as ChooseOptionDecision
            choice.playerId shouldBe game.player2Id
            choice.options.size shouldBe 2

            game.submitDecision(OptionChosenResponse(choice.id, 0)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("the attacker can take an opposing creature and have it attack its previous controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Midnight Crusader Shuttle")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.execute(CrewVehicle(
                game.player1Id, game.findPermanent("Midnight Crusader Shuttle")!!, listOf(game.findPermanent("Grizzly Bears")!!)
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Midnight Crusader Shuttle" to 2)).error shouldBe null
            game.resolveStack()

            val choice = game.getPendingDecision() as ChooseOptionDecision
            choice.playerId shouldBe game.player2Id
            choice.options.size shouldBe 2

            val giant = game.findPermanent("Hill Giant")!!
            game.submitDecision(OptionChosenResponse(choice.id, 1)).error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) {
                game.selectCards(listOf(giant)).error shouldBe null
                game.resolveStack()
            }
            game.state.projectedState.getController(giant) shouldBe game.player1Id
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
            game.state.getEntity(giant)!!.get<AttackingComponent>()?.defenderId shouldBe game.player2Id
        }
    }
}
