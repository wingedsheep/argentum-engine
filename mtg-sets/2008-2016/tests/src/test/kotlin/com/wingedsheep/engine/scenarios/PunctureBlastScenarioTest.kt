package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Puncture Blast (EVE #60) — {2}{R} Instant.
 *
 *   Wither (This deals damage to creatures in the form of -1/-1 counters.)
 *   Puncture Blast deals 3 damage to any target.
 *
 * The wither is printed on the spell, not on a permanent: the damage reads it off the spell on
 * the stack.
 */
class PunctureBlastScenarioTest : ScenarioTestBase() {

    init {
        test("damage to a creature arrives as -1/-1 counters, not marked damage") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Puncture Blast")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(2, "Craw Wurm") // 6/4
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val wurm = game.findPermanent("Craw Wurm")!!
            val cast = game.castSpell(1, "Puncture Blast", wurm)
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            game.state.getEntity(wurm)?.get<CountersComponent>()
                ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 3
            (game.state.getEntity(wurm)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
            game.state.projectedState.getPower(wurm) shouldBe 3
            game.state.projectedState.getToughness(wurm) shouldBe 1
        }

        test("damage to a player is ordinary life loss") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Puncture Blast")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cast = game.castSpellTargetingPlayer(1, "Puncture Blast", 2)
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 17
        }
    }
}
