package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MarvelBoyNohVarrScenarioTest : ScenarioTestBase() {

    init {
        test("another creature entering and a power-up activation each add one counter") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marvel Boy, Noh-Varr")
                .withCardOnBattlefield(1, "Donald Blake, Guise of Thor")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Plains", 6)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val marvel = game.findPermanent("Marvel Boy, Noh-Varr")!!
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(marvel) shouldBe 2
            val blake = game.findPermanent("Donald Blake, Guise of Thor")!!
            val ability = cardRegistry.getCard("Donald Blake, Guise of Thor")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, blake, ability.id)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(marvel) shouldBe 3
        }
    }
}
