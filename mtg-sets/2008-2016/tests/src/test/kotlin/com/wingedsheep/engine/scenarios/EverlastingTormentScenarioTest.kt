package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.EverlastingTorment
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Everlasting Torment (SHM #186): "Players can't gain life. Damage can't be prevented. All damage is
 * dealt as though its source had wither."
 */
class EverlastingTormentScenarioTest : FunSpec({

    val lifelinker = card("Torment Test Lifelinker") {
        manaCost = "{1}{B}"
        typeLine = "Creature — Vampire"
        power = 2
        toughness = 2
        keywords(Keyword.LIFELINK)
        oracleText = "Lifelink"
    }

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + EverlastingTorment + lifelinker)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 30, "Plains" to 30), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val active = driver.activePlayer!!
        val opponent = driver.getOpponent(active)
        driver.putPermanentOnBattlefield(opponent, "Everlasting Torment")
        return Triple(driver, active, opponent)
    }

    test("a spell's damage to a creature becomes -1/-1 counters") {
        val (driver, active, opponent) = setup()
        val force = driver.putCreatureOnBattlefield(opponent, "Force of Nature")
        driver.giveMana(active, Color.RED, 1)
        val bolt = driver.putCardInHand(active, "Lightning Bolt")
        driver.castSpellWithTargets(active, bolt, listOf(ChosenTarget.Permanent(force))).error shouldBe null
        driver.bothPass()

        driver.state.getEntity(force)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 3
        (driver.state.getEntity(force)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
        driver.state.projectedState.getToughness(force) shouldBe 2
    }

    test("lifelink damage to a player is still dealt as life loss, but no life is gained") {
        val (driver, active, opponent) = setup()
        val vampire = driver.putCreatureOnBattlefield(active, "Torment Test Lifelinker")
        driver.removeSummoningSickness(vampire)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(active, listOf(vampire), opponent).error shouldBe null
        driver.bothPass()
        driver.declareNoBlockers(opponent)
        driver.bothPass()
        driver.bothPass()

        driver.assertLifeTotal(opponent, 18)
        driver.assertLifeTotal(active, 20)
    }
})
