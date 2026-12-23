package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MartyrdomScenarioTest : ScenarioTestBase() {
    init {
        test("the temporary ability diverts exactly one point to its own bearer") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Martyrdom")
                .withCardInHand(1, "Lightning Bolt")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Martyrdom", bears).error shouldBe null
            game.resolveStack()
            val grant = game.state.grantedActivatedAbilities.single { it.entityId == bears }
            grant.restrictedActivatorId shouldBe game.player1Id
            game.execute(ActivateAbility(
                game.player1Id, bears, grant.ability.id, listOf(ChosenTarget.Player(game.player1Id))
            )).error shouldBe null
            game.resolveStack()
            game.execute(CastSpell(
                game.player1Id, game.state.getHand(game.player1Id).single(), listOf(ChosenTarget.Player(game.player1Id))
            )).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
            game.state.getEntity(bears)!!.get<DamageComponent>()!!.amount shouldBe 1
        }
    }
}
