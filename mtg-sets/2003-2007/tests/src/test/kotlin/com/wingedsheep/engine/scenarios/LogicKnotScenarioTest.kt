package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AlternativePaymentChoice
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Logic Knot — Delve can pay for {X}, so two Islands and three dead cards tax for three. */
class LogicKnotScenarioTest : ScenarioTestBase() {

    init {
        test("X = 3 paid entirely by delve counters a spell whose controller can't pay") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(2, "Logic Knot")
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardInGraveyard(2, "Forest")
                .withCardInGraveyard(2, "Forest")
                .withCardInGraveyard(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.passPriority()
            game.execute(
                CastSpell(
                    game.player2Id, game.findCardsInHand(2, "Logic Knot").single(),
                    listOf(ChosenTarget.Spell(game.state.stack.single())), xValue = 3,
                    alternativePayment = AlternativePaymentChoice(delvedCards = game.state.getGraveyard(game.player2Id))
                )
            ).error shouldBe null
            withClue("delve paid for {X}") { game.graveyardSize(2) shouldBe 0 }
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 20
            game.isInGraveyard(1, "Lightning Bolt") shouldBe true
        }

        test("the spell resolves if its controller pays {3}") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInHand(2, "Logic Knot")
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardInGraveyard(2, "Forest")
                .withCardInGraveyard(2, "Forest")
                .withCardInGraveyard(2, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.passPriority()
            game.execute(
                CastSpell(
                    game.player2Id, game.findCardsInHand(2, "Logic Knot").single(),
                    listOf(ChosenTarget.Spell(game.state.stack.single())), xValue = 3,
                    alternativePayment = AlternativePaymentChoice(delvedCards = game.state.getGraveyard(game.player2Id))
                )
            ).error shouldBe null
            withClue("delve paid for {X}") { game.graveyardSize(2) shouldBe 0 }
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
