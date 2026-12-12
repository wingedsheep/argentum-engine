package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Augur of Skulls — The discard is the target player's choice, and only in your own upkeep. */
class AugurOfSkullsScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Augur of Skulls")!!,
            cardRegistry.getCard("Augur of Skulls")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("sacrificed in your upkeep, the target player chooses two cards to discard") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Augur of Skulls")
                .withCardInHand(2, "Island")
                .withCardInHand(2, "Forest")
                .withCardInHand(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            game.activate(game.player1Id, 1, ChosenTarget.Player(game.player2Id)).error shouldBe null
            game.isInGraveyard(1, "Augur of Skulls") shouldBe true
            game.resolveStack()
            game.state.pendingDecision?.playerId shouldBe game.player2Id
            game.selectCards(game.findCardsInHand(2, "Island") + game.findCardsInHand(2, "Swamp")).error shouldBe null
            game.handSize(2) shouldBe 1
            game.isInHand(2, "Forest") shouldBe true
        }

        test("it can only be activated during your own upkeep") {
            for ((active, upkeep) in listOf(1 to false, 2 to true)) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Augur of Skulls")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(active)
                    .withPriorityPlayer(1)
                    .inPhase(if (upkeep) Phase.BEGINNING else Phase.PRECOMBAT_MAIN, if (upkeep) Step.UPKEEP else Step.PRECOMBAT_MAIN)
                    .build()
                game.activate(game.player1Id, 1, ChosenTarget.Player(game.player2Id)).error shouldNotBe null
                game.isOnBattlefield("Augur of Skulls") shouldBe true
            }
        }
    }
}
