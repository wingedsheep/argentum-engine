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
 * Hotheaded Giant (EVE #57) — {3}{R} Creature — Giant Warrior 4/4.
 *
 *   Haste
 *   This creature enters with two -1/-1 counters on it unless you've cast another red spell this turn.
 *
 * The point of the test is "another", read as the Giant enters: its own red cast must not count,
 * a red spell cast earlier does, and an opponent's red spell doesn't.
 */
class HotheadedGiantScenarioTest : ScenarioTestBase() {

    private fun minusCounters(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

    init {
        test("cast alone, its own cast doesn't count — enters as a 2/2") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Hotheaded Giant")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Hotheaded Giant").error shouldBe null
            game.resolveStack()

            val giant = game.findPermanent("Hotheaded Giant")!!
            minusCounters(game, giant) shouldBe 2
            game.state.projectedState.getPower(giant) shouldBe 2
            game.state.projectedState.getToughness(giant) shouldBe 2
        }

        test("after another red spell this turn — enters as a 4/4 with no counters") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Hotheaded Giant")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bolt = game.castSpellTargetingPlayer(1, "Lightning Bolt", 2)
            withClue("Lightning Bolt should cast: ${bolt.error}") { bolt.error shouldBe null }
            game.resolveStack()

            game.castSpell(1, "Hotheaded Giant").error shouldBe null
            game.resolveStack()

            val giant = game.findPermanent("Hotheaded Giant")!!
            minusCounters(game, giant) shouldBe 0
            game.state.projectedState.getPower(giant) shouldBe 4
            game.state.projectedState.getToughness(giant) shouldBe 4
        }

        test("an opponent's red spell doesn't count") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Hotheaded Giant")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passPriority()
            val bolt = game.castSpellTargetingPlayer(2, "Lightning Bolt", 1)
            withClue("Lightning Bolt should cast: ${bolt.error}") { bolt.error shouldBe null }
            game.resolveStack()

            game.castSpell(1, "Hotheaded Giant").error shouldBe null
            game.resolveStack()

            val giant = game.findPermanent("Hotheaded Giant")!!
            minusCounters(game, giant) shouldBe 2
        }
    }
}
