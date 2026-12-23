package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MercenariesScenarioTest : ScenarioTestBase() {
    init {
        test("defender may activate prevention against the attacking Mercenaries") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mercenaries")
                .withLandsOnBattlefield(2, "Plains", 3)
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Mercenaries" to 2)).error shouldBe null
            game.passPriority()
            val ability = cardRegistry.getCard("Mercenaries")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player2Id, game.findPermanent("Mercenaries")!!, ability.id)).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
