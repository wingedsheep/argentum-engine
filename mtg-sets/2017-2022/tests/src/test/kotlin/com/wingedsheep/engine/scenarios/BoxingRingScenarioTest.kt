package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BoxingRingScenarioTest : ScenarioTestBase() {

    init {
        test("a zero-power fight enables the Ring while a fighter remains under your control") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Boxing Ring")
                .withCardInHand(1, "Ornithopter")
                .withCardOnBattlefield(2, "Ornithopter")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val ring = game.findPermanent("Boxing Ring")!!
            val other = game.findPermanent("Ornithopter")!!
            fun canActivate() = game.getLegalActions(1).map { it.action }
                .filterIsInstance<ActivateAbility>().firstOrNull { it.sourceId == ring }
            canActivate() shouldBe null

            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(other)).error shouldBe null
            game.resolveStack()
            game.execute(requireNotNull(canActivate())).error shouldBe null
            game.resolveStack()

            game.findPermanents("Treasure").size shouldBe 1
            game.findPermanents("Ornithopter").size shouldBe 2
        }
    }
}
