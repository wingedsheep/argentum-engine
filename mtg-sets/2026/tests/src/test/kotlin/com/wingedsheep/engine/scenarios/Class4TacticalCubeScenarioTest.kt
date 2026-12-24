package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class Class4TacticalCubeScenarioTest : ScenarioTestBase() {
    init {
        test("the seventh charge turns the Cube into a flier and boosts it and the Borg it made") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Class-4 Tactical Cube")
                .withCardOnBattlefield(1, "Sulu, Heroic Helmsman")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()

            game.castSpell(1, "Class-4 Tactical Cube").error shouldBe null
            game.resolveStack()
            val ship = game.findPermanent("Class-4 Tactical Cube")!!
            val borg = game.state.getBattlefield().filter { game.state.getEntity(it)?.has<TokenComponent>() == true }
            borg.size shouldBe 2
            val station = cardRegistry.getCard("Class-4 Tactical Cube")!!.activatedAbilities.single()
            val pilots = listOf(game.findPermanent("Sulu, Heroic Helmsman")!!, borg.first())
            for (pilot in pilots) {
                game.state.projectedState.isCreature(ship) shouldBe false
                game.state.projectedState.getPower(borg.last()) shouldBe 1
                game.execute(ActivateAbility(
                    game.player1Id, ship, station.id,
                    costPayment = AdditionalCostPayment(tappedPermanents = listOf(pilot))
                )).error shouldBe null
                game.resolveStack()
            }

            val board = game.state.projectedState
            game.state.getEntity(ship)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 7
            board.isCreature(ship) shouldBe true
            board.hasKeyword(ship, Keyword.FLYING) shouldBe true
            board.getPower(ship) shouldBe 5
            for (token in borg) {
                ("Borg" in board.getSubtypes(token)) shouldBe true
                ("ARTIFACT" in board.getTypes(token)) shouldBe true
                board.getPower(token) shouldBe 2
                board.getToughness(token) shouldBe 2
            }
        }
    }
}
