package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BarbarianGuidesScenarioTest : ScenarioTestBase() {
    init {
        test("choosing Forest grants snow forestwalk then returns the creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Barbarian Guides")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Snow-Covered Forest")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Barbarian Guides")!!,
                cardRegistry.getCard("Barbarian Guides")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()

            val choice = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOf("Forest"))).error shouldBe null
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(bears, Keyword.SNOW_FORESTWALK) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            (game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error != null) shouldBe true
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInHand(1, "Grizzly Bears") shouldBe true
        }
    }
}
