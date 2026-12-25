package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WaytaTrainerProdigyScenarioTest : ScenarioTestBase() {

    init {
        test("a friendly fight costs one green and the damaged creature triggers twice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wayta, Trainer Prodigy")
                .withCardOnBattlefield(1, "Ripjaw Raptor")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardOnBattlefield(2, "Hill Giant")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Wayta, Trainer Prodigy")!!
            val ability = cardRegistry.getCard("Wayta, Trainer Prodigy")!!.script.activatedAbilities.single()
            fun fight(other: String) = game.execute(ActivateAbility(
                game.player1Id, source, ability.id,
                targets = listOf("Grizzly Bears", other).map { ChosenTarget.Permanent(game.findPermanent(it)!!) }
            ))
            (fight("Hill Giant").error != null) shouldBe true
            // "Another target creature": the same creature can't be both.
            (fight("Grizzly Bears").error != null) shouldBe true
            fight("Ripjaw Raptor").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as? OrderTriggersDecision)?.let {
                game.submitDecision(TriggerOrderResponse(it.id, it.triggers.indices.toList())).error shouldBe null
            }
            game.resolveStack()
            game.state.getEntity(source)!!.has<TappedComponent>() shouldBe true
            game.handSize(1) shouldBe 2
        }
    }
}
