package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.roe.cards.CurseOfWizardry
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Curse of Wizardry (ROE #104) — "As this enchantment enters, choose a color. Whenever a
 * player casts a spell of the chosen color, that player loses 1 life."
 *
 * Proves the any-player cast trigger reads the color chosen on the Curse and that the
 * *caster* (not the Curse's controller) loses the life — including the controller themself.
 * The chosen color is injected directly; the EntersWithChoice(COLOR) path is covered elsewhere.
 */
class CurseOfWizardryScenarioTest : FunSpec({

    fun newGame(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(CurseOfWizardry))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 20, "Mountain" to 20), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val active = driver.activePlayer!!
        return Triple(driver, active, driver.getOpponent(active))
    }

    fun GameTestDriver.lifeOf(playerId: EntityId): Int =
        state.getEntity(playerId)?.get<LifeTotalComponent>()?.life ?: 0

    fun GameTestDriver.curseWithColor(controller: EntityId, color: Color) {
        val curse = putPermanentOnBattlefield(controller, "Curse of Wizardry")
        addComponent(curse, CastChoicesComponent(chosen = mapOf(ChoiceSlot.COLOR to ChoiceValue.ColorChoice(color))))
    }

    test("an opponent casting a spell of the chosen color loses 1 life") {
        val (driver, active, defender) = newGame()
        driver.curseWithColor(active, Color.RED)

        driver.passPriority(active)
        driver.giveMana(defender, Color.RED, 1)
        val bolt = driver.putCardInHand(defender, "Lightning Bolt")
        driver.castSpellWithTargets(defender, bolt, listOf(ChosenTarget.Player(active)))

        // Resolve the Curse trigger, which sits above the Bolt.
        driver.bothPass()
        driver.lifeOf(defender) shouldBe 19
        driver.lifeOf(active) shouldBe 20
    }

    test("the Curse's controller loses life for their own spells of the chosen color") {
        val (driver, active, defender) = newGame()
        driver.curseWithColor(active, Color.RED)

        driver.giveMana(active, Color.RED, 1)
        val bolt = driver.putCardInHand(active, "Lightning Bolt")
        driver.castSpellWithTargets(active, bolt, listOf(ChosenTarget.Player(defender)))

        driver.bothPass()
        driver.lifeOf(active) shouldBe 19
        driver.lifeOf(defender) shouldBe 20
    }

    test("spells of another color do not trigger it") {
        val (driver, active, defender) = newGame()
        driver.curseWithColor(active, Color.BLUE)

        driver.giveMana(active, Color.RED, 1)
        val bolt = driver.putCardInHand(active, "Lightning Bolt")
        driver.castSpellWithTargets(active, bolt, listOf(ChosenTarget.Player(defender)))

        driver.stackSize shouldBe 1
        driver.bothPass()
        driver.lifeOf(active) shouldBe 20
        driver.lifeOf(defender) shouldBe 17
    }
})
