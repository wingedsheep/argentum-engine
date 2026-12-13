package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Whipgrass Entangler — the target *gains* a quoted ability, so it no longer has "no abilities". */
class WhipgrassEntanglerScenarioTest : ScenarioTestBase() {
    init {
        test("the entangled creature has gained an ability") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withCardOnBattlefield(1, "Whipgrass Entangler")
                .withCardOnBattlefield(1, "Muraganda Petroglyphs")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            game.state.projectedState.getPower(giant) shouldBe 5
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Whipgrass Entangler")!!,
                    abilityId = cardRegistry.requireCard("Whipgrass Entangler").activatedAbilities[0].id,
                    targets = listOf(ChosenTarget.Permanent(giant))
                )
            ).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 3
        }
    }
}
