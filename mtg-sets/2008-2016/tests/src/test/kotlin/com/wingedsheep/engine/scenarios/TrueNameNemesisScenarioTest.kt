package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class TrueNameNemesisScenarioTest : ScenarioTestBase() {
    init {
        test("choosing yourself prevents your spells from targeting or damaging the Nemesis") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "True-Name Nemesis")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Pyroclasm")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            game.castSpell(1, "True-Name Nemesis").error shouldBe null
            game.resolveStack()
            val decision = game.state.pendingDecision as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(decision.id, game.state.turnOrder.indexOf(game.player1Id))).error shouldBe null
            game.resolveStack()
            val protected = game.findPermanent("True-Name Nemesis")!!
            game.castSpell(1, "Lightning Bolt", protected).error shouldNotBe null
            game.castSpell(1, "Pyroclasm").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("True-Name Nemesis") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}
