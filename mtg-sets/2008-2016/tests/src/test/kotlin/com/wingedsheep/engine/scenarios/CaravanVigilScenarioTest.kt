package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.LibrarySearchedEvent
import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Caravan Vigil (ISD #173) — {G} Sorcery.
 *
 *   Search your library for a basic land card, reveal it, put it into your hand, then shuffle.
 *   Morbid — You may put that card onto the battlefield instead of putting it into your hand if a
 *   creature died this turn.
 */
class CaravanVigilScenarioTest : ScenarioTestBase() {

    private fun buildGame(): TestGame = scenario()
        .withPlayers("P1", "P2")
        .withCardInHand(1, "Caravan Vigil")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Forest", 1)
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.killBears() {
        castSpell(1, "Lightning Bolt", findPermanent("Grizzly Bears")!!).error shouldBe null
        resolveStack()
    }

    init {
        test("without morbid the revealed basic land goes to hand with no battlefield option") {
            val game = buildGame()
            val forest = game.findCardsInLibrary(1, "Forest").single()
            game.castSpell(1, "Caravan Vigil").error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().options
                .shouldContainExactlyInAnyOrder(listOf(forest))
            val result = game.selectCards(listOf(forest))
            result.error shouldBe null
            result.events.filterIsInstance<CardsRevealedEvent>().single().cardIds shouldBe listOf(forest)
            game.hasPendingDecision() shouldBe false
            game.findCardsInHand(1, "Forest").single() shouldBe forest
            result.events.filterIsInstance<LibraryShuffledEvent>().size shouldBe 1
            result.events.filterIsInstance<LibrarySearchedEvent>().size shouldBe 1
        }

        test("with morbid the land may be put onto the battlefield untapped") {
            val game = buildGame()
            game.killBears()
            val forest = game.findCardsInLibrary(1, "Forest").single()
            game.castSpell(1, "Caravan Vigil").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(forest)).error shouldBe null
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.state.getBattlefield().contains(forest) shouldBe true
            game.state.getEntity(forest)!!.has<TappedComponent>() shouldBe false
        }

        test("with morbid the player may still put the land into hand") {
            val game = buildGame()
            game.killBears()
            val forest = game.findCardsInLibrary(1, "Forest").single()
            game.castSpell(1, "Caravan Vigil").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(forest)).error shouldBe null
            game.answerYesNo(false).error shouldBe null
            game.findCardsInHand(1, "Forest").single() shouldBe forest
        }

        test("failing to find skips the morbid question and still shuffles") {
            val game = buildGame()
            game.killBears()
            game.castSpell(1, "Caravan Vigil").error shouldBe null
            game.resolveStack()
            val result = game.selectCards(emptyList())
            result.error shouldBe null
            game.hasPendingDecision() shouldBe false
            result.events.filterIsInstance<LibraryShuffledEvent>().size shouldBe 1
            result.events.filterIsInstance<LibrarySearchedEvent>().size shouldBe 1
        }
    }
}
