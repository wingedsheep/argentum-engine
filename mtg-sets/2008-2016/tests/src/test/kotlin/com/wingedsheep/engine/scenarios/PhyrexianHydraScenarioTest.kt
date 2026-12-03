package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Phyrexian Hydra (MBS #85) — damage that would be dealt to it is prevented, and it puts a -1/-1
 * counter on itself per point prevented, as part of the prevention. Damage that can't be prevented
 * is dealt normally and places no counters.
 */
class PhyrexianHydraScenarioTest : ScenarioTestBase() {
    init {
        fun base() = scenario().withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Phyrexian Hydra")
            .withActivePlayer(2).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.minusCounters(): Int =
            state.getEntity(findPermanent("Phyrexian Hydra")!!)?.get<CountersComponent>()
                ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

        fun TestGame.hydraDamage(): Int =
            state.getEntity(findPermanent("Phyrexian Hydra")!!)?.get<DamageComponent>()?.amount ?: 0

        test("burn becomes -1/-1 counters instead of marked damage") {
            val game = base().withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1).build()
            game.castSpell(2, "Lightning Bolt", game.findPermanent("Phyrexian Hydra")!!).error shouldBe null
            game.resolveStack()
            game.minusCounters() shouldBe 3
            game.hydraDamage() shouldBe 0
            game.state.projectedState.getPower(game.findPermanent("Phyrexian Hydra")!!) shouldBe 4
            game.state.projectedState.getToughness(game.findPermanent("Phyrexian Hydra")!!) shouldBe 4
        }

        test("combat damage to it as a blocker becomes counters") {
            val game = base().withCardOnBattlefield(2, "Hill Giant").build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Phyrexian Hydra" to listOf("Hill Giant"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.minusCounters() shouldBe 3
            game.hydraDamage() shouldBe 0
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }

        test("damage that can't be prevented is dealt and places no counters") {
            val game = base().withCardOnBattlefield(2, "Sunspine Lynx")
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1).build()
            game.castSpell(2, "Lightning Bolt", game.findPermanent("Phyrexian Hydra")!!).error shouldBe null
            game.resolveStack()
            game.minusCounters() shouldBe 0
            game.hydraDamage() shouldBe 3
        }
    }
}
