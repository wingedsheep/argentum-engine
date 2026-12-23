package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Wurmcalling (TSP #234) — {X}{G} Sorcery.
 * "Buyback {2}{G}. Create an X/X green Wurm creature token."
 */
class WurmcallingScenarioTest : ScenarioTestBase() {

    private fun gameWith(forests: Int): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Wurmcalling")
        .withLandsOnBattlefield(1, "Forest", forests)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.castWithBuyback(xValue: Int): ExecutionResult = execute(
        CastSpell(
            player1Id,
            findCardsInHand(1, "Wurmcalling").single(),
            xValue = xValue,
            declaredCostSlot = ChoiceSlot.BOUGHT_BACK,
        )
    )

    private fun TestGame.tappedForests(): Int =
        findPermanents("Forest").count { state.getEntity(it)?.has<TappedComponent>() == true }

    init {
        test("X=3 without buyback makes a 3/3 green Wurm and goes to the graveyard") {
            val game = gameWith(forests = 7)

            game.castXSpell(1, "Wurmcalling", xValue = 3).error shouldBe null
            game.tappedForests() shouldBe 4
            game.resolveStack()

            val wurm = game.findPermanents("Wurm Token").single()
            val projected = game.state.projectedState
            projected.getPower(wurm) shouldBe 3
            projected.getToughness(wurm) shouldBe 3
            projected.hasColor(wurm, Color.GREEN) shouldBe true
            projected.hasSubtype(wurm, "Wurm") shouldBe true
            game.isInGraveyard(1, "Wurmcalling") shouldBe true
            game.isInHand(1, "Wurmcalling") shouldBe false
        }

        test("X and buyback are paid together, and buyback doesn't feed X") {
            val game = gameWith(forests = 7)

            game.castWithBuyback(xValue = 3).error shouldBe null
            withClue("{3}{G} plus buyback {2}{G}") { game.tappedForests() shouldBe 7 }
            game.resolveStack()

            val wurm = game.findPermanents("Wurm Token").single()
            game.state.projectedState.getPower(wurm) shouldBe 3
            game.state.projectedState.getToughness(wurm) shouldBe 3
            game.isInHand(1, "Wurmcalling") shouldBe true
            game.isInGraveyard(1, "Wurmcalling") shouldBe false
        }

        test("the buyback offer caps X at the mana left after paying buyback") {
            val game = gameWith(forests = 6)

            val offers = game.getLegalActions(1).filter { it.action is CastSpell }
            val plain = offers.firstOrNull { (it.action as CastSpell).declaredCostSlot == null }.shouldNotBeNull()
            val boughtBack = offers
                .firstOrNull { (it.action as CastSpell).declaredCostSlot == ChoiceSlot.BOUGHT_BACK }
                .shouldNotBeNull()
            plain.maxAffordableX shouldBe 5
            boughtBack.hasXCost shouldBe true
            boughtBack.maxAffordableX shouldBe 2

            game.castWithBuyback(xValue = 3).error shouldNotBe null
            game.isInHand(1, "Wurmcalling") shouldBe true
        }

        test("recasting with a different X leaves the first token's size unchanged") {
            val game = gameWith(forests = 9)

            game.castWithBuyback(xValue = 3).error shouldBe null
            game.resolveStack()
            val first = game.findPermanents("Wurm Token").single()

            game.castXSpell(1, "Wurmcalling", xValue = 1).error shouldBe null
            game.resolveStack()

            val second = game.findPermanents("Wurm Token").single { it != first }
            game.state.projectedState.getPower(first) shouldBe 3
            game.state.projectedState.getToughness(first) shouldBe 3
            game.state.projectedState.getPower(second) shouldBe 1
            game.state.projectedState.getToughness(second) shouldBe 1
        }

        test("X=0 with buyback makes a 0/0 that dies, and the card still returns to hand") {
            val game = gameWith(forests = 4)

            game.castWithBuyback(xValue = 0).error shouldBe null
            val events = game.resolveStack().flatMap { it.events }

            withClue("the 0/0 token was created and then died") {
                events.filterIsInstance<ZoneChangeEvent>()
                    .count { it.fromZone == Zone.BATTLEFIELD && it.toZone == Zone.GRAVEYARD } shouldBe 1
            }
            game.findPermanent("Wurm Token") shouldBe null
            game.isInHand(1, "Wurmcalling") shouldBe true
        }
    }
}
