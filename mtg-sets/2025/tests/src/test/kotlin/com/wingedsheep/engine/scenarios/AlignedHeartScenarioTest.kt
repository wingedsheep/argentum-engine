package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.AlignedHeart
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class AlignedHeartScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + AlignedHeart)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("only the second spell adds a rally counter and it counts toward its own token") {
        val d = game()
        val me = d.player1
        val heart = d.putPermanentOnBattlefield(me, AlignedHeart.name)
        d.giveMana(me, Color.GREEN, 6)
        repeat(3) { index ->
            d.castSpell(me, d.putCardInHand(me, "Grizzly Bears")).error shouldBe null
            if (index == 1) d.bothPass()
            d.stackSize shouldBe 1
            d.bothPass()
        }
        d.state.getEntity(heart)?.get<CountersComponent>()?.getCount(CounterType.RALLY) shouldBe 1
        val monk = d.getCreatures(me).single { d.state.projectedState.hasSubtype(it, "Monk") }
        d.state.projectedState.hasKeyword(monk, Keyword.PROWESS) shouldBe true
    }
})
