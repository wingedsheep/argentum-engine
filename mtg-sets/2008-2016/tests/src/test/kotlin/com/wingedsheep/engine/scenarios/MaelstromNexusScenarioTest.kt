package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.MaelstromNexus
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Maelstrom Nexus (Alara Reborn #130) — {W}{U}{B}{R}{G} Enchantment.
 *
 * "The first spell you cast each turn has cascade."
 */
class MaelstromNexusScenarioTest : FunSpec({

    fun setup(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + MaelstromNexus)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        driver.putPermanentOnBattlefield(me, "Maelstrom Nexus")
        return driver to me
    }

    fun castCourser(driver: GameTestDriver, me: EntityId) {
        val courser = driver.putCardInHand(me, "Centaur Courser")
        driver.giveMana(me, Color.GREEN, 1)
        driver.giveColorlessMana(me, 2)
        driver.castSpell(me, courser).outcome shouldBe Outcome.Done
    }

    test("the first spell you cast in a turn cascades; the second does not") {
        val (driver, me) = setup()

        // First spell: Centaur Courser (MV 3) cascades past a Forest into Grizzly Bears (MV 2).
        driver.putCardOnTopOfLibrary(me, "Grizzly Bears")
        driver.putCardOnTopOfLibrary(me, "Forest")
        castCourser(driver, me)
        driver.state.stack.size shouldBe 2 // Courser + the Nexus's cascade trigger
        driver.bothPass()
        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(me, true)
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()
        driver.findPermanent(me, "Grizzly Bears") shouldNotBe null
        driver.getPermanents(me).count { driver.getCardName(it) == "Centaur Courser" } shouldBe 1

        // Second Courser this turn: no cascade trigger, and the Bears on top stays in the library.
        val bears = driver.putCardOnTopOfLibrary(me, "Grizzly Bears")
        castCourser(driver, me)
        driver.state.stack.size shouldBe 1
        driver.bothPass()
        driver.state.stack.isEmpty() shouldBe true
        driver.state.getLibrary(me).first() shouldBe bears
    }
})
