package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Venerated Teacher (ROE #93) — "put two level counters on each creature you control with level
 * up": reads the Level up keyword, skips creatures without it and the opponent's levelers.
 */
class VeneratedTeacherScenarioTest : ScenarioTestBase() {
    init {
        test("ETB puts two level counters on each creature you control with level up, and only those") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Student of Warfare")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Student of Warfare")
                .withCardInHand(1, "Venerated Teacher")
                .withLandsOnBattlefield(1, "Island", 3)
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            fun levels(id: EntityId) =
                game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.LEVEL) ?: 0

            val mine = game.findPermanents("Student of Warfare").single { game.state.projectedState.getController(it) == game.player1Id }
            val theirs = game.findPermanents("Student of Warfare").single { it != mine }
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Venerated Teacher").error shouldBe null
            game.resolveStack()

            levels(mine) shouldBe 2
            levels(theirs) shouldBe 0
            levels(bears) shouldBe 0
            game.state.projectedState.getPower(mine) shouldBe 3
            game.state.projectedState.hasKeyword(mine, Keyword.FIRST_STRIKE) shouldBe true
        }
    }
}
