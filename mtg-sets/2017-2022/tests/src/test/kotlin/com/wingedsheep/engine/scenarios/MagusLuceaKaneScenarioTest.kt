package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MagusLuceaKaneScenarioTest : ScenarioTestBase() {
    init {
        test("copying an activation preserves the announced X") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Magus Lucea Kane")
                .withCardOnBattlefield(1, "Oracle of Nectars")
                .withCardInHand(1, "Walking Ballista")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val magus = game.findPermanent("Magus Lucea Kane")!!
            game.execute(ActivateAbility(
                game.player1Id, magus, cardRegistry.getCard("Magus Lucea Kane")!!.activatedAbilities.single().id
            )).error shouldBe null

            val oracle = game.findPermanent("Oracle of Nectars")!!
            game.execute(ActivateAbility(
                game.player1Id, oracle, cardRegistry.getCard("Oracle of Nectars")!!.activatedAbilities.single().id,
                xValue = 2
            )).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 24
        }

        test("the next permanent spell with X resolves twice with the same number of counters") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Magus Lucea Kane")
                .withCardOnBattlefield(1, "Oracle of Nectars")
                .withCardInHand(1, "Walking Ballista")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val magus = game.findPermanent("Magus Lucea Kane")!!
            game.execute(ActivateAbility(
                game.player1Id, magus, cardRegistry.getCard("Magus Lucea Kane")!!.activatedAbilities.single().id
            )).error shouldBe null

            val spell = game.state.getHand(game.player1Id).single()
            game.execute(CastSpell(game.player1Id, spell, xValue = 1)).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getBattlefieldControlledBy(game.player1Id).count {
                projected.getPower(it) == 1
            } shouldBe 3
        }
    }
}
