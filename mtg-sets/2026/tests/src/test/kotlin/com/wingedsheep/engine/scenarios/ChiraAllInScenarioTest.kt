package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SagaComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ChiraAllInScenarioTest : ScenarioTestBase() {

    init {
        test("a randomly chosen chapter mode triggers Chira once after targets are chosen") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Chira, All In")
                .withCardOnBattlefield(1, "Summon: Magus Sisters")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .withRngSeed(3L)
                .build()

            val sisters = game.findPermanent("Summon: Magus Sisters")!!
            game.state = game.state.updateEntity(sisters) { container ->
                container.with(CountersComponent().withAdded(CounterType.LORE, 1))
                    .with(SagaComponent(triggeredChapters = setOf(1)))
            }
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            val choice = game.getPendingDecision() as ChooseTargetsDecision
            val target = if (sisters in choice.legalTargets[0].orEmpty()) sisters else game.findPermanent("Grizzly Bears")!!
            game.selectTargets(listOf(target)).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(game.findPermanent("Chira, All In")!!) shouldBe 4
            game.findPermanents("Treasure").size shouldBe 1
        }

        test("discarding two at random is one event") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Chira, All In")
                .withCardInHand(1, "Hymn to Tourach")
                .withCardInHand(1, "Forest")
                .withCardInHand(1, "Plains")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingPlayer(1, "Hymn to Tourach", 1).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.handSize(1) shouldBe 0
            game.state.projectedState.getPower(game.findPermanent("Chira, All In")!!) shouldBe 4
            val treasure = game.findPermanents("Treasure").single()
            game.state.getEntity(treasure)!!.has<TappedComponent>() shouldBe true
        }
    }
}
