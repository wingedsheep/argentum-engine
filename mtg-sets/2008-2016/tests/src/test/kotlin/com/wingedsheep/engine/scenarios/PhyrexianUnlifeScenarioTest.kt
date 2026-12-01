package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.PhyrexianUnlife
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
 * Phyrexian Unlife (NPH #18): "You don't lose the game for having 0 or less life. As long as you
 * have 0 or less life, all damage is dealt to you as though its source had infect."
 *
 * Ruling: damage that takes you from positive life to 0 or less is ordinary life loss — including
 * all of one simultaneous combat damage step — and only later damage turns into poison counters.
 */
class PhyrexianUnlifeScenarioTest : FunSpec({

    val lifelinker = card("Unlife Test Lifelinker") {
        manaCost = "{1}{B}"
        typeLine = "Creature — Vampire"
        power = 2
        toughness = 2
        keywords(Keyword.LIFELINK)
        oracleText = "Lifelink"
    }

    fun setup(unlifeLife: Int): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + PhyrexianUnlife + lifelinker)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 30, "Plains" to 30), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val active = driver.activePlayer!!
        val unlifePlayer = driver.getOpponent(active)
        driver.putPermanentOnBattlefield(unlifePlayer, "Phyrexian Unlife")
        driver.setLifeTotal(unlifePlayer, unlifeLife)
        return Triple(driver, active, unlifePlayer)
    }

    fun GameTestDriver.poison(player: EntityId): Int =
        state.getEntity(player)?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0

    fun GameTestDriver.bolt(caster: EntityId, target: EntityId) {
        giveMana(caster, Color.RED, 1)
        val bolt = putCardInHand(caster, "Lightning Bolt")
        castSpellWithTargets(caster, bolt, listOf(ChosenTarget.Player(target))).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.attackUnblocked(attacker: EntityId, defender: EntityId, creatures: List<EntityId>) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(attacker, creatures, defender).error shouldBe null
        bothPass()
        declareNoBlockers(defender)
        bothPass()
        bothPass()
    }

    test("damage that takes you from positive life below 0 is life loss, and you don't lose") {
        val (driver, active, unlife) = setup(unlifeLife = 2)
        driver.bolt(active, unlife)

        driver.assertLifeTotal(unlife, -1)
        driver.poison(unlife) shouldBe 0
        driver.state.gameOver shouldBe false
    }

    test("at 0 or less life, noncombat damage gives poison counters instead of life loss") {
        val (driver, active, unlife) = setup(unlifeLife = 0)
        driver.bolt(active, unlife)

        driver.assertLifeTotal(unlife, 0)
        driver.poison(unlife) shouldBe 3
        driver.state.gameOver shouldBe false
    }

    test("one combat damage step that crosses 0 is all life loss — the gate is read before it") {
        val (driver, active, unlife) = setup(unlifeLife = 3)
        val creatures = List(2) {
            driver.putCreatureOnBattlefield(active, "Centaur Courser").also { driver.removeSummoningSickness(it) }
        }
        driver.attackUnblocked(active, unlife, creatures)

        driver.assertLifeTotal(unlife, -3)
        driver.poison(unlife) shouldBe 0
    }

    test("at 0 or less life, combat damage is poison, and lifelink still sees the damage") {
        val (driver, active, unlife) = setup(unlifeLife = -1)
        val vampire = driver.putCreatureOnBattlefield(active, "Unlife Test Lifelinker")
        driver.removeSummoningSickness(vampire)
        driver.attackUnblocked(active, unlife, listOf(vampire))

        driver.assertLifeTotal(unlife, -1)
        driver.poison(unlife) shouldBe 2
        driver.assertLifeTotal(active, 22)
    }

    test("damage to the Unlife player's creatures is unaffected") {
        val (driver, active, unlife) = setup(unlifeLife = 0)
        val bear = driver.putCreatureOnBattlefield(unlife, "Centaur Courser")
        driver.giveMana(active, Color.RED, 1)
        val bolt = driver.putCardInHand(active, "Lightning Bolt")
        driver.castSpellWithTargets(active, bolt, listOf(ChosenTarget.Permanent(bear))).error shouldBe null
        driver.bothPass()

        // Lightning Bolt's 3 damage is marked as ordinary damage and kills the 3/3 — not -1/-1 counters.
        driver.findPermanent(unlife, "Centaur Courser") shouldBe null
    }
})
