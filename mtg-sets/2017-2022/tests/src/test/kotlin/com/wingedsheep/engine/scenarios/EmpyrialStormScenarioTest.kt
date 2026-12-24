package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class EmpyrialStormScenarioTest : ScenarioTestBase() {
    init {
        test("both commanders count across zones even if they have different cast histories") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Empyrial Storm")
                .withCardInHand(1, "Llanowar Elves")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build()
            val a = game.findPermanent("Grizzly Bears")!!
            val b = game.findCardsInHand(1, "Llanowar Elves").single()
            game.state = game.state.updateEntity(a) {
                it.with(CommanderComponent(game.player1Id, castsFromCommandZone = 1))
            }.updateEntity(b) {
                it.with(CommanderComponent(game.player1Id, castsFromCommandZone = 2))
            }.updateEntity(game.player1Id) {
                it.with(CommanderRegistryComponent(listOf(a, b)))
            }
            game.castSpell(1, "Empyrial Storm").error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Angel Token").size shouldBe 4
        }

        test("no commander history creates only the original Angel") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Empyrial Storm")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build()
            game.castSpell(1, "Empyrial Storm").error shouldBe null
            game.resolveStack()
            game.findAllPermanents("Angel Token").size shouldBe 1
        }
    }
}
