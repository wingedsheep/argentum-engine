package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Parasitic Implant (NPH #67) — {3}{B} Enchantment — Aura.
 *
 *   Enchant creature
 *   At the beginning of your upkeep, enchanted creature's controller sacrifices it and you create
 *   a 1/1 colorless Phyrexian Myr artifact creature token.
 */
class ParasiticImplantScenarioTest : ScenarioTestBase() {

    private val token = "Phyrexian Myr Token"

    private fun TestGame.passToNextUpkeep() {
        passUntilPhase(Phase.ENDING, Step.END)
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
    }

    /** Player 1's Implant on Player 2's Grizzly Bears, starting on [activePlayer]'s main phase. */
    private fun implantOnOpposingBears(
        activePlayer: Int = 2,
        hand: List<String> = emptyList(),
        opponentAlsoControls: List<String> = emptyList(),
    ): TestGame {
        val builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardAttachedTo(1, "Parasitic Implant", "Grizzly Bears")
            .withLandsOnBattlefield(1, "Forest", 2)
            .withLandsOnBattlefield(1, "Swamp", 2)
            .withActivePlayer(activePlayer)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        hand.forEach { builder.withCardInHand(1, it) }
        opponentAlsoControls.forEach { builder.withCardOnBattlefield(2, it) }
        repeat(3) {
            builder.withCardInLibrary(1, "Swamp")
            builder.withCardInLibrary(2, "Forest")
        }
        return builder.build()
    }

    private fun TestGame.assertOneMyrForPlayer1() {
        val myr = findPermanents(token).single()
        val projected = state.projectedState
        projected.getController(myr) shouldBe player1Id
        projected.getPower(myr) shouldBe 1
        projected.getToughness(myr) shouldBe 1
        projected.isCreature(myr) shouldBe true
        projected.hasType(myr, "ARTIFACT") shouldBe true
        projected.getColors(myr) shouldBe emptySet<String>()
    }

    init {
        test("only on your upkeep: the opponent sacrifices the creature, the Implant goes too, you get the Myr") {
            val game = implantOnOpposingBears(activePlayer = 1)

            game.passToNextUpkeep()
            game.state.activePlayerId shouldBe game.player2Id
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.findPermanents(token).size shouldBe 0

            game.passToNextUpkeep()
            game.state.activePlayerId shouldBe game.player1Id
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Parasitic Implant") shouldBe true
            game.assertOneMyrForPlayer1()
        }

        test("if the controller can't be made to sacrifice it, you still create the Myr") {
            val game = implantOnOpposingBears(opponentAlsoControls = listOf("Sigarda, Host of Herons"))
            game.passToNextUpkeep()
            game.state.activePlayerId shouldBe game.player1Id
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Parasitic Implant") shouldBe true
            game.assertOneMyrForPlayer1()
        }

        test("with the Implant destroyed in response, the creature it last enchanted is still sacrificed") {
            val game = implantOnOpposingBears(hand = listOf("Naturalize"))
            game.passToNextUpkeep()
            game.castSpell(1, "Naturalize", game.findPermanent("Parasitic Implant")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Parasitic Implant") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.assertOneMyrForPlayer1()
        }

        test("with the creature destroyed in response, you still create the Myr") {
            val game = implantOnOpposingBears(hand = listOf("Murder"))
            game.passToNextUpkeep()
            game.castSpell(1, "Murder", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.assertOneMyrForPlayer1()
        }

        test("a creature blinked in response is a new object and isn't sacrificed; you still create the Myr") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Parasitic Implant", "Grizzly Bears")
                .withLandsOnBattlefield(2, "Plains", 1)
                .withCardInHand(2, "Cloudshift")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Forest")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passToNextUpkeep()
            game.passPriority()
            game.castSpell(2, "Cloudshift", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Parasitic Implant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.assertOneMyrForPlayer1()
        }
    }
}
