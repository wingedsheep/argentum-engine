package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MeriekeRiBeritScenarioTest : ScenarioTestBase() {
    init {
        test("untapping Merieke destroys the stolen creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Merieke Ri Berit")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(1, "Norritt")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            val merieke = game.findPermanent("Merieke Ri Berit")!!
            val ability = cardRegistry.getCard("Merieke Ri Berit")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, merieke, ability.id, targets = listOf(ChosenTarget.Permanent(bears))
            )).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getController(bears) shouldBe game.player1Id
            val untap = cardRegistry.getCard("Norritt")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Norritt")!!, untap.id, targets = listOf(ChosenTarget.Permanent(merieke))
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(merieke)!!.has<TappedComponent>() shouldBe false
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
