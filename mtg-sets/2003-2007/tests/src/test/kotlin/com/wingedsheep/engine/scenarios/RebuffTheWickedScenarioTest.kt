package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Rebuff the Wicked (PLC #12) — {W} Instant.
 * "Counter target spell that targets a permanent you control."
 *
 * Pinned to its rulings: one of several targets being yours is enough; once that permanent leaves
 * the battlefield the spell is no longer a legal target; a permanent that merely became an illegal
 * target for the spell still counts. Jagged Lightning (3 damage to each of two target creatures) is
 * aimed at player 1's Grizzly Bears and player 2's own Hill Giant, so the Giant dies exactly when
 * the spell isn't countered.
 */
class RebuffTheWickedScenarioTest : ScenarioTestBase() {

    /** Player 2 has cast Jagged Lightning at the Bears and the Giant; player 1 has priority. */
    private fun jaggedLightningOnStack(): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Rebuff the Wicked")
            .withCardInHand(1, "Unsummon")
            .withCardInHand(1, "Ranger's Guile")
            .withLandsOnBattlefield(1, "Plains", 1)
            .withLandsOnBattlefield(1, "Island", 1)
            .withLandsOnBattlefield(1, "Forest", 1)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Hill Giant")
            .withCardInHand(2, "Jagged Lightning")
            .withLandsOnBattlefield(2, "Mountain", 5)
            .withActivePlayer(2)
            .withPriorityPlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val lightning = game.state.getHand(game.player2Id)
            .first { game.state.getEntity(it)?.get<CardComponent>()?.name == "Jagged Lightning" }
        game.execute(
            CastSpell(
                game.player2Id,
                lightning,
                listOf(
                    ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!),
                    ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!),
                ),
            )
        ).error shouldBe null
        game.passPriority().error shouldBe null
        return game
    }

    /** Player 1 casts [spell] on the Bears and it resolves; player 2 then passes priority back. */
    private fun TestGame.resolveOnBears(spell: String) {
        castSpell(1, spell, findPermanent("Grizzly Bears")!!).error shouldBe null
        passPriority().error shouldBe null
        passPriority().error shouldBe null
        withClue("only Jagged Lightning is left on the stack") { state.stack.size shouldBe 1 }
        passPriority().error shouldBe null
        state.priorityPlayerId shouldBe player1Id
    }

    init {
        test("counters a spell when only one of its targets is a permanent you control") {
            val game = jaggedLightningOnStack()
            game.castSpellTargetingStackSpell(1, "Rebuff the Wicked", "Jagged Lightning").error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Jagged Lightning") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
        }

        test("can't target the spell once your targeted permanent has left the battlefield") {
            val game = jaggedLightningOnStack()
            game.resolveOnBears("Unsummon")

            game.castSpellTargetingStackSpell(1, "Rebuff the Wicked", "Jagged Lightning").error shouldNotBe null
            game.isInHand(1, "Rebuff the Wicked") shouldBe true
        }

        test("doesn't counter the spell if your targeted permanent leaves in response") {
            val game = jaggedLightningOnStack()
            game.castSpellTargetingStackSpell(1, "Rebuff the Wicked", "Jagged Lightning").error shouldBe null
            game.castSpell(1, "Unsummon", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Rebuff the Wicked") shouldBe true
            withClue("Jagged Lightning resolved and killed its other target") {
                game.isInGraveyard(2, "Hill Giant") shouldBe true
            }
        }

        test("counters the spell even if your permanent became an illegal target for it") {
            val game = jaggedLightningOnStack()
            game.resolveOnBears("Ranger's Guile")

            game.castSpellTargetingStackSpell(1, "Rebuff the Wicked", "Jagged Lightning").error shouldBe null
            game.resolveStack()

            withClue("Jagged Lightning was countered, so the Giant took no damage") {
                game.isInGraveyard(2, "Jagged Lightning") shouldBe true
                game.isOnBattlefield("Hill Giant") shouldBe true
            }
        }
    }
}
