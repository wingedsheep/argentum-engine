package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class FylgjaScenarioTest : ScenarioTestBase() {
    init {
        test("enters with four counters and spends one to prevent damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInHand(1, "Fylgja")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Fylgja", giant).error shouldBe null
            game.resolveStack()
            val aura = game.findPermanent("Fylgja")!!
            game.state.getEntity(aura)!!.get<CountersComponent>()!!.getCount(CounterType.HEALING) shouldBe 4
            val ability = cardRegistry.getCard("Fylgja")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Fylgja")!!, ability.id
            )).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", giant).error shouldBe null
            game.resolveStack()
            game.state.getEntity(giant)!!.get<DamageComponent>()!!.amount shouldBe 2
            game.state.getEntity(aura)!!.get<CountersComponent>()!!.getCount(CounterType.HEALING) shouldBe 3
        }
    }
}
