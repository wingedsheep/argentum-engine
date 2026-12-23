package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SerratedArrowsScenarioTest : ScenarioTestBase() {
    init {
        test("the final arrow pays immediately and leaves the artifact until its controller's upkeep") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Serrated Arrows")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(2, "Forest")
                .build()
            game.castSpell(1, "Serrated Arrows").error shouldBe null
            game.resolveStack()
            val arrows = game.findPermanent("Serrated Arrows")!!
            game.state.getEntity(arrows)!!.get<CountersComponent>()!!.getCount(CounterType.ARROWHEAD) shouldBe 3
            game.state = game.state.updateEntity(arrows) { it.with(CountersComponent(mapOf(CounterType.ARROWHEAD to 1))) }
            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(ActivateAbility(
                game.player1Id, arrows, cardRegistry.getCard("Serrated Arrows")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(bears))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 1
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isOnBattlefield("Serrated Arrows") shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInGraveyard(1, "Serrated Arrows") shouldBe true
        }
    }
}
