package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class CycleOfLifeScenarioTest : ScenarioTestBase() {
    init {
        test("only a creature spell you cast this turn qualifies, and your upkeep restores and grows it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Cycle of Life")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(2, "Mountain")
                .withCardInLibrary(1, "Plains")
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            val cycle = ActivateAbility(
                game.player1Id,
                game.findPermanent("Cycle of Life")!!,
                cardRegistry.getCard("Cycle of Life")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!))
            )
            game.execute(cycle).error shouldNotBe null
            game.execute(cycle.copy(targets = listOf(ChosenTarget.Permanent(bears)))).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Cycle of Life") shouldBe true
            game.state.projectedState.getPower(bears) shouldBe 0
            game.state.projectedState.getToughness(bears) shouldBe 1
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 0
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 3
        }
    }
}
