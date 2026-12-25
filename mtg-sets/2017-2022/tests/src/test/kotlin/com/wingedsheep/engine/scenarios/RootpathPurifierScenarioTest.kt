package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.matchers.shouldBe

class RootpathPurifierScenarioTest : ScenarioTestBase() {
    init {
        test("basic applies to your lands and your library but skips other zones and players") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rootpath Purifier")
                .withCardOnBattlefield(1, "Urza's Tower")
                .withCardOnBattlefield(2, "Urza's Mine")
                .withCardInLibrary(1, "Urza's Power Plant")
                .withCardInGraveyard(1, "Urza's Tower")
                .withCardInLibrary(2, "Urza's Mine")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            fun basic(id: EntityId) = services.predicateEvaluator.matches(
                game.state, game.state.projectedState, id, GameObjectFilter.BasicLand, PredicateContext(game.player1Id)
            )
            basic(game.findPermanent("Urza's Tower")!!) shouldBe true
            basic(game.findPermanent("Urza's Mine")!!) shouldBe false
            basic(game.findCardsInLibrary(1, "Urza's Power Plant").single()) shouldBe true
            basic(game.findCardsInGraveyard(1, "Urza's Tower").single()) shouldBe false
            basic(game.findCardsInLibrary(2, "Urza's Mine").single()) shouldBe false
        }
    }
}
