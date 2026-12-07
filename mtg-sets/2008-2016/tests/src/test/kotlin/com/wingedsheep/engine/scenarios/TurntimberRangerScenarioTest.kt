package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Turntimber Ranger (ZEN #191) — {3}{G}{G} 2/2 Ally. "Whenever this creature or another Ally you
 * control enters, you may create a 2/2 green Wolf creature token. If you do, put a +1/+1 counter
 * on this creature."
 *
 * Proves accepting makes a Wolf and puts the counter on the Ranger, and declining makes neither.
 */
class TurntimberRangerScenarioTest : ScenarioTestBase() {
    private fun TestGame.plusOneCounters(): Int =
        state.getEntity(findPermanent("Turntimber Ranger")!!)
            ?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    init {
        test("its own arrival creates a Wolf and puts a +1/+1 counter on it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Turntimber Ranger")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Turntimber Ranger").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            game.findPermanents("Wolf Token") shouldHaveSize 1
            game.plusOneCounters() shouldBe 1
        }

        test("declining creates no Wolf and adds no counter") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Turntimber Ranger")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Turntimber Ranger").error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            game.findPermanents("Wolf Token") shouldHaveSize 0
            game.plusOneCounters() shouldBe 0
        }
    }
}
