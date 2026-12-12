package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Bonded Fetch — Haste matters for a {T} ability: it loots the turn it arrives. */
class BondedFetchScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Bonded Fetch")!!,
            cardRegistry.getCard("Bonded Fetch")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("it loots while summoning sick") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Bonded Fetch", summoningSickness = true)
                .withCardInHand(1, "Swamp")
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 0).error shouldBe null
            game.resolveStack()
            withClue("draw first, then discard from the new hand") { game.handSize(1) shouldBe 2 }
            game.selectCards(game.findCardsInHand(1, "Swamp")).error shouldBe null
            game.isInHand(1, "Island") shouldBe true
            game.isInGraveyard(1, "Swamp") shouldBe true
        }
    }
}
