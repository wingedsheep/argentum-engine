package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.brc.cards.TawnosSolemnSurvivor
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TawnosSolemnSurvivorScenarioTest : ScenarioTestBase() {
    init {
        test("choosing no target still mills two cards") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Tawnos, Solemn Survivor")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val tawnos = game.findPermanent("Tawnos, Solemn Survivor")!!
            game.execute(ActivateAbility(game.player1Id, tawnos, TawnosSolemnSurvivor.activatedAbilities.first().id)).error shouldBe null
            game.resolveStack()
            game.librarySize(1) shouldBe 0
            game.graveyardSize(1) shouldBe 2
        }
    }
}
