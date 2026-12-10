package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AsThoughDamageRecipients
import com.wingedsheep.sdk.scripting.DamageAsThoughSourceHad
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [DamageAsThoughSourceHad]: "all damage is dealt [to you] as though its source had wither/infect".
 * The damage keeps its source and is still dealt; only its result changes (CR 120.3b, 120.3d). The
 * wither form puts -1/-1 counters on creatures, placed by the source's controller (CR 702.80a), and
 * leaves damage to players alone; the infect form also turns damage to players into poison
 * (CR 702.90b). The sources never gain the keyword.
 */
class DamageAsThoughSourceHadTest : FunSpec({

    val allWither = card("As-Though Wither Static") {
        manaCost = "{2}"
        typeLine = "Enchantment"
        staticAbility { ability = DamageAsThoughSourceHad(Keyword.WITHER) }
    }
    val youWither = card("As-Though Wither To You Static") {
        manaCost = "{2}"
        typeLine = "Enchantment"
        staticAbility { ability = DamageAsThoughSourceHad(Keyword.WITHER, AsThoughDamageRecipients.YOU) }
    }
    val allInfect = card("As-Though Infect Static") {
        manaCost = "{2}"
        typeLine = "Enchantment"
        staticAbility { ability = DamageAsThoughSourceHad(Keyword.INFECT) }
    }

    fun setup(static: String?): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + allWither + youWither + allInfect)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 30, "Plains" to 30), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val active = driver.activePlayer!!
        val opponent = driver.getOpponent(active)
        if (static != null) driver.putPermanentOnBattlefield(opponent, static)
        return Triple(driver, active, opponent)
    }

    fun GameTestDriver.minusCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.MINUS_ONE_MINUS_ONE) ?: 0

    fun GameTestDriver.marked(id: EntityId): Int = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    fun GameTestDriver.poison(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0

    fun GameTestDriver.bolt(caster: EntityId, target: ChosenTarget) {
        giveMana(caster, Color.RED, 1)
        val bolt = putCardInHand(caster, "Lightning Bolt")
        castSpellWithTargets(caster, bolt, listOf(target)).error shouldBe null
        bothPass()
    }

    test("a spell's damage to a creature is dealt as -1/-1 counters, put there by the spell's controller") {
        val (driver, active, opponent) = setup("As-Though Wither Static")
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        driver.giveMana(active, Color.RED, 1)
        val bolt = driver.putCardInHand(active, "Lightning Bolt")
        driver.castSpellWithTargets(active, bolt, listOf(ChosenTarget.Permanent(courser))).error shouldBe null
        val result = driver.bothPass()

        // 3 -1/-1 counters on a 3/3: it dies to the counters, not to marked damage.
        driver.findPermanent(opponent, "Centaur Courser") shouldBe null
        val placed = driver.events.filterIsInstance<CountersAddedEvent>()
            .single { it.counterType == CounterType.MINUS_ONE_MINUS_ONE }
        placed.amount shouldBe 3
        placed.placedBy shouldBe active
        result.error shouldBe null
    }

    test("smaller damage leaves counters and no marked damage, so it outlasts the turn") {
        val (driver, active, opponent) = setup("As-Though Wither Static")
        val force = driver.putCreatureOnBattlefield(opponent, "Force of Nature")
        val courser = driver.putCreatureOnBattlefield(active, "Centaur Courser")
        driver.removeSummoningSickness(courser)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(active, listOf(courser), opponent).error shouldBe null
        driver.bothPass()
        driver.declareBlockers(opponent, mapOf(force to listOf(courser))).error shouldBe null
        driver.bothPass()
        driver.bothPass()

        // Combat damage both ways takes wither's form: the 3/3 attacker puts three counters on the
        // 5/5 blocker, which survives as a 2/2; the blocker's five counters kill the 3/3.
        driver.minusCounters(force) shouldBe 3
        driver.marked(force) shouldBe 0
        driver.findPermanent(active, "Centaur Courser") shouldBe null
    }

    test("damage to a player is ordinary life loss under the wither form") {
        val (driver, active, opponent) = setup("As-Though Wither Static")
        driver.bolt(active, ChosenTarget.Player(opponent))

        driver.assertLifeTotal(opponent, 17)
        driver.poison(opponent) shouldBe 0
    }

    test("the sources don't gain wither") {
        val (driver, active, _) = setup("As-Though Wither Static")
        val scout = driver.putCreatureOnBattlefield(active, "Test Goblin Scout")
        driver.state.projectedState.hasKeyword(scout, Keyword.WITHER) shouldBe false
    }

    test("without the static, the same damage is marked normally") {
        val (driver, active, opponent) = setup(null)
        val force = driver.putCreatureOnBattlefield(opponent, "Force of Nature")
        driver.bolt(active, ChosenTarget.Permanent(force))

        driver.minusCounters(force) shouldBe 0
        driver.marked(force) shouldBe 3
    }

    test("a YOU-scoped wither form reaches only the player, so its controller's creatures are dealt damage normally") {
        val (driver, active, opponent) = setup("As-Though Wither To You Static")
        val force = driver.putCreatureOnBattlefield(opponent, "Force of Nature")
        driver.bolt(active, ChosenTarget.Permanent(force))

        driver.minusCounters(force) shouldBe 0
        driver.marked(force) shouldBe 3
    }

    test("the all-recipient infect form gives every player poison and every creature -1/-1 counters") {
        val (driver, active, opponent) = setup("As-Though Infect Static")
        driver.bolt(active, ChosenTarget.Player(active))
        driver.assertLifeTotal(active, 20)
        driver.poison(active) shouldBe 3

        val force = driver.putCreatureOnBattlefield(active, "Force of Nature")
        driver.bolt(active, ChosenTarget.Permanent(force))
        driver.minusCounters(force) shouldBe 3
        driver.marked(force) shouldBe 0
        driver.poison(opponent) shouldBe 0
    }
})
