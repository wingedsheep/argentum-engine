package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BenalishMissionaryScenarioTest : ScenarioTestBase() {
    init {
        test("a blocked attacker deals no combat damage but its blocker still does") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Benalish Missionary")
                .withLandsOnBattlefield(2, "Plains", 2)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Savannah Lions" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Savannah Lions"))).error shouldBe null
            game.passPriority()
            game.execute(ActivateAbility(
                game.player2Id, game.findPermanent("Benalish Missionary")!!,
                cardRegistry.getCard("Benalish Missionary")!!.script.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Savannah Lions")!!))
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.isInGraveyard(1, "Savannah Lions") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
