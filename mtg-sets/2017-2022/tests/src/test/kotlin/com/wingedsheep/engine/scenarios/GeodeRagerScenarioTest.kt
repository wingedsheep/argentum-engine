package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.combat.GoadedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GeodeRagerScenarioTest : ScenarioTestBase() {

    init {
        test("landfall goads all and only the target player's creatures") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Geode Rager")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Walking Corpse")
                .withCardOnBattlefield(2, "Island")
                .withCardInHand(1, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val mountain = game.findCardsInHand(1, "Mountain").single()
            game.execute(PlayLand(game.player1Id, mountain)).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()

            fun goaders(name: String) = game.state.getEntity(game.findPermanent(name)!!)
                ?.get<GoadedComponent>()?.goaderIds.orEmpty()
            goaders("Grizzly Bears") shouldBe setOf(game.player1Id)
            goaders("Walking Corpse") shouldBe setOf(game.player1Id)
            goaders("Island").isEmpty() shouldBe true
            goaders("Geode Rager").isEmpty() shouldBe true
        }
    }
}
