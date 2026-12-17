package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Ixidron — As this creature enters, turn all other nontoken creatures face down. Ixidron's power
 * and toughness are each equal to the number of face-down creatures on the battlefield.
 */
class IxidronScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("First", "Second")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .withCardInHand(1, "Ixidron")
            .withLandsOnBattlefield(1, "Island", 5)

        fun TestGame.faceDown(id: EntityId) = state.getEntity(id)!!.has<FaceDownComponent>()
        fun TestGame.size(id: EntityId) =
            state.projectedState.getPower(id) to state.projectedState.getToughness(id)

        test("turns every other nontoken creature face down, both sides, and counts them") {
            val game = board()
                .withCardOnBattlefield(1, "Gravel Slinger")
                .withCardOnBattlefield(1, "Hill Giant", isToken = true)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val slinger = game.findPermanent("Gravel Slinger")!!
            val token = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Ixidron").error shouldBe null
            game.resolveStack()

            val ixidron = game.findPermanent("Ixidron")!!
            game.faceDown(slinger) shouldBe true
            game.faceDown(bears) shouldBe true
            game.faceDown(token) shouldBe false
            game.faceDown(ixidron) shouldBe false
            game.size(bears) shouldBe (2 to 2)
            game.size(ixidron) shouldBe (2 to 2)
        }

        test("a creature with morph turned down by Ixidron turns back up for its morph cost; others can't") {
            val game = board()
                .withCardOnBattlefield(1, "Gravel Slinger")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 4)
                .build()
            val slinger = game.findPermanent("Gravel Slinger")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Ixidron").error shouldBe null
            game.resolveStack()
            val ixidron = game.findPermanent("Ixidron")!!
            game.size(ixidron) shouldBe (2 to 2)

            game.execute(TurnFaceUp(game.player1Id, bears)).error shouldNotBe null
            game.execute(TurnFaceUp(game.player1Id, slinger)).error shouldBe null
            game.faceDown(slinger) shouldBe false
            game.size(slinger) shouldBe (1 to 3)
            game.size(ixidron) shouldBe (1 to 1)
        }

        test("the turn-down happens as it enters, so a 'whenever another creature enters' ability never sees it") {
            val game = board()
                .withCardOnBattlefield(1, "Soul Warden")
                .build()
            game.castSpell(1, "Ixidron").error shouldBe null
            game.resolveStack()

            game.faceDown(game.findPermanent("Soul Warden")!!) shouldBe true
            game.getLifeTotal(1) shouldBe 20
        }

        test("with no other nontoken creature it enters as a 0/0 and dies") {
            val game = board().build()
            game.castSpell(1, "Ixidron").error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Ixidron") shouldBe true
        }
    }
}
