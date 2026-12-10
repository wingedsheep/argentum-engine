package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.shm.cards.Valleymaker
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Valleymaker (SHM #221) — "{T}, Sacrifice a Forest: Choose a player. That player adds {G}{G}{G}."
 *
 * A mana ability (ruling): the player is chosen, not targeted, as the ability resolves off the
 * stack, and the three green mana land in the chosen player's pool — the activator's or an
 * opponent's.
 */
class ValleymakerScenarioTest : ScenarioTestBase() {

    private fun board(): TestGame = scenario()
        .withPlayers("Activator", "Opponent")
        .withCardOnBattlefield(1, "Valleymaker")
        .withLandsOnBattlefield(1, "Forest", 1)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Plains")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.activateForest(): EntityId {
        val forest = findPermanent("Forest")!!
        execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = findPermanent("Valleymaker")!!,
                abilityId = Valleymaker.activatedAbilities.first { it.isManaAbility }.id,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(forest))
            )
        ).error shouldBe null
        return forest
    }

    private fun TestGame.choosePlayer(player: EntityId) {
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
        withClue("the activator chooses the player") { decision.playerId shouldBe player1Id }
        withClue("any player may be chosen") {
            decision.legalTargets[0]!!.shouldContainExactlyInAnyOrder(player1Id, player2Id)
        }
        submitDecision(TargetsResponse(decision.id, mapOf(0 to listOf(player)))).error shouldBe null
    }

    private fun TestGame.pool(player: EntityId): ManaPoolComponent =
        state.getEntity(player)?.get<ManaPoolComponent>() ?: ManaPoolComponent()

    init {
        test("the chosen opponent adds {G}{G}{G}; the Forest is sacrificed and nothing uses the stack") {
            val game = board()
            val forest = game.activateForest()
            game.choosePlayer(game.player2Id)

            withClue("the opponent gets exactly {G}{G}{G}") {
                game.pool(game.player2Id).green shouldBe 3
                game.pool(game.player2Id).total shouldBe 3
            }
            withClue("the activator gets nothing") { game.pool(game.player1Id).total shouldBe 0 }
            withClue("the Forest was sacrificed") { game.state.getBattlefield().contains(forest) shouldBe false }
            withClue("a mana ability never uses the stack") { game.state.stack.size shouldBe 0 }
            game.getPendingDecision() shouldBe null
        }

        test("choosing yourself adds {G}{G}{G} to your own pool") {
            val game = board()
            game.activateForest()
            game.choosePlayer(game.player1Id)

            game.pool(game.player1Id).green shouldBe 3
            game.pool(game.player2Id).total shouldBe 0
            game.getPendingDecision() shouldBe null
        }
    }
}
