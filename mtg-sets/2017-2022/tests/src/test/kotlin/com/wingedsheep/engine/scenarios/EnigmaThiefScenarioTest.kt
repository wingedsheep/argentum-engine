package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class EnigmaThiefScenarioTest : ScenarioTestBase() {

    init {
        test("a Rogue enables prowl and the enters trigger bounces a chosen nonland") {
            val game = scenario()
                .withPlayers("Attacker", "Defender")
                .withCardInHand(1, "Enigma Thief")
                .withCardOnBattlefield(1, "Prickly Boggart")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Walking Corpse")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.getLegalActions(1).none { it.actionType == "CastWithProwl" } shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Prickly Boggart" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            val prowl = game.getLegalActions(1).single { it.actionType == "CastWithProwl" }
            game.execute(prowl.action).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.findCardsInHand(2, "Grizzly Bears") shouldBe listOf(bears)
            game.findPermanent("Walking Corpse") shouldNotBe null
            game.findPermanent("Enigma Thief") shouldNotBe null
        }
    }
}
