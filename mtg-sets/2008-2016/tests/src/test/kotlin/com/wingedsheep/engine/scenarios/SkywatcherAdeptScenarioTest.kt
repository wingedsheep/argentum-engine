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
 * Skywatcher Adept (ROE #88) — Level up {3}; printed 1/1 with no keywords, LEVEL 1-2 2/2 flying,
 * LEVEL 3+ 4/2 flying.
 */
class SkywatcherAdeptScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Skywatcher Adept")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Skywatcher Adept")
            .withLandsOnBattlefield(1, "Island", 3)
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
        fun TestGame.flying(id: EntityId) = state.projectedState.hasKeyword(id, Keyword.FLYING)

        test("printed 1/1 without flying; one level up for {3} makes it a 2/2 flier") {
            val game = board()
            val adept = game.findPermanent("Skywatcher Adept")!!
            game.pt(adept) shouldBe (1 to 1)
            game.flying(adept) shouldBe false

            val result = game.execute(ActivateAbility(game.player1Id, adept, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.pt(adept) shouldBe (2 to 2)
            game.flying(adept) shouldBe true
        }

        test("level 2 is still 2/2; level 3 becomes a 4/2 flier") {
            val game = board()
            val adept = game.findPermanent("Skywatcher Adept")!!

            game.addLevels(adept, 2)
            game.pt(adept) shouldBe (2 to 2)

            game.addLevels(adept, 1)
            game.pt(adept) shouldBe (4 to 2)
            game.flying(adept) shouldBe true
        }
    }
}
