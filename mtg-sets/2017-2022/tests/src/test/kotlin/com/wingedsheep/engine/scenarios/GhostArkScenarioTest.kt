package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CrewVehicle
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GhostArkScenarioTest : ScenarioTestBase() {
    init {
        test("crewing grants an activatable unearth only to artifact creatures in the graveyard") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Ghost Ark")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Ornithopter")
                .withCardInGraveyard(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val ark = game.findPermanent("Ghost Ark")!!
            val bear = game.findPermanent("Grizzly Bears")!!
            game.execute(CrewVehicle(game.player1Id, ark, listOf(bear))).error shouldBe null
            game.resolveStack()
            val thopter = game.findCardsInGraveyard(1, "Ornithopter").single()
            val giant = game.findCardsInGraveyard(1, "Hill Giant").single()
            val options = game.getLegalActions(1).map { it.action }.filterIsInstance<ActivateAbility>()
            options.any { it.sourceId == giant } shouldBe false
            game.execute(options.single { it.sourceId == thopter }).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(thopter, Keyword.HASTE) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.state.getExile(game.player1Id).contains(thopter) shouldBe true
        }
    }
}
