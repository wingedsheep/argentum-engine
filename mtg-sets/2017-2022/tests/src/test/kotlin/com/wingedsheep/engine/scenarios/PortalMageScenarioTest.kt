package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.matchers.shouldBe

class PortalMageScenarioTest : ScenarioTestBase() {
    init {
        test("entering before attackers are declared does not offer a redirection") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Portal Mage")
                .withLandsOnBattlefield(1, "Island", 3)
                .build()
            game.castSpell(1, "Portal Mage").error shouldBe null
            game.resolveStack()
            game.state.pendingDecision shouldBe null
            game.state.stack.size shouldBe 0
        }

        test("during the declare attackers step it turns an attacker on another player") {
            val driver = GameTestDriver()
            driver.registerCards(TestCards.all + listOf("Portal Mage").map { cardRegistry.getCard(it)!! })
            val (me, second, third) = driver.initMultiplayer(decks = List(3) { Deck.of("Island" to 40) })
            driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
            val bears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
            driver.removeSummoningSickness(bears)
            driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
            driver.declareAttackers(me, listOf(bears), second).error shouldBe null
            driver.passPriority(me).error shouldBe null

            val mage = driver.putCardInHand(second, "Portal Mage")
            driver.giveMana(second, Color.BLUE, 3)
            driver.castSpell(second, mage).error shouldBe null
            repeat(12) {
                when (val decision = driver.pendingDecision) {
                    is YesNoDecision -> driver.submitYesNo(second, true)
                    is ChooseTargetsDecision -> {
                        val legal = decision.legalTargets.getValue(0)
                        driver.submitTargetSelection(second, listOf(if (bears in legal) bears else third))
                    }
                    else -> if (driver.state.stack.isNotEmpty()) driver.passPriority(driver.state.priorityPlayerId!!)
                }
            }
            driver.state.getEntity(bears)!!.get<AttackingComponent>()!!.defenderId shouldBe third
        }
    }
}
