package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ElvishHealerScenarioTest : ScenarioTestBase() {
    init {
        test("prevents two damage to a green creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Elvish Healer")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            val ability = cardRegistry.getCard("Elvish Healer")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Elvish Healer")!!, ability.id,
                targets = listOf(ChosenTarget.Permanent(bear))
            )).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", bear).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bear)!!.get<DamageComponent>()!!.amount shouldBe 1
        }
    }
}
