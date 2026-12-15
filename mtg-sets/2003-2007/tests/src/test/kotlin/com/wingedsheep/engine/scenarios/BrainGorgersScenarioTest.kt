package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Brain Gorgers — "When you cast this spell, any player may sacrifice a creature of their choice.
 * If a player does, counter Brain Gorgers."
 *
 * The 2007-02-01 ruling is the one worth pinning: the active player is asked first, then each other
 * player, and once someone sacrifices "the remaining players still get the option".
 */
class BrainGorgersScenarioTest : ScenarioTestBase() {

    private fun ScenarioBuilder.castable() = this
        .withCardInHand(1, "Brain Gorgers")
        .withLandsOnBattlefield(1, "Swamp", 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.castGorgersAndResolveTrigger() {
        castSpell(1, "Brain Gorgers").error shouldBe null
        resolveStack()
    }

    init {
        test("an opponent sacrificing a creature counters Brain Gorgers") {
            val game = scenario().withPlayers()
                .castable()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()

            game.castGorgersAndResolveTrigger()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("I control no creature, so only the opponent is offered the sacrifice") {
                decision.playerId shouldBe game.player2Id
            }
            game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            withClue("the spell was countered") {
                game.isOnBattlefield("Brain Gorgers") shouldBe false
                game.isInGraveyard(1, "Brain Gorgers") shouldBe true
            }
        }

        test("when every player declines, Brain Gorgers resolves") {
            val game = scenario().withPlayers()
                .castable()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()

            game.castGorgersAndResolveTrigger()

            withClue("the active player is asked first") {
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player1Id
            }
            game.skipSelection().error shouldBe null
            withClue("then the next player in turn order") {
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player2Id
            }
            game.skipSelection().error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Brain Gorgers") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("ruling: after one player sacrifices, the remaining players still get the option") {
            val game = scenario().withPlayers()
                .castable()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()

            game.castGorgersAndResolveTrigger()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player1Id
            game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null

            withClue("the opponent is still asked once the spell is already countered") {
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe game.player2Id
            }
            game.selectCards(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Brain Gorgers") shouldBe true
            game.isOnBattlefield("Brain Gorgers") shouldBe false
        }
    }
}
