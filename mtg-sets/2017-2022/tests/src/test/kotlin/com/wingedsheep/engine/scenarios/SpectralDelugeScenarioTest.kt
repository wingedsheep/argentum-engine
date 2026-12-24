package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SpectralDelugeScenarioTest : FunSpec({
    test("only opposing creatures with toughness at most the Island count are returned") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val opp = d.getOpponent(p)
        repeat(2) { d.putLandOnBattlefield(p, "Island") }
        val own = d.putCreatureOnBattlefield(p, "Grizzly Bears")
        val small = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val big = d.putCreatureOnBattlefield(opp, "Hill Giant")
        d.giveMana(p, Color.BLUE, 6)
        d.castSpell(p, d.putCardInHand(p, "Spectral Deluge")).error shouldBe null
        d.bothPass()
        (small in d.getHand(opp)) shouldBe true
        (big in d.getCreatures(opp)) shouldBe true
        (own in d.getCreatures(p)) shouldBe true
    }
})
