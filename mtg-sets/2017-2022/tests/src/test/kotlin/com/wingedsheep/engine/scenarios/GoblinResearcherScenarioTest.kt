package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.combat.AttackersDeclaredThisCombatComponent
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Goblin Researcher (J22) — {3}{R} 3/3 Goblin Wizard.
 *
 * "When this creature enters, exile the top card of your library. During any turn you attacked
 * with this creature, you may play that card."
 *
 * The permission is gated on the Researcher having attacked this turn, re-checked on every query:
 * closed before it attacks, open once it has (even after it has died in combat, per the ruling),
 * closed again on a later turn it doesn't attack, and never opened by another creature attacking,
 * by this card attacking after it came back as a new object, or by an opponent attacking with it.
 */
class GoblinResearcherScenarioTest : ScenarioTestBase() {

    private fun setup(
        withBears: Boolean = false,
        extraHand: List<String> = emptyList(),
        opponentHand: List<String> = emptyList(),
        plains: Int = 0,
    ): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Goblin Researcher")
            .withLandsOnBattlefield(1, "Mountain", 5)
            .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
        extraHand.forEach { builder.withCardInHand(1, it) }
        opponentHand.forEach { builder.withCardInHand(2, it) }
        if (plains > 0) builder.withLandsOnBattlefield(1, "Plains", plains)
        if (opponentHand.isNotEmpty()) builder.withLandsOnBattlefield(2, "Mountain", 3)
        if (withBears) builder.withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
        repeat(4) { builder.withCardInLibrary(1, "Lightning Bolt") }
        repeat(4) { builder.withCardInLibrary(2, "Mountain") }
        return builder
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
    }

    /** Casts the Researcher, resolves it and its enters trigger, and returns the exiled card. */
    private fun castResearcher(game: TestGame): EntityId {
        game.castSpell(1, "Goblin Researcher").error shouldBe null
        game.resolveStack()
        val exiled = game.state.getExile(game.player1Id).single()
        withClue("the enters trigger exiled the top card of the library") {
            game.state.getEntity(exiled)?.get<CardComponent>()?.name shouldBe "Lightning Bolt"
        }
        return exiled
    }

    init {
        context("Goblin Researcher") {
            test("the exiled card is playable only during a turn the Researcher attacked") {
                val game = setup()
                val exiled = castResearcher(game)

                withClue("it hasn't attacked this turn, so the card can't be played") {
                    canCast(game, exiled) shouldBe false
                }

                advanceTo(game, game.player1Id, Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                withClue("next turn, before attacking, the card still can't be played") {
                    canCast(game, exiled) shouldBe false
                }

                advanceTo(game, game.player1Id, Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Goblin Researcher" to 2)).error shouldBe null
                withClue("once the Researcher has attacked, the card can be played") {
                    canCast(game, exiled) shouldBe true
                }
            }

            test("the card stays playable that turn after the Researcher dies in combat, but not the next") {
                val game = setup()
                val exiled = castResearcher(game)

                advanceTo(game, game.player1Id, Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Goblin Researcher" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Hill Giant" to listOf("Goblin Researcher"))).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

                withClue("the Researcher traded with Hill Giant") {
                    game.isOnBattlefield("Goblin Researcher") shouldBe false
                }
                withClue("it attacked this turn, so the card is still playable after it left") {
                    canCast(game, exiled) shouldBe true
                }

                advanceTo(game, game.player1Id, Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                withClue("a later turn it didn't attack closes the window; the card stays exiled") {
                    canCast(game, exiled) shouldBe false
                    game.state.getExile(game.player1Id).contains(exiled) shouldBe true
                }
            }

            test("attacking with a different creature doesn't open the window") {
                val game = setup(withBears = true)
                val exiled = castResearcher(game)

                advanceTo(game, game.player1Id, Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                withClue("only the Researcher attacking counts") {
                    canCast(game, exiled) shouldBe false
                }
            }

            test("a Researcher that left and came back opens only the card it exiled itself") {
                val game = setup(extraHand = listOf("Cloudshift"), plains = 1)
                val first = castResearcher(game)
                game.castSpell(1, "Cloudshift", game.findPermanent("Goblin Researcher")!!).error shouldBe null
                game.resolveStack()
                val second = game.state.getExile(game.player1Id).single { it != first }

                advanceTo(game, game.player1Id, Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Goblin Researcher" to 2)).error shouldBe null
                withClue("the Researcher that attacked is a new object (CR 400.7)") {
                    canCast(game, first) shouldBe false
                    canCast(game, second) shouldBe true
                }
            }

            test("a Researcher blinked after attacking keeps its own card open, not its new self's") {
                val game = setup(extraHand = listOf("Cloudshift"), plains = 1)
                val first = castResearcher(game)

                advanceTo(game, game.player1Id, Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Goblin Researcher" to 2)).error shouldBe null
                game.castSpell(1, "Cloudshift", game.findPermanent("Goblin Researcher")!!).error shouldBe null
                game.resolveStack()
                val second = game.state.getExile(game.player1Id).single { it != first }

                withClue("you attacked with the old one this turn, and not with the new one") {
                    canCast(game, first) shouldBe true
                    canCast(game, second) shouldBe false
                }
            }

            test("an opponent attacking with a stolen Researcher doesn't open the window") {
                val game = setup(opponentHand = listOf("Act of Treason"))
                val exiled = castResearcher(game)

                advanceTo(game, game.player2Id, Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                game.castSpell(2, "Act of Treason", game.findPermanent("Goblin Researcher")!!).error shouldBe null
                game.resolveStack()
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Goblin Researcher" to 1)).error shouldBe null
                game.passPriority()

                withClue("you didn't attack with it") {
                    game.state.priorityPlayerId shouldBe game.player1Id
                    canCast(game, exiled) shouldBe false
                }
            }
        }
    }

    private fun canCast(game: TestGame, cardId: EntityId): Boolean =
        game.getLegalActions(1).any { (it.action as? CastSpell)?.cardId == cardId }

    /**
     * Advance to the next [phase]/[step] of [activePlayer]'s turn, always leaving the current step
     * first. The opponent's attack declaration is submitted empty, since passUntilPhase stops at it.
     */
    private fun advanceTo(game: TestGame, activePlayer: EntityId, phase: Phase, step: Step) {
        // A declare attackers step whose declaration is already made — the engine makes the empty
        // one itself when nothing can attack — is not one the test can attack in.
        fun alreadyDeclared() = step == Step.DECLARE_ATTACKERS &&
            game.state.getEntity(game.state.activePlayerId!!)?.has<AttackersDeclaredThisCombatComponent>() == true
        var guard = 0
        do {
            check(guard++ < 30) { "Could not reach $phase/$step for $activePlayer" }
            if (game.state.phase == phase && game.state.step == step) {
                if (step == Step.DECLARE_ATTACKERS && !alreadyDeclared()) game.declareAttackers(emptyMap())
                game.passPriority()
            }
            game.passUntilPhase(phase, step)
        } while (game.state.activePlayerId != activePlayer || alreadyDeclared())
    }
}
