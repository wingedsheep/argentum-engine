package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Semblance Anvil (SOM #201) — {3} Artifact.
 *
 *   Imprint — When this artifact enters, you may exile a nonland card from your hand.
 *   Spells you cast that share a card type with the exiled card cost {2} less to cast.
 *
 * The reduction is a flat {2} behind `CardPredicate.SharesCardTypeWithLinkedExile` on the spell
 * filter. Before this card the cost calculator treated that predicate as always true, so every
 * spell got the reduction. What these tests pin: the imprint links the exiled card, a spell sharing
 * a type is {2} cheaper, a spell sharing none is not, sharing two types is still only {2} (the
 * card's ruling), and an empty pile reduces nothing.
 */
class SemblanceAnvilScenarioTest : ScenarioTestBase() {

    init {
        context("Semblance Anvil") {

            /** An Anvil on player 1's battlefield with [exiled] (player 1's exile) linked to it. */
            fun anvilWithExile(vararg exiled: String): TestGame {
                var builder = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Semblance Anvil")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Forest")
                exiled.forEach { builder = builder.withCardInExile(1, it) }
                val game = builder
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val anvil = game.findPermanent("Semblance Anvil")!!
                val exiledIds: List<EntityId> = game.state.getExile(game.player1Id).toList()
                game.state = game.state.updateEntity(anvil) { container ->
                    container.with(LinkedExileComponent(exiledIds))
                }
                return game
            }

            fun genericCost(game: TestGame, spellName: String): Int =
                CostCalculator(cardRegistry, predicateEvaluator = services.predicateEvaluator).calculateEffectiveCost(
                    game.state,
                    cardRegistry.requireCard(spellName),
                    game.player1Id,
                ).genericAmount

            test("imprinting a creature card makes creature spells {2} cheaper, other spells not") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Semblance Anvil")
                    .withCardInHand(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 3)
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Semblance Anvil").error shouldBe null
                game.resolveStack()

                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true)
                val bears = game.findCardsInHand(1, "Grizzly Bears").single()
                game.selectCards(listOf(bears))
                game.resolveStack()

                withClue("the chosen card is exiled and linked to the Anvil") {
                    game.state.getExile(game.player1Id).contains(bears) shouldBe true
                    val anvil = game.findPermanent("Semblance Anvil")!!
                    game.state.getEntity(anvil)!!.get<LinkedExileComponent>()!!.exiledIds shouldBe listOf(bears)
                }
                withClue("Juggernaut ({4} artifact creature) shares creature: {2} off") {
                    genericCost(game, "Juggernaut") shouldBe 2
                }
                withClue("Divination ({2}{U} sorcery) shares nothing: full price") {
                    genericCost(game, "Divination") shouldBe 2
                }
            }

            test("declining the imprint leaves nothing to share") {
                val game = anvilWithExile()
                genericCost(game, "Juggernaut") shouldBe 4
            }

            test("sharing two card types is still only {2} less") {
                // The card's ruling: an artifact creature spell against an exiled artifact creature
                // card shares two types but gets one flat reduction.
                val game = anvilWithExile("Juggernaut")
                genericCost(game, "Juggernaut") shouldBe 2
            }

            test("the reduction never touches coloured mana") {
                val game = anvilWithExile("Grizzly Bears")
                withClue("Grizzly Bears is {1}{G}: the generic part bottoms out at zero") {
                    genericCost(game, "Grizzly Bears") shouldBe 0
                }
            }
        }
    }
}
