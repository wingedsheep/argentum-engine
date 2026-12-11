package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.ObsidianBattleAxe
import com.wingedsheep.mtg.sets.definitions.p02.cards.GoblinPiker
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Obsidian Battle-Axe (MOR #144) — "Equipped creature gets +2/+1 and has haste. / Whenever a
 * Warrior creature enters, you may attach this Equipment to it. / Equip {3}"
 *
 * Pins that the trigger fires for any Warrior — including an opponent's, which the Axe may be
 * attached to while its controller keeps the Axe (ruling) — and not for a non-Warrior.
 */
class ObsidianBattleAxeScenarioTest : FunSpec({

    fun newGame(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(ObsidianBattleAxe, GoblinPiker))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    /** Casts [name] and passes priority until the Axe's may-decision appears or the stack is empty. */
    fun GameTestDriver.castCreature(caster: EntityId, name: String, color: Color): EntityId {
        val card = putCardInHand(caster, name)
        giveMana(caster, color, 2)
        castSpell(caster, card).error shouldBe null
        var guard = 0
        while (pendingDecision == null && stackSize > 0 && guard++ < 20) {
            passPriority(state.priorityPlayerId!!)
        }
        return card
    }

    fun GameTestDriver.attachedTo(equipment: EntityId): EntityId? =
        state.getEntity(equipment)?.get<AttachedToComponent>()?.targetId

    test("a Warrior you cast can pick up the Axe and gets +2/+1 and haste") {
        val driver = newGame()
        val me = driver.player1
        val axe = driver.putPermanentOnBattlefield(me, "Obsidian Battle-Axe")

        val piker = driver.castCreature(me, "Goblin Piker", Color.RED)
        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe me
        driver.submitYesNo(me, true)

        withClue("The Axe is attached to the Piker, a 2/1 that becomes 4/2 with haste") {
            driver.attachedTo(axe) shouldBe piker
            driver.state.projectedState.getPower(piker) shouldBe 4
            driver.state.projectedState.getToughness(piker) shouldBe 2
            driver.state.projectedState.hasKeyword(piker, Keyword.HASTE) shouldBe true
        }
    }

    test("an opponent's Warrior triggers it too, and the Axe's controller may attach it there") {
        val driver = newGame()
        val me = driver.player1
        val opponent = driver.player2
        val axe = driver.putPermanentOnBattlefield(me, "Obsidian Battle-Axe")
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)

        val piker = driver.castCreature(opponent, "Goblin Piker", Color.RED)
        withClue("The Axe's controller, not the Warrior's, makes the choice") {
            driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe me
        }
        driver.submitYesNo(me, true)

        withClue("The Axe equips the opponent's Piker but stays under its controller's control") {
            driver.attachedTo(axe) shouldBe piker
            driver.getController(axe) shouldBe me
            driver.getController(piker) shouldBe opponent
            driver.state.projectedState.getPower(piker) shouldBe 4
            driver.state.projectedState.hasKeyword(piker, Keyword.HASTE) shouldBe true
        }
    }

    test("declining leaves the Axe unattached, and a non-Warrior doesn't trigger it") {
        val driver = newGame()
        val me = driver.player1
        val axe = driver.putPermanentOnBattlefield(me, "Obsidian Battle-Axe")

        driver.castCreature(me, "Goblin Piker", Color.RED)
        driver.submitYesNo(me, false)
        driver.attachedTo(axe) shouldBe null

        val bears = driver.castCreature(me, "Grizzly Bears", Color.GREEN)
        withClue("Grizzly Bears isn't a Warrior: no trigger, no decision") {
            driver.pendingDecision shouldBe null
            driver.getCardName(bears) shouldBe "Grizzly Bears"
            driver.attachedTo(axe) shouldBe null
        }
    }
})
