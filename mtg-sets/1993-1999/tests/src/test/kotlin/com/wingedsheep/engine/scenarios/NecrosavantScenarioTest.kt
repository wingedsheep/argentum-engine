package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class NecrosavantScenarioTest : ScenarioTestBase() {
    private fun board(active: Int = 1, phase: Phase = Phase.BEGINNING, step: Step = Step.UPKEEP) =
        scenario().withPlayers()
            .withCardInGraveyard(1, "Necrosavant")
            .withLandsOnBattlefield(1, "Swamp", 5)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withActivePlayer(active)
            .withPriorityPlayer(1)
            .inPhase(phase, step)
            .build()

    private fun TestGame.activate() = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findCardsInGraveyard(1, "Necrosavant").single(),
            abilityId = cardRegistry.getCard("Necrosavant")!!.activatedAbilities.single().id,
            costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(findPermanent("Grizzly Bears")!!))
        )
    )

    init {
        test("the sacrifice is paid before Necrosavant returns from the graveyard") {
            val game = board()
            game.activate().error shouldBe null
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Necrosavant") shouldBe true
            game.resolveStack()
            game.isOnBattlefield("Necrosavant") shouldBe true
            game.isInGraveyard(1, "Necrosavant") shouldBe false
        }

        test("neither the opponent's upkeep nor the owner's main phase allows activation") {
            for (game in listOf(board(active = 2), board(1, Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN))) {
                game.activate().error shouldNotBe null
                game.isOnBattlefield("Grizzly Bears") shouldBe true
            }
        }
    }
}
