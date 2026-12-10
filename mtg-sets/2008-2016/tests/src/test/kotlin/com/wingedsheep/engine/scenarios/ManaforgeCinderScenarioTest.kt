package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.ManaforgeCinder
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Manaforge Cinder ({B/R} Creature — Elemental Shaman 1/1):
 * {1}: Add {B} or {R}. Activate no more than three times each turn.
 *
 * The first card to put a per-turn activation cap on a *mana* ability. Mana abilities skip the
 * stack and are activated through their own enumerator, so what is pinned here is that the cap
 * still holds there: three activations — of either colour, since it is one ability — and then
 * neither the legal-action list nor a submitted activation lets a fourth through.
 */
class ManaforgeCinderScenarioTest : FunSpec({

    val abilityId = ManaforgeCinder.activatedAbilities.first().id

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(ManaforgeCinder)
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        return driver
    }

    fun pool(driver: GameTestDriver, player: EntityId): ManaPoolComponent =
        driver.state.getEntity(player)?.get<ManaPoolComponent>() ?: ManaPoolComponent()

    fun activate(driver: GameTestDriver, player: EntityId, cinder: EntityId, color: Color) =
        driver.submit(ActivateAbility(player, cinder, abilityId, manaColorChoice = color))

    fun offered(driver: GameTestDriver, player: EntityId, cinder: EntityId): Boolean =
        driver.legalActions(player).any { (it.action as? ActivateAbility)?.sourceId == cinder }

    test("turns {1} into black or red mana") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val cinder = driver.putCreatureOnBattlefield(me, "Manaforge Cinder")

        driver.giveColorlessMana(me, 2)
        activate(driver, me, cinder, Color.BLACK).outcome shouldBe Outcome.Done
        activate(driver, me, cinder, Color.RED).outcome shouldBe Outcome.Done

        pool(driver, me).black shouldBe 1
        pool(driver, me).red shouldBe 1
        pool(driver, me).colorless shouldBe 0
    }

    test("can't be activated a fourth time in the same turn") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val cinder = driver.putCreatureOnBattlefield(me, "Manaforge Cinder")

        driver.giveColorlessMana(me, 4)
        activate(driver, me, cinder, Color.BLACK).outcome shouldBe Outcome.Done
        activate(driver, me, cinder, Color.RED).outcome shouldBe Outcome.Done
        activate(driver, me, cinder, Color.BLACK).outcome shouldBe Outcome.Done

        withClue("the cap counts the single ability, whichever colour each activation made") {
            offered(driver, me, cinder) shouldBe false
        }
        activate(driver, me, cinder, Color.RED).outcome shouldNotBe Outcome.Done

        pool(driver, me).black shouldBe 2
        pool(driver, me).red shouldBe 1
        withClue("the rejected fourth activation spent nothing") {
            pool(driver, me).colorless shouldBe 1
        }
    }
})
