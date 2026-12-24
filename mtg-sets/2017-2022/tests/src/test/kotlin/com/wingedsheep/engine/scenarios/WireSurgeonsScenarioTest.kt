package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WireSurgeonsScenarioTest : ScenarioTestBase() {
    init {
        test("encore is granted to artifact creatures and the copy has haste") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wire Surgeons")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInGraveyard(1, "Yotian Soldier")
                .withCardInGraveyard(1, "Mind Stone")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val soldier = game.findCardsInGraveyard(1, "Yotian Soldier").single()
            val actions = game.getLegalActions(1).mapNotNull { it.action as? ActivateAbility }
                .filter { it.sourceId in game.state.getGraveyard(game.player1Id) }
            actions.single().sourceId shouldBe soldier
            game.execute(actions.single()).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Yotian Soldier") shouldBe true
            val token = game.findPermanent("Yotian Soldier")!!
            game.state.projectedState.hasKeyword(token, Keyword.HASTE) shouldBe true
        }
    }
}
