package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TerritorialAetherkiteScenarioTest : ScenarioTestBase() {

    init {
        test("energy payment creates a separate damage trigger that excludes the source") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Territorial Aetherkite")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Walking Corpse")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Territorial Aetherkite").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            (game.getPendingDecision() as ChooseNumberDecision).maxValue shouldBe 2
            game.chooseNumber(2).error shouldBe null
            game.state.stack.size shouldBe 1
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.resolveStack()
            game.isOnBattlefield("Territorial Aetherkite") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Walking Corpse") shouldBe true
        }
    }
}
