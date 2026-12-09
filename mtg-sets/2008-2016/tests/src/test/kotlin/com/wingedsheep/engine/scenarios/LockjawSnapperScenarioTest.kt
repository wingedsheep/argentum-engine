package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Lockjaw Snapper (SHM #255) — {4} Artifact Creature — Scarecrow 2/2.
 * "Wither
 *  When this creature dies, put a -1/-1 counter on each creature with a -1/-1 counter on it."
 */
class LockjawSnapperScenarioTest : ScenarioTestBase() {

    init {
        fun TestGame.minusCounters(id: EntityId) =
            state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

        test("when it dies, each creature that already has a -1/-1 counter gets another") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Lockjaw Snapper")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(giant) { c ->
                c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.MINUS_ONE_MINUS_ONE, 1))
            }

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Lockjaw Snapper")!!).error shouldBe null
            game.resolveStack()
            game.resolveStack()

            game.isInGraveyard(1, "Lockjaw Snapper") shouldBe true
            withClue("the countered Giant gets a second counter") {
                game.minusCounters(giant) shouldBe 2
            }
            withClue("the uncountered Bears are untouched") {
                game.minusCounters(bears) shouldBe 0
            }
        }
    }
}
