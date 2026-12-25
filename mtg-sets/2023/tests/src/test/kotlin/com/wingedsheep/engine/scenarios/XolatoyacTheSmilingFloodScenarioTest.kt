package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class XolatoyacTheSmilingFloodScenarioTest : ScenarioTestBase() {

    init {
        test("the attacked land keeps its previous type and is untapped at end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Xolatoyac, the Smiling Flood")
                .withCardOnBattlefield(1, "Forest", tapped = true)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Xolatoyac, the Smiling Flood" to 2)).error shouldBe null

            val forest = game.findPermanent("Forest")!!
            if (game.getPendingDecision() is ChooseTargetsDecision) game.selectTargets(listOf(forest)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasSubtype(forest, "Island") shouldBe true
            game.state.projectedState.hasSubtype(forest, "Forest") shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.state.getEntity(forest)!!.has<TappedComponent>() shouldBe false
        }
    }
}
