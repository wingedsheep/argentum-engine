package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import io.kotest.matchers.shouldBe

class PlanarNexusScenarioTest : ScenarioTestBase() {

    init {
        test("nonbasic land types apply in hand and on the battlefield") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Planar Nexus")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val id = game.findCardsInHand(1, "Planar Nexus").single()
            val line = game.state.getEntity(id)!!.get<CardComponent>()!!.typeLine
            line.hasSubtype(Subtype("Locus")) shouldBe true
            line.hasSubtype(Subtype("Forest")) shouldBe false
            val land = game.findCardsInHand(1, "Planar Nexus").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            for (type in Subtype.ALL_LAND_TYPES) {
                game.state.projectedState.hasSubtype(land, type) shouldBe (type !in Subtype.ALL_BASIC_LAND_TYPES)
            }
        }
    }
}
