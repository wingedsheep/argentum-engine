package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class TolariaWestScenarioTest : ScenarioTestBase() {
    init {
        test("transmute from hand searches for mana value 0, lands included") {
            val game = scenario().withPlayers("P1", "P2")
                .withCardInHand(1, "Tolaria West")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Ornithopter")
                .withCardInLibrary(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            val source = game.findCardsInHand(1, "Tolaria West").single()
            val ability = cardRegistry.getCard("Tolaria West")!!.activatedAbilities.single { it.activateFromZone == Zone.HAND }
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.isInGraveyard(1, "Tolaria West") shouldBe true
            game.resolveStack()
            val land = game.findCardsInLibrary(1, "Island").single()
            val thopter = game.findCardsInLibrary(1, "Ornithopter").single()
            (game.state.pendingDecision as SelectCardsDecision).options.toSet() shouldBe setOf(land, thopter)
            game.selectCards(listOf(land)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
        }
    }
}
