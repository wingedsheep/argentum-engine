package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Tempest Owl (ZEN #72) — {1}{U} 1/2 flying, Kicker {4}{U}. "When this creature enters, if it was kicked, tap up to three target permanents."
 */
class TempestOwlScenarioTest : ScenarioTestBase() {
    init {
        test("kicked, it taps up to three target permanents") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Tempest Owl")
                .withLandsOnBattlefield(1, "Island", 7)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Ornithopter")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val targets = listOf("Grizzly Bears", "Hill Giant", "Ornithopter").map { game.findPermanent(it)!! }
            val card = game.findCardsInHand(1, "Tempest Owl").single()
            game.execute(CastSpell(game.player1Id, card, declaredCostSlot = ChoiceSlot.KICKED)).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(targets).error shouldBe null
            game.resolveStack()

            targets.forEach { game.state.getEntity(it)!!.has<TappedComponent>() shouldBe true }
        }

        test("unkicked, the trigger doesn't happen") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Tempest Owl")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Tempest Owl").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)!!.has<TappedComponent>() shouldBe false
        }
    }
}
