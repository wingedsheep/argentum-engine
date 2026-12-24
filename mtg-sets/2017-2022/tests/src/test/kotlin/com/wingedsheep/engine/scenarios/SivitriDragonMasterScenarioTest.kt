package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SivitriDragonMasterScenarioTest : ScenarioTestBase() {

    init {
        test("the life payment covers attacks on both player and planeswalker") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Sivitri, Dragon Master")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .apply { repeat(4) { withCardInLibrary(2, "Forest") } }
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Sivitri, Dragon Master")!!
            val ability = cardRegistry.getCard("Sivitri, Dragon Master")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(emptyMap()).error shouldBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackersWithPermanentTargets(
                playerAttackers = mapOf("Hill Giant" to 1),
                permanentAttackers = mapOf("Grizzly Bears" to "Sivitri, Dragon Master")
            ).error shouldBe null
            game.getLifeTotal(2) shouldBe 16
        }
    }
}
