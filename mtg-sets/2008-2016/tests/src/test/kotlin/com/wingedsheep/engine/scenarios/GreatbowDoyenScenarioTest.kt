package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Greatbow Doyen (MOR #125, {4}{G} Creature — Elf Archer 2/4).
 *
 *   Other Archer creatures you control get +1/+1.
 *   Whenever an Archer you control deals damage to a creature, that Archer deals that much damage
 *   to that creature's controller.
 *
 * "That creature's controller" is the player who controlled the creature when it was dealt the
 * damage — the creature usually dies to it, and a stolen one lands in its *owner's* graveyard.
 */
class GreatbowDoyenScenarioTest : ScenarioTestBase() {

    /** [bearsOwner] owns the Grizzly Bears; the opponent always controls it. */
    private fun board(bearsOwner: Int = 2) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Greatbow Doyen")
        .withCardOnBattlefield(1, "Lys Alana Bowmaster")
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardOnBattlefield(bearsOwner, "Grizzly Bears")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()
        .also { game ->
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(bears) { it.with(ControllerComponent(game.player2Id)) }
        }

    private fun ScenarioTestBase.TestGame.powerOf(name: String) =
        state.projectedState.getPower(findPermanent(name)!!)

    /** Player 1 attacks with [attacker]; the opponent blocks it with their Grizzly Bears. */
    private fun ScenarioTestBase.TestGame.attackIntoBears(attacker: String) {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf(attacker to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        declareBlockers(mapOf("Grizzly Bears" to listOf(attacker))).error shouldBe null
        passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
    }

    init {
        test("other Archers get +1/+1; the Doyen itself and non-Archers don't") {
            val game = board()
            game.powerOf("Lys Alana Bowmaster") shouldBe 3
            game.powerOf("Greatbow Doyen") shouldBe 2
            game.powerOf("Hill Giant") shouldBe 3
        }

        test("an Archer kills a blocker: it deals that much damage to the blocker's controller") {
            val game = board()
            game.attackIntoBears("Lys Alana Bowmaster")
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(2) shouldBe 17
            game.getLifeTotal(1) shouldBe 20
        }

        test("the Doyen is an Archer too: its own damage to a creature is sent on to the controller") {
            val game = board()
            game.attackIntoBears("Greatbow Doyen")
            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 20
        }

        test("a stolen creature that dies goes to its owner's graveyard, but its controller takes the damage") {
            // Player 1 owns the Grizzly Bears; the opponent controls it.
            val game = board(bearsOwner = 1)
            game.attackIntoBears("Lys Alana Bowmaster")
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.getLifeTotal(2) shouldBe 17
            game.getLifeTotal(1) shouldBe 20
        }

        test("a non-Archer dealing damage to a creature doesn't trigger it") {
            val game = board()
            game.attackIntoBears("Hill Giant")
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(2) shouldBe 20
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
