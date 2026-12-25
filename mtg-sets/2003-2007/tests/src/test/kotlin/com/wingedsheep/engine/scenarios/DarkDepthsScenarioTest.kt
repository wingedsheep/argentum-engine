package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DarkDepthsScenarioTest : ScenarioTestBase() {

    init {
        test("the state trigger waits for the last ice counter and creates Marit Lage") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Dark Depths")
                .withLandsOnBattlefield(1, "Forest", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findCardsInHand(1, "Dark Depths").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.getEntity(land)!!.get<CountersComponent>()!!.getCount(CounterType.ICE) shouldBe 10
            game.state = game.state.updateEntity(land) {
                it.with(CountersComponent(mapOf(CounterType.ICE to 1)))
            }
            val source = game.findPermanent("Dark Depths")!!
            val ability = cardRegistry.getCard("Dark Depths")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Dark Depths") shouldBe true
            val permanent = game.findPermanent("Marit Lage")!!
            game.state.projectedState.getPower(permanent) shouldBe 20
            game.state.projectedState.getToughness(permanent) shouldBe 20
            game.state.projectedState.hasKeyword(permanent, Keyword.INDESTRUCTIBLE) shouldBe true
        }
    }
}
