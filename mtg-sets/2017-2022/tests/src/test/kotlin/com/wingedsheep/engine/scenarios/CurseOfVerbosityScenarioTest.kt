package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CurseOfVerbosityScenarioTest : ScenarioTestBase() {
    init {
        test("destroying the Curse in response doesn't stop the draws") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Curse of Verbosity")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(2, "Naturalize")
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardInLibrary(1, "Island").withCardInLibrary(1, "Island")
                .build()
            val curse = game.findPermanent("Curse of Verbosity")!!
            game.state = game.state.updateEntity(curse) { it.with(AttachedToComponent(game.player2Id)) }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            if (game.state.priorityPlayerId == game.player1Id) game.passPriority()
            game.castSpell(2, "Naturalize", curse).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Curse of Verbosity") shouldBe false
            game.handSize(1) shouldBe 1
        }
    }
}
