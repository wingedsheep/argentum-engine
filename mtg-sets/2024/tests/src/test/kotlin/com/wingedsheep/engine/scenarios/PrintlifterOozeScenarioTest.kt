package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PrintlifterOozeScenarioTest : ScenarioTestBase() {

    init {
        test("the new Ooze counts creatures already present including the face-up source") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Printlifter Ooze")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 7)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val hidden = game.findCardsInHand(1, "Printlifter Ooze").single()
            game.execute(CastSpell(game.player1Id, hidden, castFaceDown = true)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.isFaceDown(hidden) shouldBe true
            game.execute(TurnFaceUp(game.player1Id, hidden)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val ooze = game.findPermanents("Ooze Token").single()
            game.state.getEntity(ooze)!!.get<CountersComponent>()!!.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            game.state.projectedState.hasKeyword(ooze, Keyword.TRAMPLE) shouldBe true
        }
    }
}
