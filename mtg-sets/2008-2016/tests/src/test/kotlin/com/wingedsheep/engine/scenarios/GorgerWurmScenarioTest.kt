package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Gorger Wurm (Alara Reborn #56) — {3}{R}{G} Creature — Wurm 5/5. Devour 1.
 */
class GorgerWurmScenarioTest : ScenarioTestBase() {

    init {
        test("devouring one creature makes it enter with one +1/+1 counter") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Gorger Wurm")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Gorger Wurm").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()

            val wurm = game.findPermanent("Gorger Wurm")!!
            withClue("one creature devoured, devour 1 → one counter → 6/6") {
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.state.getEntity(wurm)!!.get<CountersComponent>()!!
                    .getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 1
                game.state.projectedState.getPower(wurm) shouldBe 6
            }
        }
    }
}
