package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class CapricopianScenarioTest : ScenarioTestBase() {
    init {
        test("only the defending player may put a counter on the attacking Goat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Capricopian")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(2, "Island", 2)
                .build()
            val goat = game.findPermanent("Capricopian")!!
            game.state = game.state.updateEntity(goat) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1)))
            }
            val ability = cardRegistry.getCard("Capricopian")!!.activatedAbilities.single().id
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Capricopian" to 2)).error shouldBe null
            game.execute(ActivateAbility(game.player1Id, goat, ability)).error shouldNotBe null
            game.passPriority().error shouldBe null
            game.execute(ActivateAbility(game.player2Id, goat, ability)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(goat) shouldBe 2
        }
    }
}
