package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.StoneIdolTrap
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Stone Idol Trap {5}{R} — Instant — Trap.
 *
 * "This spell costs {1} less to cast for each attacking creature. Create a 6/12 colorless Construct
 *  artifact creature token with trample. Exile it at the beginning of your next end step."
 *
 * Pins the two things the script can't show on its own: the reduction counts attacking creatures
 * whoever controls them, and "your next end step" skips the opponent's end step when the Trap is
 * cast on their turn but is this turn's end step when cast on your own.
 */
class StoneIdolTrapScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(StoneIdolTrap))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("cast during an opponent's attack: costs {1} less per attacker, and the Construct lasts until your end step") {
        val driver = createDriver()
        val opponent = driver.activePlayer!!
        val you = driver.getOpponent(opponent)

        val lions = driver.putCreatureOnBattlefield(opponent, "Savannah Lions")
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        driver.removeSummoningSickness(lions)
        driver.removeSummoningSickness(bears)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(opponent, listOf(lions, bears), you).error shouldBe null
        driver.passPriority(opponent)

        // Two attackers: {5}{R} becomes {3}{R}, so three mana isn't enough...
        val trap = driver.putCardInHand(you, "Stone Idol Trap")
        driver.giveMana(you, Color.RED, 1)
        driver.giveColorlessMana(you, 2)
        driver.castSpell(you, trap).error shouldNotBe null

        // ...but four is.
        driver.giveColorlessMana(you, 1)
        driver.castSpell(you, trap).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()

        val construct = driver.findPermanent(you, "Construct Token")
        construct shouldNotBe null
        driver.state.projectedState.getPower(construct!!) shouldBe 6
        driver.state.projectedState.getToughness(construct) shouldBe 12

        // The opponent's end step passes it by; it is still there when your end step begins.
        driver.passPriorityUntil(Step.END, you)
        driver.findPermanent(you, "Construct Token") shouldBe construct

        while (driver.stackSize > 0) driver.bothPass()
        driver.findPermanent(you, "Construct Token") shouldBe null
    }

    test("cast during your own attack: it counts your attackers and is exiled at this turn's end step") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)

        val bears = driver.putCreatureOnBattlefield(you, "Grizzly Bears")
        driver.removeSummoningSickness(bears)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(you, listOf(bears), opponent).error shouldBe null

        val trap = driver.putCardInHand(you, "Stone Idol Trap")
        driver.giveMana(you, Color.RED, 1)
        driver.giveColorlessMana(you, 4)
        driver.castSpell(you, trap).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()
        driver.findPermanent(you, "Construct Token") shouldNotBe null

        driver.passPriorityUntil(Step.END, you)
        while (driver.stackSize > 0) driver.bothPass()
        driver.findPermanent(you, "Construct Token") shouldBe null
        driver.activePlayer shouldBe you
    }
})
