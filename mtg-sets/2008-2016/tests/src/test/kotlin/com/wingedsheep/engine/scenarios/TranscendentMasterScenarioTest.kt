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
 * Transcendent Master (ROE #51) — Level up {1}; printed 3/3, LEVEL 6-11 6/6 lifelink,
 * LEVEL 12+ 9/9 lifelink and indestructible.
 */
class TranscendentMasterScenarioTest : ScenarioTestBase() {
    init {
        val levelUpId = cardRegistry.getCard("Transcendent Master")!!.script.activatedAbilities.single().id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Transcendent Master")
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

        test("levels 0-5: printed 3/3 with no keywords") {
            val game = board()
            val master = game.findPermanent("Transcendent Master")!!
            game.pt(master) shouldBe (3 to 3)

            val result = game.execute(ActivateAbility(game.player1Id, master, levelUpId))
            withClue("level up: ${result.error}") { result.error shouldBe null }
            game.resolveStack()
            game.state.getEntity(master)!!.get<CountersComponent>()!!.getCount(CounterType.LEVEL) shouldBe 1

            game.addLevels(master, 4)
            withClue("level 5") {
                game.pt(master) shouldBe (3 to 3)
                game.has(master, Keyword.LIFELINK) shouldBe false
                game.has(master, Keyword.INDESTRUCTIBLE) shouldBe false
            }
        }

        test("level 6-11: 6/6 lifelink, not indestructible") {
            val game = board()
            val master = game.findPermanent("Transcendent Master")!!
            game.addLevels(master, 5)

            val result = game.execute(ActivateAbility(game.player1Id, master, levelUpId))
            withClue("level up to 6: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.pt(master) shouldBe (6 to 6)
            game.has(master, Keyword.LIFELINK) shouldBe true
            game.has(master, Keyword.INDESTRUCTIBLE) shouldBe false

            game.addLevels(master, 5)
            withClue("level 11 is still the 6-11 striation") {
                game.pt(master) shouldBe (6 to 6)
                game.has(master, Keyword.INDESTRUCTIBLE) shouldBe false
            }
        }

        test("level 12+: 9/9 lifelink and indestructible") {
            val game = board()
            val master = game.findPermanent("Transcendent Master")!!
            game.addLevels(master, 12)
            game.pt(master) shouldBe (9 to 9)
            game.has(master, Keyword.LIFELINK) shouldBe true
            game.has(master, Keyword.INDESTRUCTIBLE) shouldBe true
        }
    }
}
