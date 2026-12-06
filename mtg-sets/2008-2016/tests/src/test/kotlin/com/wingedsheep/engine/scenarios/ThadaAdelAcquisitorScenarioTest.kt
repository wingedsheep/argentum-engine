package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Thada Adel, Acquisitor (WWK #40) — "Whenever Thada Adel deals combat damage to a player, search
 * that player's library for an artifact card and exile it. Then that player shuffles. Until end of
 * turn, you may play that card."
 *
 * Proves the search runs over the *damaged* player's library, offers only artifact cards, exiles the
 * found card under its owner, and lets Thada's controller cast it later in the same turn.
 */
class ThadaAdelAcquisitorScenarioTest : ScenarioTestBase() {

    private fun buildGame() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Thada Adel, Acquisitor")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Ornithopter")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.connect() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Thada Adel, Acquisitor" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        declareNoBlockers()
        passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        var guard = 0
        while (state.pendingDecision !is SelectCardsDecision && guard++ < 20) resolveStack()
    }

    init {
        context("Thada Adel, Acquisitor") {
            test("exiles an artifact from the damaged player's library and lets you cast it this turn") {
                val game = buildGame()
                val ornithopter = game.findCardsInLibrary(2, "Ornithopter").single()
                val forest = game.findCardsInLibrary(2, "Forest").single()
                game.connect()
                game.getLifeTotal(2) shouldBe 18

                val search = game.getPendingDecision()
                search.shouldBeInstanceOf<SelectCardsDecision>()
                search.playerId shouldBe game.player1Id
                withClue("only artifact cards can be found") {
                    search.options shouldContain ornithopter
                    search.options shouldNotContain forest
                }
                search.minSelections shouldBe 0
                game.selectCards(listOf(ornithopter)).error shouldBe null
                game.resolveStack()

                game.state.getExile(game.player2Id).contains(ornithopter) shouldBe true
                game.state.getLibrary(game.player2Id).contains(forest) shouldBe true

                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                val offered = game.getLegalActions(1).firstOrNull { (it.action as? CastSpell)?.cardId == ornithopter }
                offered shouldNotBe null
                game.execute(CastSpell(game.player1Id, ornithopter)).error shouldBe null
                game.resolveStack()
                game.isOnBattlefield("Ornithopter") shouldBe true
            }

            test("finding nothing still leaves the library intact") {
                val game = buildGame()
                game.connect()
                val search = game.getPendingDecision()
                search.shouldBeInstanceOf<SelectCardsDecision>()
                game.selectCards(emptyList()).error shouldBe null
                game.resolveStack()

                game.state.getExile(game.player2Id).isEmpty() shouldBe true
                game.state.getLibrary(game.player2Id).size shouldBe 2
            }
        }
    }
}
