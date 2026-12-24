package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TopographyTrackerScenarioTest : ScenarioTestBase() {

    init {
        test("the second explore waits for the first decision and can reveal the same card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Topography Tracker")
                .withCardOnBattlefield(1, "Seeker of Sunlight")
                .withLandsOnBattlefield(1, "Forest", 4)
                .apply { repeat(1) { withCardInLibrary(1, "Hill Giant") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val creature = game.findPermanent("Seeker of Sunlight")!!
            val explore = cardRegistry.getCard("Seeker of Sunlight")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, creature, explore.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.state.getEntity(creature)!!.get<CountersComponent>()!!.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            game.isInGraveyard(1, "Hill Giant") shouldBe true
        }
    }
}
