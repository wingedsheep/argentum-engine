package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SkeletonCrewScenarioTest : ScenarioTestBase() {

    init {
        test("returning itself enters tapped without triggering its own graveyard ability") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Skeleton Crew")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findCardsInGraveyard(1, "Skeleton Crew").single()
            val ability = cardRegistry.getCard("Skeleton Crew")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.getEntity(source)!!.has<TappedComponent>() shouldBe true
            game.state.getBattlefield().size shouldBe 7
        }
    }
}
