package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AwesomePresenceScenarioTest : ScenarioTestBase() {
    init {
        test("a blocker assigned elsewhere owes no mana, even alongside one blocking the host") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(1, "Awesome Presence", "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardOnBattlefield(2, "Air Elemental")
                .withLandsOnBattlefield(2, "Island", 3)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf(
                "Serra Angel" to listOf("Hill Giant"),
                "Air Elemental" to listOf("Grizzly Bears"),
            )).error shouldBe null
            game.submitManaSourcesAutoPay().error shouldBe null
            game.findPermanents("Island").count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 3
        }
    }
}
