package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class StarshipEnterpriseScenarioTest : ScenarioTestBase() {
    init {
        test("landfall and station combine to enable flight and the damage-based draw at sixteen charges") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Starship Enterprise")
                .withCardOnBattlefield(1, "Sulu, Heroic Helmsman")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardInHand(1, "Island")
                .apply { repeat(6) { withCardInLibrary(1, "Forest") } }
                .build()

            val ship = game.findPermanent("Starship Enterprise")!!
            val station = cardRegistry.getCard("Starship Enterprise")!!.activatedAbilities.single()
            for (name in listOf("Sulu, Heroic Helmsman", "Craw Wurm")) {
                val pilot = game.findPermanent(name)!!
                game.execute(ActivateAbility(
                    game.player1Id, ship, station.id,
                    costPayment = AdditionalCostPayment(tappedPermanents = listOf(pilot))
                )).error shouldBe null
                game.resolveStack()
            }
            game.state.getEntity(ship)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 12
            game.state.projectedState.isCreature(ship) shouldBe false

            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Island").single())).error shouldBe null
            game.resolveStack()
            game.state.getEntity(ship)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 16
            game.state.projectedState.hasKeyword(ship, Keyword.FLYING) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Starship Enterprise" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 16
            game.handSize(1) shouldBe 4
        }
    }
}
