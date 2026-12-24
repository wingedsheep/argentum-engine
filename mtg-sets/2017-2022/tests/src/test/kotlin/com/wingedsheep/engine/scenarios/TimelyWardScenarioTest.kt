package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class TimelyWardScenarioTest : ScenarioTestBase() {
    init {
        test("only the commander is a flash speed target without another timing permission") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Timely Ward")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            val commander = game.findPermanent("Hill Giant")!!
            game.state = game.state.updateEntity(commander) { it.with(CommanderComponent(game.player1Id)) }

            game.castSpell(1, "Timely Ward", game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
            game.castSpell(1, "Timely Ward", commander).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(commander, Keyword.INDESTRUCTIBLE) shouldBe true
        }
    }
}
