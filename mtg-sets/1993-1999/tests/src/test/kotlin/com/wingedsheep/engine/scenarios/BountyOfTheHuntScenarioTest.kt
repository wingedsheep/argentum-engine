package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class BountyOfTheHuntScenarioTest : ScenarioTestBase() {
    init {
        test("pitch cost distributes the announced shares and cleanup leaves older counters intact") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Bounty of the Hunt")
                .withCardInHand(1, "Giant Growth")
                .withCardInLibrary(2, "Island")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            val growth = game.findCardsInHand(1, "Giant Growth").single()
            game.state = game.state.updateEntity(bears) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1)))
            }
            game.execute(CastSpell(
                game.player1Id,
                game.findCardsInHand(1, "Bounty of the Hunt").single(),
                targets = listOf(ChosenTarget.Permanent(bears), ChosenTarget.Permanent(giant)),
                damageDistribution = mapOf(bears to 2, giant to 1),
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
                additionalCostPayment = AdditionalCostPayment(exiledCards = listOf(growth))
            )).error shouldBe null
            game.resolveStack()
            game.state.getExile(game.player1Id) shouldBe listOf(growth)
            game.state.projectedState.getPower(bears) shouldBe 5
            game.state.projectedState.getPower(giant) shouldBe 4

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getPower(giant) shouldBe 3
        }
    }
}
