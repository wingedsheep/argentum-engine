package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KjeldoranEliteGuardScenarioTest : ScenarioTestBase() {
    init {
        test("guard dies when the boosted creature is exiled later this turn") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kjeldoran Elite Guard")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInHand(1, "Swords to Plowshares")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            val ability = cardRegistry.getCard("Kjeldoran Elite Guard")!!.script.activatedAbilities.single()
            val bear = game.findPermanent("Grizzly Bears")!!
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Kjeldoran Elite Guard")!!, ability.id, listOf(ChosenTarget.Permanent(bear))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 4
            game.castSpell(1, "Swords to Plowshares", bear).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Kjeldoran Elite Guard") shouldBe true
        }
    }
}
