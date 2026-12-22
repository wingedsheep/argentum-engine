package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lea.cards.ProdigalSorcerer
import com.wingedsheep.mtg.sets.definitions.tsp.cards.TemporalIsolation
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Temporal Isolation (TSP #43): a flash Aura that grants shadow and prevents all damage the
 * enchanted creature would deal — combat or not — but none of the damage dealt to it.
 */
class TemporalIsolationScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(TemporalIsolation, ProdigalSorcerer))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Triple(driver, me, driver.getOpponent(me))
    }

    /** [caster], who must have priority, casts Temporal Isolation on [creature] and it resolves. */
    fun GameTestDriver.isolate(caster: EntityId, creature: EntityId) {
        val aura = putCardInHand(caster, "Temporal Isolation")
        giveMana(caster, Color.WHITE, 2)
        castSpell(caster, aura, listOf(creature)).error shouldBe null
        bothPass()
        findPermanent(caster, "Temporal Isolation") shouldBe aura
        state.projectedState.hasKeyword(creature, Keyword.SHADOW) shouldBe true
    }

    fun GameTestDriver.creature(player: EntityId, name: String): EntityId =
        putCreatureOnBattlefield(player, name).also { removeSummoningSickness(it) }

    test("flashed in response to a ping, it prevents that noncombat damage") {
        val (driver, me, opponent) = setup()
        val pinger = driver.creature(me, "Prodigal Sorcerer")

        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = pinger,
                abilityId = ProdigalSorcerer.activatedAbilities[0].id,
                targets = listOf(ChosenTarget.Player(opponent))
            )
        )
        driver.passPriority(me)
        driver.isolate(opponent, pinger)
        withClue("the ping is still on the stack") { driver.state.stack.size shouldBe 1 }

        driver.bothPass()
        driver.state.stack.size shouldBe 0
        driver.getLifeTotal(opponent) shouldBe 20
    }

    test("an enchanted attacker can't be blocked by a creature without shadow and deals no combat damage") {
        val (driver, me, opponent) = setup()
        val attacker = driver.creature(me, "Centaur Courser")
        val blocker = driver.creature(opponent, "Centaur Courser")
        driver.isolate(me, attacker)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(attacker), opponent).error shouldBe null
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(attacker))).error shouldNotBe null

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        withClue("3 unblocked combat damage was prevented") {
            driver.getLifeTotal(opponent) shouldBe 20
        }
    }

    test("an enchanted creature can't block a creature without shadow") {
        val (driver, me, opponent) = setup()
        val attacker = driver.creature(me, "Centaur Courser")
        val blocker = driver.creature(opponent, "Centaur Courser")
        driver.isolate(me, blocker)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(attacker), opponent).error shouldBe null
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(attacker))).error shouldNotBe null

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getLifeTotal(opponent) shouldBe 17
    }

    test("flashed onto a blocked attacker, it stays blocked, deals nothing and still takes damage") {
        val (driver, me, opponent) = setup()
        val attacker = driver.creature(me, "Centaur Courser")
        val blocker = driver.creature(opponent, "Centaur Courser")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(attacker), opponent).error shouldBe null
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(attacker))).error shouldBe null
        driver.passPriority(me)
        driver.isolate(opponent, attacker)

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        withClue("the blocker's 3 damage killed the enchanted 3/3") {
            driver.findPermanent(me, "Centaur Courser") shouldBe null
        }
        withClue("the attacker's 3 damage to the blocker was prevented") {
            driver.findPermanent(opponent, "Centaur Courser") shouldBe blocker
        }
        driver.getLifeTotal(opponent) shouldBe 20
        withClue("the Aura fell off with its creature") {
            driver.findPermanent(opponent, "Temporal Isolation") shouldBe null
        }
    }
})
