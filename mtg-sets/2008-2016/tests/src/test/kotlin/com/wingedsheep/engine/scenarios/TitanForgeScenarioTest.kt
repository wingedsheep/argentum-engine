package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Titan Forge (MBS #141) — {3} Artifact.
 *
 * "{3}, {T}: Put a charge counter on this artifact.
 *  {T}, Remove three charge counters from this artifact: Create a 9/9 colorless Golem artifact creature token."
 */
class TitanForgeScenarioTest : ScenarioTestBase() {

    private fun board(chargeCounters: Int): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Titan Forge")
            .withLandsOnBattlefield(1, "Plains", 3)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        if (chargeCounters > 0) {
            val forge = game.findPermanent("Titan Forge")!!
            game.state = game.state.updateEntity(forge) { container ->
                container.with(CountersComponent().withAdded(CounterType.CHARGE, chargeCounters))
            }
        }
        return game
    }

    private fun TestGame.charges(): Int? =
        state.getEntity(findPermanent("Titan Forge")!!)!!.get<CountersComponent>()?.getCount(CounterType.CHARGE)

    init {
        val abilities = cardRegistry.getCard("Titan Forge")!!.script.activatedAbilities
        val chargeId = abilities[0].id
        val golemId = abilities[1].id

        context("Titan Forge") {
            test("{3}, {T} puts a charge counter on it") {
                val game = board(0)
                val forge = game.findPermanent("Titan Forge")!!
                game.execute(ActivateAbility(game.player1Id, forge, chargeId)).error shouldBe null
                game.resolveStack()
                game.charges() shouldBe 1
            }

            test("removing three charge counters creates a 9/9 Golem artifact token") {
                val game = board(3)
                val forge = game.findPermanent("Titan Forge")!!
                val result = game.execute(ActivateAbility(game.player1Id, forge, golemId))
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                val golem = game.findPermanents("Golem Token").single()
                game.state.projectedState.getPower(golem) shouldBe 9
                game.state.projectedState.getToughness(golem) shouldBe 9
                game.state.projectedState.hasType(golem, "ARTIFACT") shouldBe true
                withClue("the three counters were spent") { (game.charges() ?: 0) shouldBe 0 }
            }

            test("can't make a Golem with only two charge counters") {
                val game = board(2)
                val forge = game.findPermanent("Titan Forge")!!
                game.execute(ActivateAbility(game.player1Id, forge, golemId)).error shouldNotBe null
            }
        }
    }
}
