package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.rav.cards.LightningHelix
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ParadisePlume
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Paradise Plume (TSP #260) — "As this artifact enters, choose a color. Whenever a player casts a
 * spell of the chosen color, you may gain 1 life. {T}: Add one mana of the chosen color."
 */
class ParadisePlumeScenarioTest : FunSpec({

    fun newGame(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(ParadisePlume, LightningHelix))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 20, "Mountain" to 20), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val active = driver.activePlayer!!
        return Triple(driver, active, driver.getOpponent(active))
    }

    fun GameTestDriver.plume(controller: EntityId, color: Color): EntityId {
        val plume = putPermanentOnBattlefield(controller, "Paradise Plume")
        addComponent(plume, CastChoicesComponent(chosen = mapOf(ChoiceSlot.COLOR to ChoiceValue.ColorChoice(color))))
        return plume
    }

    fun GameTestDriver.pool(player: EntityId): ManaPoolComponent =
        state.getEntity(player)?.get<ManaPoolComponent>() ?: ManaPoolComponent()

    fun tapForMana(player: EntityId, plume: EntityId) = ActivateAbility(
        playerId = player,
        sourceId = plume,
        abilityId = ParadisePlume.activatedAbilities[0].id,
        paymentStrategy = PaymentStrategy.FromPool,
    )

    test("the color chosen as it enters is the color it taps for") {
        val (driver, active, _) = newGame()
        driver.giveColorlessMana(active, 4)
        driver.castSpell(active, driver.putCardInHand(active, "Paradise Plume")).outcome shouldBe Outcome.Done
        driver.bothPass()

        val decision = driver.pendingDecision.shouldBeInstanceOf<ChooseColorDecision>()
        driver.submitDecision(active, ColorChosenResponse(decision.id, Color.GREEN))

        val plume = driver.findPermanent(active, "Paradise Plume")!!
        driver.submitSuccess(tapForMana(active, plume))

        driver.isTapped(plume) shouldBe true
        driver.pool(active).green shouldBe 1
    }

    test("auto-payment taps it for the chosen color, and that spell still triggers it") {
        val (driver, active, defender) = newGame()
        val plume = driver.plume(active, Color.RED)

        val bolt = driver.putCardInHand(active, "Lightning Bolt")
        driver.castSpell(active, bolt, listOf(defender)).outcome shouldBe Outcome.Done
        driver.isTapped(plume) shouldBe true

        driver.bothPass()
        driver.submitYesNo(active, true)
        driver.getLifeTotal(active) shouldBe 21
        // The trigger resolved first; the Bolt is still on the stack.
        driver.getLifeTotal(defender) shouldBe 20
        driver.stackSize shouldBe 1
    }

    test("auto-payment cannot use it for another color") {
        val (driver, active, defender) = newGame()
        val plume = driver.plume(active, Color.BLUE)

        val bolt = driver.putCardInHand(active, "Lightning Bolt")
        (driver.castSpell(active, bolt, listOf(defender)).outcome is Outcome.Done) shouldBe false
        driver.isTapped(plume) shouldBe false
    }

    test("an opponent's spell of the chosen color lets the Plume's controller gain the life") {
        val (driver, active, defender) = newGame()
        driver.plume(active, Color.RED)

        driver.passPriority(active)
        driver.giveMana(defender, Color.RED, 1)
        val bolt = driver.putCardInHand(defender, "Lightning Bolt")
        driver.castSpell(defender, bolt, listOf(defender)).outcome shouldBe Outcome.Done
        driver.bothPass()

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe active
        driver.submitYesNo(active, true)
        driver.getLifeTotal(active) shouldBe 21
        driver.getLifeTotal(defender) shouldBe 20
    }

    test("the life gain may be declined") {
        val (driver, active, defender) = newGame()
        driver.plume(active, Color.RED)

        driver.giveMana(active, Color.RED, 1)
        val bolt = driver.putCardInHand(active, "Lightning Bolt")
        driver.castSpell(active, bolt, listOf(defender)).outcome shouldBe Outcome.Done
        driver.bothPass()
        driver.submitYesNo(active, false)

        driver.getLifeTotal(active) shouldBe 20
        driver.stackSize shouldBe 1
    }

    test("a multicolored spell that includes the chosen color triggers it once") {
        val (driver, active, defender) = newGame()
        driver.plume(active, Color.WHITE)

        driver.giveMana(active, Color.RED, 1)
        driver.giveMana(active, Color.WHITE, 1)
        val helix = driver.putCardInHand(active, "Lightning Helix")
        driver.castSpell(active, helix, listOf(defender)).outcome shouldBe Outcome.Done

        driver.stackSize shouldBe 2
        driver.bothPass()
        driver.submitYesNo(active, true)
        driver.getLifeTotal(active) shouldBe 21
    }

    test("spells of another color and colorless spells do not trigger it") {
        val (driver, active, defender) = newGame()
        driver.plume(active, Color.BLUE)

        driver.giveMana(active, Color.RED, 1)
        val bolt = driver.putCardInHand(active, "Lightning Bolt")
        driver.castSpell(active, bolt, listOf(defender)).outcome shouldBe Outcome.Done
        driver.stackSize shouldBe 1
        driver.bothPass()

        driver.giveColorlessMana(active, 2)
        val golem = driver.putCardInHand(active, "Artifact Creature")
        driver.castSpell(active, golem).outcome shouldBe Outcome.Done
        driver.stackSize shouldBe 1
    }

    test("with no color chosen it neither triggers on a colorless spell nor makes mana") {
        val (driver, active, _) = newGame()
        val plume = driver.putPermanentOnBattlefield(active, "Paradise Plume")

        driver.giveColorlessMana(active, 2)
        val golem = driver.putCardInHand(active, "Artifact Creature")
        driver.castSpell(active, golem).outcome shouldBe Outcome.Done
        driver.stackSize shouldBe 1

        driver.submit(tapForMana(active, plume))
        val pool = driver.pool(active)
        listOf(pool.white, pool.blue, pool.black, pool.red, pool.green, pool.colorless).sum() shouldBe 0
    }
})
