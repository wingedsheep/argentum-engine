package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Spectral Force (TSP #217) — "Whenever this creature attacks, if defending player controls no black
 * permanents, it doesn't untap during your next untap step."
 */
class SpectralForceScenarioTest : ScenarioTestBase() {

    init {
        fun board() = scenario().withPlayers("Player1", "Player2")
            .withCardsInLibraries()

        fun TestGame.forceIsTapped() =
            state.getEntity(findPermanent("Spectral Force")!!)!!.has<TappedComponent>()

        fun TestGame.attackWithForce() {
            passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            declareAttackers(mapOf("Spectral Force" to 2)).error shouldBe null
        }

        // From anywhere in a turn, to the upkeep of the following one.
        fun TestGame.toNextUpkeep() {
            passUntilPhase(Phase.ENDING, Step.END)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        }

        test("stays tapped through its controller's next untap step only") {
            val game = board()
                .withCardOnBattlefield(1, "Spectral Force")
                // Your own black permanent is irrelevant.
                .withCardOnBattlefield(1, "Drudge Skeletons")
                .withCardOnBattlefield(2, "Swamp")
                .build()

            game.attackWithForce()
            game.state.stack.size shouldBe 1

            game.toNextUpkeep()
            game.toNextUpkeep()
            game.state.activePlayerId shouldBe game.player1Id
            game.forceIsTapped() shouldBe true

            game.toNextUpkeep()
            game.toNextUpkeep()
            game.state.activePlayerId shouldBe game.player1Id
            game.forceIsTapped() shouldBe false
        }

        for (token in listOf(false, true)) {
            test("doesn't trigger when the defending player controls a black permanent (token = $token)") {
                val game = board()
                    .withCardOnBattlefield(1, "Spectral Force")
                    .withCardOnBattlefield(2, "Drudge Skeletons", isToken = token)
                    .build()

                game.attackWithForce()
                game.state.stack.isEmpty() shouldBe true

                game.toNextUpkeep()
                game.toNextUpkeep()
                game.forceIsTapped() shouldBe false
            }
        }

        test("a permanent turned black in response makes the ability do nothing") {
            val game = board()
                .withCardOnBattlefield(1, "Spectral Force")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Swamp", 1)
                .withCardInHand(2, "Deathlace")
                .build()

            game.attackWithForce()
            game.state.stack.size shouldBe 1
            game.passPriority().error shouldBe null
            game.castSpell(2, "Deathlace", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.toNextUpkeep()
            game.toNextUpkeep()
            game.forceIsTapped() shouldBe false
        }

        test("if it was stolen for the attack, it untaps in its previous controller's untap step") {
            val game = board()
                .withCardOnBattlefield(2, "Spectral Force")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInHand(1, "Word of Seizing")
                .build()

            game.castSpell(1, "Word of Seizing", game.findPermanent("Spectral Force")!!).error shouldBe null
            game.resolveStack()
            game.attackWithForce()
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.forceIsTapped() shouldBe true

            game.toNextUpkeep()
            game.state.activePlayerId shouldBe game.player2Id
            game.state.projectedState.getController(game.findPermanent("Spectral Force")!!) shouldBe game.player2Id
            game.forceIsTapped() shouldBe false
        }

        for (blackDefender in listOf(false, true)) {
            test("multiplayer: only the attacked player's permanents count (black defender = $blackDefender)") {
                val driver = GameTestDriver()
                driver.registerCards(TestCards.all)
                val (attacker, defender, bystander) = driver.initMultiplayer(List(3) { Deck.of("Forest" to 40) })
                driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
                driver.activePlayer shouldBe attacker
                val force = driver.putCreatureOnBattlefield(attacker, "Spectral Force")
                driver.removeSummoningSickness(force)
                driver.putCreatureOnBattlefield(if (blackDefender) defender else bystander, "Drudge Skeletons")

                driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
                driver.declareAttackers(attacker, listOf(force), defender).error shouldBe null
                driver.passPriorityUntil(Step.UPKEEP, bystander)
                driver.passPriorityUntil(Step.UPKEEP, attacker)

                withClue("held only if the attacked player had nothing black") {
                    driver.isTapped(force) shouldBe !blackDefender
                }
            }
        }
    }

    private fun ScenarioBuilder.withCardsInLibraries() = apply {
        repeat(4) {
            withCardInLibrary(1, "Forest")
            withCardInLibrary(2, "Forest")
        }
    }
}
