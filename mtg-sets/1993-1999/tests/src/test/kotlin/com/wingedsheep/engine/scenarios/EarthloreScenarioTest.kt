package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EarthloreScenarioTest : ScenarioTestBase() {
    init {
        test("taps the attached land and pumps a blocker") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardAttachedTo(1, "Earthlore", "Forest")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).error shouldBe null
            game.passPriority()
            val bear = game.findPermanent("Grizzly Bears")!!
            val ability = cardRegistry.getCard("Earthlore")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Earthlore")!!, ability.id,
                targets = listOf(ChosenTarget.Permanent(bear))
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Forest")!!)!!.has<TappedComponent>() shouldBe true
            game.state.projectedState.getToughness(bear) shouldBe 4
        }
    }
}
