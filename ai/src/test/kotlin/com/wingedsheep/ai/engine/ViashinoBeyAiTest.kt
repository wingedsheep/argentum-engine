package com.wingedsheep.ai.engine

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** "If this creature attacks, all creatures you control attack if able" depends on the plan, so it is never a mandatory attacker. */
class ViashinoBeyAiTest : FunSpec({
    test("a plan with the Bey takes everyone along, and one without it is left alone") {
        val driver = GameTestDriver().apply {
            registerCards(TestCards.all)
            initMirrorMatch(Deck.of("Mountain" to 40))
        }
        val me = driver.player1
        val foe = driver.player2
        val bey = driver.putCreatureOnBattlefield(me, "Viashino Bey")
        val bear = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        listOf(bey, bear).forEach(driver::removeSummoningSickness)
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)

        fun joined(plan: Map<EntityId, EntityId>) =
            AttackRequirementRepair.withJoiningAttackers(driver.state, driver.cardRegistry, me, plan, listOf(bey, bear)) { _, defender ->
                defender == foe
            }
        joined(mapOf(bear to foe)) shouldBe mapOf(bear to foe)
        joined(emptyMap()) shouldBe emptyMap()

        // The engine rejects the Bey alone and accepts the completed plan.
        driver.declareAttackers(me, mapOf(bey to foe)).error shouldNotBe null
        val plan = joined(mapOf(bey to foe))
        plan shouldBe mapOf(bey to foe, bear to foe)
        driver.declareAttackers(me, plan).error shouldBe null
    }
})
