package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.vis.cards.MatopiGolem
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class MatopiGolemScenarioTest : ScenarioTestBase() {

    init {
        test("only using the shield produces a separate trigger to put a counter on the Golem") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Matopi Golem")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(1, "Lightning Bolt")
                .build()

            val golem = game.findPermanent("Matopi Golem")!!
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = golem,
                    abilityId = MatopiGolem.activatedAbilities.single().id
                )
            ).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(golem) shouldBe 3

            game.castSpell(1, "Lightning Bolt", golem).error shouldBe null
            game.passPriority().error shouldBe null
            game.passPriority().error shouldBe null

            game.state.getEntity(golem)?.has<TappedComponent>() shouldBe true
            game.state.projectedState.getPower(golem) shouldBe 3
            game.state.stack.size shouldBe 1
            game.resolveStack()

            game.state.getEntity(golem)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
            game.state.projectedState.getPower(golem) shouldBe 2
        }
    }
}
