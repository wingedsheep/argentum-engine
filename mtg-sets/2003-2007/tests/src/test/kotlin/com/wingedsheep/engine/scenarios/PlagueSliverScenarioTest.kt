package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Plague Sliver (TSP #124).
 *
 * "All Slivers have "At the beginning of your upkeep, this permanent deals 1 damage to you.""
 *
 * Under test: each Sliver triggers on its own controller's upkeep and is itself the damage source,
 * two Plague Slivers are cumulative, and a Sliver that died in response still deals its damage.
 */
class PlagueSliverScenarioTest : ScenarioTestBase() {

    /** Player 2's main phase, so the next upkeep is Player 1's. */
    private fun board(): ScenarioBuilder {
        var builder = scenario()
            .withPlayers("Player1", "Player2")
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(3) { builder = builder.withCardInLibrary(1, "Plains").withCardInLibrary(2, "Plains") }
        return builder
    }

    /** Advance to the next turn's upkeep, leaving its triggers on the stack. */
    private fun TestGame.toNextUpkeep() {
        passUntilPhase(Phase.ENDING, Step.END)
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
    }

    /** Resolve the whole stack; (source, recipient, amount) of each damage event it produced. */
    private fun TestGame.resolveDamage(): List<Triple<EntityId?, EntityId, Int>> =
        resolveStack().flatMap { it.events }
            .filterIsInstance<DamageDealtEvent>()
            .map { Triple(it.sourceId, it.targetId, it.amount) }

    init {
        test("each Sliver damages its own controller on that player's upkeep, and is the source") {
            val game = board()
                .withCardOnBattlefield(1, "Metallic Sliver")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Plague Sliver")
                .withCardOnBattlefield(2, "Might Sliver")
                .build()
            val metallic = game.findPermanent("Metallic Sliver")!!
            val plague = game.findPermanent("Plague Sliver")!!
            val might = game.findPermanent("Might Sliver")!!

            game.toNextUpkeep()
            withClue("Player 1's upkeep: only their Sliver triggers, not Hill Giant or Player 2's Slivers") {
                game.state.activePlayerId shouldBe game.player1Id
                game.resolveDamage() shouldContainExactlyInAnyOrder listOf(Triple(metallic, game.player1Id, 1))
                game.getLifeTotal(1) shouldBe 19
                game.getLifeTotal(2) shouldBe 20
            }

            game.toNextUpkeep()
            withClue("Player 2's upkeep: Plague Sliver and Might Sliver each deal their own damage") {
                game.state.activePlayerId shouldBe game.player2Id
                game.resolveDamage() shouldContainExactlyInAnyOrder listOf(
                    Triple(plague, game.player2Id, 1),
                    Triple(might, game.player2Id, 1)
                )
                game.getLifeTotal(1) shouldBe 19
                game.getLifeTotal(2) shouldBe 18
            }
        }

        test("two Plague Slivers give every Sliver two instances of the trigger") {
            val game = board()
                .withCardOnBattlefield(1, "Plague Sliver")
                .withCardOnBattlefield(1, "Plague Sliver")
                .build()
            val (first, second) = game.findPermanents("Plague Sliver")

            game.toNextUpkeep()
            game.resolveDamage() shouldContainExactlyInAnyOrder listOf(
                Triple(first, game.player1Id, 1),
                Triple(first, game.player1Id, 1),
                Triple(second, game.player1Id, 1),
                Triple(second, game.player1Id, 1)
            )
            game.getLifeTotal(1) shouldBe 16
        }

        test("a Sliver that dies with its trigger on the stack still deals the damage") {
            val game = board()
                .withCardOnBattlefield(1, "Metallic Sliver")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardOnBattlefield(2, "Plague Sliver")
                .build()
            val metallic = game.findPermanent("Metallic Sliver")!!
            val shock = game.findCardsInHand(1, "Shock").single()

            game.toNextUpkeep()
            game.castSpell(1, "Shock", metallic).error shouldBe null
            withClue("Shock hits the Sliver, then the Sliver's trigger still hits Player 1") {
                game.resolveDamage() shouldContainExactlyInAnyOrder listOf(
                    Triple(shock, metallic, 2),
                    Triple(metallic, game.player1Id, 1)
                )
            }
            game.isInGraveyard(1, "Metallic Sliver") shouldBe true
            game.getLifeTotal(1) shouldBe 19
        }
    }
}
