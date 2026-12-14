package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Body Double (PLC #35) — {4}{U} Creature — Shapeshifter 0/0.
 *
 *   You may have this creature enter as a copy of any creature card in a graveyard.
 *
 * Pins the graveyard-sourced creature copy: every graveyard is offered, the copied card stays put,
 * the copied card's own "enters with" and "when this enters" abilities work, and declining (or
 * having nothing to copy) leaves a 0/0 that dies.
 */
class BodyDoubleScenarioTest : ScenarioTestBase() {

    init {
        context("Body Double") {

            fun board() = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Body Double")
                .withLandsOnBattlefield(1, "Island", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

            fun TestGame.castBodyDouble() {
                val cast = castSpell(1, "Body Double")
                withClue("Casting should succeed: ${cast.error}") { cast.error shouldBe null }
                if (hasPendingDecision()) submitManaSourcesAutoPay()
                resolveStack()
            }

            test("offers the creature cards in every graveyard, and nothing else") {
                val game = board()
                    .withCardInGraveyard(1, "Grizzly Bears")
                    .withCardInGraveyard(1, "Island")
                    .withCardInGraveyard(2, "Aven Riftwatcher")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
                game.castBodyDouble()

                val choice = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                choice.playerId shouldBe game.player1Id
                choice.minSelections shouldBe 0
                choice.maxSelections shouldBe 1
                choice.options shouldContainExactlyInAnyOrder
                    game.findCardsInGraveyard(1, "Grizzly Bears") + game.findCardsInGraveyard(2, "Aven Riftwatcher")
            }

            test("copies a card in an opponent's graveyard, with its counters and enters trigger") {
                val game = board()
                    .withCardInGraveyard(2, "Aven Riftwatcher")
                    .build()
                game.castBodyDouble()

                val riftwatcher = game.findCardsInGraveyard(2, "Aven Riftwatcher").single()
                game.selectCards(listOf(riftwatcher)).error shouldBe null

                val copy = game.findPermanent("Aven Riftwatcher")!!
                val projected = game.state.projectedState
                projected.getController(copy) shouldBe game.player1Id
                projected.getPower(copy) shouldBe 2
                projected.getToughness(copy) shouldBe 3
                projected.hasKeyword(copy, Keyword.FLYING) shouldBe true
                withClue("vanishing 3 gives the copy its time counters") {
                    game.state.getEntity(copy)?.get<CountersComponent>()?.getCount(CounterType.TIME) shouldBe 3
                }
                withClue("the copied card is not moved") {
                    game.findCardsInGraveyard(2, "Aven Riftwatcher") shouldBe listOf(riftwatcher)
                }

                game.resolveStack()
                withClue("the copied enters trigger gains its controller 2 life") {
                    game.getLifeTotal(1) shouldBe 22
                    game.getLifeTotal(2) shouldBe 20
                }
            }

            test("declining leaves a 0/0 that dies") {
                val game = board()
                    .withCardInGraveyard(2, "Aven Riftwatcher")
                    .build()
                game.castBodyDouble()
                game.skipSelection().error shouldBe null

                game.isOnBattlefield("Body Double") shouldBe false
                game.isOnBattlefield("Aven Riftwatcher") shouldBe false
                game.isInGraveyard(1, "Body Double") shouldBe true
                game.getLifeTotal(1) shouldBe 20
            }

            test("with no creature card in any graveyard it enters as a 0/0 without asking, and dies") {
                val game = board()
                    .withCardInGraveyard(1, "Island")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .build()
                game.castBodyDouble()

                game.hasPendingDecision() shouldBe false
                game.isInGraveyard(1, "Body Double") shouldBe true
            }

            test("makes the choice when it is put onto the battlefield without being cast") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Zombify")
                    .withLandsOnBattlefield(1, "Swamp", 4)
                    .withCardInGraveyard(1, "Body Double")
                    .withCardInGraveyard(2, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val bodyDouble = game.findCardsInGraveyard(1, "Body Double").single()
                val giant = game.findCardsInGraveyard(2, "Hill Giant").single()

                val cast = game.castSpellTargetingGraveyardCard(1, "Zombify", listOf(bodyDouble))
                withClue("Casting should succeed: ${cast.error}") { cast.error shouldBe null }
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack()

                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                game.selectCards(listOf(giant)).error shouldBe null

                game.findPermanent("Hill Giant") shouldBe bodyDouble
                game.state.projectedState.getPower(bodyDouble) shouldBe 3
                game.state.projectedState.getToughness(bodyDouble) shouldBe 3
                game.state.projectedState.getController(bodyDouble) shouldBe game.player1Id
            }
        }
    }
}
