package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.GameConfig
import com.wingedsheep.engine.core.GameInitializer
import com.wingedsheep.engine.core.PlayerConfig
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.matchers.shouldBe

class ThePrismaticPiperScenarioTest : ScenarioTestBase() {
    init {
        test("declared and required colors each become part of the registered commander identity") {
            val piper = "The Prismatic Piper"
            val result = GameInitializer(cardRegistry).initializeGame(
                GameConfig(
                    players = listOf(
                        PlayerConfig("Blue", Deck(List(10) { "Island" }), commanderCardNames = listOf(piper)),
                        PlayerConfig(
                            "Red", Deck(List(10) { "Sol Ring" }), commanderCardNames = listOf(piper),
                            commanderColorChoices = mapOf(piper to Color.RED),
                        ),
                    ),
                    format = Format.Commander(),
                    skipMulligans = true,
                ),
            )
            for ((player, color) in result.playerIds.zip(listOf(Color.BLUE, Color.RED))) {
                val commander = result.state.getZone(player, Zone.COMMAND).single()
                result.state.getEntity(commander)!!.get<CardComponent>()!!.colors shouldBe setOf(color)
                services.predicateEvaluator.commanderColorIdentity(result.state, player) shouldBe setOf(color)
            }
        }
    }
}
