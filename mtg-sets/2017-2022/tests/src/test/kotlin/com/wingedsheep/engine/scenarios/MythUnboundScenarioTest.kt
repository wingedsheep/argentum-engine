package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class MythUnboundScenarioTest : ScenarioTestBase() {
    init {
        test("the commander discount also applies from hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Myth Unbound")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            val commander = game.findCardsInHand(1, "Grizzly Bears").single()
            game.state = game.state.updateEntity(commander) {
                it.with(CommanderComponent(game.player1Id, castsFromCommandZone = 1))
            }
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("another commander does not give a discount to an uncast partner") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Myth Unbound")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            val commander = game.findCardsInHand(1, "Grizzly Bears").single()
            val partner = game.findPermanent("Hill Giant")!!
            game.state = game.state.updateEntity(commander) {
                it.with(CommanderComponent(game.player1Id))
            }.updateEntity(partner) {
                it.with(CommanderComponent(game.player1Id, castsFromCommandZone = 3))
            }.updateEntity(game.player1Id) {
                it.with(CommanderRegistryComponent(listOf(commander, partner)))
            }
            game.castSpell(1, "Grizzly Bears").error shouldNotBe null
        }
    }
}
