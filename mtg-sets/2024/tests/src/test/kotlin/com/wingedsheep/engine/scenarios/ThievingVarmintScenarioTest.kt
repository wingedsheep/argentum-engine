package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ThievingVarmintScenarioTest : ScenarioTestBase() {
    init {
        test("Two restricted mana pay for an opposing card and cannot pay for your own copy") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Thieving Varmint")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Dream-Thief's Bandana", "Grizzly Bears")
                .withCardInLibrary(2, "Grizzly Bears")
                .withCardInHand(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            val stolen = game.state.getExile(game.player2Id).single()
            val own = game.findCardsInHand(1, "Grizzly Bears").single()
            val actions = game.getLegalActions(1)
            actions.any { (it.action as? CastSpell)?.cardId == stolen && it.isAffordable } shouldBe true
            actions.any { (it.action as? CastSpell)?.cardId == own && it.isAffordable } shouldBe false
            game.execute(CastSpell(game.player1Id, stolen)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.findPermanents("Grizzly Bears").size shouldBe 2
            game.getLifeTotal(1) shouldBe 19
        }
    }
}
