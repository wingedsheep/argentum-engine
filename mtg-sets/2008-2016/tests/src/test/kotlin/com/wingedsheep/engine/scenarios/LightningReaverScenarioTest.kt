package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Lightning Reaver (Alara Reborn #42) — {3}{B}{R} Creature — Zombie Beast 3/3.
 *
 * "Haste; fear. Whenever this creature deals combat damage to a player, put a charge counter on it.
 * At the beginning of your end step, this creature deals damage equal to the number of charge
 * counters on it to each opponent."
 */
class LightningReaverScenarioTest : ScenarioTestBase() {
    init {
        test("combat damage to a player adds a charge counter, which the end step turns into damage") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Lightning Reaver", summoningSickness = true)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val reaver = game.findPermanent("Lightning Reaver")!!

            withClue("haste and fear") {
                game.state.projectedState.hasKeyword(reaver, Keyword.HASTE) shouldBe true
                game.state.projectedState.hasKeyword(reaver, Keyword.FEAR) shouldBe true
            }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            withClue("haste lets it attack the turn it arrived") {
                game.declareAttackers(mapOf("Lightning Reaver" to 2)).error shouldBe null
            }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers()
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.passPriority()
            game.resolveStack()

            withClue("3 combat damage, then a charge counter") {
                game.getLifeTotal(2) shouldBe 17
                game.state.getEntity(reaver)!!.get<CountersComponent>()!!.getCount(CounterType.CHARGE) shouldBe 1
            }

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            withClue("the end step deals 1 damage per charge counter to the opponent") {
                game.getLifeTotal(2) shouldBe 16
                game.getLifeTotal(1) shouldBe 20
            }
        }
    }
}
