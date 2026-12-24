package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VillagePillagersScenarioTest : ScenarioTestBase() {

    init {
        test("wither gives survivors counters and the dying Elf makes tapped Treasure") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Village Pillagers")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Village Pillagers").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 1
            game.isInGraveyard(2, "Llanowar Elves") shouldBe true
            game.state.getEntity(game.findPermanent("Treasure")!!)!!.has<TappedComponent>() shouldBe true
        }
    }
}
