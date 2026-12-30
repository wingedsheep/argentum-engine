package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * An optional attack-trigger pump is bought when it is what makes the declared attack lethal.
 *
 * Off a 2-player playtest (2026-12-30, game 02, turn 11): Contract Hero, "you may sacrifice an
 * artifact or discard a card. If you do, this creature gets +2/+0", attacked beside three others into
 * one untapped blocker at 9 life. After General Thunderbolt Ross's battalion the attack is 3 + 3 + 4 + 2;
 * with the pump the Hero is a 5/3 and the best block still lets 9 through. The AI kept its card and
 * the opponent lived at 1.
 */
class PumpForLethalTest : ScenarioTestBase() {

    private val team = listOf(
        "Chase Stein, Runaway", "Contract Hero", "The Howling Commandos", "General Thunderbolt Ross",
    )

    /** The board of the log, attacked up to the Hero's question. */
    private fun attack(
        life: Int,
        blockerTapped: Boolean = false,
        heroAttacks: String? = null,
        team: List<String> = this.team,
    ): TestGame {
        val builder = scenario().withPlayers()
            .withCardInHand(1, "Concentrated Fire")
            .withCardInHand(1, "Wiccan, Young Avenger")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withCardOnBattlefield(2, "Library Larcenist", tapped = blockerTapped)
            .withLifeTotal(2, life)
        team.forEach { builder.withCardOnBattlefield(1, it) }
        heroAttacks?.let { builder.withCardOnBattlefield(2, it) }
        repeat(5) { builder.withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains") }
        val game = builder.build()
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        if (heroAttacks == null) {
            game.declareAttackers(team.associateWith { 2 }).error shouldBe null
        } else {
            game.declareAttackersWithPermanentTargets(
                (team - "Contract Hero").associateWith { 2 }, mapOf("Contract Hero" to heroAttacks),
            ).error shouldBe null
        }
        var guard = 0
        while (game.state.pendingDecision == null && guard++ < 20) {
            game.execute(PassPriority(game.state.priorityPlayerId!!))
        }
        game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        return game
    }

    private fun TestGame.buysThePump(): Boolean {
        val decision = state.pendingDecision!!
        val ai = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE)
        return (ai.respondToDecision(state, decision) as YesNoResponse).choice
    }

    init {
        test("the pump that makes the attack lethal through the best block is bought") {
            attack(life = 9).buysThePump() shouldBe true
        }

        test("control: with nothing to block, the pump that is the last of the damage was always bought") {
            for (life in listOf(13, 14)) withClue("life $life") {
                attack(life, blockerTapped = true).buysThePump() shouldBe true
            }
        }

        test("control: one life more and the best block survives the pump, so the card is kept") {
            attack(life = 10).buysThePump() shouldBe false
        }

        test("control: an attack that is lethal without the pump keeps the card") {
            attack(life = 8).buysThePump() shouldBe false
            attack(life = 12, blockerTapped = true).buysThePump() shouldBe false
        }

        test("control: a pump on the creature attacking a planeswalker is no damage to the player") {
            attack(life = 9, heroAttacks = "Jace Beleren").buysThePump() shouldBe false
        }

        test("control: an infect attacker's power is no part of lethal damage") {
            // 5 + 4 + 2 with infect + 2 reads as 13, 8 of it past the best block; only 6 of that is life.
            val infectious = team - "Chase Stein, Runaway" + "Glistener Elf"
            attack(life = 8, team = infectious).buysThePump() shouldBe false
        }
    }
}
