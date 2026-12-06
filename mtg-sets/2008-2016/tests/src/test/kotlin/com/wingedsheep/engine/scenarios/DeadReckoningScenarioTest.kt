package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.DeadReckoning
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Dead Reckoning — {1}{B}{B} Sorcery.
 *   "You may put target creature card from your graveyard on top of your library. If you do,
 *    Dead Reckoning deals damage equal to that card's power to target creature."
 *
 * Covers the "you may … if you do" gate: accepting moves the card to the top of the library and
 * deals damage equal to its power; declining leaves the card in the graveyard and deals none.
 */
class DeadReckoningScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(DeadReckoning)
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun castDeadReckoning(driver: GameTestDriver, player: EntityId, graveyardCard: EntityId, damageTarget: EntityId) {
        val spell = driver.putCardInHand(player, "Dead Reckoning")
        driver.giveMana(player, Color.BLACK, 3)
        driver.submit(
            CastSpell(
                player, spell,
                targets = listOf(
                    ChosenTarget.Card(graveyardCard, player, Zone.GRAVEYARD),
                    ChosenTarget.Permanent(damageTarget)
                ),
                paymentStrategy = PaymentStrategy.FromPool
            )
        ).outcome shouldBe Outcome.Done
        driver.bothPass()
    }

    test("accepting puts the card on top of the library and deals damage equal to its power") {
        val driver = createDriver()
        val player = driver.activePlayer!!
        val opponent = driver.state.turnOrder.first { it != player }

        // Force of Nature is a 5/5; Centaur Courser is a 3/3.
        val graveyardCreature = driver.putCardInGraveyard(player, "Force of Nature")
        val damageTarget = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        castDeadReckoning(driver, player, graveyardCreature, damageTarget)
        driver.submitYesNo(player, true)

        driver.state.getZone(ZoneKey(player, Zone.LIBRARY)).first() shouldBe graveyardCreature
        driver.state.getZone(ZoneKey(player, Zone.GRAVEYARD)).contains(graveyardCreature) shouldBe false
        driver.state.getBattlefield().contains(damageTarget) shouldBe false
    }

    test("declining leaves the card in the graveyard and deals no damage") {
        val driver = createDriver()
        val player = driver.activePlayer!!
        val opponent = driver.state.turnOrder.first { it != player }

        val graveyardCreature = driver.putCardInGraveyard(player, "Force of Nature")
        val damageTarget = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        castDeadReckoning(driver, player, graveyardCreature, damageTarget)
        driver.submitYesNo(player, false)

        driver.state.getZone(ZoneKey(player, Zone.GRAVEYARD)).contains(graveyardCreature) shouldBe true
        driver.state.getBattlefield().contains(damageTarget) shouldBe true
        (driver.state.getEntity(damageTarget)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
    }
})
