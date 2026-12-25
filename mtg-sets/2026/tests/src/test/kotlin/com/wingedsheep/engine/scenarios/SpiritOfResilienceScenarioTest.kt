package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SpiritOfResilienceScenarioTest : ScenarioTestBase() {
    init {
        test("Only the card returned from the graveyard is available to copy") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Spirit of Resilience")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Llanowar Elves")
                .withCardInHand(1, "Raise Dead")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val spirit = game.findPermanent("Spirit of Resilience")!!
            val giant = game.findCardsInGraveyard(1, "Hill Giant").single()
            game.castSpellTargetingGraveyardCard(1, "Raise Dead", 1, "Hill Giant").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(spirit) shouldBe 4
            game.state.getEntity(spirit)!!.get<CardComponent>()!!.name shouldBe "Hill Giant"
            game.isInGraveyard(1, "Llanowar Elves") shouldBe true
        }
    }
}
