package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Ravenous Trap (ZEN #109) — "If an opponent had three or more cards put into their graveyard from
 * anywhere this turn, you may pay {0} rather than pay this spell's mana cost. Exile target player's
 * graveyard."
 *
 * The caster has no Swamps, so only the {0} alternative cost can pay for it. An opponent milling
 * three or more (Tome Scour) springs it; two (Thought Scour) doesn't, and neither does the caster
 * milling themselves.
 */
class RavenousTrapScenarioTest : ScenarioTestBase() {

    private fun TestGame.castTrap(targetPlayerNumber: Int): ExecutionResult {
        val trap = state.getHand(player1Id).first { state.getEntity(it)?.get<CardComponent>()?.name == "Ravenous Trap" }
        val target = if (targetPlayerNumber == 1) player1Id else player2Id
        return execute(
            CastSpell(
                playerId = player1Id,
                cardId = trap,
                targets = listOf(ChosenTarget.Player(target)),
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
            )
        )
    }

    private fun board(millSpell: String): TestGame {
        val builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Ravenous Trap")
            .withCardInHand(1, millSpell)
            .withLandsOnBattlefield(1, "Island", 1)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(6) {
            builder.withCardInLibrary(1, "Grizzly Bears")
            builder.withCardInLibrary(2, "Grizzly Bears")
        }
        return builder.build()
    }

    init {
        test("an opponent milling three or more springs the {0} cost, and it exiles their graveyard") {
            val game = board("Tome Scour")

            game.castSpellTargetingPlayer(1, "Tome Scour", 2).error shouldBe null
            game.resolveStack()
            game.graveyardSize(2) shouldBe 5

            game.castTrap(targetPlayerNumber = 2).error shouldBe null
            game.resolveStack()

            withClue("the opponent's graveyard is exiled") {
                game.graveyardSize(2) shouldBe 0
                game.state.getExile(game.player2Id).size shouldBe 5
            }
        }

        test("only two cards put into an opponent's graveyard doesn't spring the trap") {
            val game = board("Thought Scour")

            game.castSpellTargetingPlayer(1, "Thought Scour", 2).error shouldBe null
            game.resolveStack()
            game.graveyardSize(2) shouldBe 2

            game.castTrap(targetPlayerNumber = 2).error shouldNotBe null
        }

        test("cards put into your own graveyard don't count") {
            val game = board("Tome Scour")

            game.castSpellTargetingPlayer(1, "Tome Scour", 1).error shouldBe null
            game.resolveStack()
            withClue("five milled cards plus Tome Scour itself") { game.graveyardSize(1) shouldBe 6 }

            game.castTrap(targetPlayerNumber = 1).error shouldNotBe null
        }
    }
}
