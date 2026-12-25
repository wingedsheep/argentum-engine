package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AngelicAberrationScenarioTest : ScenarioTestBase() {

    init {
        test("zero base power qualifies and two power bears do not") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Angelic Aberration")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Ornithopter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Angelic Aberration").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val offer = game.getPendingDecision() as SelectCardsDecision
            offer.options shouldBe listOf(game.findPermanent("Ornithopter")!!)
            game.selectCards(offer.options).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            val permanent = game.findPermanent("Eldrazi Angel Token")!!
            game.state.projectedState.getPower(permanent) shouldBe 4
            game.state.projectedState.getToughness(permanent) shouldBe 4
        }
    }
}
