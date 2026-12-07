package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.m10.cards.MirrorOfFate
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mirror of Fate (M10 #215) — {5} Artifact.
 * "{T}, Sacrifice this artifact: Choose up to seven face-up exiled cards you own. Exile all the cards
 *  from your library, then put the chosen cards on top of your library."
 */
class MirrorOfFateScenarioTest : ScenarioTestBase() {
    init {
        test("chosen face-up exiled cards go on top in the chosen order; the library is exiled") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Mirror of Fate")
                .withCardInExile(1, "Grizzly Bears")
                .withCardInExile(1, "Hill Giant")
                .withCardInExile(1, "Savannah Lions")
                .withCardInExile(2, "Lightning Bolt")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            fun exiledCard(playerId: EntityId, name: String): EntityId =
                game.state.getExile(playerId).single {
                    game.state.getEntity(it)?.get<CardComponent>()?.name == name
                }

            val bears = exiledCard(game.player1Id, "Grizzly Bears")
            val giant = exiledCard(game.player1Id, "Hill Giant")
            val lions = exiledCard(game.player1Id, "Savannah Lions")
            val bolt = exiledCard(game.player2Id, "Lightning Bolt")
            // Savannah Lions was exiled face down (as by foretell or hideaway).
            game.state = game.state.updateEntity(lions) { it.with(FaceDownComponent) }
            val island = game.findCardsInLibrary(1, "Island").single()
            val mountain = game.findCardsInLibrary(1, "Mountain").single()

            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Mirror of Fate")!!,
                    abilityId = MirrorOfFate.activatedAbilities.single().id,
                )
            )
            withClue("${result.error}") { result.error shouldBe null }
            game.resolveStack()

            val select = game.getPendingDecision()
            select.shouldBeInstanceOf<SelectCardsDecision>()
            withClue("only face-up exiled cards the controller owns are choosable") {
                select.options shouldContainExactlyInAnyOrder listOf(bears, giant)
                select.maxSelections shouldBe 2 // "up to seven", capped at the two choosable cards
            }
            game.selectCards(listOf(bears, giant)).error shouldBe null

            val order = game.getPendingDecision()
            order.shouldBeInstanceOf<ReorderLibraryDecision>()
            order.cards shouldContainExactlyInAnyOrder listOf(bears, giant)
            game.submitDecision(OrderedResponse(order.id, listOf(giant, bears))).error shouldBe null
            game.resolveStack()

            withClue("the chosen cards are the whole library, Hill Giant on top") {
                game.state.getLibrary(game.player1Id) shouldBe listOf(giant, bears)
            }
            withClue("the old library was exiled, the face-down card stayed in exile") {
                game.state.getExile(game.player1Id) shouldContainExactlyInAnyOrder listOf(lions, island, mountain)
            }
            withClue("the opponent's exiled card is untouched") {
                game.state.getExile(game.player2Id) shouldBe listOf(bolt)
            }
            game.findPermanent("Mirror of Fate") shouldBe null
            game.isInGraveyard(1, "Mirror of Fate") shouldBe true
        }

        test("choosing nothing still exiles the whole library") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Mirror of Fate")
                .withCardInExile(1, "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Mirror of Fate")!!,
                    abilityId = MirrorOfFate.activatedAbilities.single().id,
                )
            ).error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.skipSelection().error shouldBe null
            game.resolveStack()

            game.state.getLibrary(game.player1Id).shouldBeEmpty()
            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isInExile(1, "Island") shouldBe true
            game.isInExile(1, "Mountain") shouldBe true
        }
    }
}
