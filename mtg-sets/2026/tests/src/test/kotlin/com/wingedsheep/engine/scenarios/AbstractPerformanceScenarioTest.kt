package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.view.DecisionMasker
import com.wingedsheep.engine.view.Visibility
import com.wingedsheep.mtg.sets.definitions.soc.cards.AbstractPerformance
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class AbstractPerformanceScenarioTest : FunSpec({
    test("neither player sees the hidden pile until the opponent leaves it for the caster") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(AbstractPerformance)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40))
        val active = driver.activePlayer!!
        val opponent = driver.getOpponent(active)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val visible = List(4) { driver.putCardOnTopOfLibrary(active, "Island") }
        val lands = List(3) { driver.putCardOnTopOfLibrary(active, "Forest") }
        val bear = driver.putCardOnTopOfLibrary(active, "Grizzly Bears")
        val hidden = lands + bear
        val visibility = Visibility(
            driver.cardRegistry,
            conditionEvaluator = PredicateEvaluator(cardRegistry = driver.cardRegistry).conditions
        )
        val spell = driver.putCardInHand(active, "Abstract Performance")
        driver.giveMana(active, Color.BLUE, 1)
        driver.giveColorlessMana(active, 5)
        driver.castSpell(active, spell).outcome shouldBe Outcome.Done
        driver.bothPass()

        val choice = driver.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        choice.playerId shouldBe opponent
        val preview = DecisionMasker(visibility).maskFor(choice, driver.state, opponent) as ChooseOptionDecision
        preview.optionCardIds shouldBe mapOf(1 to visible.reversed())
        hidden.forEach {
            visibility.isCardIdentityHiddenFrom(driver.state, it, active) shouldBe true
            visibility.isCardIdentityHiddenFrom(driver.state, it, opponent) shouldBe true
        }

        driver.submitDecision(opponent, OptionChosenResponse(choice.id, 1))
        driver.state.getGraveyard(active).containsAll(visible) shouldBe true
        val cast = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        cast.playerId shouldBe active
        cast.options shouldBe listOf(bear)
        hidden.forEach {
            visibility.isCardIdentityHiddenFrom(driver.state, it, active) shouldBe false
            visibility.isCardIdentityHiddenFrom(driver.state, it, opponent) shouldBe true
        }
        driver.submitDecision(active, CardsSelectedResponse(cast.id, emptyList()))
        driver.isPaused shouldBe false
        driver.state.getHand(active).containsAll(hidden) shouldBe true
    }
})
