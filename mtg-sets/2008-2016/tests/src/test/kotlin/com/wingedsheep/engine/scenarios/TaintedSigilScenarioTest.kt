package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.TaintedSigil
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Tainted Sigil (Alara Reborn #83) — {1}{W}{B} Artifact.
 *
 * "{T}, Sacrifice this artifact: You gain life equal to the total life lost by all players this turn."
 *
 * Pins the sum over *all* players — the controller's own loss counts too (ruling) — rather than
 * just opponents, which is what every other card on this tracker reads.
 */
class TaintedSigilScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + TaintedSigil)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.bolt(target: EntityId) {
        val me = activePlayer!!
        giveMana(me, Color.RED, 1)
        val bolt = putCardInHand(me, "Lightning Bolt")
        castSpellWithTargets(me, bolt, listOf(ChosenTarget.Player(target))).error shouldBe null
        bothPass()
    }

    test("gains life equal to the life lost by every player this turn, including you") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)

        val sigil = driver.putPermanentOnBattlefield(me, "Tainted Sigil")
        driver.bolt(opp)
        driver.bolt(me)
        driver.getLifeTotal(opp) shouldBe 17
        driver.getLifeTotal(me) shouldBe 17

        val abilityId = TaintedSigil.activatedAbilities.single().id
        driver.submit(ActivateAbility(me, sigil, abilityId)).error shouldBe null
        driver.bothPass()

        driver.getLifeTotal(me) shouldBe 23
        driver.getLifeTotal(opp) shouldBe 17
        driver.getGraveyardCardNames(me) shouldContain "Tainted Sigil"
    }

    test("gains nothing when no one lost life this turn") {
        val driver = createDriver()
        val me = driver.activePlayer!!

        val sigil = driver.putPermanentOnBattlefield(me, "Tainted Sigil")
        val abilityId = TaintedSigil.activatedAbilities.single().id
        driver.submit(ActivateAbility(me, sigil, abilityId)).error shouldBe null
        driver.bothPass()

        driver.getLifeTotal(me) shouldBe 20
    }
})
