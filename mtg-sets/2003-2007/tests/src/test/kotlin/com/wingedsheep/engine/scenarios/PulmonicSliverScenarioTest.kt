package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Pulmonic Sliver — All Sliver creatures have flying. All Slivers have "If this permanent would be
 * put into a graveyard, you may put it on top of its owner's library instead."
 */
class PulmonicSliverScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("First", "Second")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        test("Sliver creatures have flying") {
            val game = board()
                .withCardOnBattlefield(1, "Pulmonic Sliver")
                .withCardOnBattlefield(1, "Muscle Sliver")
                .build()
            game.state.projectedState.hasKeyword(game.findPermanent("Muscle Sliver")!!, Keyword.FLYING) shouldBe true
            game.state.projectedState.hasKeyword(game.findPermanent("Pulmonic Sliver")!!, Keyword.FLYING) shouldBe true
        }

        test("a Sliver dealt lethal damage may go on top of its owner's library instead") {
            val game = board()
                .withCardOnBattlefield(1, "Pulmonic Sliver")
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .build()
            val sliver = game.findPermanent("Pulmonic Sliver")!!
            game.passPriority()
            game.castSpell(2, "Lightning Bolt", sliver).error shouldBe null
            game.resolveStack()

            val question = game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            question.playerId shouldBe game.player1Id
            game.answerYesNo(true).error shouldBe null

            game.state.getLibrary(game.player1Id).first() shouldBe sliver
            game.isInGraveyard(1, "Pulmonic Sliver") shouldBe false
        }

        test("declined, the Sliver goes to the graveyard") {
            val game = board()
                .withCardOnBattlefield(1, "Pulmonic Sliver")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Pulmonic Sliver")).error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null

            game.isInGraveyard(1, "Pulmonic Sliver") shouldBe true
        }

        test("a wipe: Pulmonic Sliver and the Sliver dying with it are both offered, and their owner orders them") {
            val game = board()
                .withCardOnBattlefield(1, "Pulmonic Sliver")
                .withCardOnBattlefield(1, "Muscle Sliver")
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .build()
            val pulmonic = game.findPermanent("Pulmonic Sliver")!!
            val muscle = game.findPermanent("Muscle Sliver")!!
            game.castSpell(1, "Wrath of God").error shouldBe null
            game.resolveStack()

            var asked = 0
            while (game.state.pendingDecision is YesNoDecision && asked++ < 4) game.answerYesNo(true).error shouldBe null
            asked shouldBe 2

            val order = game.state.pendingDecision.shouldBeInstanceOf<OrderObjectsDecision>()
            game.submitDecision(OrderedResponse(order.id, listOf(muscle, pulmonic))).error shouldBe null

            game.state.getLibrary(game.player1Id).take(2) shouldBe listOf(muscle, pulmonic)
            game.graveyardSize(1) shouldBe 1 // only the Wrath
        }
    }
}
