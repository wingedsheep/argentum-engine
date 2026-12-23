package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FoxfireScenarioTest : ScenarioTestBase() {
    init {
        test("attacker untaps and neither combatant deals damage to the other") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Glory Seeker")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(1, "Foxfire")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Foxfire", bear).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bear)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Glory Seeker" to listOf("Grizzly Bears"))).error shouldBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Glory Seeker") shouldBe true
        }
    }
}
