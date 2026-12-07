package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.DeadshotMinotaur
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Deadshot Minotaur (Alara Reborn #52) — {3}{R}{G} Creature — Minotaur 3/4.
 *
 * "When this creature enters, it deals 3 damage to target creature with flying.
 * Cycling {R/G}"
 */
class DeadshotMinotaurScenarioTest : FunSpec({

    test("entering deals 3 damage to a creature with flying") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + DeadshotMinotaur)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val birds = driver.putCreatureOnBattlefield(opponent, "Birds of Paradise")
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        val minotaur = driver.putCardInHand(me, "Deadshot Minotaur")
        driver.giveMana(me, Color.RED, 1)
        driver.giveMana(me, Color.GREEN, 1)
        driver.giveColorlessMana(me, 3)
        driver.castSpell(me, minotaur).outcome shouldBe Outcome.Done
        driver.bothPass() // the Minotaur resolves; its enters trigger needs a flier target

        if (driver.pendingDecision is ChooseTargetsDecision) {
            driver.submitTargetSelection(me, listOf(birds))
        }
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.getGraveyard(opponent) shouldContain birds
        driver.findPermanent(opponent, "Centaur Courser") shouldBe courser
        driver.findPermanent(me, "Deadshot Minotaur") shouldNotBe null
    }
})
