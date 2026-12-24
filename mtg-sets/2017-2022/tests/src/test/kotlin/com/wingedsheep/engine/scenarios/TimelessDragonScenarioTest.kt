package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TimelessDragonScenarioTest : ScenarioTestBase() {

    init {
        test("eternalize creates a 4/4 flying Zombie Dragon") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Timeless Dragon")
                .withLandsOnBattlefield(1, "Plains", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findCardsInGraveyard(1, "Timeless Dragon").single()
            val ability = cardRegistry.getCard("Timeless Dragon")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInExile(1, "Timeless Dragon") shouldBe true
            val token = game.findPermanent("Timeless Dragon")!!
            val projected = game.state.projectedState
            projected.hasSubtype(token, "Zombie") shouldBe true
            projected.hasSubtype(token, "Dragon") shouldBe true
            projected.getPower(token) shouldBe 4
            projected.getToughness(token) shouldBe 4
            projected.hasKeyword(token, Keyword.FLYING) shouldBe true
        }
    }
}
