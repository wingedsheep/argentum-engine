package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CrownOfTheAgesScenarioTest : ScenarioTestBase() {
    init {
        test("only the Aura is targeted and the current host is excluded from the new choice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Crown of the Ages")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(2, "Holy Strength", "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 4)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Crown of the Ages")!!,
                cardRegistry.getCard("Crown of the Ages")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(game.findPermanent("Holy Strength")!!))
            )).error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as ChooseTargetsDecision).legalTargets[0] shouldBe listOf(bears)
            game.selectTargets(listOf(bears)).error shouldBe null
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }
    }
}
