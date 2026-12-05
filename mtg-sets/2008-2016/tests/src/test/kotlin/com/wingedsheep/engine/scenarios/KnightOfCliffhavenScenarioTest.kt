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
 * Knight of Cliffhaven (ROE #29) — Level up {3}; printed 2/2 with no keywords, LEVEL 1-3 2/3
 * flying, LEVEL 4+ 4/4 flying and vigilance.
 */
class KnightOfCliffhavenScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Knight of Cliffhaven")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Knight of Cliffhaven")
            .withLandsOnBattlefield(1, "Plains", 3)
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
        fun TestGame.has(id: EntityId, k: Keyword) = state.projectedState.hasKeyword(id, k)

        test("printed 2/2 without flying; one level up for {3} makes it a 2/3 flier without vigilance") {
            val game = board()
            val knight = game.findPermanent("Knight of Cliffhaven")!!
            game.pt(knight) shouldBe (2 to 2)
            game.has(knight, Keyword.FLYING) shouldBe false

            val result = game.execute(ActivateAbility(game.player1Id, knight, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.pt(knight) shouldBe (2 to 3)
            game.has(knight, Keyword.FLYING) shouldBe true
            game.has(knight, Keyword.VIGILANCE) shouldBe false
        }

        test("level 3 is still 2/3; level 4 becomes 4/4 with flying and vigilance") {
            val game = board()
            val knight = game.findPermanent("Knight of Cliffhaven")!!

            game.addLevels(knight, 3)
            game.pt(knight) shouldBe (2 to 3)
            game.has(knight, Keyword.VIGILANCE) shouldBe false

            game.addLevels(knight, 1)
            game.pt(knight) shouldBe (4 to 4)
            game.has(knight, Keyword.FLYING) shouldBe true
            game.has(knight, Keyword.VIGILANCE) shouldBe true
        }
    }
}
