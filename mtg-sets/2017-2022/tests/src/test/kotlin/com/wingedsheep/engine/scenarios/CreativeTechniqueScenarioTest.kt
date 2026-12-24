package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CreativeTechniqueScenarioTest : ScenarioTestBase() {
    init {
        test("the opponent copies above both spells controlled by the original caster") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Creative Technique")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .build()
            game.castSpell(1, "Creative Technique").error shouldBe null
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
            }
            game.state.stack.map { game.state.getEntity(it)!!.get<SpellOnStackComponent>()!!.casterId } shouldBe
                listOf(game.player1Id, game.player1Id, game.player2Id)
        }

        test("the first nonland card is cast for free and the lands go to the bottom") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Creative Technique")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Forest")
                .build()
            game.castSpell(1, "Creative Technique").error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            repeat(6) {
                when (val decision = game.getPendingDecision()) {
                    is YesNoDecision -> game.answerYesNo(true).error shouldBe null
                    is SelectCardsDecision -> game.selectCards(decision.options).error shouldBe null
                    null -> Unit
                    else -> error("Unexpected decision: $decision")
                }
                game.resolveStack()
            }
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.findCardsInLibrary(1, "Forest").size shouldBe 2
        }
    }
}
