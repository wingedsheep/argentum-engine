package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Lumithread Field — A noncreature card with morph: a 2/2 until it turns into an enchantment. */
class LumithreadFieldScenarioTest : ScenarioTestBase() {

    init {
        test("cast face down, then turned up, it stops being a creature and starts pumping toughness") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Lumithread Field")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val field = game.findCardsInHand(1, "Lumithread Field").single()
            game.execute(CastSpell(game.player1Id, field, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.isCreature(field) shouldBe true
            game.state.projectedState.getPower(field) shouldBe 2
            game.state.projectedState.getToughness(bears) shouldBe 2
            game.execute(TurnFaceUp(game.player1Id, field)).error shouldBe null
            game.state.projectedState.isCreature(field) shouldBe false
            game.state.projectedState.getPower(bears) shouldBe 2
            game.state.projectedState.getToughness(bears) shouldBe 3
        }
    }
}
