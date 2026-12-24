package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class SpikeBreederScenarioTest : ScenarioTestBase() {
    init {
        test("Spend two different counters to grow a creature and make a Spike") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Spike Breeder")
                .withLandsOnBattlefield(1, "Forest", 8)
                .build()
            game.castSpell(1, "Spike Breeder").error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Spike Breeder")!!,
                cardRegistry.getCard("Spike Breeder")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Spike Breeder")!!,
                cardRegistry.getCard("Spike Breeder")!!.activatedAbilities[1].id
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 3
            game.state.projectedState.getPower(game.findPermanent("Spike Breeder")!!) shouldBe 1
            game.findPermanents("Spike Token").size shouldBe 1
        }
    }
}
