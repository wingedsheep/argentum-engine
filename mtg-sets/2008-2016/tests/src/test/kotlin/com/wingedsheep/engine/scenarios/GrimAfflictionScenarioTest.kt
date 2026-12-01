package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/**
 * Grim Affliction (NPH #63) — {2}{B} Instant.
 *
 *   Put a -1/-1 counter on target creature, then proliferate.
 */
class GrimAfflictionScenarioTest : ScenarioTestBase() {

    private fun minusOnes(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

    init {
        test("puts a -1/-1 counter on the target, then proliferating adds a second") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Grim Affliction")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!

            game.castSpell(1, "Grim Affliction", giant).error shouldBe null
            game.resolveStack()

            game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()

            minusOnes(game, giant) shouldBe 2
            game.state.projectedState.getPower(giant) shouldBe 1
            game.state.projectedState.getToughness(giant) shouldBe 1
        }
    }
}
