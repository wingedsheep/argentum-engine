package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Sword of War and Peace (NPH #161) — "Whenever equipped creature deals combat damage to a player,
 * this Equipment deals damage to that player equal to the number of cards in their hand and you
 * gain 1 life for each card in your hand."
 *
 * Pins the two hand counts to the right players: the damage reads the *damaged* player's hand
 * (Player.TriggeringPlayer through an ATTACHED trigger), the life gain reads the Sword
 * controller's hand.
 */
class SwordOfWarAndPeaceScenarioTest : ScenarioTestBase() {
    init {
        test("damage equals the damaged player's hand, life gain equals your hand") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardAttachedTo(1, "Sword of War and Peace", "Grizzly Bears")
                .withCardInHand(1, "Forest")
                .withCardInHand(1, "Forest")
                .withCardInHand(2, "Mountain")
                .withCardInHand(2, "Mountain")
                .withCardInHand(2, "Mountain")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            withClue("4 combat damage from the 4/4 plus 3 from the Sword (three cards in the defender's hand)") {
                game.getLifeTotal(2) shouldBe 13
            }
            withClue("1 life per card in the attacker's own hand (two)") {
                game.getLifeTotal(1) shouldBe 22
            }
        }
    }
}
