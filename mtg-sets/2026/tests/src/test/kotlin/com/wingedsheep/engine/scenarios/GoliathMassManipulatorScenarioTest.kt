package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GoliathMassManipulatorScenarioTest : ScenarioTestBase() {

    init {
        test("the reduced power-up counts Goliath after the counters but ignores opposing creatures") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Goliath, Mass Manipulator", enteredThisTurn = true)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Shivan Dragon")
                .withLandsOnBattlefield(1, "Forest", 3)
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Goliath, Mass Manipulator")!!
            val ability = cardRegistry.getCard("Goliath, Mass Manipulator")!!.script.activatedAbilities.single()
            val activate = ActivateAbility(game.player1Id, source, ability.id)
            game.execute(activate).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.state.projectedState.getPower(source) shouldBe 4
            game.handSize(1) shouldBe 2
        }
    }
}
