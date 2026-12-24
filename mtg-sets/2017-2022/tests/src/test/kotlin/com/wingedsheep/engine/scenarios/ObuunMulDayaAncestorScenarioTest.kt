package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ObuunMulDayaAncestorScenarioTest : ScenarioTestBase() {

    init {
        test("landfall increases Obuun's power before the land's base stats are set for combat") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Obuun, Mul Daya Ancestor")
                .withCardOnBattlefield(2, "Walking Corpse")
                .withCardInHand(1, "Forest")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val forest = game.findCardsInHand(1, "Forest").single()
            val obuun = game.findPermanent("Obuun, Mul Daya Ancestor")!!
            game.execute(PlayLand(game.player1Id, forest)).error shouldBe null
            game.selectTargets(listOf(obuun)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(obuun) shouldBe 4

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.selectTargets(listOf(forest)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasType(forest, "LAND") shouldBe true
            game.state.projectedState.hasSubtype(forest, "Elemental") shouldBe true
            game.state.projectedState.hasKeyword(forest, Keyword.TRAMPLE) shouldBe true
            game.state.projectedState.hasKeyword(forest, Keyword.HASTE) shouldBe true

            game.castSpell(1, "Giant Growth", obuun).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.state.projectedState.getPower(obuun) shouldBe 7
            game.state.projectedState.getPower(forest) shouldBe 4
            game.state.projectedState.getToughness(forest) shouldBe 4
        }
    }
}
