package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Caravan Escort (ROE #15) — Level up {2}; printed 1/1, LEVEL 1-4 2/2, LEVEL 5+ 5/5 first strike.
 * Unlike Student of Warfare its first striation starts at level 1, so a single activation changes it.
 */
class CaravanEscortScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Caravan Escort")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Caravan Escort")
            .withLandsOnBattlefield(1, "Plains", 2)
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.addLevels(id: EntityId, n: Int) {
            state = state.updateEntity(id) { c ->
                val existing = c.get<CountersComponent>() ?: CountersComponent()
                c.with(existing.withAdded(CounterType.LEVEL, n))
            }
        }

        fun TestGame.pt(id: EntityId) = state.projectedState.let { it.getPower(id) to it.getToughness(id) }
        fun TestGame.firstStrike(id: EntityId) = state.projectedState.hasKeyword(id, Keyword.FIRST_STRIKE)

        test("printed 1/1; one level up for {2} makes it a 2/2") {
            val game = board()
            val escort = game.findPermanent("Caravan Escort")!!
            game.pt(escort) shouldBe (1 to 1)

            val result = game.execute(ActivateAbility(game.player1Id, escort, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.state.getEntity(escort)!!.get<CountersComponent>()!!.getCount(CounterType.LEVEL) shouldBe 1
            game.pt(escort) shouldBe (2 to 2)
            game.firstStrike(escort) shouldBe false
        }

        test("level 4 is still 2/2; level 5 becomes 5/5 with first strike") {
            val game = board()
            val escort = game.findPermanent("Caravan Escort")!!

            game.addLevels(escort, 4)
            game.pt(escort) shouldBe (2 to 2)
            game.firstStrike(escort) shouldBe false

            game.addLevels(escort, 1)
            game.pt(escort) shouldBe (5 to 5)
            game.firstStrike(escort) shouldBe true
        }
    }
}
