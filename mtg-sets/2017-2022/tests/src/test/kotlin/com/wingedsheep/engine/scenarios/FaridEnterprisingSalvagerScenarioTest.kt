package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.wth.cards.MindStone
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FaridEnterprisingSalvagerScenarioTest : ScenarioTestBase() {
    init {
        test("a nontoken artifact dying produces a noncreature Scrap artifact") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Farid, Enterprising Salvager")
                .withCardOnBattlefield(1, "Mind Stone")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val stone = game.findPermanent("Mind Stone")!!
            game.execute(ActivateAbility(game.player1Id, stone, MindStone.activatedAbilities.last().id)).error shouldBe null
            game.resolveStack()
            val scrap = game.findPermanent("Scrap")!!
            game.state.projectedState.isCreature(scrap) shouldBe false
            game.state.projectedState.hasType(scrap, "ARTIFACT") shouldBe true
        }
    }
}
