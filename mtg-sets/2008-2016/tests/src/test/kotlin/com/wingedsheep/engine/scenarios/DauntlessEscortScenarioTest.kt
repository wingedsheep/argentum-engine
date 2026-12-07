package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.DauntlessEscort
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Dauntless Escort (Alara Reborn #67) — {1}{G}{W} Creature — Rhino Soldier 3/3.
 *
 * "Sacrifice this creature: Creatures you control gain indestructible until end of turn."
 */
class DauntlessEscortScenarioTest : FunSpec({

    test("sacrificing it makes your creatures indestructible, but not the opponent's") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + DauntlessEscort)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val escort = driver.putCreatureOnBattlefield(me, "Dauntless Escort")
        val bears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        val theirBears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val abilityId = DauntlessEscort.activatedAbilities.first().id
        driver.submit(ActivateAbility(me, escort, abilityId)).outcome shouldBe Outcome.Done
        driver.bothPass()

        driver.getGraveyard(me) shouldContain escort
        driver.state.projectedState.hasKeyword(bears, Keyword.INDESTRUCTIBLE) shouldBe true
        driver.state.projectedState.hasKeyword(theirBears, Keyword.INDESTRUCTIBLE) shouldBe false

        // Lethal damage doesn't destroy the indestructible Bears.
        val bolt = driver.putCardInHand(me, "Lightning Bolt")
        driver.giveMana(me, Color.RED, 1)
        driver.castSpell(me, bolt, listOf(bears)).outcome shouldBe Outcome.Done
        driver.bothPass()
        driver.findPermanent(me, "Grizzly Bears") shouldNotBe null
    }
})
