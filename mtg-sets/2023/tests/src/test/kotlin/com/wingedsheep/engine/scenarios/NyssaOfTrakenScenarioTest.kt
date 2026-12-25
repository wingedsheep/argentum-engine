package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NyssaOfTrakenScenarioTest : ScenarioTestBase() {
    init {
        test("one sacrifice allows tapping one creature and draws a card") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nyssa of Traken")
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Island")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Nyssa of Traken" to 2)).error shouldBe null
            game.resolveStack()

            game.selectCards(listOf(game.findPermanent("Sol Ring")!!)).error shouldBe null
            val target = game.findPermanent("Hill Giant")!!
            game.selectTargets(listOf(target)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Sol Ring") shouldBe true
            game.isInHand(1, "Island") shouldBe true
            game.state.getEntity(target)!!.has<TappedComponent>() shouldBe true
        }

        test("declining all sacrifices creates no reflexive ability") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nyssa of Traken")
                .withCardOnBattlefield(1, "Sol Ring")
                .withCardInLibrary(1, "Island")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Nyssa of Traken" to 2)).error shouldBe null
            game.resolveStack()

            game.skipSelection().error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.state.stack.size shouldBe 0
            game.isOnBattlefield("Sol Ring") shouldBe true
            game.handSize(1) shouldBe 0
        }
    }
}
