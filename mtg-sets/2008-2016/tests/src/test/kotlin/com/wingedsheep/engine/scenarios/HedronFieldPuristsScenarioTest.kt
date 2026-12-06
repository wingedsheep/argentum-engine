package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Hedron-Field Purists (ROE #25) — Level up {2}{W}; printed 0/3, LEVEL 1-4 1/4 and "prevent 1 of
 * that damage" to you or a creature you control, LEVEL 5+ 2/5 and "prevent 2 of that damage".
 *
 * Each case has the opponent Lightning Bolt the Purists' controller, then their Craw Wurm (6/4,
 * survives 3), and reads how much of each Bolt got through.
 */
class HedronFieldPuristsScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Hedron-Field Purists")!!.script.activatedAbilities.single().id

        fun TestGame.addLevels(id: EntityId, n: Int) {
            if (n == 0) return
            state = state.updateEntity(id) { c ->
                val existing = c.get<CountersComponent>() ?: CountersComponent()
                c.with(existing.withAdded(CounterType.LEVEL, n))
            }
        }

        fun TestGame.damageOn(id: EntityId) = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

        /** Bolt player 1 and then their Craw Wurm with the Purists at [level]; returns (life, Wurm damage). */
        fun boltBothAtLevel(level: Int): Pair<Int, Int> {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Hedron-Field Purists")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardInHand(2, "Lightning Bolt")
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 2)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.addLevels(game.findPermanent("Hedron-Field Purists")!!, level)
            val wurm = game.findPermanent("Craw Wurm")!!

            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.castSpell(2, "Lightning Bolt", wurm).error shouldBe null
            game.resolveStack()
            return game.getLifeTotal(1) to game.damageOn(wurm)
        }

        test("level 0: nothing is prevented") {
            boltBothAtLevel(0) shouldBe (17 to 3)
        }

        test("levels 1 and 4: 1 of each Bolt is prevented, to you and to your creature") {
            withClue("level 1") { boltBothAtLevel(1) shouldBe (18 to 2) }
            withClue("level 4") { boltBothAtLevel(4) shouldBe (18 to 2) }
        }

        test("levels 5 and 8: 2 of each Bolt is prevented") {
            withClue("level 5") { boltBothAtLevel(5) shouldBe (19 to 1) }
            withClue("level 8") { boltBothAtLevel(8) shouldBe (19 to 1) }
        }

        test("level up for {2}{W} turns on the prevention and the 1/4 striation") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Hedron-Field Purists")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val purists = game.findPermanent("Hedron-Field Purists")!!
            val result = game.execute(ActivateAbility(game.player1Id, purists, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.state.projectedState.let { it.getPower(purists) to it.getToughness(purists) } shouldBe (1 to 4)

            game.passPriority()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
        }
    }
}
