package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Kargan Dragonlord (ROE #152) — {R}{R} 2/2, Level up {R}.
 * LEVEL 4-7 — 4/4, flying. LEVEL 8+ — 8/8, flying, trample, "{R}: +1/+0 until end of turn."
 *
 * The level 8+ pump is a granted ability on top of the band's set 8/8, so the +1/+0 has to layer over
 * the striation's base P/T rather than be overwritten by it.
 */
class KarganDragonlordScenarioTest : ScenarioTestBase() {
    init {
        val firebreathingId = cardRegistry.getCard("Kargan Dragonlord")!!.script.staticAbilities
            .filterIsInstance<ConditionalStaticAbility>()
            .map { it.ability }
            .filterIsInstance<GrantActivatedAbility>()
            .single().ability.id

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Kargan Dragonlord")
            .withLandsOnBattlefield(1, "Mountain", 3)
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Forest")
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

        test("level 7 is a 4/4 flier without trample, and the {R} pump isn't available yet") {
            val game = board()
            val lord = game.findPermanent("Kargan Dragonlord")!!
            game.addLevels(lord, 7)

            game.pt(lord) shouldBe (4 to 4)
            game.has(lord, Keyword.FLYING) shouldBe true
            game.has(lord, Keyword.TRAMPLE) shouldBe false
            game.execute(ActivateAbility(game.player1Id, lord, firebreathingId)).error.shouldNotBeNull()
        }

        test("level 8 is an 8/8 flying trampler whose {R} pump adds +1/+0 on top of the 8/8") {
            val game = board()
            val lord = game.findPermanent("Kargan Dragonlord")!!
            game.addLevels(lord, 8)

            game.pt(lord) shouldBe (8 to 8)
            game.has(lord, Keyword.FLYING) shouldBe true
            game.has(lord, Keyword.TRAMPLE) shouldBe true

            repeat(2) {
                val result = game.execute(ActivateAbility(game.player1Id, lord, firebreathingId))
                withClue("pump: ${result.error}") { result.error shouldBe null }
                game.resolveStack()
            }
            game.pt(lord) shouldBe (10 to 8)
        }
    }
}
