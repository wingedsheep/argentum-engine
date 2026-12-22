package com.wingedsheep.engine.view

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.battlefield.NotedCreatureTypesComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

/**
 * A face-up permanent is projected once per state and shown to every viewer. Anything one viewer may
 * see and another may not has to be projected for each of them.
 */
class SharedCardViewTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.transformer() =
        ClientStateTransformer(cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = cardRegistry))

    test("both players get the same view of a face-up permanent, and a new one once it changes") {
        val driver = driver()
        val lions = driver.putCreatureOnBattlefield(driver.player1, "Savannah Lions")
        val views = driver.transformer()

        val mine = views.transform(driver.state, driver.player1).cards.getValue(lions)
        views.transform(driver.state, driver.player2).cards.getValue(lions) shouldBeSameInstanceAs mine
        mine.isTapped shouldBe false

        val tapped = driver.state.updateEntity(lions) { it.with(TappedComponent) }
        views.transform(tapped, driver.player2).cards.getValue(lions).isTapped shouldBe true
        views.transform(driver.state, driver.player2).cards.getValue(lions).isTapped shouldBe false
    }

    test("a face-down permanent its controller looked at first stays hidden from the opponent") {
        val driver = driver()
        val lions = driver.putCreatureOnBattlefield(driver.player1, "Savannah Lions")
        val state = driver.state.updateEntity(lions) { it.with(FaceDownComponent) }
        val views = driver.transformer()

        val mine = views.transform(state, driver.player1).cards.getValue(lions)
        val theirs = views.transform(state, driver.player2).cards.getValue(lions)
        theirs shouldNotBe mine
        theirs.toString().contains("Savannah Lions") shouldBe false
    }

    test("a secretly noted creature type its chooser looked at first stays hidden from the opponent") {
        val driver = driver()
        val lions = driver.putCreatureOnBattlefield(driver.player1, "Savannah Lions")
        val state = driver.state.updateEntity(lions) {
            it.with(NotedCreatureTypesComponent(setOf("Goblin"), secretTo = driver.player1))
        }
        val views = driver.transformer()

        views.transform(state, driver.player1).cards.getValue(lions).toString().contains("Goblin") shouldBe true
        views.transform(state, driver.player2).cards.getValue(lions).toString().contains("Goblin") shouldBe false
    }
})
