package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ProfessorHojoScenarioTest : ScenarioTestBase() {
    init {
        test("The first activation targeting your creature is discounted only once") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Professor Hojo")
                .withCardOnBattlefield(1, "Vulshok Morningstar")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val equipment = game.findPermanent("Vulshok Morningstar")!!
            val creature = game.findPermanent("Grizzly Bears")!!
            val equip = cardRegistry.requireCard("Vulshok Morningstar").activatedAbilities.single()
            val targets = listOf(ChosenTarget.Permanent(creature))
            val action = ActivateAbility(game.player1Id, equipment, equip.id, targets)
            game.execute(action).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(creature) shouldBe 4
            game.handSize(1) shouldBe 1
            game.getLegalActions(1).any { (it.action as? ActivateAbility)?.sourceId == equipment && it.isAffordable } shouldBe false
        }
    }
}
