package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.DuergarCaveGuard
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Duergar Cave-Guard (EVE #51) — {3}{R} Creature — Dwarf Warrior 1/3.
 *
 *   Wither
 *   {R/W}: This creature gets +1/+0 until end of turn.
 */
class DuergarCaveGuardScenarioTest : ScenarioTestBase() {

    private val pumpAbilityId = DuergarCaveGuard.activatedAbilities.first().id

    init {
        test("pumps its power, then deals its combat damage as -1/-1 counters") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Duergar Cave-Guard")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardOnBattlefield(2, "Craw Wurm")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val guard = game.findPermanent("Duergar Cave-Guard")!!
            val wurm = game.findPermanent("Craw Wurm")!!

            repeat(2) {
                game.execute(ActivateAbility(game.player1Id, guard, pumpAbilityId)).error shouldBe null
                game.resolveStack()
            }
            game.state.projectedState.getPower(guard) shouldBe 3
            game.state.projectedState.getToughness(guard) shouldBe 3

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Duergar Cave-Guard" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Craw Wurm" to listOf("Duergar Cave-Guard"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            withClue("wither: the Wurm took 3 damage as three -1/-1 counters and is now 3/1") {
                game.state.getEntity(wurm)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 3
                game.state.projectedState.getToughness(wurm) shouldBe 1
            }
            game.isInGraveyard(1, "Duergar Cave-Guard") shouldBe true
        }
    }
}
