package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Memory Sluice (SHM #170) — {U/B} Sorcery.
 * "Target player mills four cards.
 *  Conspire (As you cast this spell, you may tap two untapped creatures you control that share a
 *  color with it. When you do, copy it and you may choose a new target for the copy.)"
 */
class MemorySluiceScenarioTest : ScenarioTestBase() {

    init {
        fun game(): TestGame {
            var builder = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Memory Sluice")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(1, "Coral Merfolk")
                .withCardOnBattlefield(1, "Merfolk of the Pearl Trident")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            repeat(10) { builder = builder.withCardInLibrary(2, "Grizzly Bears") }
            return builder.build()
        }

        test("target player mills four cards") {
            val game = game()
            game.castSpellTargetingPlayer(1, "Memory Sluice", 2).error shouldBe null
            game.resolveStack()

            game.librarySize(2) shouldBe 6
            game.graveyardSize(2) shouldBe 4
            game.isInGraveyard(1, "Memory Sluice") shouldBe true
        }

        test("conspired, the copy mills four more") {
            val game = game()
            val sluice = game.findCardsInHand(1, "Memory Sluice").single()
            game.execute(
                CastSpell(
                    playerId = game.player1Id,
                    cardId = sluice,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                    conspiredCreatures = listOf(
                        game.findPermanent("Coral Merfolk")!!,
                        game.findPermanent("Merfolk of the Pearl Trident")!!,
                    ),
                )
            ).error shouldBe null

            var guard = 0
            while (game.state.stack.isNotEmpty() && guard++ < 20) {
                if (game.getPendingDecision() is ChooseTargetsDecision) {
                    game.selectTargets(listOf(game.player2Id)).error shouldBe null
                } else if (game.getPendingDecision() == null) {
                    game.passPriority()
                } else {
                    break
                }
            }

            game.librarySize(2) shouldBe 2
            game.graveyardSize(2) shouldBe 8
        }
    }
}
