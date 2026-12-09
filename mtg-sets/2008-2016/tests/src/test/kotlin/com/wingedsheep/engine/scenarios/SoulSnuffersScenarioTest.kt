package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Soul Snuffers (EVE #45) — {2}{B}{B} Creature — Elemental Shaman 3/3.
 *
 *   When this creature enters, put a -1/-1 counter on each creature.
 *
 * "Each creature" includes both players' creatures and Soul Snuffers itself.
 */
class SoulSnuffersScenarioTest : ScenarioTestBase() {

    init {
        test("puts a -1/-1 counter on every creature, including itself") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Soul Snuffers")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Soul Snuffers").error shouldBe null
            game.resolveStack()

            fun minusCounters(name: String): Int? =
                game.state.getEntity(game.findPermanent(name)!!)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE)

            withClue("Soul Snuffers itself, our Bears and the opponent's Giant each got one") {
                minusCounters("Soul Snuffers") shouldBe 1
                minusCounters("Grizzly Bears") shouldBe 1
                minusCounters("Hill Giant") shouldBe 1
            }
            withClue("the 2/1 Savannah Lions died to its counter") {
                game.isOnBattlefield("Savannah Lions") shouldBe false
                game.isInGraveyard(2, "Savannah Lions") shouldBe true
            }
        }
    }
}
