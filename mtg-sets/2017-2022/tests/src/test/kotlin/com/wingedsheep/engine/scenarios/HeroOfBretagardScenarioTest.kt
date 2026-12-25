package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class HeroOfBretagardScenarioTest : FunSpec({
    test("an immediate exile and return counts the effect controller even after the card returns") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val hero = d.putCreatureOnBattlefield(p, "Hero of Bretagard")
        val bear = d.putCreatureOnBattlefield(p, "Grizzly Bears")
        val before = d.state.projectedState.getPower(hero)!!
        d.giveMana(p, Color.WHITE)
        d.castSpell(p, d.putCardInHand(p, "Cloudshift"), listOf(bear)).error shouldBe null
        d.bothPass()
        d.assertStackSize(1)
        d.bothPass()
        d.state.projectedState.getPower(hero) shouldBe before + 1
    }
})
