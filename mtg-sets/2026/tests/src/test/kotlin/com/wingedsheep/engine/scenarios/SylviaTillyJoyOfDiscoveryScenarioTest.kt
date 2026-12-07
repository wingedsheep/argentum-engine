package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sylvia Tilly, Joy of Discovery (TRK #217).
 *
 *   At the beginning of combat on your turn, you may pay {1} and exile a card from your graveyard.
 *   When you do, put a +1/+1 counter on target creature.
 *
 * Pins the whole beginning-of-combat flow with a graveyard that offers a real choice (issue #4992
 * reported the graveyard pick as unanswerable): the pick is offered over every card in the graveyard,
 * answering it exiles that card, and the reflexive trigger then targets a creature.
 */
class SylviaTillyJoyOfDiscoveryScenarioTest : ScenarioTestBase() {
    init {
        test("pay {1}, exile the chosen graveyard card, then put a +1/+1 counter on the target") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Sylvia Tilly, Joy of Discovery")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(1, "Lightning Bolt")
                .withCardInGraveyard(1, "Shock")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bolt = game.findCardsInGraveyard(1, "Lightning Bolt").single()
            val shock = game.findCardsInGraveyard(1, "Shock").single()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true)

            val pick = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            withClue("every card in the graveyard is offered") {
                pick.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(bolt, shock)
            }
            game.selectTargets(listOf(bolt))

            withClue("the chosen card is exiled, the other stays") {
                game.isInExile(1, "Lightning Bolt") shouldBe true
                game.findCardsInGraveyard(1, "Shock") shouldBe listOf(shock)
            }

            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(bears))
            game.resolveStack()

            withClue("the reflexive trigger put a +1/+1 counter on the target") {
                game.state.getEntity(bears)?.get<CountersComponent>()
                    ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 1
            }
        }
    }
}
