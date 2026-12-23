package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.core.Concede
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.BlockTax
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * CR 509.2 — once blockers are declared, the *active* player gets priority. Triggers from the
 * declaration are already on the stack by then (CR 509.2a), and with several defending players
 * every one of them declares first (CR 802.4).
 */
class PriorityAfterBlocksTest : FunSpec({
    val tax = card("Priority Block Tax") {
        typeLine = "Enchantment"
        staticAbility { ability = BlockTax(DynamicAmounts.fixed(1)) }
    }
    val watchdog = card("Priority Watchdog") {
        manaCost = "{2}"
        typeLine = "Creature — Dog"
        power = 1
        toughness = 4
        triggeredAbility {
            trigger = Triggers.self.blocks()
            effect = Effects.GainLife(1)
        }
    }
    val sniper = card("Priority Sniper") {
        manaCost = "{2}"
        typeLine = "Creature — Archer"
        power = 1
        toughness = 4
        triggeredAbility {
            trigger = Triggers.self.blocks()
            val victim = target(TargetFilter.Creature)
            effect = Effects.DealDamage(1, victim)
        }
    }

    class Combat(val driver: GameTestDriver, val players: List<EntityId>, val attackers: List<EntityId>, val blocker: EntityId) {
        val active get() = players[0]
        val defender get() = players[1]
        fun blocks() = mapOf(blocker to listOf(attackers.first()))
    }

    /** The first player attacks each of [attacked] with a Centaur Courser; the game is at declare blockers. */
    fun combat(seats: Int = 2, attacked: List<Int> = listOf(1), blockerName: String = "Centaur Courser", taxed: Boolean = false): Combat {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(tax, watchdog, sniper))
        val players = d.initMultiplayer(decks = List(seats) { Deck.of("Mountain" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        if (taxed) {
            d.putPermanentOnBattlefield(players[0], tax.name)
            d.putPermanentOnBattlefield(players[1], "Mountain")
        }
        val attackers = attacked.map { d.putCreatureOnBattlefield(players[0], "Centaur Courser") }
        val blocker = d.putCreatureOnBattlefield(players[1], blockerName)
        attackers.forEach { d.removeSummoningSickness(it) }
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.submit(
            DeclareAttackers(players[0], attackers.zip(attacked.map { players[it] }).toMap())
        ).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.state.priorityPlayerId shouldBe players[attacked.min()]
        return Combat(d, players, attackers, blocker)
    }

    test("the active player acts first after a block, then the defending player") {
        val c = combat()
        c.driver.declareBlockers(c.defender, c.blocks()).error shouldBe null

        c.driver.state.step shouldBe Step.DECLARE_BLOCKERS
        c.driver.state.priorityPlayerId shouldBe c.active
        c.driver.passPriority(c.defender).error shouldNotBe null

        c.driver.passPriority(c.active).error shouldBe null
        c.driver.state.step shouldBe Step.DECLARE_BLOCKERS
        c.driver.state.priorityPlayerId shouldBe c.defender
        c.driver.state.getEntity(c.blocker)!!.has<DamageComponent>() shouldBe false

        c.driver.passPriority(c.defender).error shouldBe null
        c.driver.state.step shouldBe Step.COMBAT_DAMAGE
    }

    test("the active player acts first when no blockers are declared") {
        val c = combat()
        c.driver.declareNoBlockers(c.defender).error shouldBe null
        c.driver.state.priorityPlayerId shouldBe c.active
    }

    test("a block trigger is on the stack before the active player gets priority (CR 509.2a)") {
        val c = combat(blockerName = watchdog.name)
        c.driver.declareBlockers(c.defender, c.blocks()).error shouldBe null

        c.driver.state.stack.size shouldBe 1
        c.driver.state.priorityPlayerId shouldBe c.active
    }

    test("paying a block tax finishes the declaration and hands priority to the active player") {
        val c = combat(taxed = true)
        c.driver.declareBlockers(c.defender, c.blocks()).error shouldBe null
        c.driver.pendingDecision shouldNotBe null
        c.driver.submitManaAutoPayOrDecline(c.defender, true).error shouldBe null

        c.driver.pendingDecision shouldBe null
        c.driver.state.priorityPlayerId shouldBe c.active
    }

    test("declining a block tax leaves the declaration with the defending player") {
        val c = combat(taxed = true)
        c.driver.declareBlockers(c.defender, c.blocks()).error shouldBe null
        c.driver.submitManaAutoPayOrDecline(c.defender, false).error shouldBe null

        c.driver.state.priorityPlayerId shouldBe c.defender
        c.driver.passPriority(c.defender).error shouldNotBe null
        c.driver.declareNoBlockers(c.defender).error shouldBe null
        c.driver.state.priorityPlayerId shouldBe c.active
    }

    test("a taxed block still waits for the next defending player") {
        val c = combat(seats = 4, attacked = listOf(1, 3), taxed = true)
        c.driver.declareBlockers(c.players[1], c.blocks()).error shouldBe null
        c.driver.submitManaAutoPayOrDecline(c.players[1], true).error shouldBe null
        c.driver.state.priorityPlayerId shouldBe c.players[3]

        c.driver.declareNoBlockers(c.players[3]).error shouldBe null
        c.driver.state.priorityPlayerId shouldBe c.active
    }

    test("a defending player who leaves before declaring hands the round on, not to the next seat") {
        val c = combat(seats = 4, attacked = listOf(1, 2))
        c.driver.submit(DeclareBlockers(c.players[1], emptyMap())).error shouldBe null
        c.driver.state.priorityPlayerId shouldBe c.players[2]

        // The seat after the leaver isn't being attacked: the declarations are all in.
        c.driver.submit(Concede(c.players[2])).error shouldBe null
        c.driver.state.step shouldBe Step.DECLARE_BLOCKERS
        c.driver.state.priorityPlayerId shouldBe c.active
    }

    test("a player who leaves over their own block trigger doesn't skip a defender who still owes blocks") {
        val c = combat(seats = 4, attacked = listOf(1, 3), blockerName = sniper.name)
        c.driver.declareBlockers(c.players[1], c.blocks()).error shouldBe null
        c.driver.pendingDecision!!.playerId shouldBe c.players[1]

        c.driver.submit(Concede(c.players[1])).error shouldBe null
        c.driver.pendingDecision shouldBe null
        c.driver.state.priorityPlayerId shouldBe c.players[3]
    }

    test("a defending player who leaves early doesn't take the turn of one who still owes blocks") {
        val c = combat(seats = 4, attacked = listOf(1, 3))
        c.driver.submit(Concede(c.players[1])).error shouldBe null
        c.driver.state.priorityPlayerId shouldBe c.players[3]
        c.driver.submit(PassPriority(c.players[2])).error shouldNotBe null
    }
})
