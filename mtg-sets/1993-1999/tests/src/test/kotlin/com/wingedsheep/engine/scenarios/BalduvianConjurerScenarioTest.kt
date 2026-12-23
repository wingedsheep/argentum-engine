package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BalduvianConjurerScenarioTest : ScenarioTestBase() {
    init {
        test("only a snow land can become a 2-2 creature and the land type is retained") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Balduvian Conjurer")
                .withCardOnBattlefield(2, "Island")
                .withCardOnBattlefield(2, "Snow-Covered Island")
                .build()
            val source = game.findPermanent("Balduvian Conjurer")!!
            val ability = cardRegistry.getCard("Balduvian Conjurer")!!.script.activatedAbilities.single()
            fun animate(name: String) = game.execute(ActivateAbility(
                game.player1Id, source, ability.id, targets = listOf(ChosenTarget.Permanent(game.findPermanent(name)!!))
            ))
            (animate("Island").error != null) shouldBe true
            animate("Snow-Covered Island").error shouldBe null
            game.resolveStack()
            val land = game.findPermanent("Snow-Covered Island")!!
            game.state.projectedState.hasType(land, "LAND") shouldBe true
            game.state.projectedState.isCreature(land) shouldBe true
            game.state.projectedState.getPower(land) shouldBe 2
            game.state.projectedState.getToughness(land) shouldBe 2
        }
    }
}
