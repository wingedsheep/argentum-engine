package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TalonGatesOfMadaraScenarioTest : ScenarioTestBase() {

    init {
        test("the hand ability puts the land onto the battlefield without using the land play") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Talon Gates of Madara")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInHand(1, "Plains")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findCardsInHand(1, "Talon Gates of Madara").single()
            val ability = cardRegistry.getCard("Talon Gates of Madara")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Talon Gates of Madara") shouldBe true
            val plains = game.findCardsInHand(1, "Plains").single()
            game.execute(PlayLand(game.player1Id, plains)).error shouldBe null
        }
    }
}
