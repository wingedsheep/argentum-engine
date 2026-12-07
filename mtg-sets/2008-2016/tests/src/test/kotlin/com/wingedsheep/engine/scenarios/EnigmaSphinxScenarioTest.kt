package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.EnigmaSphinx
import com.wingedsheep.mtg.sets.definitions.arb.cards.SlaveOfBolas
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Enigma Sphinx (Alara Reborn #106) — {4}{W}{U}{B} Artifact Creature — Sphinx 5/4.
 *
 * "When this creature is put into your graveyard from the battlefield, put it into your library
 * third from the top."
 *
 * "Your graveyard" is ownership: the trigger fires when its owner-controller loses it, and not when
 * it dies under a player who doesn't own it (it goes to its owner's graveyard instead).
 */
class EnigmaSphinxScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + EnigmaSphinx + SlaveOfBolas)
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun libraryNames(driver: GameTestDriver, player: EntityId): List<String?> =
        driver.state.getZone(ZoneKey(player, Zone.LIBRARY)).map { driver.getCardName(it) }

    test("dying under its owner's control puts it into its owner's library third from the top") {
        val driver = createDriver()
        val me = driver.activePlayer!!

        val sphinx = driver.putCreatureOnBattlefield(me, "Enigma Sphinx")

        driver.giveMana(me, Color.RED, 2)
        driver.giveColorlessMana(me, 2)
        val stoke = driver.putCardInHand(me, "Stoke the Flames")
        driver.castSpell(me, stoke, targets = listOf(sphinx)).error shouldBe null
        driver.bothPass()

        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.getGraveyardCardNames(me) shouldNotContain "Enigma Sphinx"
        val library = libraryNames(driver, me)
        library[2] shouldBe "Enigma Sphinx"
        library.count { it == "Enigma Sphinx" } shouldBe 1
    }

    test("dying under a non-owner's control does not trigger — it stays in its owner's graveyard") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)

        val sphinx = driver.putCreatureOnBattlefield(opp, "Enigma Sphinx")

        driver.giveMana(me, Color.BLUE, 1)
        driver.giveMana(me, Color.BLACK, 1)
        driver.giveColorlessMana(me, 3)
        val slave = driver.putCardInHand(me, "Slave of Bolas")
        driver.castSpell(me, slave, targets = listOf(sphinx)).error shouldBe null
        driver.bothPass()
        driver.state.projectedState.getController(sphinx) shouldBe me

        driver.passPriorityUntil(Step.END)
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.getGraveyardCardNames(opp) shouldContain "Enigma Sphinx"
        libraryNames(driver, opp) shouldNotContain "Enigma Sphinx"
        libraryNames(driver, me) shouldNotContain "Enigma Sphinx"
    }
})
