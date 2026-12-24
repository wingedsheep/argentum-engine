package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CrewVehicle
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class ImposterMechScenarioTest : ScenarioTestBase() {

    init {
        test("the copied creature loses creature types and can be crewed for three") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Imposter Mech")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(1, "Centaur Courser")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Shivan Dragon")
                .build()
            val dragon = game.findPermanent("Shivan Dragon")!!
            game.castSpell(1, "Imposter Mech").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision() as SelectCardsDecision
            decision.options shouldBe listOf(dragon)
            game.selectCards(listOf(dragon)).error shouldBe null
            game.resolveStack()

            val mech = game.findPermanents("Shivan Dragon").single { it != dragon }
            val copied = game.state.projectedState
            copied.isCreature(mech) shouldBe false
            copied.hasType(mech, "ARTIFACT") shouldBe true
            copied.hasSubtype(mech, "Vehicle") shouldBe true
            copied.hasSubtype(mech, "Dragon") shouldBe false
            val bears = game.findPermanent("Grizzly Bears")!!
            val courser = game.findPermanent("Centaur Courser")!!
            val tooSmall = game.execute(CrewVehicle(game.player1Id, mech, listOf(bears)))
            (tooSmall.error != null) shouldBe true
            game.execute(CrewVehicle(game.player1Id, mech, listOf(courser))).error shouldBe null
            game.resolveStack()
            val crewed = game.state.projectedState
            crewed.isCreature(mech) shouldBe true
            crewed.hasSubtype(mech, "Dragon") shouldBe false
            crewed.hasKeyword(mech, Keyword.FLYING) shouldBe true
            crewed.getPower(mech) shouldBe 5
        }

        test("declining the copy keeps the printed Vehicle") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Imposter Mech")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.castSpell(1, "Imposter Mech").error shouldBe null
            game.resolveStack()
            game.skipSelection().error shouldBe null
            game.resolveStack()
            val mech = game.findPermanent("Imposter Mech")!!
            game.state.projectedState.isCreature(mech) shouldBe false
            game.state.projectedState.hasSubtype(mech, "Vehicle") shouldBe true
        }
    }
}
