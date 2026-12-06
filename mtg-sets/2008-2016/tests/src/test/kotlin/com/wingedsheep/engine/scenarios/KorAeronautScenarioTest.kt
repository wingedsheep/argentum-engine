package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Kor Aeronaut (ZEN #17) — {W}{W} 2/2 flying, Kicker {1}{W}. "When this creature enters, if it was kicked, target creature gains flying until end of turn."
 */
class KorAeronautScenarioTest : ScenarioTestBase() {
    init {
        test("kicked, its enters trigger hits the target") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Kor Aeronaut")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val victim = game.findPermanent("Grizzly Bears")!!
            val card = game.findCardsInHand(1, "Kor Aeronaut").single()
            game.execute(CastSpell(game.player1Id, card, declaredCostSlot = ChoiceSlot.KICKED)).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(victim)).error shouldBe null
            game.resolveStack()

            game.state.projectedState.hasKeyword(victim, Keyword.FLYING) shouldBe true
        }

        test("unkicked, the trigger doesn't happen") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Kor Aeronaut")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Kor Aeronaut").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, Keyword.FLYING) shouldBe false
        }
    }
}
