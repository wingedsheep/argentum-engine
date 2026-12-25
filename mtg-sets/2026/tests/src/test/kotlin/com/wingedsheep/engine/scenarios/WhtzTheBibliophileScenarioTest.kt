package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WhtzTheBibliophileScenarioTest : ScenarioTestBase() {

    init {
        test("a small deck pays three for the draw and life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Whtz, the Bibliophile")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Whtz, the Bibliophile")!!
            val ability = cardRegistry.getCard("Whtz, the Bibliophile")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 21
            game.handSize(1) shouldBe 1
            game.findPermanents("Mountain").count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 3
        }
    }
}
