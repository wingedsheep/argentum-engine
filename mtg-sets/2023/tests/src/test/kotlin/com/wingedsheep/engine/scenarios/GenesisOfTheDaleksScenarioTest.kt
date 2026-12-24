package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SagaComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GenesisOfTheDaleksScenarioTest : ScenarioTestBase() {
    init {
        test("the first chapter counts its lore counter and makes a menacing Dalek") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Genesis of the Daleks")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Genesis of the Daleks").error shouldBe null
            game.resolveStack()

            val dalek = game.findPermanents("Dalek Token").single()
            game.state.projectedState.getPower(dalek) shouldBe 3
            game.state.projectedState.hasKeyword(dalek, Keyword.MENACE) shouldBe true
        }

        test("the final chapter totals the last known power of the destroyed Daleks") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Genesis of the Daleks")
                .withCardOnBattlefield(1, "The Dalek Emperor")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Swamp")
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()

            val saga = game.findPermanent("Genesis of the Daleks")!!
            game.state = game.state.updateEntity(saga) {
                it.with(SagaComponent(triggeredChapters = setOf(1, 2, 3)))
                    .with(CountersComponent(mapOf(CounterType.LORE to 3)))
            }
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            if (game.getPendingDecision() is ChooseTargetsDecision) {
                game.selectTargets(listOf(game.player2Id)).error shouldBe null
            }
            game.resolveStack()
            val question = game.getPendingDecision() as ChooseOptionDecision
            question.playerId shouldBe game.player2Id
            game.submitDecision(OptionChosenResponse(question.id, 0)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("The Dalek Emperor") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 14
        }
    }
}
