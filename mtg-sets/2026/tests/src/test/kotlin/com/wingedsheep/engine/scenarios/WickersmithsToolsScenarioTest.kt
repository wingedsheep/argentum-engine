package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WickersmithsToolsScenarioTest : ScenarioTestBase() {

    init {
        test("reads charge counters on the sacrificed artifact and makes tapped Scarecrows") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wickersmith's Tools")
                .withLandsOnBattlefield(1, "Forest", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val subject = game.findPermanent("Wickersmith's Tools")!!
            game.state = game.state.updateEntity(subject) {
                it.with(CountersComponent(mapOf(CounterType.CHARGE to 2)))
            }
            val ability = cardRegistry.getCard("Wickersmith's Tools")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, subject, ability.id)).error shouldBe null
            game.resolveStack()
            val tokens = game.findPermanents("Scarecrow Token")
            tokens.size shouldBe 2
            tokens.all { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true
        }
    }
}
