package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Sporesower Thallid — at the beginning of your upkeep, put a spore counter on each Fungus you control
 * (itself included); nothing else gets one.
 */
class SporesowerThallidScenarioTest : ScenarioTestBase() {
    init {
        test("each Fungus you control gets a spore counter; other permanents don't") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Sporesower Thallid")
                .withCardOnBattlefield(1, "Fungusaur")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Deathspore Thallid")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()

            fun spores(id: EntityId) =
                game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.SPORE) ?: 0

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            spores(game.findPermanent("Sporesower Thallid")!!) shouldBe 1
            spores(game.findPermanent("Fungusaur")!!) shouldBe 1
            spores(game.findPermanent("Grizzly Bears")!!) shouldBe 0
            spores(game.findPermanent("Deathspore Thallid")!!) shouldBe 0
        }
    }
}
