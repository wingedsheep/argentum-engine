package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Acolyte of Xathrid (M10) — {1}{B}, {T}: Target player loses 1 life. */
class AcolyteOfXathridScenarioTest : ScenarioTestBase() {
    init {
        test("{1}{B}, {T}: target player loses 1 life") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Acolyte of Xathrid")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val acolyte = game.findPermanent("Acolyte of Xathrid")!!
            val abilityId = cardRegistry.getCard("Acolyte of Xathrid")!!.activatedAbilities.single().id

            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = acolyte,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                )
            )
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 20
            game.state.getEntity(acolyte)?.has<TappedComponent>() shouldBe true
        }
    }
}
