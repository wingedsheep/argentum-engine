package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Ravaging Riftwurm — Future Sight #135, {1}{G}{G} Creature — Wurm 6/6.
 * "Kicker {4}. Vanishing 2. If this creature was kicked, it enters with three additional time
 * counters on it."
 *
 * Two enters-with replacements stack on one entry: vanishing's synthesized two time counters and
 * the kicked clause's three — five in all when kicked, two otherwise.
 */
class RavagingRiftwurmScenarioTest : ScenarioTestBase() {

    init {
        context("Ravaging Riftwurm") {

            fun game(kicked: Boolean) = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Ravaging Riftwurm")
                .withLandsOnBattlefield(1, "Forest", if (kicked) 7 else 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            fun TestGame.timeCounters(): Int {
                val wurm = findPermanent("Ravaging Riftwurm").shouldNotBeNull()
                return state.getEntity(wurm)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0
            }

            test("unkicked, it enters with vanishing's two time counters") {
                val game = game(kicked = false)

                game.castSpell(1, "Ravaging Riftwurm").error shouldBe null
                game.resolveStack()

                game.timeCounters() shouldBe 2
            }

            test("kicked, it enters with two plus three additional time counters") {
                val game = game(kicked = true)
                val wurm = game.findCardsInHand(1, "Ravaging Riftwurm").single()

                game.execute(
                    CastSpell(
                        playerId = game.player1Id,
                        cardId = wurm,
                        declaredCostSlot = ChoiceSlot.KICKED,
                        paymentStrategy = PaymentStrategy.AutoPay,
                    )
                ).error shouldBe null
                game.resolveStack()

                game.timeCounters() shouldBe 5
            }
        }
    }
}
