package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mdc.cards.GargantosTheEndbringer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class GargantosTheEndbringerScenarioTest : FunSpec({
    test("Gargantos doubles counters on your upkeep and repeats the damage only to the other opponents") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + GargantosTheEndbringer)
        val (you, first, defender, last) = game.initMultiplayer(List(4) { Deck.of("Grizzly Bears" to 40) })
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val card = game.putCardInHand(you, GargantosTheEndbringer.name)
        game.giveMana(you, Color.BLACK, 2)
        game.giveMana(you, Color.GREEN, 2)
        game.castSpell(you, card).error shouldBe null
        game.passPriorityUntil(Step.BEGIN_COMBAT)
        val gargantos = checkNotNull(game.findPermanent(you, GargantosTheEndbringer.name))
        fun counters() = game.state.getEntity(gargantos)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE)
        counters() shouldBe 3

        game.passPriorityUntil(Step.PRECOMBAT_MAIN, last)
        counters() shouldBe 3
        game.passPriorityUntil(Step.DECLARE_ATTACKERS, you)
        counters() shouldBe 6
        game.declareAttackers(you, mapOf(gargantos to defender)).error shouldBe null
        game.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        game.getLifeTotal(you) shouldBe 20
        game.getLifeTotal(defender) shouldBe 14
        game.getLifeTotal(first) shouldBe 14
        game.getLifeTotal(last) shouldBe 14
    }
})
