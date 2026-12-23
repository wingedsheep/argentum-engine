package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class FireCovenantScenarioTest : ScenarioTestBase() {
    init {
        test("life is paid on announcement and distributed damage resolves later") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Fire Covenant")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Fire Covenant").single(),
                targets = listOf(ChosenTarget.Permanent(bears), ChosenTarget.Permanent(giant)),
                additionalCostPayment = AdditionalCostPayment(payXLifeAmount = 5),
                damageDistribution = mapOf(bears to 2, giant to 3)
            )).error shouldBe null
            game.getLifeTotal(1) shouldBe 15
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}
