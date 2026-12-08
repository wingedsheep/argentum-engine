package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.PuppetConjurer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Puppet Conjurer (Shards of Alara) — {1}{B} Artifact Creature — Human Wizard 1/2.
 *
 * "{U}, {T}: Create a 0/1 blue Homunculus artifact creature token.
 * At the beginning of your upkeep, sacrifice a Homunculus."
 */
class PuppetConjurerScenarioTest : FunSpec({

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (guard++ < 30 && (stackSize > 0 || pendingDecision != null)) {
            if (pendingDecision != null) autoResolveDecision() else passPriority(priorityPlayer!!)
        }
    }

    test("it makes a Homunculus, and your next upkeep sacrifices it") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + PuppetConjurer)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!

        val conjurer = driver.putCreatureOnBattlefield(me, "Puppet Conjurer")
        driver.removeSummoningSickness(conjurer)
        driver.giveMana(me, Color.BLUE, 1)
        val abilityId = PuppetConjurer.activatedAbilities.first().id
        driver.submit(
            ActivateAbility(me, conjurer, abilityId, paymentStrategy = PaymentStrategy.FromPool)
        ).outcome shouldBe Outcome.Done
        driver.bothPass()

        val homunculus = driver.findPermanent(me, "Homunculus Token")
        homunculus shouldNotBe null
        driver.state.projectedState.getPower(homunculus!!) shouldBe 0
        driver.state.projectedState.getToughness(homunculus) shouldBe 1
        driver.state.projectedState.isCreature(homunculus) shouldBe true

        driver.passPriorityUntil(Step.UPKEEP, me)
        driver.resolveStack()

        driver.findPermanent(me, "Homunculus Token") shouldBe null
        driver.findPermanent(me, "Puppet Conjurer") shouldBe conjurer
    }
})
