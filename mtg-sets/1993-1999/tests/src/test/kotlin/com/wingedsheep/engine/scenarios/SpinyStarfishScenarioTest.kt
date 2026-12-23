package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SpinyStarfishScenarioTest : ScenarioTestBase() {
    init {
        test("unused shields don't count, regenerating an already tapped Starfish does") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Spiny Starfish")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardsInHand(1, "Lightning Bolt", 2)
                .build()
            val source = game.findPermanent("Spiny Starfish")!!
            repeat(3) {
                game.execute(ActivateAbility(
                    game.player1Id, source,
                    cardRegistry.getCard("Spiny Starfish")!!.script.activatedAbilities.single().id,
                )).error shouldBe null
                game.resolveStack()
            }
            repeat(2) {
                game.castSpell(1, "Lightning Bolt", source).error shouldBe null
                game.resolveStack()
            }
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanents("Starfish Token").size shouldBe 2
            game.isOnBattlefield("Spiny Starfish") shouldBe true
        }
    }
}
