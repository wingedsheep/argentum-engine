package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.DamageUnpreventableThisTurnComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Phytohydra (RAV) — "If damage would be dealt to this creature, put that many +1/+1 counters on it
 * instead." An "instead" replacement (`ReplaceDamageWith` + `AddDynamicCounters(wouldBeDamage())`):
 * the damage is never dealt, damage that can't be prevented is replaced too (ruling), and the
 * counters are a placement Hardened Scales modifies.
 */
class PhytohydraScenarioTest : FunSpec({

    fun newGame(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val you = driver.activePlayer!!
        return Triple(driver, you, driver.getOpponent(you))
    }

    fun GameTestDriver.bolt(player: EntityId, target: EntityId) {
        giveMana(player, Color.RED, 1)
        val bolt = putCardInHand(player, "Lightning Bolt")
        castSpellWithTargets(player, bolt, listOf(ChosenTarget.Permanent(target))).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.counters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun GameTestDriver.damage(id: EntityId): Int = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    test("damage becomes that many +1/+1 counters and is never dealt") {
        val (driver, you, _) = newGame()
        val hydra = driver.putCreatureOnBattlefield(you, "Phytohydra") // 1/1

        driver.bolt(you, hydra)

        driver.damage(hydra) shouldBe 0
        driver.counters(hydra) shouldBe 3
        driver.state.projectedState.getToughness(hydra) shouldBe 4
        driver.state.getBattlefield().contains(hydra) shouldBe true
    }

    test("damage that can't be prevented is still replaced by counters") {
        val (driver, you, _) = newGame()
        val hydra = driver.putCreatureOnBattlefield(you, "Phytohydra")
        driver.replaceState(driver.state.updateEntity(hydra) { it.with(DamageUnpreventableThisTurnComponent) })

        driver.bolt(you, hydra)

        driver.damage(hydra) shouldBe 0
        driver.counters(hydra) shouldBe 3
    }

    test("the counters are a placement Hardened Scales adds to") {
        val (driver, you, _) = newGame()
        driver.putPermanentOnBattlefield(you, "Hardened Scales")
        val hydra = driver.putCreatureOnBattlefield(you, "Phytohydra")

        driver.bolt(you, hydra)

        driver.counters(hydra) shouldBe 4
    }

    test("combat damage from a blocker becomes counters and the Hydra survives") {
        val (driver, you, opponent) = newGame()
        val hydra = driver.putCreatureOnBattlefield(you, "Phytohydra")
        driver.removeSummoningSickness(hydra)
        val blocker = driver.putCreatureOnBattlefield(opponent, "Centaur Courser") // 3/3

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(you, listOf(hydra), defendingPlayer = opponent).error shouldBe null
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(hydra)))
        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        driver.state.getBattlefield().contains(hydra) shouldBe true
        driver.damage(hydra) shouldBe 0
        driver.counters(hydra) shouldBe 3
    }
})
