package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class TheNobleSerpentScenarioTest : ScenarioTestBase() {
    init {
        val serpent = "The Noble Serpent"

        test("the second player mills from the command zone on their first upkeep only") {
            val game = scenario().withPlayers()
                .withCardInCommandZone(2, serpent)
                .withCardInLibrary(1, "Island")
                .apply { repeat(10) { withCardInLibrary(2, "Forest") } }
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.graveyardSize(2) shouldBe 4

            repeat(2) {
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.stack.size shouldBe 0
            }
            game.state.activePlayerId shouldBe game.player2Id
            game.graveyardSize(2) shouldBe 4
        }

        test("leaving the command zone in response stops the mill") {
            val game = scenario().withPlayers()
                .withCardInCommandZone(2, serpent)
                .apply { repeat(4) { withCardInLibrary(2, "Forest") } }
                .build()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.stack.size shouldBe 1
            val source = game.state.getZone(game.player2Id, Zone.COMMAND).single()
            game.state = zones.moveToZone(game.state, source, Zone.HAND).state
            game.resolveStack()
            game.librarySize(2) shouldBe 4
            game.graveyardSize(2) shouldBe 0
        }

        test("the battlefield ability returns only a sea monster creature from your own graveyard") {
            val monsters = listOf(
                "Kraken Hatchling", "Segovian Leviathan", "Giant Octopus", "Sea Serpent", "Narwhal",
                "Universal Automaton" // Changeling
            )
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, serpent)
                .withCardInLibrary(2, "Island")
                .apply { monsters.forEach { withCardInGraveyard(2, it) } }
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Nameless Inversion") // Changeling, but not a creature
                .withCardInGraveyard(1, "Narwhal")
                .build()

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.state.stack.size shouldBe 0
            game.hasPendingDecision() shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.stack.size shouldBe 0
            game.passUntilPhase(Phase.ENDING, Step.END)
            val choice = game.state.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
            choice.legalTargets.getValue(0).toSet() shouldBe
                monsters.map { game.findCardsInGraveyard(2, it).single() }.toSet()
            game.selectTargets(game.findCardsInGraveyard(2, "Narwhal")).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Narwhal") shouldBe true
            game.isInGraveyard(1, "Narwhal") shouldBe true
            game.isInGraveyard(2, "Narwhal") shouldBe false
        }
    }
}
