package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Sigil Blessing (Shards of Alara #195) — {G}{W} Instant.
 *
 * "Until end of turn, target creature you control gets +3/+3 and other creatures you control get +1/+1."
 *
 * The target gets only +3/+3 ("other" is relative to the target), the rest of your creatures get
 * +1/+1, opponents' creatures get nothing, and a creature entering after resolution is not pumped.
 */
class SigilBlessingScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun stats(driver: GameTestDriver, id: EntityId) =
        driver.state.projectedState.getPower(id) to driver.state.projectedState.getToughness(id)

    test("target gets +3/+3, other creatures you control get +1/+1, later arrivals get nothing") {
        val driver = createDriver()
        val player = driver.activePlayer!!
        val opponent = driver.getOpponent(player)

        val target = driver.putCreatureOnBattlefield(player, "Grizzly Bears")
        val other = driver.putCreatureOnBattlefield(player, "Grizzly Bears")
        val theirs = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        val spell = driver.putCardInHand(player, "Sigil Blessing")
        driver.giveMana(player, Color.GREEN, 1)
        driver.giveMana(player, Color.WHITE, 1)

        driver.castSpell(player, spell, targets = listOf(target)).outcome shouldBe Outcome.Done
        while (driver.state.stack.isNotEmpty()) driver.bothPass()

        stats(driver, target) shouldBe (5 to 5)
        stats(driver, other) shouldBe (3 to 3)
        stats(driver, theirs) shouldBe (2 to 2)

        val latecomer = driver.putCreatureOnBattlefield(player, "Grizzly Bears")
        stats(driver, latecomer) shouldBe (2 to 2)
    }
})
