package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.chosenOpponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Canker Abomination (EVE #115) — "As this creature enters, choose an opponent. This creature
 * enters with a -1/-1 counter on it for each creature that player controls."
 *
 * The counter count is a dynamic entry replacement that reads the opponent chosen by the *other*
 * entry replacement, so the choice must already be recorded when the counters are placed — and
 * only the chosen player's creatures count, never its controller's or the chosen player's lands.
 */
class CankerAbominationScenarioTest : ScenarioTestBase() {

    init {
        test("enters with a -1/-1 counter for each creature the chosen opponent controls") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Canker Abomination")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(2, "Forest", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Canker Abomination").error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(decision.id, 0)).error shouldBe null
            game.resolveStack()

            val abomination = game.findPermanent("Canker Abomination")!!
            game.state.getEntity(abomination)!!.chosenOpponent() shouldBe game.player2Id

            withClue("two counters for the opponent's two creatures; its controller's three Bears and the lands don't count") {
                game.state.getEntity(abomination)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 2
                game.state.projectedState.getPower(abomination) shouldBe 4
                game.state.projectedState.getToughness(abomination) shouldBe 4
            }
        }

        test("an opponent with no creatures leaves it a full 6/6") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Canker Abomination")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Forest", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Canker Abomination").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(decision.id, 0)).error shouldBe null
            game.resolveStack()

            val abomination = game.findPermanent("Canker Abomination")!!
            (game.state.getEntity(abomination)?.get<CountersComponent>()
                ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0) shouldBe 0
            game.state.projectedState.getPower(abomination) shouldBe 6
            game.state.projectedState.getToughness(abomination) shouldBe 6
        }
    }
}
