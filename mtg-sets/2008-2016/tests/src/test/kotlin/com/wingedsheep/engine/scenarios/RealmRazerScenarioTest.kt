package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Realm Razer (ALA #187) — "When this creature enters, exile all lands. When this creature leaves
 * the battlefield, return the exiled cards to the battlefield tapped under their owners' control."
 *
 * A linked exile across every player's lands: the return must find exactly the cards this Razer
 * exiled, put them back tapped, and hand each back to its owner. The 2008-10-01 ruling covers the
 * Razer leaving before its enters trigger resolves.
 */
class RealmRazerScenarioTest : ScenarioTestBase() {

    private fun TestGame.payIfAsked() {
        if (getPendingDecision() is SelectManaSourcesDecision) submitManaSourcesAutoPay()
    }

    private val lands = listOf("Mountain", "Forest", "Plains", "Island", "Swamp")

    private fun TestGame.allLands() = lands.flatMap { findPermanents(it) }

    /** Cast Realm Razer paying with exactly Player 1's six lands, leaving the Mox for the Bolt. */
    private fun TestGame.castRazerWithLands() {
        val razer = state.getHand(player1Id).single {
            state.getEntity(it)?.get<CardComponent>()?.name == "Realm Razer"
        }
        val myLands = allLands().filter { state.projectedState.getController(it) == player1Id }
        myLands shouldHaveSize 6
        execute(CastSpell(player1Id, razer, paymentStrategy = PaymentStrategy.Explicit(myLands)))
            .error shouldBe null
    }

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Realm Razer")
        .withCardInHand(1, "Lightning Bolt")
        .withCardOnBattlefield(1, "Mox Ruby")
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withLandsOnBattlefield(1, "Forest", 2)
        .withLandsOnBattlefield(1, "Plains", 2)
        .withLandsOnBattlefield(2, "Island", 2)
        .withLandsOnBattlefield(2, "Swamp", 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("exiles every land, then returns them tapped under their owners' control when it leaves") {
            val game = board().build()
            val opponentLands = game.allLands().filter {
                game.state.projectedState.getController(it) == game.player2Id
            }
            opponentLands shouldHaveSize 3
            opponentLands.forEach { game.state.getEntity(it)?.has<TappedComponent>() shouldBe false }

            game.castRazerWithLands()
            game.resolveStack()

            withClue("all nine lands are exiled, both players'; the Mox is not a land and stays") {
                game.allLands().shouldBeEmpty()
                game.isInExile(1, "Mountain") shouldBe true
                game.isInExile(2, "Island") shouldBe true
                game.findPermanent("Mox Ruby").shouldNotBeNull()
                game.findPermanent("Realm Razer").shouldNotBeNull()
            }

            val razer = game.findPermanent("Realm Razer")!!
            game.castSpell(1, "Lightning Bolt", razer).error shouldBe null
            game.payIfAsked()
            game.resolveStack()

            withClue("the Razer left, so every land comes back tapped to its owner") {
                game.isInGraveyard(1, "Realm Razer") shouldBe true
                val returned = game.allLands()
                returned shouldHaveSize 9
                returned.forEach { game.state.getEntity(it)?.has<TappedComponent>() shouldBe true }
                returned.filter { game.state.projectedState.getController(it) == game.player2Id }
                    .map { game.state.getEntity(it)!!.get<CardComponent>()!!.name } shouldContainExactlyInAnyOrder
                    listOf("Island", "Island", "Swamp")
                returned.count { game.state.projectedState.getController(it) == game.player1Id } shouldBe 6
            }
        }

        test("if it leaves before its enters trigger resolves, the lands are exiled for good") {
            val game = board().build()

            game.castRazerWithLands()
            // Both players pass once: the Razer resolves and its enters trigger goes on the stack.
            game.passPriority().error shouldBe null
            game.passPriority().error shouldBe null
            game.state.stack shouldHaveSize 1

            val razer = game.findPermanent("Realm Razer")!!
            game.castSpell(1, "Lightning Bolt", razer).error shouldBe null
            game.payIfAsked()
            game.resolveStack()

            withClue("the leaves trigger found nothing; the enters trigger then exiled every land forever") {
                game.isInGraveyard(1, "Realm Razer") shouldBe true
                game.allLands().shouldBeEmpty()
                game.isInExile(1, "Forest") shouldBe true
                game.isInExile(2, "Swamp") shouldBe true
                game.state.stack.shouldBeEmpty()
            }
        }
    }
}
