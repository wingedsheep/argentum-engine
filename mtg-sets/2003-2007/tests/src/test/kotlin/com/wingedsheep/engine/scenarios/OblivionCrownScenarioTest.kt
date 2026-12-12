package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Oblivion Crown — The ability belongs to the creature, so its controller activates it and discards. */
class OblivionCrownScenarioTest : ScenarioTestBase() {

    init {
        test("on an opponent's creature, the opponent pays with their own hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Oblivion Crown", "Grizzly Bears")
                .withCardInHand(1, "Island")
                .withCardInHand(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val ability = cardRegistry.getCard("Oblivion Crown")!!.staticAbilities
                .filterIsInstance<GrantActivatedAbility>().single().ability.id
            game.execute(
                ActivateAbility(
                    game.player1Id, bears, ability,
                    costPayment = AdditionalCostPayment(discardedCards = game.findCardsInHand(1, "Island"))
                )
            ).error shouldNotBe null
            game.passPriority()
            game.execute(
                ActivateAbility(
                    game.player2Id, bears, ability,
                    costPayment = AdditionalCostPayment(discardedCards = game.findCardsInHand(2, "Forest"))
                )
            ).error shouldBe null
            game.isInGraveyard(2, "Forest") shouldBe true
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 3
        }
    }
}
