package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class YumeChroniclerOfValorScenarioTest : ScenarioTestBase() {

    init {
        test("another player pays the generic mana and both draw") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Yume, Chronicler of Valor")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(2, "Island", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .withCardInLibrary(2, "Plains")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            val ask = game.getPendingDecision() as ChooseOptionDecision
            ask.playerId shouldBe game.player1Id
            game.submitDecision(OptionChosenResponse(ask.id, 1)).error shouldBe null
            val payment = game.getPendingDecision() as ChooseOptionDecision
            payment.playerId shouldBe game.player2Id
            game.submitDecision(OptionChosenResponse(payment.id, 1)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            val trigger = game.state.stack.firstNotNullOf { game.state.getEntity(it)?.get<TriggeredAbilityOnStackComponent>() }
            trigger.sourceId shouldBe game.findPermanent("Yume, Chronicler of Valor")
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInHand(1, "Forest") shouldBe true
            game.isInHand(2, "Plains") shouldBe true
            game.state.getEntity(game.findPermanent("Island")!!)!!.has<TappedComponent>() shouldBe true
        }

        test("each of two Yumes draws when the spell is assisted") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mirror Box")
                .withCardOnBattlefield(1, "Yume, Chronicler of Valor")
                .withCardOnBattlefield(1, "Yume, Chronicler of Valor")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(2, "Island", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest"); withCardInLibrary(2, "Plains") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            repeat(2) {
                val ask = game.getPendingDecision() as ChooseOptionDecision
                game.submitDecision(OptionChosenResponse(ask.id, 1)).error shouldBe null
            }
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
            game.handSize(2) shouldBe 2
        }
    }
}
