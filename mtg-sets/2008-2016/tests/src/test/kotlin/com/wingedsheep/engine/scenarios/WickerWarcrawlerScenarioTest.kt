package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Wicker Warcrawler (SHM #269) — {5} Artifact Creature — Scarecrow 6/6.
 * "Whenever this creature attacks or blocks, put a -1/-1 counter on it at end of combat."
 *
 * The counter is delayed: the Warcrawler deals combat damage as a 6/6 and only shrinks afterwards.
 */
class WickerWarcrawlerScenarioTest : ScenarioTestBase() {
    init {
        fun TestGame.warcrawlerCounters(): Int {
            val id = findPermanent("Wicker Warcrawler")!!
            return state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0
        }

        test("attacking puts a -1/-1 counter on it at end of combat, after it dealt 6 damage") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Wicker Warcrawler")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Wicker Warcrawler" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.getLifeTotal(2) shouldBe 14
            withClue("the counter arrives at end of combat") {
                game.warcrawlerCounters() shouldBe 1
            }
        }

        test("blocking puts a -1/-1 counter on it at end of combat") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Wicker Warcrawler")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wicker Warcrawler" to listOf("Grizzly Bears"))).error shouldBe null

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.warcrawlerCounters() shouldBe 1
        }
    }
}
