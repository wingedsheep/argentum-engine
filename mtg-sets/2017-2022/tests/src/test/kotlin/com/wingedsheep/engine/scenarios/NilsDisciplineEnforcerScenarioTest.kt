package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.CombatTaxes
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class NilsDisciplineEnforcerScenarioTest : ScenarioTestBase() {
    init {
        test("each creature owes only the number of counters on it of all kinds") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Nils, Discipline Enforcer")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val elves = game.findPermanent("Llanowar Elves")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.state = game.state.updateEntity(bears) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1, CounterType.CHARGE to 2)))
            }.updateEntity(giant) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 2)))
            }
            val attackers = listOf(bears, elves, giant).associateWith { game.player2Id }
            CombatTaxes.attackTax(
                game.state, cardRegistry, attackers, game.state.projectedState, PredicateEvaluator(cardRegistry = null),
            ).cmc shouldBe 5
        }
    }
}
