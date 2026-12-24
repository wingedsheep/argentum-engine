package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class VirtualAssistantScenarioTest : ScenarioTestBase() {

    init {
        test("casting with teamwork creates one token") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Virtual Assistant")
                .withCardInHand(1, "Quantum Reduction")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val aura = game.findCardsInHand(1, "Quantum Reduction").single()
            val giant = game.findPermanent("Hill Giant")!!
            val before = game.state.getBattlefield().size
            game.execute(CastSpell(
                game.player1Id, aura,
                targets = listOf(ChosenTarget.Permanent(giant)),
                declaredCostSlot = ChoiceSlot.TEAMWORK,
                additionalCostPayment = AdditionalCostPayment(
                    variableCostPermanents = listOf(game.findPermanent("Grizzly Bears")!!)
                )
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe -2
            game.state.getBattlefield().size shouldBe before + 2
        }

        test("casting without teamwork creates no token") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Virtual Assistant")
                .withCardInHand(1, "Quantum Reduction")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val aura = game.findCardsInHand(1, "Quantum Reduction").single()
            val giant = game.findPermanent("Hill Giant")!!
            val before = game.state.getBattlefield().size
            game.execute(CastSpell(
                game.player1Id, aura,
                targets = listOf(ChosenTarget.Permanent(giant)),
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe -2
            game.state.getBattlefield().size shouldBe before + 1
        }
    }
}
