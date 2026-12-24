package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.combat.MustAttackDefendersThisTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.c14.cards.RavingDead
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class RavingDeadScenarioTest : FunSpec({
    test("the random opponent is the only legal defender for this combat and loses half their remaining life") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + RavingDead)
        val players = driver.initMultiplayer(List(3) { Deck.of("Plains" to 40) }, startingLife = 21)
        val attacker = players.first()
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val zombie = driver.putCreatureOnBattlefield(attacker, "Raving Dead")
        driver.removeSummoningSickness(zombie)
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.pendingDecision shouldBe null
        val mark = driver.state.getEntity(zombie)!!.get<MustAttackDefendersThisTurnComponent>()!!
        val chosen = mark.thisCombat.playerIds.single()
        val other = players.single { it != chosen && it != attacker }
        driver.declareAttackers(attacker, mapOf(zombie to other)).error shouldNotBe null
        driver.declareAttackers(attacker, mapOf(zombie to chosen)).error shouldBe null
        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getLifeTotal(chosen) shouldBe 10
        driver.getLifeTotal(other) shouldBe 21
        driver.state.getEntity(zombie)!!.has<MustAttackDefendersThisTurnComponent>() shouldBe false
    }
})
