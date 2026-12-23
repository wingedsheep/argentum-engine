package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BrokenVisageScenarioTest : ScenarioTestBase() {
    init {
        test("the Spirit retains the attacking creature's final power and toughness through the end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Unholy Strength", "Grizzly Bears")
                .withCardInHand(2, "Broken Visage")
                .withLandsOnBattlefield(2, "Swamp", 5)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            if (game.state.priorityPlayerId != game.player2Id) game.passPriority()
            game.castSpell(2, "Broken Visage", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            val spirit = game.findPermanent("Spirit Token")!!
            game.state.projectedState.getController(spirit) shouldBe game.player2Id
            game.state.projectedState.getPower(spirit) shouldBe 4
            game.state.projectedState.getToughness(spirit) shouldBe 3

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isOnBattlefield("Spirit Token") shouldBe false
        }
    }
}
