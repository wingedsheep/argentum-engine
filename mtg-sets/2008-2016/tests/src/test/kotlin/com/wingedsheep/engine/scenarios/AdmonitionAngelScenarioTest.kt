package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.AdmonitionAngel
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Admonition Angel (Worldwake #1) — landfall exiles a nonland permanent; when the Angel leaves,
 * every card exiled with it returns. Per the 2010-03-01 ruling, if the Angel leaves before a
 * landfall trigger resolves, that trigger still exiles its target — forever.
 */
class AdmonitionAngelScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + AdmonitionAngel)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        return Triple(driver, me, driver.getOpponent(me))
    }

    /** Answer the landfall trigger's prompts — yes, targeting [target] — that are pending now. */
    fun GameTestDriver.answer(me: EntityId, angel: EntityId, target: EntityId) {
        var guard = 0
        while (pendingDecision != null && guard++ < 5) {
            when (val d = pendingDecision) {
                is ChooseTargetsDecision -> {
                    d.legalTargets[0].orEmpty() shouldNotContain angel
                    submitTargetSelection(me, listOf(target))
                }
                is YesNoDecision -> submitYesNo(me, true)
                else -> error("unexpected decision $d")
            }
        }
    }

    fun GameTestDriver.landfallExile(me: EntityId, angel: EntityId, target: EntityId) {
        val land = putCardInHand(me, "Plains")
        playLand(me, land)
        answer(me, angel, target)
    }

    /** Pass until the stack is empty, answering any prompt on the way. */
    fun GameTestDriver.settle(me: EntityId, angel: EntityId, target: EntityId) {
        var guard = 0
        while ((state.stack.isNotEmpty() || pendingDecision != null) && guard++ < 30) {
            if (pendingDecision != null) answer(me, angel, target) else bothPass()
        }
    }

    fun GameTestDriver.boltAngelAndResolve(me: EntityId, angel: EntityId) {
        val bolt = putCardInHand(me, "Lightning Bolt")
        giveMana(me, Color.RED, 1)
        // Bolt alone doesn't kill a 6/6: three of them do.
        repeat(2) {
            val extra = putCardInHand(me, "Lightning Bolt")
            giveMana(me, Color.RED, 1)
            castSpell(me, extra, targets = listOf(angel)).outcome shouldBe Outcome.Done
        }
        castSpell(me, bolt, targets = listOf(angel)).outcome shouldBe Outcome.Done
    }

    test("landfall exiles a permanent and it returns when the Angel leaves") {
        val (driver, me, opponent) = setup()
        val angel = driver.putCreatureOnBattlefield(me, "Admonition Angel")
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        driver.landfallExile(me, angel, bears)
        driver.settle(me, angel, bears)
        driver.findPermanent(opponent, "Grizzly Bears") shouldBe null
        driver.getExile(opponent) shouldContain bears

        driver.boltAngelAndResolve(me, angel)
        driver.settle(me, angel, bears)

        driver.findPermanent(me, "Admonition Angel") shouldBe null
        driver.findPermanent(opponent, "Grizzly Bears").shouldNotBeNull()
    }

    test("if the Angel leaves before the landfall trigger resolves, the target is exiled forever") {
        val (driver, me, opponent) = setup()
        val angel = driver.putCreatureOnBattlefield(me, "Admonition Angel")
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        driver.landfallExile(me, angel, bears)
        // Landfall trigger is on the stack; kill the Angel in response.
        driver.state.stack.isNotEmpty() shouldBe true
        driver.boltAngelAndResolve(me, angel)
        driver.settle(me, angel, bears)

        driver.findPermanent(me, "Admonition Angel") shouldBe null
        driver.findPermanent(opponent, "Grizzly Bears") shouldBe null
        driver.getExile(opponent) shouldContain bears
    }
})
