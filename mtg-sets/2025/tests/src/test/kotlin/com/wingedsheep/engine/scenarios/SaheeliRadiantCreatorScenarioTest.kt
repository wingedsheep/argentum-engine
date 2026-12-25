package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SaheeliRadiantCreatorScenarioTest : ScenarioTestBase() {

    init {
        test("pay at combat then choose a land to copy until the end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Saheeli, Radiant Creator")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player1Id) {
                it.with(CountersComponent(mapOf(CounterType.ENERGY to 3)))
            }

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            (game.state.getEntity(game.player1Id)!!.get<CountersComponent>()?.getCount(CounterType.ENERGY) ?: 0) shouldBe 0

            val forest = game.findPermanent("Forest")!!
            game.selectTargets(listOf(forest)).error shouldBe null
            game.resolveStack()
            val copy = game.findPermanents("Forest").single { it != forest }
            game.state.projectedState.isCreature(copy) shouldBe true
            game.state.projectedState.getPower(copy) shouldBe 5
            game.state.projectedState.hasKeyword(copy, Keyword.HASTE) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()

            game.findPermanents("Forest") shouldBe listOf(forest)
        }
    }
}
