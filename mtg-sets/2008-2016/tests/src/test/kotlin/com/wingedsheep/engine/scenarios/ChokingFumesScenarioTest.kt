package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Choking Fumes (MBS #4) — {2}{W} Instant.
 *
 * "Put a -1/-1 counter on each attacking creature."
 */
class ChokingFumesScenarioTest : ScenarioTestBase() {

    init {
        context("Choking Fumes") {
            test("puts a -1/-1 counter on each attacking creature and spares non-attackers") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Choking Fumes")
                    .withLandsOnBattlefield(1, "Plains", 3)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
                    .withCardOnBattlefield(2, "Memnite", summoningSickness = false)
                    .withActivePlayer(2)
                    .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                    .build()

                game.declareAttackers(mapOf("Hill Giant" to 1, "Memnite" to 1)).error shouldBe null
                game.execute(PassPriority(game.player2Id))

                game.castSpell(1, "Choking Fumes").error shouldBe null
                game.resolveStack()

                val giant = game.findPermanent("Hill Giant")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                withClue("the attacking Hill Giant is now 2/2") {
                    game.state.getEntity(giant)!!.get<CountersComponent>()
                        ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                    game.state.projectedState.getPower(giant) shouldBe 2
                    game.state.projectedState.getToughness(giant) shouldBe 2
                }
                withClue("the attacking 1/1 Memnite dies") {
                    game.isInGraveyard(2, "Memnite") shouldBe true
                }
                withClue("the non-attacking Grizzly Bears is untouched") {
                    (game.state.getEntity(bears)!!.get<CountersComponent>()
                        ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0) shouldBe 0
                }
            }
        }
    }
}
