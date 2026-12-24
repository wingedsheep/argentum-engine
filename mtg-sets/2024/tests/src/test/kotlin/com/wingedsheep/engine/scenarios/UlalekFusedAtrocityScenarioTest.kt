package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UlalekFusedAtrocityScenarioTest : ScenarioTestBase() {

    init {
        test("a colorless hybrid pip accepts colorless or its own color but no others") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ulalek, Fused Atrocity")
                .withLandsOnBattlefield(1, "Wastes", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cost = cardRegistry.getCard("Ulalek, Fused Atrocity")!!.manaCost
            cost.cmc shouldBe 5
            ManaPool(colorless = 5).canPay(cost) shouldBe true
            ManaPool(white = 1, blue = 1, black = 1, red = 1, green = 1).canPay(cost) shouldBe true
            ManaPool(white = 2, blue = 1, black = 1, red = 1).canPay(cost) shouldBe false
            game.castSpell(1, "Ulalek, Fused Atrocity").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Ulalek, Fused Atrocity") shouldBe true
        }
    }
}
