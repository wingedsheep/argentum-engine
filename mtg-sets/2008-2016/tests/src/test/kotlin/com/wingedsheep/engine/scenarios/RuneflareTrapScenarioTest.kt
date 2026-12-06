package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Runeflare Trap (ZEN #146) — "If an opponent drew three or more cards this turn, you may pay {R}
 * rather than pay this spell's mana cost. Runeflare Trap deals damage to target player equal to the
 * number of cards in that player's hand."
 *
 * An opponent's three draws (Concentrate) spring the {R} cost; two draws (Divination), or three draws
 * by the caster themself, don't. Damage reads the targeted player's hand size on resolution.
 */
class RuneflareTrapScenarioTest : ScenarioTestBase() {

    private fun TestGame.castTrap(target: EntityId, alternative: Boolean): ExecutionResult {
        val trap = state.getHand(player1Id).first { state.getEntity(it)?.get<CardComponent>()?.name == "Runeflare Trap" }
        return execute(
            CastSpell(
                playerId = player1Id,
                cardId = trap,
                targets = listOf(ChosenTarget.Player(target)),
                useAlternativeCost = alternative,
                alternativeCostType = if (alternative) AlternativeCostType.SELF_ALTERNATIVE else null,
            )
        )
    }

    private fun ScenarioBuilder.withLibraries(): ScenarioBuilder {
        repeat(5) {
            withCardInLibrary(1, "Island")
            withCardInLibrary(2, "Island")
        }
        return this
    }

    init {
        test("an opponent drawing three cards springs the {R} cost; it deals damage equal to their hand size") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Runeflare Trap")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(2, "Concentrate")
                .withCardInHand(2, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Island", 4)
                .withLibraries()
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(2, "Concentrate").error shouldBe null
            game.resolveStack()
            game.passPriority()

            withClue("Grizzly Bears plus three drawn cards") { game.handSize(2) shouldBe 4 }
            game.castTrap(game.player2Id, alternative = true).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 16
        }

        test("two draws aren't enough, but the full {4}{R}{R} still works") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Runeflare Trap")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardInHand(2, "Divination")
                .withLandsOnBattlefield(2, "Island", 3)
                .withLibraries()
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(2, "Divination").error shouldBe null
            game.resolveStack()
            game.passPriority()

            withClue("two draws don't spring the trap") {
                game.castTrap(game.player2Id, alternative = true).error shouldNotBe null
            }
            game.castTrap(game.player2Id, alternative = false).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
        }

        test("your own three draws don't count") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Runeflare Trap")
                .withCardInHand(1, "Concentrate")
                .withLandsOnBattlefield(1, "Island", 4)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(2, "Grizzly Bears")
                .withLibraries()
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Concentrate").error shouldBe null
            game.resolveStack()

            game.castTrap(game.player2Id, alternative = true).error shouldNotBe null
        }
    }
}
