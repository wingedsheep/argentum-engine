package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.SangriteBacklash
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Sangrite Backlash (Alara Reborn #139) — {B/G}{R} Enchantment — Aura.
 *
 * "Enchant creature. Enchanted creature gets +3/-3."
 */
class SangriteBacklashScenarioTest : FunSpec({

    fun setup(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + SangriteBacklash)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to driver.activePlayer!!
    }

    fun cast(driver: GameTestDriver, me: EntityId, target: EntityId) {
        val aura = driver.putCardInHand(me, "Sangrite Backlash")
        driver.giveMana(me, Color.BLACK, 1)
        driver.giveMana(me, Color.RED, 1)
        driver.castSpell(me, aura, listOf(target)).error shouldBe null
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()
    }

    test("a 2/2 enchanted with it becomes 5/-1 and dies") {
        val (driver, me) = setup()
        val opponent = driver.getOpponent(me)
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        cast(driver, me, bears)

        driver.findPermanent(opponent, "Grizzly Bears") shouldBe null
        driver.getGraveyardCardNames(me) shouldBe listOf("Sangrite Backlash")
    }

    test("a 5/5 enchanted with it survives as an 8/2") {
        val (driver, me) = setup()
        val force = driver.putCreatureOnBattlefield(me, "Force of Nature")

        cast(driver, me, force)

        driver.findPermanent(me, "Force of Nature") shouldNotBe null
        val projected = driver.state.projectedState
        projected.getPower(force) shouldBe 8
        projected.getToughness(force) shouldBe 2
    }
})
