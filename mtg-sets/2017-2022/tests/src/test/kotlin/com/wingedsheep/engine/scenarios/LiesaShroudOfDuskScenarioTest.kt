package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class LiesaShroudOfDuskScenarioTest : ScenarioTestBase() {
    init {
        test("a third command zone cast costs four life and only the printed mana") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Liesa, Shroud of Dusk")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val liesa = game.state.getHand(game.player1Id).single()
            game.state = zones.moveToZone(game.state, liesa, Zone.COMMAND).state
                .copy(format = Format.Commander())
                .updateEntity(liesa) { it.with(CommanderComponent(game.player1Id, castsFromCommandZone = 2)) }
            game.execute(CastSpell(game.player1Id, liesa)).error shouldBe null
            game.getLifeTotal(1) shouldBe 16
            game.resolveStack()
            game.findPermanent("Liesa, Shroud of Dusk") shouldBe liesa
        }
    }
}
