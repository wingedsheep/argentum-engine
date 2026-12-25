package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class CosmicInterventionScenarioTest : FunSpec({
    test("the replacement protects even a creature that entered after resolution and returns it next end step") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        d.giveMana(p, Color.WHITE, 4)
        d.castSpell(p, d.putCardInHand(p, "Cosmic Intervention")).error shouldBe null
        d.bothPass()
        val bear = d.putCreatureOnBattlefield(p, "Grizzly Bears")
        d.giveMana(p, Color.RED)
        d.castSpell(p, d.putCardInHand(p, "Lightning Bolt"), listOf(bear)).error shouldBe null
        d.bothPass()
        (bear in d.getExile(p)) shouldBe true
        d.passPriorityUntil(Step.END)
        d.assertStackSize(1)
        d.bothPass()
        (bear in d.getCreatures(p)) shouldBe true
    }
})
