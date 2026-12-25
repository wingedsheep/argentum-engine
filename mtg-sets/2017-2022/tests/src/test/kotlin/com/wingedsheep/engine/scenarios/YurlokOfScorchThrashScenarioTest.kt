package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class YurlokOfScorchThrashScenarioTest : ScenarioTestBase() {
    init {
        test("unspent mana drains life from each player when the phase ends") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Yurlok of Scorch Thrash")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val source = game.findPermanent("Yurlok of Scorch Thrash")!!
            val ability = cardRegistry.requireCard("Yurlok of Scorch Thrash").script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 20
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.getLifeTotal(1) shouldBe 17
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
