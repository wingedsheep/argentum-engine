package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RysorianBadgerScenarioTest : ScenarioTestBase() {
    init {
        test("exiling defending player's creature cards gains life and replaces combat damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rysorian Badger")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Hill Giant")
                .withCardInGraveyard(2, "Plains")
                .withCardInGraveyard(1, "Centaur Courser")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Rysorian Badger" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            val picked = listOf("Grizzly Bears", "Hill Giant").map { game.findCardsInGraveyard(2, it).single() }
            val decision = game.getPendingDecision() as ChooseTargetsDecision
            decision.legalTargets.getValue(0).toSet() shouldBe picked.toSet()
            game.selectTargets(picked).error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 22
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Hill Giant") shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.getLifeTotal(2) shouldBe 20
        }
    }
}
