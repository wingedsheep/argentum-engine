package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.PlayLand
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
 * Lavaball Trap (ZEN #135) — "If an opponent had two or more lands enter the battlefield under their
 * control this turn, you may pay {3}{R}{R} rather than pay this spell's mana cost. Destroy two target
 * lands. Lavaball Trap deals 4 damage to each creature."
 *
 * An opponent's second land of the turn (Exploration supplies the extra drop) springs the {3}{R}{R}
 * cost; one land, or two lands entering under the caster's own control, doesn't.
 */
class LavaballTrapScenarioTest : ScenarioTestBase() {

    private fun TestGame.playLand(playerNumber: Int, name: String) {
        val playerId = if (playerNumber == 1) player1Id else player2Id
        val land = findCardsInHand(playerNumber, name).first()
        withClue("playing $name is legal") { execute(PlayLand(playerId, land)).error shouldBe null }
    }

    private fun TestGame.castTrap(targets: List<EntityId>, alternative: Boolean): ExecutionResult {
        val trap = state.getHand(player1Id).first { state.getEntity(it)?.get<CardComponent>()?.name == "Lavaball Trap" }
        return execute(
            CastSpell(
                playerId = player1Id,
                cardId = trap,
                targets = targets.map { ChosenTarget.Permanent(it) },
                useAlternativeCost = alternative,
                alternativeCostType = if (alternative) AlternativeCostType.SELF_ALTERNATIVE else null,
            )
        )
    }

    private fun board(activePlayer: Int, mountains: Int = 5) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(activePlayer, "Exploration")
        .withCardInHand(activePlayer, "Forest")
        .withCardInHand(activePlayer, "Forest")
        .withCardInHand(1, "Lavaball Trap")
        .withLandsOnBattlefield(1, "Mountain", mountains)
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withCardOnBattlefield(2, "Craw Wurm")
        .withActivePlayer(activePlayer)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("an opponent's two lands this turn spring the {3}{R}{R} cost; it destroys two lands and burns every creature") {
            val game = board(activePlayer = 2).build()

            game.playLand(2, "Forest")
            game.playLand(2, "Forest")
            game.passPriority()

            val forests = game.findPermanents("Forest")
            forests.size shouldBe 2
            game.castTrap(forests, alternative = true).error shouldBe null
            game.resolveStack()

            withClue("both targeted lands are destroyed") { game.findPermanents("Forest").size shouldBe 0 }
            withClue("4 damage kills creatures on both sides") {
                game.findPermanent("Hill Giant") shouldBe null
                game.findPermanent("Grizzly Bears") shouldBe null
            }
            withClue("a 6/4 dies to 4 damage too") { game.findPermanent("Craw Wurm") shouldBe null }
        }

        test("one opponent land isn't enough, but the full {6}{R}{R} still works") {
            val game = board(activePlayer = 2, mountains = 8).build()

            game.playLand(2, "Forest")
            game.passPriority()

            val forest = game.findPermanents("Forest").single()
            val mountain = game.findPermanents("Mountain").first()
            withClue("a single land doesn't spring the trap") {
                game.castTrap(listOf(forest, mountain), alternative = true).error shouldNotBe null
            }
            game.castTrap(listOf(forest, mountain), alternative = false).error shouldBe null
            game.resolveStack()

            game.findPermanents("Forest").size shouldBe 0
            game.findPermanent("Grizzly Bears") shouldBe null
        }

        test("lands entering under your own control don't count") {
            val game = board(activePlayer = 1).build()

            game.playLand(1, "Forest")
            game.playLand(1, "Forest")

            game.castTrap(game.findPermanents("Forest"), alternative = true).error shouldNotBe null
        }
    }
}
