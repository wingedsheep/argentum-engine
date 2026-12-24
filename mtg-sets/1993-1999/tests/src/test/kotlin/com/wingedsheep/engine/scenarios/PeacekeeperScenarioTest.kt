package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class PeacekeeperScenarioTest : ScenarioTestBase() {
    init {
        test("paying the upkeep prevents attacks by the controller too") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Peacekeeper")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInLibrary(1, "Forest")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) {
                game.submitManaSourcesAutoPay().error shouldBe null
            }
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Peacekeeper") shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldNotBe null
        }

        test("an unaffordable upkeep removes the attack restriction") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Peacekeeper")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInGraveyard(1, "Peacekeeper") shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
        }
    }
}
