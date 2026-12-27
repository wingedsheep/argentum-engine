package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.mtg.sets.definitions.dmu.cards.DominariaUnitedForest274
import com.wingedsheep.mtg.sets.definitions.unf.cards.ClownCar
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ClownCarScenarioTest : FunSpec({
    for (x in listOf(0, 6)) {
        test("each of $x dice yields exactly one Robot or one counter") {
            val game = GameTestDriver()
            game.registerCards(listOf(ClownCar, DominariaUnitedForest274))
            game.initMirrorMatch(deck = Deck.of("Forest" to 30), skipMulligans = true)
            game.passPriorityUntil(Step.PRECOMBAT_MAIN)
            val player = game.activePlayer!!
            val car = game.putCardInHand(player, ClownCar.name)
            if (x > 0) game.giveMana(player, Color.GREEN, x)
            game.submit(CastSpell(player, car, xValue = x, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
            game.passPriorityUntil(Step.BEGIN_COMBAT)
            val vehicle = game.findPermanent(player, ClownCar.name)!!
            val counters = game.state.getEntity(vehicle)?.get<CountersComponent>()
                ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0
            game.getCreatures(player).size + counters shouldBe x
        }
    }
})
