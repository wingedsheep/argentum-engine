package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TemporalTribulationScenarioTest : ScenarioTestBase() {
    init {
        test("one delayed trigger returns both exiled permanents at the next end step") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Temporal Tribulation")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardOnBattlefield(1, "Jefferies Tube", tapped = true)
                .build()

            val spell = game.findCardsInHand(1, "Temporal Tribulation").single()
            val targets = listOf("Grizzly Bears", "Jefferies Tube")
            game.execute(CastSpell(
                game.player1Id, spell, targets.map { ChosenTarget.Permanent(game.findPermanent(it)!!) }
            )).error shouldBe null
            game.resolveStack()
            for (name in targets) game.isInExile(1, name) shouldBe true

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.state.stack.size shouldBe 1
            game.resolveStack()
            for (name in targets) {
                game.isInExile(1, name) shouldBe false
                game.state.getEntity(game.findPermanent(name)!!)?.has<TappedComponent>() shouldBe false
            }
        }
    }
}
