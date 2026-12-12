package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AlternativePaymentChoice
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ConvokePayment
import io.kotest.matchers.shouldBe

/** Kavu Primarch — Convoke can help pay the kicker, and only a kicked Primarch gets counters. */
class KavuPrimarchScenarioTest : ScenarioTestBase() {

    init {
        test("kicked with convoke's help, it enters as a 7/7") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Kavu Primarch")
                .withLandsOnBattlefield(1, "Forest", 7)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(
                CastSpell(
                    game.player1Id, game.findCardsInHand(1, "Kavu Primarch").single(),
                    alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(bears to ConvokePayment())),
                    declaredCostSlot = ChoiceSlot.KICKED
                )
            ).error shouldBe null
            game.state.getEntity(bears)?.has<TappedComponent>() shouldBe true
            game.resolveStack()
            val kavu = game.findPermanent("Kavu Primarch")!!
            game.state.projectedState.getPower(kavu) shouldBe 7
            game.state.projectedState.getToughness(kavu) shouldBe 7
        }

        test("unkicked, it is a plain 3/3") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Kavu Primarch")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Kavu Primarch").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Kavu Primarch")!!) shouldBe 3
        }
    }
}
