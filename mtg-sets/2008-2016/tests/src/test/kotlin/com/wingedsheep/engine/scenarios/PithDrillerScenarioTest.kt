package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Pith Driller (NPH #69) — {4}{B/P} Artifact Creature — Phyrexian Horror, 2/4.
 *
 *   ({B/P} can be paid with either {B} or 2 life.)
 *   When this creature enters, put a -1/-1 counter on target creature.
 */
class PithDrillerScenarioTest : ScenarioTestBase() {
    init {
        context("Pith Driller") {
            test("entering puts a -1/-1 counter on the target creature") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Pith Driller")
                    .withLandsOnBattlefield(1, "Swamp", 5)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!

                val cast = game.castSpell(1, "Pith Driller")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
                game.submitDecision(TargetsResponse(decision.id, mapOf(0 to listOf(bears)))).error shouldBe null
                game.resolveStack()

                game.state.getEntity(bears)!!.get<CountersComponent>()!!
                    .getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getPower(bears) shouldBe 1
                game.state.projectedState.getToughness(bears) shouldBe 1
            }
        }
    }
}
