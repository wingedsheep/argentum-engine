package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class AvizoaScenarioTest : ScenarioTestBase() {
    init {
        test("the free pump is limited to once and skips its controller's next untap step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Avizoa")
                .withCardOnBattlefield(1, "Island", tapped = true)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .inPhase(Phase.ENDING, Step.END)
                .withActivePlayer(2).withPriorityPlayer(1)
                .build()
            val jellyfish = game.findPermanent("Avizoa")!!
            val pump = ActivateAbility(
                game.player1Id, jellyfish, cardRegistry.getCard("Avizoa")!!.script.activatedAbilities.single().id
            )
            game.execute(pump).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(jellyfish) shouldBe 4
            game.passPriority()
            game.execute(pump).error shouldNotBe null
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getEntity(game.findPermanent("Island")!!)!!.has<TappedComponent>() shouldBe true
            game.state.projectedState.getPower(jellyfish) shouldBe 2
        }
    }
}
