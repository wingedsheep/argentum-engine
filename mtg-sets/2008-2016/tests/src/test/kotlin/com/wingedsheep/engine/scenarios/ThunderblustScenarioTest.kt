package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Thunderblust (EVE #63) — {2}{R}{R}{R} Creature — Elemental 7/2.
 *
 *   Haste
 *   This creature has trample as long as it has a -1/-1 counter on it.
 *   Persist
 *
 * A fresh Thunderblust has haste but no trample. Shocked, it persists back with a -1/-1 counter
 * as a 6/1 that now has trample (and still haste).
 */
class ThunderblustScenarioTest : ScenarioTestBase() {

    init {
        test("gains trample only after persisting back with a -1/-1 counter") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Thunderblust")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val original = game.findPermanent("Thunderblust")!!
            withClue("fresh: 7/2 with haste, no trample") {
                game.state.projectedState.getPower(original) shouldBe 7
                game.state.projectedState.hasKeyword(original, Keyword.HASTE) shouldBe true
                game.state.projectedState.hasKeyword(original, Keyword.TRAMPLE) shouldBe false
            }

            game.castSpell(1, "Shock", original).error shouldBe null
            game.resolveStack()

            val returned = game.findPermanent("Thunderblust")
            withClue("persist returns it with a -1/-1 counter") {
                returned shouldNotBe null
                game.state.getEntity(returned!!)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
            }
            withClue("returned: 6/1 with trample and haste") {
                game.state.projectedState.getPower(returned!!) shouldBe 6
                game.state.projectedState.getToughness(returned) shouldBe 1
                game.state.projectedState.hasKeyword(returned, Keyword.TRAMPLE) shouldBe true
                game.state.projectedState.hasKeyword(returned, Keyword.HASTE) shouldBe true
            }
        }
    }
}
