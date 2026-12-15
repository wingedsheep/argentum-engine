package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.plc.cards.Phantasmagorian
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Phantasmagorian — "When you cast this spell, any player may discard three cards. If a player
 * does, counter Phantasmagorian. Discard three cards: Return this card from your graveyard to your
 * hand."
 *
 * Pins the discard side of the "any player may" punisher: the cards come from the player who
 * accepts, a player with fewer than three cards in hand isn't offered the option (2013-07-01
 * ruling), and the graveyard ability's discard-three cost.
 */
class PhantasmagorianScenarioTest : ScenarioTestBase() {

    private fun ScenarioBuilder.castable() = this
        .withCardInHand(1, "Phantasmagorian")
        .withLandsOnBattlefield(1, "Swamp", 7)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.castAndResolveTrigger() {
        castSpell(1, "Phantasmagorian").error shouldBe null
        resolveStack()
    }

    init {
        test("an opponent discarding three cards counters Phantasmagorian") {
            val game = scenario().withPlayers()
                .castable()
                .withCardInHand(2, "Grizzly Bears")
                .withCardInHand(2, "Grizzly Bears")
                .withCardInHand(2, "Grizzly Bears")
                .withCardInHand(2, "Grizzly Bears")
                .build()

            game.castAndResolveTrigger()

            withClue("my hand is empty after casting, so only the opponent is asked") {
                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>().playerId shouldBe game.player2Id
            }
            game.answerYesNo(true).error shouldBe null

            val pick = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            pick.playerId shouldBe game.player2Id
            game.selectCards(game.findCardsInHand(2, "Grizzly Bears").take(3)).error shouldBe null
            game.resolveStack()

            game.handSize(2) shouldBe 1
            game.findCardsInGraveyard(2, "Grizzly Bears").size shouldBe 3
            withClue("the spell was countered") {
                game.isOnBattlefield("Phantasmagorian") shouldBe false
                game.isInGraveyard(1, "Phantasmagorian") shouldBe true
            }
        }

        test("ruling: a player with fewer than three cards in hand isn't offered the discard") {
            val game = scenario().withPlayers()
                .castable()
                .withCardInHand(1, "Hill Giant")
                .withCardInHand(1, "Hill Giant")
                .withCardInHand(2, "Grizzly Bears")
                .withCardInHand(2, "Grizzly Bears")
                .build()

            game.castAndResolveTrigger()

            withClue("neither player has three cards, so nobody is asked") {
                game.getPendingDecision().shouldBeNull()
            }
            game.resolveStack()

            game.isOnBattlefield("Phantasmagorian") shouldBe true
            game.handSize(1) shouldBe 2
            game.handSize(2) shouldBe 2
        }

        test("discard three cards: return Phantasmagorian from the graveyard to hand") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Phantasmagorian")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val phantasmagorian = game.findCardsInGraveyard(1, "Phantasmagorian").single()
            val fodder = game.findCardsInHand(1, "Grizzly Bears")

            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = phantasmagorian,
                    abilityId = Phantasmagorian.activatedAbilities.first().id,
                    costPayment = AdditionalCostPayment(discardedCards = fodder),
                )
            )
            withClue("${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.isInHand(1, "Phantasmagorian") shouldBe true
            game.isInGraveyard(1, "Phantasmagorian") shouldBe false
            game.findCardsInGraveyard(1, "Grizzly Bears").size shouldBe 3
            game.handSize(1) shouldBe 1
        }
    }
}
