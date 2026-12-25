package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TangleweaveArmorScenarioTest : ScenarioTestBase() {

    init {
        test("the highest mana value among commanders counts across zones") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tangleweave Armor")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val commander = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(commander) { it.with(CommanderComponent(game.player1Id)) }

            val partner = game.findCardsInGraveyard(1, "Hill Giant").single()
            game.state = game.state.updateEntity(partner) { it.with(CommanderComponent(game.player1Id)) }
                .updateEntity(game.player1Id) { it.with(CommanderRegistryComponent(listOf(commander, partner))) }
            game.castSpell(1, "Tangleweave Armor").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val germ = game.state.getBattlefield().single { game.state.projectedState.hasSubtype(it, "Germ") }
            game.state.projectedState.getPower(germ) shouldBe 4
            game.state.projectedState.getToughness(germ) shouldBe 4
        }
    }
}
