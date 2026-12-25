package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class USSStargazerHereAndThereScenarioTest : ScenarioTestBase() {
    init {
        test("the Illusion joins the attack, deals damage and leaves at end of combat") {
            val shipName = "U.S.S. Stargazer, Here and There"
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, shipName)
                .withCardOnBattlefield(1, "Sulu, Heroic Helmsman")
                .build()

            val ship = game.findPermanent(shipName)!!
            val pilot = game.findPermanent("Sulu, Heroic Helmsman")!!
            val station = cardRegistry.getCard(shipName)!!.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, ship, station.id,
                costPayment = AdditionalCostPayment(tappedPermanents = listOf(pilot))
            )).error shouldBe null
            game.resolveStack()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf(shipName to 2)).error shouldBe null
            game.resolveStack()
            val token = game.state.getBattlefield().single { game.state.getEntity(it)?.has<TokenComponent>() == true }
            val board = game.state.projectedState
            ("Illusion" in board.getSubtypes(token)) shouldBe true
            ("Spacecraft" in board.getSubtypes(token)) shouldBe true
            board.hasKeyword(token, Keyword.FLYING) shouldBe true
            game.state.getEntity(token)?.has<TappedComponent>() shouldBe true
            game.state.getEntity(token)?.get<AttackingComponent>()?.defenderId shouldBe game.player2Id

            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 12
            (token in game.state.getBattlefield()) shouldBe true
            game.resolveStack()
            (token in game.state.getBattlefield()) shouldBe false
            (ship in game.state.getBattlefield()) shouldBe true
        }
    }
}
