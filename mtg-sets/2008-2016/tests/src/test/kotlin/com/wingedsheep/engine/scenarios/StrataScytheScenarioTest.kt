package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Strata Scythe (SOM #206) — {3} Artifact — Equipment.
 *
 *   Imprint — When this Equipment enters, search your library for a land card, exile it, then shuffle.
 *   Equipped creature gets +1/+1 for each land on the battlefield with the same name as the exiled card.
 *   Equip {3}
 *
 * Pins the first use of the linked-exile *name* predicate inside a projection-time battlefield
 * count: the bonus must read the Scythe's own pile, count every player's lands (the ruling), and
 * ignore lands with other names.
 */
class StrataScytheScenarioTest : ScenarioTestBase() {

    private val equipAbilityId =
        cardRegistry.getCard("Strata Scythe")!!.activatedAbilities.first { it.isEquipAbility }.id

    init {
        context("Strata Scythe") {

            fun libraryCard(game: TestGame, name: String): EntityId? =
                game.state.getLibrary(game.player1Id).firstOrNull { id ->
                    game.state.getEntity(id)?.get<CardComponent>()?.name == name
                }

            test("imprints a Forest and pumps the equipped creature per Forest on the whole battlefield") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Strata Scythe")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Plains", 6)
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withLandsOnBattlefield(2, "Forest", 1)
                    .withLandsOnBattlefield(2, "Mountain", 2)
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Strata Scythe")
                withClue("Casting should succeed: ${cast.error}") { cast.error shouldBe null }
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack() // Scythe enters → imprint search pauses for the pick

                val forest = libraryCard(game, "Forest")!!
                withClue("the imprint search asks for a land") { game.hasPendingDecision() shouldBe true }
                game.selectCards(listOf(forest))
                game.resolveStack()

                val scythe = game.findPermanent("Strata Scythe")!!
                withClue("the found Forest is exiled, linked to the Scythe") {
                    game.state.getEntity(scythe)?.get<LinkedExileComponent>()?.exiledIds?.contains(forest) shouldBe true
                    game.state.getExile(game.player1Id).contains(forest) shouldBe true
                }

                val bears = game.findPermanent("Grizzly Bears")!!
                val equip = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = scythe,
                        abilityId = equipAbilityId,
                        targets = listOf(ChosenTarget.Permanent(bears)),
                    )
                )
                withClue("Equip should succeed: ${equip.error}") { equip.error shouldBe null }
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack()

                withClue("three Forests on the battlefield (two yours, one the opponent's) → +3/+3") {
                    game.state.projectedState.getPower(bears) shouldBe 5
                    game.state.projectedState.getToughness(bears) shouldBe 5
                }
            }

            test("with nothing imprinted the equipped creature gets no bonus") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(1, "Strata Scythe", "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 3)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getPower(bears) shouldBe 2
                game.state.projectedState.getToughness(bears) shouldBe 2
            }
        }
    }
}
