package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class HeroicTeamworkScenarioTest : ScenarioTestBase() {

    init {
        test("the threshold sums two teammates and the two targets share a single draw") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Heroic Teamwork")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Silvercoat Lion")
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .withLandsOnBattlefield(1, "Plains", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            val lion = game.findPermanent("Silvercoat Lion")!!
            val spell = game.findCardsInHand(1, "Heroic Teamwork").single()
            val cast = CastSpell(
                game.player1Id, spell,
                targets = listOf(ChosenTarget.Permanent(bears), ChosenTarget.Permanent(lion)),
                declaredCostSlot = ChoiceSlot.TEAMWORK,
                additionalCostPayment = AdditionalCostPayment(variableCostPermanents = listOf(bears))
            )
            (game.execute(cast).error != null) shouldBe true
            game.execute(cast.copy(
                additionalCostPayment = AdditionalCostPayment(variableCostPermanents = listOf(bears, lion))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getPower(lion) shouldBe 4
            for (teammate in listOf(bears, lion)) {
                game.state.projectedState.getToughness(teammate) shouldBe 3
                game.state.getEntity(teammate)!!.has<TappedComponent>() shouldBe true
            }
            game.handSize(1) shouldBe 1
        }
    }
}
