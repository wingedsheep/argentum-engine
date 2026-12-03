package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Fuel for the Cause (MBS #25) — {2}{U}{U} Instant.
 *
 * "Counter target spell, then proliferate."
 */
class FuelForTheCauseScenarioTest : ScenarioTestBase() {

    init {
        context("Fuel for the Cause") {
            test("counters the target spell, then proliferates") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardInHand(2, "Fuel for the Cause")
                    .withLandsOnBattlefield(2, "Island", 4)
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val giant = game.findPermanent("Hill Giant")!!
                game.state = game.state.updateEntity(giant) { container ->
                    container.with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 1))
                }

                game.castSpell(1, "Grizzly Bears").error shouldBe null
                game.execute(PassPriority(game.player1Id))

                val bearsSpell = game.state.stack.first {
                    game.state.getEntity(it)?.get<CardComponent>()?.name == "Grizzly Bears"
                }
                val fuel = game.state.getHand(game.player2Id).first {
                    game.state.getEntity(it)?.get<CardComponent>()?.name == "Fuel for the Cause"
                }
                game.execute(
                    CastSpell(game.player2Id, fuel, listOf(ChosenTarget.Spell(bearsSpell)))
                ).error shouldBe null
                game.resolveStack()

                game.selectCards(listOf(giant)).error shouldBe null
                game.resolveStack()

                withClue("Grizzly Bears was countered") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe false
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                }
                withClue("proliferate added a second +1/+1 counter to Hill Giant") {
                    game.state.getEntity(giant)!!.get<CountersComponent>()
                        ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
                }
            }
        }
    }
}
