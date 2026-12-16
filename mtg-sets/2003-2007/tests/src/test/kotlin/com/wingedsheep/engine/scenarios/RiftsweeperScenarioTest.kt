package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.Riftsweeper
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncestralVision
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Riftsweeper — {1}{G} Creature — Elf Shaman 2/2 (Future Sight).
 *
 * "When this creature enters, choose target face-up exiled card. Its owner shuffles it into their
 * library."
 *
 * Covers the cross-player exile target narrowed by `faceUp()` (a face-down exiled card is not a
 * legal target), and the shuffle landing in the card's *owner's* library, stripping a suspended
 * card's time counters and suspended status on the way out.
 */
class RiftsweeperScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(Riftsweeper, AncestralVision))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40))
        return driver
    }

    test("shuffles an opponent's suspended card into that opponent's library; face-down exiled cards can't be chosen") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        // The opponent's suspended Ancestral Vision with three time counters.
        val vision = driver.putCardInExile(opponent, "Ancestral Vision")
        driver.replaceState(
            driver.state.updateEntity(vision) {
                it.with(SuspendedComponent).with(CountersComponent().withAdded(CounterType.TIME, 3))
            }
        )
        // My own face-up exiled card — also legal.
        val myExiled = driver.putCardInExile(me, "Forest")
        // A face-down exiled card (foretold-style) — not legal.
        val faceDown = driver.putCardInExile(opponent, "Forest")
        driver.replaceState(driver.state.updateEntity(faceDown) { it.with(FaceDownComponent) })

        val opponentLibraryBefore = driver.state.getLibrary(opponent).size
        val myLibraryBefore = driver.state.getLibrary(me).size

        val sweeper = driver.putCardInHand(me, "Riftsweeper")
        driver.giveMana(me, Color.GREEN, 2)
        driver.castSpell(me, sweeper).error shouldBe null
        driver.bothPass()

        val decision = driver.pendingDecision
        decision.shouldBeInstanceOf<ChooseTargetsDecision>()
        decision.legalTargets[0].orEmpty() shouldContainExactlyInAnyOrder listOf(vision, myExiled)

        driver.submitTargetSelection(me, listOf(vision))
        driver.bothPass()

        driver.getExile(opponent).contains(vision) shouldBe false
        driver.state.getLibrary(opponent).contains(vision) shouldBe true
        driver.state.getLibrary(opponent).size shouldBe opponentLibraryBefore + 1
        driver.state.getLibrary(me).size shouldBe myLibraryBefore
        driver.state.getEntity(vision)?.has<SuspendedComponent>() shouldBe false
        (driver.state.getEntity(vision)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0) shouldBe 0

        // The untouched exiled cards stay put.
        driver.getExile(opponent).contains(faceDown) shouldBe true
        driver.getExile(me).contains(myExiled) shouldBe true
    }
})
