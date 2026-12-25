package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.player.CantGainLifeComponent
import com.wingedsheep.engine.state.components.player.CantLoseLifeComponent
import com.wingedsheep.engine.state.components.player.PlayerProtectionComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TeferisReproachScenarioTest : ScenarioTestBase() {

    init {
        test("the opponent phases out nonlands and is protected until their turn") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Teferi's Reproach")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Forest")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpellTargetingPlayer(1, "Teferi's Reproach", 2).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.getEntity(giant)!!.has<PhasedOutComponent>() shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Forest") shouldBe true
            val opponent = game.state.getEntity(game.player2Id)!!
            opponent.has<PlayerProtectionComponent>() shouldBe true
            opponent.has<CantGainLifeComponent>() shouldBe true
            opponent.has<CantLoseLifeComponent>() shouldBe true
            game.isInExile(1, "Teferi's Reproach") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.getEntity(giant)!!.has<PhasedOutComponent>() shouldBe false
            game.state.getEntity(game.player2Id)!!.has<PlayerProtectionComponent>() shouldBe false
        }
    }
}
