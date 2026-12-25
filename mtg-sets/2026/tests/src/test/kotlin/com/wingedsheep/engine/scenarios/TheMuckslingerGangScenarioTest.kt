package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TheMuckslingerGangScenarioTest : ScenarioTestBase() {

    init {
        test("a variable creature gets the bonus in hand and on the stack, once per zone") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Muckslinger Gang")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(1, "Dungrove Elder")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val elder = game.findCardsInHand(1, "Dungrove Elder").single()
            game.state.projectedState.getPower(elder) shouldBe 6
            game.castSpell(1, "Dungrove Elder").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.state.projectedState.getToughness(elder) shouldBe 6
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Dungrove Elder")!!) shouldBe 6
        }

        test("Alesha cannot target a graveyard creature whose modified power exceeds two") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Muckslinger Gang")
                .withCardOnBattlefield(1, "Alesha, Who Smiles at Death")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Alesha, Who Smiles at Death" to 2)).error shouldBe null
            game.resolveStack()
            game.getPendingDecision() shouldBe null
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("bonus follows owned creature cards outside combat and outside play") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "The Muckslinger Gang")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Hill Giant")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            val hillGiant = game.findCardsInHand(1, "Hill Giant").single()
            game.state.projectedState.getPower(bears) shouldBe 5
            game.state.projectedState.getPower(hillGiant) shouldBe 6
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.state.projectedState.getPower(bears) shouldBe 2
            game.state.projectedState.getToughness(hillGiant) shouldBe 6
        }
    }
}
