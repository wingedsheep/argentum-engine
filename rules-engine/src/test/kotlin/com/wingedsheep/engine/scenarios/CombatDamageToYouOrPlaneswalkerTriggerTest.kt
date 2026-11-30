package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.event.TriggerDetector
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * `OneOrMoreDealCombatDamageToYouEvent(orPlaneswalkersYouControl = true)` — "whenever combat damage
 * is dealt to you or a planeswalker you control" (Vengeful Pharaoh).
 *
 * Pins the batching the card's rulings spell out: several creatures hitting you fire it once;
 * damage to you *and* a planeswalker you control at once fires it twice (once per recipient), and
 * each damaged planeswalker gets its own firing; damage to an opponent's planeswalker never counts;
 * the default (no axis) still ignores planeswalkers. And, for an ability that functions from the
 * graveyard: a card the same combat damage put into the graveyard doesn't trigger, while one that
 * was already there does; a battlefield-only batch trigger never fires from the graveyard.
 */
class CombatDamageToYouOrPlaneswalkerTriggerTest : FunSpec({

    val watcher = card("Test Walker Damage Watch") {
        manaCost = "{2}"; typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToYou(orPlaneswalkersYouControl = true)
            effect = Effects.GainLife(1)
        }
    }
    val youOnlyWatcher = card("Test You Only Damage Watch") {
        manaCost = "{2}"; typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToYou()
            effect = Effects.GainLife(1)
        }
    }
    // One battlefield-only and one graveyard-only batch trigger on the same card.
    val graveyardWatcher = card("Test Graveyard Damage Watch") {
        manaCost = "{1}"; typeLine = "Creature — Zombie"; power = 1; toughness = 1
        triggeredAbility {
            trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToYou()
            effect = Effects.GainLife(5)
        }
        triggeredAbility {
            trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToYou(orPlaneswalkersYouControl = true)
            triggerZone = Zone.GRAVEYARD
            effect = Effects.GainLife(1)
        }
    }
    val walker = card("Test Damaged Walker") {
        manaCost = "{3}"; typeLine = "Planeswalker — Test"; startingLoyalty = 5; oracleText = ""
    }
    val bear = card("Test Damage Bear") {
        manaCost = "{1}{G}"; typeLine = "Creature — Bear"; power = 2; toughness = 2
    }

    // player1 (active) attacks; player2 controls the watchers and the planeswalkers.
    fun createDriver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(watcher, youOnlyWatcher, graveyardWatcher, walker, bear))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        return d
    }

    fun GameTestDriver.walker(owner: EntityId = player2): EntityId =
        putPermanentOnBattlefield(owner, "Test Damaged Walker").also { pw ->
            replaceState(state.updateEntity(pw) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 5)) })
        }

    fun GameTestDriver.bear(): EntityId =
        putCreatureOnBattlefield(player1, "Test Damage Bear").also { removeSummoningSickness(it) }

    /** Attack as declared, no blocks, and return how many triggers sit on the stack after damage. */
    fun GameTestDriver.triggersAfterDamage(attacks: Map<EntityId, EntityId>): Int {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, attacks).error shouldBe null
        passPriorityUntil(Step.DECLARE_BLOCKERS)
        declareNoBlockers(player2).error shouldBe null
        passPriorityUntil(Step.COMBAT_DAMAGE)
        return state.stack.size
    }

    test("two creatures hitting you fire it once") {
        val d = createDriver()
        d.putPermanentOnBattlefield(d.player2, "Test Walker Damage Watch")
        val a = d.bear()
        val b = d.bear()
        d.triggersAfterDamage(mapOf(a to d.player2, b to d.player2)) shouldBe 1
    }

    test("damage to you and to a planeswalker you control at once fires it twice") {
        val d = createDriver()
        d.putPermanentOnBattlefield(d.player2, "Test Walker Damage Watch")
        val pw = d.walker()
        val a = d.bear()
        val b = d.bear()
        d.triggersAfterDamage(mapOf(a to d.player2, b to pw)) shouldBe 2
    }

    test("each damaged planeswalker you control fires it once, however many creatures hit it") {
        val d = createDriver()
        d.putPermanentOnBattlefield(d.player2, "Test Walker Damage Watch")
        val first = d.walker()
        val second = d.walker()
        val a = d.bear()
        val b = d.bear()
        val c = d.bear()
        d.triggersAfterDamage(mapOf(a to first, b to first, c to second)) shouldBe 2
    }

    test("a planeswalker the same damage destroyed still counts") {
        val d = createDriver()
        d.putPermanentOnBattlefield(d.player2, "Test Walker Damage Watch")
        val pw = d.walker()
        d.replaceState(d.state.updateEntity(pw) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 1)) })
        val a = d.bear()
        d.triggersAfterDamage(mapOf(a to pw)) shouldBe 1
        withClue("the planeswalker died to the damage") { (pw in d.state.getBattlefield()) shouldBe false }
    }

    test("without the planeswalker axis, damage to a planeswalker you control doesn't fire it") {
        val d = createDriver()
        d.putPermanentOnBattlefield(d.player2, "Test You Only Damage Watch")
        val pw = d.walker()
        val a = d.bear()
        d.triggersAfterDamage(mapOf(a to pw)) shouldBe 0
    }

    test("damage to a planeswalker an opponent controls doesn't fire it") {
        val d = createDriver()
        // The watcher's controller is the attacker; the planeswalker is the defender's.
        d.putPermanentOnBattlefield(d.player1, "Test Walker Damage Watch")
        val pw = d.walker()
        val a = d.bear()
        d.triggersAfterDamage(mapOf(a to pw)) shouldBe 0
    }

    context("from the graveyard") {
        fun detector(d: GameTestDriver) = TriggerDetector(
            d.cardRegistry,
            conditionEvaluator = PredicateEvaluator(cardRegistry = null).conditions,
            predicateEvaluator = PredicateEvaluator(cardRegistry = null)
        )

        test("a card already in the graveyard fires its graveyard ability only") {
            val d = createDriver()
            d.putCardInGraveyard(d.player2, "Test Graveyard Damage Watch")
            val a = d.bear()
            val fired = detector(d).detectTriggers(
                d.state, listOf(DamageDealtEvent(a, d.player2, 2, isCombatDamage = true, targetIsPlayer = true))
            )
            fired shouldHaveSize 1
            (fired[0].ability.trigger as EventPattern.OneOrMoreDealCombatDamageToYouEvent).orPlaneswalkersYouControl shouldBe true
        }

        test("a card put into the graveyard by the same combat damage doesn't trigger from it") {
            val d = createDriver()
            val zombie = d.putCardInGraveyard(d.player2, "Test Graveyard Damage Watch")
            val a = d.bear()
            val events = listOf(
                DamageDealtEvent(a, d.player2, 2, isCombatDamage = true, targetIsPlayer = true),
                ZoneChangeEvent(
                    entityId = zombie, entityName = "Test Graveyard Damage Watch",
                    fromZone = Zone.BATTLEFIELD, toZone = Zone.GRAVEYARD, ownerId = d.player2
                )
            )
            detector(d).detectTriggers(d.state, events).shouldBeEmpty()
        }
    }
})
