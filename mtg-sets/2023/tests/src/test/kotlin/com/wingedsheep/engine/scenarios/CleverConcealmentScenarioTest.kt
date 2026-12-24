package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CleverConcealmentScenarioTest : ScenarioTestBase() {

    init {
        test("nonland artifacts and creatures phase out together") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Clever Concealment")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Arcane Signet")
                .withLandsOnBattlefield(1, "Plains", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val ids = listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Arcane Signet")!!)
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Clever Concealment").single(),
                targets = ids.map { ChosenTarget.Permanent(it) }
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            ids.forEach { game.state.getEntity(it)!!.has<PhasedOutComponent>() shouldBe true }
        }
    }
}
