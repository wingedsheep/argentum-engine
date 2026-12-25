package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class EspersToMagiciteScenarioTest : ScenarioTestBase() {
    init {
        test("Exile opposing graveyards and copy one of the exiled creatures only as an artifact") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Espers to Magicite")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInGraveyard(1, "Ornithopter")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Forest")
                .withCardInExile(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findCardsInGraveyard(2, "Grizzly Bears").single()
            game.castSpell(1, "Espers to Magicite").error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Forest") shouldBe true
            game.isInGraveyard(1, "Ornithopter") shouldBe true
            val decision = game.getPendingDecision() as ChooseTargetsDecision
            decision.legalTargets.getValue(0) shouldBe listOf(bear)
            game.selectTargets(listOf(bear)).error shouldBe null
            game.resolveStack()
            val copy = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasType(copy, "ARTIFACT") shouldBe true
            game.state.projectedState.isCreature(copy) shouldBe false
        }
    }
}
