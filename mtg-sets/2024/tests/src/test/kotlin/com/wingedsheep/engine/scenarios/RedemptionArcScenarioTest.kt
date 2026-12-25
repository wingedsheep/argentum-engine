package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RedemptionArcScenarioTest : ScenarioTestBase() {

    init {
        test("the Aura grants indestructible then exiles its enchanted creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Redemption Arc")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Plains", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Redemption Arc", giant).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(giant, Keyword.INDESTRUCTIBLE) shouldBe true
            val source = game.findPermanent("Redemption Arc")!!
            val ability = cardRegistry.getCard("Redemption Arc")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInExile(2, "Hill Giant") shouldBe true
        }
    }
}
