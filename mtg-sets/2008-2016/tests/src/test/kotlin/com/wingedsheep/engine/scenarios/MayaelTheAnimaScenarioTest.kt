package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.MayaelTheAnima
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mayael the Anima (Shards of Alara) — {R}{G}{W} Legendary Creature — Elf Shaman 2/3.
 *
 * "{3}{R}{G}{W}, {T}: Look at the top five cards of your library. You may put a creature card with
 * power 5 or greater from among them onto the battlefield. Put the rest on the bottom of your library
 * in any order."
 */
class MayaelTheAnimaScenarioTest : FunSpec({

    test("only a power-5+ creature can be put onto the battlefield; the rest go to the bottom") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + MayaelTheAnima)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!

        val mayael = driver.putCreatureOnBattlefield(me, "Mayael the Anima")
        driver.removeSummoningSickness(mayael)

        // Top five (top first): Grizzly Bears, Force of Nature, then three Forests from the deck.
        val force = driver.putCardOnTopOfLibrary(me, "Force of Nature")
        val bears = driver.putCardOnTopOfLibrary(me, "Grizzly Bears")
        val topFive = driver.state.getLibrary(me).take(5)

        driver.giveMana(me, Color.RED, 1)
        driver.giveMana(me, Color.GREEN, 1)
        driver.giveMana(me, Color.WHITE, 1)
        driver.giveColorlessMana(me, 3)
        val abilityId = MayaelTheAnima.activatedAbilities.first().id
        driver.submit(
            ActivateAbility(me, mayael, abilityId, paymentStrategy = PaymentStrategy.FromPool)
        ).outcome shouldBe Outcome.Done
        driver.isTapped(mayael) shouldBe true
        driver.bothPass()

        val choice = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        choice.options shouldContain force
        choice.options shouldNotContain bears
        driver.submitCardSelection(me, listOf(force))

        // Ordering the rest on the bottom may prompt; any order is fine.
        var guard = 0
        while (driver.pendingDecision != null && guard++ < 5) driver.autoResolveDecision()

        driver.findPermanent(me, "Force of Nature") shouldNotBe null
        val library = driver.state.getLibrary(me)
        val bottomFour = library.takeLast(4).toSet()
        bottomFour shouldBe (topFive - force).toSet()
        library.take(library.size - 4) shouldNotContain bears
    }
})
