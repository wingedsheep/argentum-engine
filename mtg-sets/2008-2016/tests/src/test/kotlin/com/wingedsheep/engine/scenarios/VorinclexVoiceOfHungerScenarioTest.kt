package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Vorinclex, Voice of Hunger (NPH #127):
 * "Whenever you tap a land for mana, add one mana of any type that land produced.
 *  Whenever an opponent taps a land for mana, that land doesn't untap during its controller's next
 *  untap step."
 *
 * Proves the mana line mirrors the produced type (colorless included) without using the stack, and
 * that the opponent line uses the stack and holds the tapped land through exactly one of its
 * controller's untap steps — whichever player's turn the tap happened on.
 */
class VorinclexVoiceOfHungerScenarioTest : ScenarioTestBase() {

    /** Player 1 has Vorinclex, a Forest and a Wastes; player 2 has a Forest. */
    private fun setup(active: Int, priority: Int): TestGame {
        var builder = scenario()
            .withPlayers("Vorinclex", "Opponent")
            .withCardOnBattlefield(1, "Vorinclex, Voice of Hunger")
            .withCardOnBattlefield(1, "Forest")
            .withCardOnBattlefield(1, "Wastes")
            .withCardOnBattlefield(2, "Forest")
            .withActivePlayer(active)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .withPriorityPlayer(priority)
        repeat(10) { builder = builder.withCardInLibrary(1, "Plains").withCardInLibrary(2, "Island") }
        return builder.build()
    }

    private fun TestGame.landOf(playerId: EntityId, name: String): EntityId =
        findPermanents(name).single { state.projectedState.getController(it) == playerId }

    private fun TestGame.tapForMana(playerId: EntityId, landId: EntityId, name: String) {
        val ability = cardRegistry.getCard(name)!!.script.activatedAbilities.single().id
        execute(ActivateAbility(playerId, landId, ability)).error shouldBe null
    }

    private fun TestGame.pool(playerId: EntityId): ManaPoolComponent =
        state.getEntity(playerId)?.get<ManaPoolComponent>() ?: ManaPoolComponent()

    private fun TestGame.isTapped(id: EntityId) = state.getEntity(id)!!.has<TappedComponent>()

    private fun TestGame.nextMain() {
        passUntilPhase(Phase.ENDING, Step.END)
        passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
    }

    init {
        context("Vorinclex, Voice of Hunger") {
            test("tapping your Forest adds an extra green, as a mana ability off the stack") {
                val game = setup(active = 1, priority = 1)
                game.tapForMana(game.player1Id, game.landOf(game.player1Id, "Forest"), "Forest")

                game.state.stack.size shouldBe 0
                game.pool(game.player1Id).green shouldBe 2
            }

            test("tapping Wastes adds an extra colorless — colorless is a type of mana") {
                val game = setup(active = 1, priority = 1)
                game.tapForMana(game.player1Id, game.landOf(game.player1Id, "Wastes"), "Wastes")

                game.pool(game.player1Id).colorless shouldBe 2
                game.pool(game.player1Id).green shouldBe 0
            }

            test("an opponent's land tapped on your turn skips their next untap step only") {
                val game = setup(active = 1, priority = 2)
                val theirForest = game.landOf(game.player2Id, "Forest")

                game.tapForMana(game.player2Id, theirForest, "Forest")
                withClue("the opponent gets no bonus mana") { game.pool(game.player2Id).green shouldBe 1 }
                withClue("the trigger uses the stack") { game.state.stack.size shouldBe 1 }
                game.resolveStack()

                game.nextMain() // the opponent's turn
                game.state.activePlayerId shouldBe game.player2Id
                withClue("it stayed tapped through their untap step") { game.isTapped(theirForest) shouldBe true }

                game.nextMain() // your turn
                game.nextMain() // the opponent's following turn
                game.state.activePlayerId shouldBe game.player2Id
                withClue("only the one untap step is skipped") { game.isTapped(theirForest) shouldBe false }
            }

            test("an opponent's land tapped on their own turn stays tapped through their next turn's untap") {
                val game = setup(active = 2, priority = 2)
                val theirForest = game.landOf(game.player2Id, "Forest")

                game.tapForMana(game.player2Id, theirForest, "Forest")
                game.resolveStack()

                game.nextMain() // your turn
                game.nextMain() // their next turn
                game.state.activePlayerId shouldBe game.player2Id
                game.isTapped(theirForest) shouldBe true

                game.nextMain()
                game.nextMain()
                game.isTapped(theirForest) shouldBe false
            }

            test("your own tapped land untaps normally") {
                val game = setup(active = 1, priority = 1)
                val myForest = game.landOf(game.player1Id, "Forest")
                game.tapForMana(game.player1Id, myForest, "Forest")
                game.state.stack.size shouldBe 0

                game.nextMain() // the opponent's turn
                game.nextMain() // your next turn
                game.state.activePlayerId shouldBe game.player1Id
                game.isTapped(myForest) shouldBe false
            }
        }
    }
}
