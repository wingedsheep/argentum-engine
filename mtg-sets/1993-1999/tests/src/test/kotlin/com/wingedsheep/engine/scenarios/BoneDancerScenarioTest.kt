package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BoneDancerScenarioTest : ScenarioTestBase() {
    init {
        test("the defending graveyard supplies the top creature in place of damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bone Dancer")
                .withCardInGraveyard(2, "Hill Giant")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Island")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Bone Dancer" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Grizzly Bears")!!) shouldBe game.player1Id
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isInGraveyard(2, "Island") shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 20
        }

        test("with no creature to take the attacker still assigns damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bone Dancer")
                .withCardInGraveyard(2, "Plains")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Bone Dancer" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 18
        }

        test("a creature card that cannot enter leaves the attacker its damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bone Dancer")
                .withCardOnBattlefield(1, "Grafdigger's Cage")
                .withCardInGraveyard(2, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Bone Dancer" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
