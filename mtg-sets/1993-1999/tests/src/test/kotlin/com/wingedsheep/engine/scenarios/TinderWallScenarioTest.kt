package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class TinderWallScenarioTest : ScenarioTestBase() {
    init {
        test("its mana ability can pay for two red spells without lands") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tinder Wall")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Lightning Bolt")
                .build()

            val ability = cardRegistry.getCard("Tinder Wall")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Tinder Wall")!!, ability.id
            )).error shouldBe null
            game.resolveStack()
            repeat(2) {
                game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
                game.resolveStack()
            }
            game.getLifeTotal(2) shouldBe 14
            game.isInGraveyard(1, "Tinder Wall") shouldBe true
        }
    }
}
