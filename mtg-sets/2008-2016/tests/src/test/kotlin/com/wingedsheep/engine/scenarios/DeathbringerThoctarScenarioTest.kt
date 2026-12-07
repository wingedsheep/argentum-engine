package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.DeathbringerThoctar
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Deathbringer Thoctar (Alara Reborn #36) — {4}{B}{R} Creature — Zombie Beast 3/3.
 *
 * "Whenever another creature dies, you may put a +1/+1 counter on this creature.
 * Remove a +1/+1 counter from this creature: It deals 1 damage to any target."
 */
class DeathbringerThoctarScenarioTest : FunSpec({

    fun GameTestDriver.plusOneCounters(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    test("another creature dying grows it, and the counter pays for 1 damage") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + DeathbringerThoctar)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val thoctar = driver.putCreatureOnBattlefield(me, "Deathbringer Thoctar")
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        // Without a counter, the ability can't be activated.
        val abilityId = DeathbringerThoctar.activatedAbilities.first().id
        driver.submit(
            ActivateAbility(me, thoctar, abilityId, targets = listOf(ChosenTarget.Player(opponent)))
        ).outcome shouldNotBe Outcome.Done

        val bolt = driver.putCardInHand(me, "Lightning Bolt")
        driver.giveMana(me, Color.RED, 1)
        driver.castSpell(me, bolt, listOf(bears)).outcome shouldBe Outcome.Done
        driver.bothPass() // Bolt resolves; the Bears die -> the Thoctar trigger goes on the stack
        driver.bothPass() // the trigger resolves -> may

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(me, true)
        driver.plusOneCounters(thoctar) shouldBe 1
        driver.state.projectedState.getPower(thoctar) shouldBe 4

        driver.submit(
            ActivateAbility(me, thoctar, abilityId, targets = listOf(ChosenTarget.Player(opponent)))
        ).outcome shouldBe Outcome.Done
        driver.plusOneCounters(thoctar) shouldBe 0
        driver.bothPass()

        driver.getLifeTotal(opponent) shouldBe 19
    }
})
