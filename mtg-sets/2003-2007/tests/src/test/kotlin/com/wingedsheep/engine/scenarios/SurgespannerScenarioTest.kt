package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Surgespanner (LRW #92) — {2}{U}{U} Creature — Merfolk Wizard 2/2.
 *
 * "Whenever this creature becomes tapped, you may pay {1}{U}. If you do, return target permanent to
 * its owner's hand."
 *
 * Guards against the bounce landing on Surgespanner itself instead of the chosen target: the target
 * is locked as the trigger goes on the stack, the payment is offered as it resolves.
 */
class SurgespannerScenarioTest : ScenarioTestBase() {
    init {
        test("attacking taps it; paying {1}{U} bounces the chosen target, not Surgespanner") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Surgespanner")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withLandsOnBattlefield(1, "Island", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val lions = game.findPermanent("Savannah Lions")!!

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Surgespanner" to 2)).error shouldBe null

            val targeting = withClue("the target is chosen as the trigger goes on the stack") {
                game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            }
            game.submitDecision(TargetsResponse(targeting.id, mapOf(0 to listOf(lions)))).error shouldBe null

            game.resolveStack()
            withClue("the {1}{U} is offered as the ability resolves") {
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            }
            game.answerYesNo(true).error shouldBe null
            game.getPendingDecision().shouldBeInstanceOf<SelectManaSourcesDecision>()
            game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Savannah Lions") shouldBe false
            game.isOnBattlefield("Surgespanner") shouldBe true
        }
    }
}
