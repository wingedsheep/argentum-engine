package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Moonlace
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Moonlace — "Target spell or permanent becomes colorless."
 *
 * The color change has no duration. A permanent stays colorless past end of turn; a permanent
 * spell keeps the effect as it resolves, so the permanent it becomes enters colorless and stays
 * that way (the 2006-09-25 ruling).
 */
class MoonlaceScenarioTest : FunSpec({

    fun newGame(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(Moonlace))
        driver.initMirrorMatch(Deck.of("Island" to 30, "Forest" to 30))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to driver.activePlayer!!
    }

    test("a permanent becomes colorless indefinitely") {
        val (driver, player) = newGame()
        val bears = driver.putCreatureOnBattlefield(player, "Grizzly Bears")
        driver.state.projectedState.colorsOf(bears) shouldBe setOf("GREEN")

        val lace = driver.putCardInHand(player, "Moonlace")
        driver.giveMana(player, Color.BLUE, 1)
        driver.castSpell(player, lace, listOf(bears)).error shouldBe null
        driver.bothPass().error shouldBe null

        driver.state.projectedState.colorsOf(bears) shouldBe emptySet()

        // No "until end of turn" — still colorless on the next turn.
        driver.passPriorityUntil(Step.END)
        driver.passPriorityUntil(Step.UPKEEP)
        driver.state.projectedState.colorsOf(bears) shouldBe emptySet()
    }

    test("a creature spell made colorless enters the battlefield colorless and stays colorless") {
        val (driver, player) = newGame()

        val bears = driver.putCardInHand(player, "Grizzly Bears")
        driver.giveMana(player, Color.GREEN, 2)
        driver.castSpell(player, bears).error shouldBe null
        driver.state.stack.contains(bears) shouldBe true
        driver.state.projectedState.colorsOf(bears) shouldBe setOf("GREEN")

        val lace = driver.putCardInHand(player, "Moonlace")
        driver.giveMana(player, Color.BLUE, 1)
        driver.castSpellWithTargets(player, lace, listOf(ChosenTarget.Spell(bears))).error shouldBe null
        driver.bothPass().error shouldBe null // resolve Moonlace only

        driver.state.stack.contains(bears) shouldBe true
        driver.state.projectedState.colorsOf(bears) shouldBe emptySet()

        driver.bothPass().error shouldBe null // resolve Grizzly Bears
        driver.state.getBattlefield().contains(bears) shouldBe true
        driver.state.projectedState.colorsOf(bears) shouldBe emptySet()

        driver.passPriorityUntil(Step.END)
        driver.passPriorityUntil(Step.UPKEEP)
        driver.state.projectedState.colorsOf(bears) shouldBe emptySet()
    }
})
