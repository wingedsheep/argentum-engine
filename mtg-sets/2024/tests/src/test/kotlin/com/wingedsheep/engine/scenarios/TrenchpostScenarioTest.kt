package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TrenchpostScenarioTest : ScenarioTestBase() {

    init {
        test("a Locus with every nonbasic land type adds one to the mill count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Trenchpost")
                .withCardOnBattlefield(1, "Planar Nexus")
                .withLandsOnBattlefield(1, "Forest", 3)
                .apply { repeat(5) { withCardInLibrary(2, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Trenchpost")!!
            val ability = cardRegistry.getCard("Trenchpost")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, source, ability.id, targets = listOf(ChosenTarget.Player(game.player2Id)))).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.librarySize(2) shouldBe 3
        }
    }
}
