package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Psychic Surgery — "Whenever an opponent shuffles their library, you may look at the top two cards
 * of that library. You may exile one of those cards. Then put the rest on top of that library in any
 * order."
 */
class PsychicSurgeryScenarioTest : ScenarioTestBase() {

    private fun TestGame.library(player: EntityId): List<EntityId> = state.getZone(player, Zone.LIBRARY)

    private fun TestGame.revealedTo(card: EntityId): Set<EntityId> =
        state.getEntity(card)?.get<RevealedToComponent>()?.playerIds.orEmpty()

    /** [shuffler] controls a ready Myr Mindservant ("{2}, {T}: Shuffle your library."). */
    private fun board(shuffler: Int, libraryCards: List<String>): TestGame {
        val builder = scenario().withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Psychic Surgery")
            .withCardOnBattlefield(shuffler, "Myr Mindservant")
            .withLandsOnBattlefield(shuffler, "Forest", 2)
            .withCardInLibrary(3 - shuffler, "Plains")
            .withActivePlayer(shuffler)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        libraryCards.forEach { builder.withCardInLibrary(shuffler, it) }
        return builder.build()
    }

    private fun TestGame.shuffleWithMyr(player: EntityId) {
        val ability = cardRegistry.getCard("Myr Mindservant")!!.activatedAbilities.single()
        execute(ActivateAbility(player, findPermanent("Myr Mindservant")!!, ability.id)).error shouldBe null
        resolveStack()
    }

    /** The shuffle has resolved and P1 is asked whether to look. */
    private fun TestGame.acceptLook(): SelectCardsDecision {
        state.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe player1Id
        answerYesNo(true).error shouldBe null
        val select = state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        select.playerId shouldBe player1Id
        return select
    }

    private val fourCards = listOf("Grizzly Bears", "Hill Giant", "Island", "Swamp")

    init {
        test("the controller looks at the shuffled library's top two, exiles one, and the other stays on top") {
            val game = board(shuffler = 2, libraryCards = fourCards)
            game.shuffleWithMyr(game.player2Id)

            val shuffled = game.library(game.player2Id)
            val select = game.acceptLook()
            select.options shouldContainExactlyInAnyOrder shuffled.take(2)
            select.minSelections shouldBe 0
            select.maxSelections shouldBe 1
            // Only the controller saw them, and nothing deeper was looked at.
            shuffled.take(2).forEach { game.revealedTo(it) shouldBe setOf(game.player1Id) }
            shuffled.drop(2).forEach { game.revealedTo(it) shouldBe emptySet() }

            game.selectCards(listOf(shuffled[0])).error shouldBe null

            game.state.pendingDecision shouldBe null
            game.state.getZone(game.player2Id, Zone.EXILE) shouldContainExactly listOf(shuffled[0])
            game.library(game.player2Id) shouldContainExactly shuffled.drop(1)
            game.librarySize(1) shouldBe 1
        }

        test("exiling nothing, the controller chooses the order both cards go back in") {
            val game = board(shuffler = 2, libraryCards = fourCards)
            game.shuffleWithMyr(game.player2Id)

            val shuffled = game.library(game.player2Id)
            game.acceptLook()
            game.selectCards(emptyList()).error shouldBe null

            val order = game.state.pendingDecision.shouldBeInstanceOf<ReorderLibraryDecision>()
            order.playerId shouldBe game.player1Id
            game.submitDecision(OrderedResponse(order.id, listOf(shuffled[1], shuffled[0]))).error shouldBe null

            game.library(game.player2Id) shouldContainExactly
                listOf(shuffled[1], shuffled[0], shuffled[2], shuffled[3])
            game.state.getZone(game.player2Id, Zone.EXILE) shouldBe emptyList()
            shuffled.take(2).forEach { game.revealedTo(it) shouldBe setOf(game.player1Id) }
        }

        test("declining to look leaves the library alone and reveals nothing") {
            val game = board(shuffler = 2, libraryCards = fourCards)
            game.shuffleWithMyr(game.player2Id)

            val shuffled = game.library(game.player2Id)
            game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(false).error shouldBe null

            game.state.pendingDecision shouldBe null
            game.library(game.player2Id) shouldContainExactly shuffled
            shuffled.forEach { game.revealedTo(it) shouldBe emptySet() }
        }

        test("the controller shuffling their own library doesn't trigger it") {
            val game = board(shuffler = 1, libraryCards = fourCards)
            game.shuffleWithMyr(game.player1Id)

            game.state.getEntity(game.findPermanent("Myr Mindservant")!!)!!.has<TappedComponent>() shouldBe true
            game.state.stack shouldBe emptyList()
            game.state.pendingDecision shouldBe null
        }

        test("a one-card library still triggers it, and that card may be exiled") {
            val game = board(shuffler = 2, libraryCards = listOf("Island"))
            game.shuffleWithMyr(game.player2Id)

            val only = game.library(game.player2Id).single()
            game.acceptLook().options shouldContainExactly listOf(only)
            game.selectCards(listOf(only)).error shouldBe null

            game.state.pendingDecision shouldBe null
            game.isInExile(2, "Island") shouldBe true
            game.library(game.player2Id) shouldBe emptyList()
        }

        test("Green Sun's Zenith shuffles twice, so it triggers twice") {
            val game = scenario().withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Psychic Surgery")
                .withCardInHand(2, "Green Sun's Zenith")
                .withLandsOnBattlefield(2, "Forest", 3)
                .withCardInLibrary(2, "Grizzly Bears")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()

            game.castXSpell(2, "Green Sun's Zenith", xValue = 2).error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInLibrary(2, "Grizzly Bears")).error shouldBe null

            var looks = 0
            repeat(5) {
                game.resolveStack()
                val ask = game.state.pendingDecision ?: return@repeat
                ask.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe game.player1Id
                looks++
                game.answerYesNo(false).error shouldBe null
            }

            game.state.stack shouldBe emptyList()
            looks shouldBe 2
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.findCardsInLibrary(2, "Green Sun's Zenith").size shouldBe 1
        }
    }
}
