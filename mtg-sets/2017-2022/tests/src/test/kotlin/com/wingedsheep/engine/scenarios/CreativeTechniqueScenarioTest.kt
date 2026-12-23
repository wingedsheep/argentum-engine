package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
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
    }
}
