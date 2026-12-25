package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.AdaptiveTrainingPost
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class AdaptiveTrainingPostScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + AdaptiveTrainingPost)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("the fourth instant cannot place a fourth charge counter") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val post = d.putPermanentOnBattlefield(me, AdaptiveTrainingPost.name)
        d.giveMana(me, Color.RED, 4)
        repeat(4) { index ->
            d.castSpell(me, d.putCardInHand(me, "Lightning Bolt"), listOf(opp)).error shouldBe null
            if (index < 3) d.bothPass()
            d.stackSize shouldBe 1
            d.bothPass()
        }
        d.state.getEntity(post)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 3
    }
})
