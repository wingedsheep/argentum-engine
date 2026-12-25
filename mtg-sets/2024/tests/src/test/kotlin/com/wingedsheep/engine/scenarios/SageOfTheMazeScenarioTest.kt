package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SageOfTheMazeScenarioTest : ScenarioTestBase() {

    init {
        test("animate a Gate for twice the Gate count") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sage of the Maze")
                .withCardOnBattlefield(1, "Planar Nexus")
                .withCardOnBattlefield(1, "Simic Guildgate")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val land = game.findPermanent("Planar Nexus")!!
            val source = game.findPermanent("Sage of the Maze")!!
            val ability = cardRegistry.getCard("Sage of the Maze")!!.script.activatedAbilities.get(1)
            game.execute(ActivateAbility(game.player1Id, source, ability.id, targets = listOf(ChosenTarget.Permanent(land)))).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Planar Nexus")!!
            game.state.projectedState.getPower(permanent) shouldBe 4
            game.state.projectedState.getToughness(permanent) shouldBe 4

            game.state.projectedState.hasSubtype(land, "Citizen") shouldBe true
            game.state.projectedState.hasKeyword(land, Keyword.HASTE) shouldBe true
        }
    }
}
