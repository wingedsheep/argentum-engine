package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class NiveaBelovedBattlemageScenarioTest : ScenarioTestBase() {

    init {
        test("sacrificing Nivea leaves a hasty Akroma token") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nivea, Beloved Battlemage")
                .withLandsOnBattlefield(1, "Plains", 8)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Nivea, Beloved Battlemage")!!
            val ability = cardRegistry.getCard("Nivea, Beloved Battlemage")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val permanent = game.findPermanent("Akroma, Angel of Wrath")!!
            game.state.projectedState.getPower(permanent) shouldBe 6
            game.state.projectedState.getToughness(permanent) shouldBe 6

            game.isInGraveyard(1, "Nivea, Beloved Battlemage") shouldBe true
            game.state.projectedState.hasKeyword(permanent, Keyword.HASTE) shouldBe true
        }
    }
}
