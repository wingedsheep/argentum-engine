package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Spread the Sickness (MBS #56) — {4}{B} Sorcery.
 *
 * "Destroy target creature, then proliferate."
 */
class SpreadTheSicknessScenarioTest : ScenarioTestBase() {

    init {
        context("Spread the Sickness") {
            test("destroys the target, then proliferates a chosen permanent's counters") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Spread the Sickness")
                    .withLandsOnBattlefield(1, "Swamp", 5)
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val giant = game.findPermanent("Hill Giant")!!
                game.state = game.state.updateEntity(giant) { container ->
                    container.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 1))
                }
                val bears = game.findPermanent("Grizzly Bears")!!

                val cast = game.castSpell(1, "Spread the Sickness", bears)
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                game.selectCards(listOf(giant)).error shouldBe null
                game.resolveStack()

                withClue("the target was destroyed") { game.isInGraveyard(2, "Grizzly Bears") shouldBe true }
                withClue("proliferate added a second +1/+1 counter") {
                    game.state.getEntity(giant)!!.get<CountersComponent>()
                        ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
                }
            }
        }
    }
}
