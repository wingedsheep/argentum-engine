package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Trapjaw Kelpie (EVE #164) — {4}{G/U}{G/U} Creature — Beast 3/3.
 *
 *   Flash
 *   Persist
 */
class TrapjawKelpieScenarioTest : ScenarioTestBase() {

    init {
        test("flash: cast during the opponent's main phase") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Trapjaw Kelpie")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withLandsOnBattlefield(1, "Island", 3)
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Trapjaw Kelpie").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Trapjaw Kelpie") shouldBe true
        }

        test("destroyed, it persists back as a 2/2") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Trapjaw Kelpie")
                .withCardInHand(1, "Doom Blade")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Doom Blade", game.findPermanent("Trapjaw Kelpie")!!).error shouldBe null
            game.resolveStack()

            val returned = game.findPermanent("Trapjaw Kelpie")
            withClue("persist returns it with a -1/-1 counter") {
                returned shouldNotBe null
                game.state.getEntity(returned!!)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getPower(returned) shouldBe 2
                game.state.projectedState.getToughness(returned) shouldBe 2
            }
        }
    }
}
