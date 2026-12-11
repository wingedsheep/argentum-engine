package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [Duration.WhileAffectedEnchanted] — "for as long as that creature is enchanted" (CR 611.2b;
 * CR 303.4: an Aura enchants the permanent it's attached to). The gate is per affected object,
 * keyed to *any* Aura being attached, and one-way:
 *
 *  - not enchanted when the effect would begin → nothing happens (the duration already ended);
 *  - losing one of two Auras keeps it; losing the last ends it;
 *  - a later Aura doesn't restart it;
 *  - it isn't control-specific: a P/T change on the same duration ends the same way.
 */
class WhileAffectedEnchantedDurationTest : FunSpec({

    val Stealer = card("Enchanted Stealer") {
        manaCost = "{0}"
        typeLine = "Creature — Test"
        power = 1
        toughness = 1
        oracleText = "{T}: Gain control of target creature for as long as that creature is enchanted."
        activatedAbility {
            cost = Costs.Tap
            val t = target(TargetFilter.Creature)
            effect = Effects.GainControl(t, Duration.WhileAffectedEnchanted)
        }
    }

    val Pumper = card("Enchanted Pumper") {
        manaCost = "{0}"
        typeLine = "Creature — Test"
        power = 1
        toughness = 1
        oracleText = "{T}: Target creature gets +2/+2 for as long as it's enchanted."
        activatedAbility {
            cost = Costs.Tap
            val t = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(2, 2, t, Duration.WhileAffectedEnchanted)
        }
    }

    val TestAura = card("Test Aura") {
        manaCost = "{0}"
        typeLine = "Enchantment — Aura"
        oracleText = "Enchant creature"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
    }

    val Shatter = card("Destroy Enchantment Test") {
        manaCost = "{0}"
        typeLine = "Instant"
        oracleText = "Destroy target enchantment."
        spell {
            val t = target(TargetFilter.Enchantment)
            effect = Effects.Destroy(t)
        }
    }

    val Victim = CardDefinition.creature("Enchanted Victim", ManaCost.parse("{1}{G}"), emptySet(), 2, 2)

    class Board(val driver: GameTestDriver, val alice: EntityId, val bob: EntityId, val victim: EntityId)

    fun setup(): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(Stealer, Pumper, TestAura, Shatter, Victim))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        val alice = driver.activePlayer!!
        val bob = driver.getOpponent(alice)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val victim = driver.putCreatureOnBattlefield(bob, "Enchanted Victim")
        return Board(driver, alice, bob, victim)
    }

    fun Board.enchant(): EntityId {
        val aura = driver.putCardInHand(alice, "Test Aura")
        driver.castSpell(alice, aura, listOf(victim)).error shouldBe null
        driver.bothPass()
        return aura
    }

    fun Board.destroy(permanent: EntityId) {
        val spell = driver.putCardInHand(alice, "Destroy Enchantment Test")
        driver.castSpell(alice, spell, listOf(permanent)).error shouldBe null
        driver.bothPass()
    }

    fun Board.activate(name: String) {
        val source = driver.putCreatureOnBattlefield(alice, name)
        driver.removeSummoningSickness(source)
        val abilityId = driver.cardRegistry.getCard(name)!!.script.activatedAbilities.single().id
        driver.submit(
            ActivateAbility(alice, source, abilityId, targets = listOf(ChosenTarget.Permanent(victim)))
        ).outcome shouldBe Outcome.Done
        driver.bothPass()
    }

    fun Board.controller() = driver.state.projectedState.getController(victim)

    test("not enchanted as the effect would begin: nothing happens") {
        val b = setup()
        b.activate("Enchanted Stealer")
        b.controller() shouldBe b.bob
        b.driver.state.floatingEffects.size shouldBe 0
    }

    test("losing one of two Auras keeps the effect; losing the last ends it") {
        val b = setup()
        val first = b.enchant()
        val second = b.enchant()
        b.activate("Enchanted Stealer")
        b.controller() shouldBe b.alice

        b.destroy(first)
        withClue("still enchanted by the second Aura") { b.controller() shouldBe b.alice }

        b.destroy(second)
        withClue("no Aura left") { b.controller() shouldBe b.bob }
    }

    test("one-way: a new Aura after the effect ended doesn't restart it") {
        val b = setup()
        val aura = b.enchant()
        b.activate("Enchanted Stealer")
        b.destroy(aura)
        b.controller() shouldBe b.bob

        b.enchant()
        b.controller() shouldBe b.bob
        b.driver.state.floatingEffects.size shouldBe 0
    }

    test("a P/T change on the same duration ends when the last Aura leaves") {
        val b = setup()
        val aura = b.enchant()
        b.activate("Enchanted Pumper")
        b.driver.state.projectedState.getPower(b.victim) shouldBe 4

        b.destroy(aura)
        b.driver.state.projectedState.getPower(b.victim) shouldBe 2
    }
})
