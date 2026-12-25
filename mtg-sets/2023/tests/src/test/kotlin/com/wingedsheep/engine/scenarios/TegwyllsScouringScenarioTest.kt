package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class TegwyllsScouringScenarioTest : ScenarioTestBase() {

    init {
        test("tapping three flyers unlocks instant timing for the sweeper") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Tegwyll's Scouring")
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardOnBattlefield(1, "Cloud Sprite")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(1, "Serra Angel")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            val spell = game.findCardsInHand(1, "Tegwyll's Scouring").single()
            (game.execute(CastSpell(game.player1Id, spell)).error != null) shouldBe true
            val fliers = listOf("Cloud Sprite", "Ornithopter", "Serra Angel").map { game.findPermanent(it)!! }
            game.execute(CastSpell(
                game.player1Id, spell, declaredCostSlot = ChoiceSlot.KICKED,
                additionalCostPayment = AdditionalCostPayment(tappedPermanents = fliers)
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.state.getBattlefield().count { game.state.projectedState.hasSubtype(it, "Faerie") } shouldBe 3
        }
    }
}
