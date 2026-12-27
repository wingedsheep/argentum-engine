package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** "If a creature an opponent controls attacks, all creatures that opponent controls attack if able", facing the AI. */
class WarsTollAiTest : FunSpec({
    for ((taxed, walkerInPlay) in listOf(false to false, true to false, true to true)) {
        val board = when {
            walkerInPlay -> ", when the others can only attack a planeswalker for free"
            taxed -> ", when it can pay for only one attacker"
            else -> ""
        }
        test("the AI's attack is one the engine accepts$board") {
            val driver = GameTestDriver().apply {
                registerCards(TestCards.all)
                initMirrorMatch(Deck.of("Mountain" to 40))
            }
            val me = driver.player1
            val foe = driver.player2
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
            driver.putPermanentOnBattlefield(foe, "War's Toll")
            if (taxed) {
                driver.putPermanentOnBattlefield(foe, "Propaganda")
                repeat(2) { driver.putPermanentOnBattlefield(me, "Mountain") }
            }
            val walker = if (walkerInPlay) driver.putPermanentOnBattlefield(foe, "Garruk Wildspeaker").also {
                driver.addComponent(it, CountersComponent().withAdded(CounterType.LOYALTY, 3))
            } else null
            val angel = driver.putCreatureOnBattlefield(me, "Serra Angel")
            val bear = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
            listOf(angel, bear).forEach(driver::removeSummoningSickness)
            // Eats the bear, so attacking for the win with the flier alone would be the better plan.
            driver.putCreatureOnBattlefield(foe, "Craw Wurm")
            driver.setLifeTotal(foe, 4)
            driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
            if (!taxed) {
                val alone = driver.state
                driver.declareAttackers(me, mapOf(angel to foe)).error shouldNotBe null
                driver.replaceState(alone)
            }

            val attack = LegalActionEnumerator.create(driver.cardRegistry).enumerate(driver.state, me)
                .single { it.actionType == "DeclareAttackers" }
            val chosen = AIPlayer.create(driver.cardRegistry, me)
                .chooseFrom(driver.state, listOf(attack)).action as DeclareAttackers
            chosen.attackers shouldBe when {
                // Propaganda taxes attacks on its controller only, so the bear must join at the planeswalker.
                walker != null -> mapOf(angel to foe, bear to walker)
                taxed -> mapOf(angel to foe)
                else -> mapOf(angel to foe, bear to foe)
            }
            driver.submit(chosen).error shouldBe null
        }
    }
})
