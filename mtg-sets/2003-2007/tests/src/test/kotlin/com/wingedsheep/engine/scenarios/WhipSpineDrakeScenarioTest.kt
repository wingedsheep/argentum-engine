package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Whip-Spine Drake — Blue to cast face up, white to turn up. */
class WhipSpineDrakeScenarioTest : ScenarioTestBase() {

    init {
        test("a deck with no blue mana can cast it face down and turn it into a 3/3 flier") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Whip-Spine Drake")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val drake = game.findCardsInHand(1, "Whip-Spine Drake").single()
            game.execute(CastSpell(game.player1Id, drake, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(drake) shouldBe 2
            game.state.projectedState.hasKeyword(drake, Keyword.FLYING) shouldBe false
            game.execute(TurnFaceUp(game.player1Id, drake)).error shouldBe null
            game.state.projectedState.getPower(drake) shouldBe 3
            game.state.projectedState.hasKeyword(drake, Keyword.FLYING) shouldBe true
        }
    }
}
