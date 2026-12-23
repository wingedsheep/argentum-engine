package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ShiftingShadowScenarioTest : ScenarioTestBase() {
    init {
        test("the Aura moves to the replacement creature after destroying its host") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(2, "Shivan Dragon")
                .withCardAttachedTo(1, "Shifting Shadow", "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            val dragon = game.findPermanent("Shivan Dragon")!!
            val aura = game.findPermanent("Shifting Shadow")!!
            game.state.getEntity(aura)!!.get<AttachedToComponent>()!!.targetId shouldBe dragon
            game.state.projectedState.hasKeyword(dragon, Keyword.HASTE) shouldBe true
        }
    }
}
