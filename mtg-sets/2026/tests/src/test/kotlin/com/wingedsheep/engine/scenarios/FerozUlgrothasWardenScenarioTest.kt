package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FerozUlgrothasWardenScenarioTest : ScenarioTestBase() {

    init {
        test("the first loyalty ability creates two flying Birds") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Feroz, Ulgrotha's Warden")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Feroz, Ulgrotha's Warden")!!
            val ability = cardRegistry.getCard("Feroz, Ulgrotha's Warden")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val birds = game.findPermanents("Bird Token")
            birds.size shouldBe 2
            birds.all { game.state.projectedState.hasKeyword(it, Keyword.FLYING) } shouldBe true
        }
    }
}
