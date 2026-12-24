package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class NomadsEnKorScenarioTest : ScenarioTestBase() {
    init {
        test("Separate activations redirect one damage each to the same creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Nomads en-Kor")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Nomads en-Kor")!!,
                cardRegistry.getCard("Nomads en-Kor")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Nomads en-Kor")!!,
                cardRegistry.getCard("Nomads en-Kor")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Shock", game.findPermanent("Nomads en-Kor")!!).error shouldBe null
            game.resolveStack()
            // Both shields can replace the initial damage event. Apply the first one first.
            val choice = game.getPendingDecision() as? ChooseOptionDecision
            if (choice != null) {
                game.submitDecision(OptionChosenResponse(choice.id, 0)).error shouldBe null
                game.resolveStack()
            }
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.findPermanent("Nomads en-Kor") shouldNotBe null
        }
    }
}
