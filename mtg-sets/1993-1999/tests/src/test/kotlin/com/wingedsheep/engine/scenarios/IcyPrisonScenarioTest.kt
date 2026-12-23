package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class IcyPrisonScenarioTest : ScenarioTestBase() {
    init {
        test("the next player may pay to prevent the sacrifice after an unaffordable first offer") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Icy Prison")
                .withLandsOnBattlefield(1, "Island", 3)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.getPendingDecision()!!.playerId shouldBe game.player1Id
            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Icy Prison") shouldBe true
            game.findAllPermanents("Island").count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 3
        }

        test("the leaves trigger releases the imprisoned creature under its owner's control") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Icy Prison")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInHand(1, "Disenchant")
                .build()
            game.castSpell(1, "Icy Prison").error shouldBe null
            game.resolveStack()
            if (game.hasPendingDecision()) game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.state = game.state.updateEntity(game.player1Id) { it.with(ManaPoolComponent(white = 2)) }
            game.castSpell(1, "Disenchant", game.findPermanent("Icy Prison")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Grizzly Bears")!!) shouldBe game.player2Id
        }
    }
}
