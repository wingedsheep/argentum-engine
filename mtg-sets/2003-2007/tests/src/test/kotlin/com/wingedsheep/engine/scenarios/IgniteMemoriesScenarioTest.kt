package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Ignite Memories (TSP #164, {4}{R} Sorcery).
 *
 *   Target player reveals a card at random from their hand. Ignite Memories deals damage to that
 *   player equal to that card's mana value.
 *   Storm
 */
class IgniteMemoriesScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Ignite Memories")
        .withLandsOnBattlefield(1, "Mountain", 6)
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun reveals(results: List<ExecutionResult>) =
        results.flatMap { it.events }.filterIsInstance<CardsRevealedEvent>()

    init {
        test("damages the target player by the revealed card's mana value and leaves it in hand") {
            val game = board().withCardInHand(2, "Hill Giant").build() // mana value 4
            val casterLife = game.getLifeTotal(1)
            val opponentLife = game.getLifeTotal(2)

            game.castSpellTargetingPlayer(1, "Ignite Memories", 2).error shouldBe null
            val revealed = reveals(game.resolveStack())

            revealed.map { it.cardNames } shouldBe listOf(listOf("Hill Giant"))
            game.getLifeTotal(2) shouldBe opponentLife - 4
            game.getLifeTotal(1) shouldBe casterLife
            withClue("the revealed card stays in hand") { game.handSize(2) shouldBe 1 }
        }

        test("an empty hand reveals nothing and deals no damage") {
            val game = board().build()
            val opponentLife = game.getLifeTotal(2)

            game.castSpellTargetingPlayer(1, "Ignite Memories", 2).error shouldBe null
            val revealed = reveals(game.resolveStack())

            revealed shouldBe emptyList()
            game.state.stack.isEmpty() shouldBe true
            game.getLifeTotal(2) shouldBe opponentLife
        }

        test("a revealed land deals no damage") {
            val game = board().withCardInHand(2, "Forest").build()
            val opponentLife = game.getLifeTotal(2)

            game.castSpellTargetingPlayer(1, "Ignite Memories", 2).error shouldBe null
            val revealed = reveals(game.resolveStack())

            revealed.map { it.cardNames } shouldBe listOf(listOf("Forest"))
            game.getLifeTotal(2) shouldBe opponentLife
        }

        test("the storm copy and the original each make their own random reveal") {
            val manaValues = mapOf("Grizzly Bears" to 2, "Hill Giant" to 4)
            val game = board()
                .withCardInHand(1, "Shock")
                .withCardInHand(2, "Grizzly Bears")
                .withCardInHand(2, "Hill Giant")
                .build()

            game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
            game.resolveStack()
            val opponentLife = game.getLifeTotal(2)

            game.castSpellTargetingPlayer(1, "Ignite Memories", 2).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            val revealed = reveals(game.resolveStack())

            withClue("one single-card reveal per spell") { revealed.map { it.cardIds.size } shouldBe listOf(1, 1) }
            withClue("damage follows the cards actually revealed") {
                game.getLifeTotal(2) shouldBe opponentLife - revealed.sumOf { manaValues.getValue(it.cardNames.single()) }
            }
            game.handSize(2) shouldBe 2
        }

        test("a retargeted storm copy reveals from the new target's hand and damages that player") {
            val game = board()
                .withCardInHand(1, "Shock")
                .withCardInHand(1, "Grizzly Bears") // mana value 2
                .withCardInHand(2, "Hill Giant") // mana value 4
                .build()

            game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
            game.resolveStack()
            val casterLife = game.getLifeTotal(1)
            val opponentLife = game.getLifeTotal(2)

            game.castSpellTargetingPlayer(1, "Ignite Memories", 2).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(game.player1Id)).error shouldBe null
            val revealed = reveals(game.resolveStack())

            withClue("the copy resolves first") {
                revealed.map { it.cardNames.single() } shouldBe listOf("Grizzly Bears", "Hill Giant")
            }
            withClue("only the opponent's card needs an owner other than the caster") {
                revealed.map { it.cardOwnerIds } shouldBe listOf(emptyList(), listOf(game.player2Id))
            }
            game.getLifeTotal(1) shouldBe casterLife - 2
            game.getLifeTotal(2) shouldBe opponentLife - 4
        }
    }
}
