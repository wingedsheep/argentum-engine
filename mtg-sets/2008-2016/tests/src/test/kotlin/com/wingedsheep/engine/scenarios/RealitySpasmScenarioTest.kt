package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.roe.cards.RealitySpasm
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Reality Spasm (ROE #81) — {X}{U}{U} Instant.
 *
 * Choose one — • Tap X target permanents. • Untap X target permanents.
 *
 * The first card to put an *exact* X target count (`targets(exactly = xValue)`) inside a modal
 * mode, so the tests pin that the per-mode count is read off the announced X: each mode acts on
 * exactly its X targets, and a cast offering fewer than X targets is refused.
 */
class RealitySpasmScenarioTest : FunSpec({

    val tapMode = 0
    val untapMode = 1

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(RealitySpasm))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.castSpasm(caster: EntityId, x: Int, mode: Int, targets: List<EntityId>): ExecutionResult {
        giveMana(caster, Color.BLUE, x + 2)
        val spell = putCardInHand(caster, "Reality Spasm")
        val chosen = targets.map { ChosenTarget.Permanent(it) }
        return submit(
            CastSpell(
                playerId = caster,
                cardId = spell,
                targets = chosen,
                chosenModes = listOf(mode),
                modeTargetsOrdered = listOf(chosen),
                xValue = x,
            )
        )
    }

    test("tap mode taps exactly the X chosen permanents") {
        val driver = newDriver()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)

        val bear = driver.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val land = driver.putLandOnBattlefield(opp, "Island")
        val bystander = driver.putCreatureOnBattlefield(opp, "Centaur Courser")

        driver.castSpasm(me, x = 2, mode = tapMode, targets = listOf(bear, land)).error shouldBe null
        driver.bothPass()

        driver.isTapped(bear) shouldBe true
        driver.isTapped(land) shouldBe true
        driver.isTapped(bystander) shouldBe false
    }

    test("untap mode untaps the X chosen permanents") {
        val driver = newDriver()
        val me = driver.activePlayer!!

        val landA = driver.putLandOnBattlefield(me, "Island")
        val landB = driver.putLandOnBattlefield(me, "Island")
        driver.tapPermanent(landA)
        driver.tapPermanent(landB)

        driver.castSpasm(me, x = 2, mode = untapMode, targets = listOf(landA, landB)).error shouldBe null
        driver.bothPass()

        driver.isTapped(landA) shouldBe false
        driver.isTapped(landB) shouldBe false
    }

    test("X target permanents means exactly X — fewer targets than X is refused") {
        val driver = newDriver()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)

        val bear = driver.putCreatureOnBattlefield(opp, "Grizzly Bears")

        driver.castSpasm(me, x = 2, mode = tapMode, targets = listOf(bear)).error shouldNotBe null
    }
})
