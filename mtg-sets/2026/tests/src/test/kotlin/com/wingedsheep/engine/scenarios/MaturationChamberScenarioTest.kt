package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class MaturationChamberScenarioTest : ScenarioTestBase() {
    init {
        test("an artifact cast adds charge and the Chamber counts the modified amount when creating Borg") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Maturation Chamber")
                .withCardOnBattlefield(1, "Optimization Annex")
                .withCardInHand(1, "Jefferies Tube")
                .withLandsOnBattlefield(1, "Plains", 5)
                .build()

            game.castSpell(1, "Jefferies Tube").error shouldBe null
            game.resolveStack()
            val source = game.findPermanent("Maturation Chamber")!!
            val ability = cardRegistry.getCard("Maturation Chamber")!!.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            game.state.getEntity(source)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 2
            val tokens = game.state.getBattlefield().filter { game.state.getEntity(it)?.has<TokenComponent>() == true }
            tokens.size shouldBe 2
            val board = game.state.projectedState
            for (token in tokens) {
                ("Borg" in board.getSubtypes(token)) shouldBe true
                ("ARTIFACT" in board.getTypes(token)) shouldBe true
                board.isCreature(token) shouldBe true
                board.getPower(token) shouldBe 1
            }
        }
    }
}
