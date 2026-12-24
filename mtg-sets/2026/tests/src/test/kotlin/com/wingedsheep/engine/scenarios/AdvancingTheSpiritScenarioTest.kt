package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AdvancingTheSpiritScenarioTest : ScenarioTestBase() {

    init {
        test("the first power-up ignores colored mana and the second keeps its cost") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Advancing the Spirit")
                .withCardOnBattlefield(1, "Donald Blake, Guise of Thor")
                .withCardOnBattlefield(1, "Molly Hayes, Runaway")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val blake = game.findPermanent("Donald Blake, Guise of Thor")!!
            val ability = cardRegistry.getCard("Donald Blake, Guise of Thor")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, blake, ability.id)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(blake) shouldBe 3

            val molly = game.findPermanent("Molly Hayes, Runaway")!!
            val other = cardRegistry.getCard("Molly Hayes, Runaway")!!.script.activatedAbilities.single()
            (game.execute(ActivateAbility(game.player1Id, molly, other.id)).error != null) shouldBe true
        }
    }
}
