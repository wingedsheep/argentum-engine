package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class GlobalRuinScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("Caster", "Opponent")
            .withCardInHand(1, "Global Ruin")
            .withCardOnBattlefield(1, "Plains")
            .withCardOnBattlefield(1, "Island")
            .withCardOnBattlefield(1, "Forest")
            .withCardOnBattlefield(1, "Mountain")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.keep(player: EntityId, type: String, candidates: Set<EntityId>, pick: EntityId) {
            val decision = state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe player
            decision.prompt.contains(type) shouldBe true
            decision.options.toSet() shouldBe candidates
            decision.minSelections shouldBe 1
            decision.maxSelections shouldBe 1
            selectCards(listOf(pick)).error shouldBe null
            resolveStack()
        }

        for (reuse in listOf(false, true)) {
            test(if (reuse) "a dual may cover both types" else "a dual may cover one type alongside a second land") {
                val game = board()
                    .withCardOnBattlefield(1, "Swamp")
                    .withCardOnBattlefield(2, "Hallowed Fountain")
                    .withCardOnBattlefield(2, "Plains")
                    .withCardOnBattlefield(2, "Island")
                    .withCardOnBattlefield(2, "Cloudpost")
                    .build()
                val dual = game.findPermanent("Hallowed Fountain")!!
                fun opponents(name: String) = game.findPermanents(name).single {
                    game.state.projectedState.getController(it) == game.player2Id
                }
                val plains = opponents("Plains")
                val island = opponents("Island")
                game.castSpell(1, "Global Ruin").error shouldBe null
                game.resolveStack()
                // The caster's five picks are forced. Each of the opponent's is a real choice.
                game.keep(game.player2Id, "Plains", setOf(dual, plains), dual)
                game.keep(game.player2Id, "Island", setOf(dual, island), if (reuse) dual else island)
                game.hasPendingDecision() shouldBe false
                game.findPermanent("Hallowed Fountain") shouldBe dual
                game.isInGraveyard(2, "Island") shouldBe reuse
                game.isInGraveyard(2, "Plains") shouldBe true
                game.isInGraveyard(2, "Cloudpost") shouldBe true
                game.state.projectedState.getBattlefieldControlledBy(game.player1Id).size shouldBe 5
            }
        }

        test("everyone chooses before sacrificing the land granting Swamp to every land") {
            val game = board()
                .withCardOnBattlefield(1, "Urborg, Tomb of Yawgmoth")
                .withCardOnBattlefield(2, "Cloudpost")
                .withCardOnBattlefield(2, "Swamp")
                .build()
            val plains = game.findPermanent("Plains")!!
            val post = game.findPermanent("Cloudpost")!!
            val swamp = game.findPermanent("Swamp")!!
            val lands = game.state.projectedState.getBattlefieldControlledBy(game.player1Id).toSet()
            game.castSpell(1, "Global Ruin").error shouldBe null
            game.resolveStack()
            game.keep(game.player1Id, "Swamp", lands, plains)
            game.isInGraveyard(1, "Urborg, Tomb of Yawgmoth") shouldBe false
            game.keep(game.player2Id, "Swamp", setOf(post, swamp), post)
            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(1, "Urborg, Tomb of Yawgmoth") shouldBe true
            game.findPermanent("Cloudpost") shouldBe post
            game.isInGraveyard(2, "Swamp") shouldBe true
        }
    }
}
