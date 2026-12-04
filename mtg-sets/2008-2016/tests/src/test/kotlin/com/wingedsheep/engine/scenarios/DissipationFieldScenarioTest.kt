package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DissipationFieldScenarioTest : ScenarioTestBase() {
    init {
        fun base() = scenario().withPlayers("P1", "P2")
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun ScenarioTestBase.TestGame.ping(card: String, targetPlayer: Int) =
            execute(ActivateAbility(
                player1Id, findPermanent(card)!!,
                cardRegistry.getCard(card)!!.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Player(if (targetPlayer == 1) player1Id else player2Id))
            ))

        test("a permanent you control that deals damage to you returns to its owner's hand") {
            val game = base().withCardOnBattlefield(1, "Dissipation Field")
                .withCardOnBattlefield(1, "Prodigal Sorcerer").build()
            game.ping("Prodigal Sorcerer", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.findPermanent("Prodigal Sorcerer") shouldBe null
            game.isInHand(1, "Prodigal Sorcerer") shouldBe true
        }

        test("damage to another player does not trigger") {
            val game = base().withCardOnBattlefield(1, "Dissipation Field")
                .withCardOnBattlefield(1, "Prodigal Sorcerer").build()
            game.ping("Prodigal Sorcerer", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
            (game.findPermanent("Prodigal Sorcerer") != null) shouldBe true
        }

        test("spell damage does not trigger") {
            val game = base().withCardOnBattlefield(1, "Dissipation Field")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1).build()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 17
            game.isInGraveyard(1, "Lightning Bolt") shouldBe true
            game.isInHand(1, "Lightning Bolt") shouldBe false
        }

        test("a permanent that already left the battlefield stays where it is") {
            val game = base().withCardOnBattlefield(1, "Dissipation Field")
                .withCardOnBattlefield(1, "Mogg Fanatic").build()
            game.ping("Mogg Fanatic", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 19
            game.isInGraveyard(1, "Mogg Fanatic") shouldBe true
            game.isInHand(1, "Mogg Fanatic") shouldBe false
        }
    }
}
