package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.VithianRenegades
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Vithian Renegades (Alara Reborn #64) — {1}{R}{G} Creature — Human Shaman 3/2.
 *
 * "When this creature enters, destroy target artifact."
 */
class VithianRenegadesScenarioTest : FunSpec({

    test("entering destroys target artifact") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + VithianRenegades)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val golem = driver.putCreatureOnBattlefield(opponent, "Artifact Creature")
        driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val renegades = driver.putCardInHand(me, "Vithian Renegades")
        driver.giveMana(me, Color.RED, 1)
        driver.giveMana(me, Color.GREEN, 1)
        driver.giveColorlessMana(me, 1)
        driver.castSpell(me, renegades).error shouldBe null
        driver.bothPass() // the creature resolves; its enters trigger needs an artifact target

        if (driver.pendingDecision is ChooseTargetsDecision) {
            driver.submitTargetSelection(me, listOf(golem))
        }
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.getGraveyard(opponent) shouldContain golem
        driver.findPermanent(opponent, "Grizzly Bears") shouldNotBe null
        driver.findPermanent(me, "Vithian Renegades") shouldNotBe null
    }
})
