package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SashAndWaistcoatUnmenScenarioTest : ScenarioTestBase() {

    init {
        test("manifest turns the top card into a two power creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sash and Waistcoat, Unmen")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Sash and Waistcoat, Unmen")!!
            val ability = cardRegistry.getCard("Sash and Waistcoat, Unmen")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.librarySize(1) shouldBe 0
            val creatures = game.state.getBattlefield().filter { game.state.projectedState.isCreature(it) }
            creatures.size shouldBe 2
            game.state.projectedState.getPower(creatures.single { it != source }) shouldBe 2
        }
    }
}
