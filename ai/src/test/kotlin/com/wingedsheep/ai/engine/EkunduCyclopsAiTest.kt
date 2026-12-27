package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/** "If a creature you control attacks, this creature also attacks if able" never arrives as a mandatory attacker. */
class EkunduCyclopsAiTest : FunSpec({
    test("an attack worth making takes the Cyclops along instead of being rejected") {
        val driver = GameTestDriver().apply {
            registerCards(TestCards.all)
            initMirrorMatch(Deck.of("Mountain" to 40))
        }
        val p1 = driver.player1
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val angel = driver.putCreatureOnBattlefield(p1, "Serra Angel")
        val cyclops = driver.putCreatureOnBattlefield(p1, "Ekundu Cyclops")
        driver.removeSummoningSickness(angel)
        driver.removeSummoningSickness(cyclops)
        // Eats the Cyclops, so attacking with the flier alone would be the better plan.
        driver.putCreatureOnBattlefield(driver.player2, "Craw Wurm")
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)

        val attack = LegalActionEnumerator.create(driver.cardRegistry).enumerate(driver.state, p1)
            .single { it.actionType == "DeclareAttackers" }
        val chosen = AIPlayer.create(driver.cardRegistry, p1)
            .chooseFrom(driver.state, listOf(attack)).action as DeclareAttackers
        if (angel in chosen.attackers) chosen.attackers.keys shouldContain cyclops
        driver.submit(chosen).error shouldBe null
    }

    test("a plan with another attacker is completed, and staying home is left alone") {
        val driver = GameTestDriver().apply {
            registerCards(TestCards.all)
            initMirrorMatch(Deck.of("Mountain" to 40))
        }
        val angel = driver.putCreatureOnBattlefield(driver.player1, "Serra Angel")
        val cyclops = driver.putCreatureOnBattlefield(driver.player1, "Ekundu Cyclops")
        fun joined(plan: Map<com.wingedsheep.sdk.model.EntityId, com.wingedsheep.sdk.model.EntityId>) =
            AttackRequirementRepair.withJoiningAttackers(driver.state, driver.cardRegistry, driver.player1, plan, listOf(angel, cyclops)) { _, defender ->
                defender == driver.player2
            }
        joined(mapOf(angel to driver.player2)) shouldBe mapOf(angel to driver.player2, cyclops to driver.player2)
        joined(emptyMap()) shouldBe emptyMap()
    }
})
