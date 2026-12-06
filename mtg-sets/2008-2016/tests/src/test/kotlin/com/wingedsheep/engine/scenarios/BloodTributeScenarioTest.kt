package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Blood Tribute (ZEN #81) — {4}{B}{B} Sorcery.
 * "Kicker—Tap an untapped Vampire you control. Target opponent loses half their life, rounded up.
 *  If this spell was kicked, you gain life equal to the life lost this way."
 *
 * First card whose kicker cost is a tap-permanents cost: proves the kicked cast taps the Vampire,
 * that a kicked cast is refused without one, and that only the kicked spell gains the life lost.
 */
class BloodTributeScenarioTest : ScenarioTestBase() {

    private fun board(withVampire: Boolean = true) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Blood Tribute")
        .withLandsOnBattlefield(1, "Swamp", 6)
        .apply { if (withVampire) withCardOnBattlefield(1, "Vampire Nighthawk") }
        .withLifeTotal(1, 10)
        .withLifeTotal(2, 15)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("unkicked: the opponent loses half their life, rounded up, and you gain nothing") {
            val game = board()
            game.execute(
                CastSpell(
                    game.player1Id,
                    game.findCardsInHand(1, "Blood Tribute").single(),
                    listOf(ChosenTarget.Player(game.player2Id)),
                )
            ).error shouldBe null
            withClue("the Vampire stays untapped") {
                game.state.getEntity(game.findPermanent("Vampire Nighthawk")!!)?.has<TappedComponent>() shouldBe false
            }
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 7
            game.getLifeTotal(1) shouldBe 10
        }

        test("kicked by tapping a Vampire: you gain the life the opponent lost") {
            val game = board()
            val vampire = game.findPermanent("Vampire Nighthawk")!!
            game.execute(
                CastSpell(
                    game.player1Id,
                    game.findCardsInHand(1, "Blood Tribute").single(),
                    listOf(ChosenTarget.Player(game.player2Id)),
                    declaredCostSlot = ChoiceSlot.KICKED,
                    additionalCostPayment = AdditionalCostPayment(tappedPermanents = listOf(vampire)),
                )
            ).error shouldBe null
            withClue("the Vampire is tapped to pay the kicker") {
                game.state.getEntity(vampire)?.has<TappedComponent>() shouldBe true
            }
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 7
            game.getLifeTotal(1) shouldBe 18
        }

        test("can't be kicked without an untapped Vampire") {
            val game = board(withVampire = false)
            game.execute(
                CastSpell(
                    game.player1Id,
                    game.findCardsInHand(1, "Blood Tribute").single(),
                    listOf(ChosenTarget.Player(game.player2Id)),
                    declaredCostSlot = ChoiceSlot.KICKED,
                )
            ).error shouldNotBe null
        }
    }
}
