package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SelectiveObliterationScenarioTest : ScenarioTestBase() {

    init {
        test("each controller keeps their chosen monocolor and colorless permanents") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Selective Obliteration")
                .withLandsOnBattlefield(1, "Wastes", 5)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Ornithopter")
                .withCardOnBattlefield(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Selective Obliteration").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            repeat(2) {
                val choice = game.getPendingDecision() as ChooseOptionDecision
                val color = if (choice.playerId == game.player1Id) "green" else "red"
                game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOfFirst { it.equals(color, true) })).error shouldBe null
                game.resolveStack()
            }
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isInExile(1, "Hill Giant") shouldBe true
            game.findPermanents("Hill Giant").size shouldBe 1
            game.isOnBattlefield("Ornithopter") shouldBe true
        }
    }
}
