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
 * Ikiral Outrider (ROE #27) — Level up {4}; printed 1/2 without vigilance, LEVEL 1-3 2/6
 * vigilance, LEVEL 4+ 3/10 vigilance.
 */
class IkiralOutriderScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Ikiral Outrider")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Ikiral Outrider")
            .withLandsOnBattlefield(1, "Plains", 4)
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
        fun TestGame.vigilance(id: EntityId) = state.projectedState.hasKeyword(id, Keyword.VIGILANCE)

        test("printed 1/2 without vigilance; one level up for {4} makes it a 2/6 with vigilance") {
            val game = board()
            val outrider = game.findPermanent("Ikiral Outrider")!!
            game.pt(outrider) shouldBe (1 to 2)
            game.vigilance(outrider) shouldBe false

            val result = game.execute(ActivateAbility(game.player1Id, outrider, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.pt(outrider) shouldBe (2 to 6)
            game.vigilance(outrider) shouldBe true
        }

        test("level 3 is still 2/6; level 4 becomes 3/10 and keeps vigilance") {
            val game = board()
            val outrider = game.findPermanent("Ikiral Outrider")!!

            game.addLevels(outrider, 3)
            game.pt(outrider) shouldBe (2 to 6)

            game.addLevels(outrider, 1)
            game.pt(outrider) shouldBe (3 to 10)
            game.vigilance(outrider) shouldBe true
        }
    }
}
