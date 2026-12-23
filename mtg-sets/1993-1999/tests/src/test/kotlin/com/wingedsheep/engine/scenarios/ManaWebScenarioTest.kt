package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ManaWebScenarioTest : ScenarioTestBase() {
    init {
        test("a dual land taps lands of either color only for its controller") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mana Web")
                .withCardOnBattlefield(1, "Tropical Island")
                .withCardOnBattlefield(2, "Taiga")
                .withCardOnBattlefield(2, "Mountain")
                .withCardOnBattlefield(2, "Forest")
                .withCardOnBattlefield(2, "Island")
                .withActivePlayer(2)
                .build()
            val taiga = game.findPermanent("Taiga")!!
            val tap = game.getLegalActions(2).map { it.action }.filterIsInstance<ActivateAbility>().first { it.sourceId == taiga }
            game.execute(tap).error shouldBe null
            fun tapped(name: String) = game.state.getEntity(game.findPermanent(name)!!)!!.has<TappedComponent>()
            tapped("Mountain") shouldBe false
            game.resolveStack()
            tapped("Mountain") shouldBe true
            tapped("Forest") shouldBe true
            tapped("Island") shouldBe false
            tapped("Tropical Island") shouldBe false
        }
    }
}
