package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import io.kotest.matchers.shouldBe

class StudyHallScenarioTest : ScenarioTestBase() {
    init {
        test("the scry counts only the commander paid for with this mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Study Hall")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Swamp")
                .build()
            val commander = game.findCardsInHand(1, "Grizzly Bears").single()
            val other = game.findCardsInHand(1, "Hill Giant").single()
            game.state = game.state.updateEntity(commander) {
                it.with(CommanderComponent(game.player1Id, castsFromCommandZone = 1))
            }.updateEntity(other) {
                it.with(CommanderComponent(game.player1Id, castsFromCommandZone = 2))
            }.updateEntity(game.player1Id) {
                it.with(CommanderRegistryComponent(listOf(commander, other)))
            }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Study Hall")!!,
                cardRegistry.getCard("Study Hall")!!.activatedAbilities[1].id,
                manaColorChoice = Color.GREEN
            )).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            val scry = game.getPendingDecision() as SelectCardsDecision
            scry.options.size shouldBe 1
        }
    }
}
