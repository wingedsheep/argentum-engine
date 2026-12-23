package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AggressionScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted creature that stayed home dies at the end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Aggression", "Grizzly Bears")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
            game.state.projectedState.hasKeyword(bears, Keyword.FIRST_STRIKE) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("moving the Aura after it triggers still destroys the creature it was on") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(1, "Aggression", "Grizzly Bears")
                .withCardInHand(1, "Enchantment Alteration")
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.castSpell(1, "Enchantment Alteration", game.findPermanent("Aggression")!!).error shouldBe null
            repeat(6) {
                if (game.hasPendingDecision()) game.selectTargets(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
                game.resolveStack()
            }
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }

        test("a creature that attacked survives the end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Aggression", "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
