package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import io.kotest.matchers.shouldBe

class OpalPalaceScenarioTest : ScenarioTestBase() {
    init {
        test("mana spent on a commander from hand counts only previous command zone casts") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Opal Palace")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            val commander = game.findCardsInHand(1, "Grizzly Bears").single()
            game.state = game.state.updateEntity(commander) {
                it.with(CommanderComponent(ownerId = game.player1Id, castsFromCommandZone = 2))
            }.updateEntity(game.player1Id) {
                it.with(CommanderRegistryComponent(listOf(commander)))
            }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Opal Palace")!!,
                cardRegistry.getCard("Opal Palace")!!.activatedAbilities[1].id,
                manaColorChoice = Color.GREEN
            )).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(commander) shouldBe 4
        }
    }
}
