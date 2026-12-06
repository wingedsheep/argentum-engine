package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * CR 608.2b — a resolving spell doesn't affect a target that has become illegal, but an effect that
 * only *refers* to that object still uses it. `ForceBlock`'s attacker is such a reference: with
 * "put a counter on target creature you control; another target creature blocks it this turn if
 * able" (Feral Contest's shape), an illegal first target gets no counter yet the second still has to
 * block it; an illegal second target gets no requirement. A first target that changed zones is a
 * new object (CR 400.7) and is no longer referenced at all.
 */
class ReferencedIllegalTargetTest : FunSpec({

    val contest = card("Test Contest") {
        manaCost = "{G}"
        typeLine = "Sorcery"
        oracleText = "Put a +1/+1 counter on target creature you control. Another target creature blocks it this turn if able."
        spell {
            val creature = target(TargetFilter.CreatureYouControl)
            val blocker = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature) then
                Effects.ForceBlock(blocker, attacker = creature)
        }
    }

    val shroud = card("Test Shroud") {
        manaCost = "{U}"
        typeLine = "Instant"
        oracleText = "Target creature gains shroud until end of turn."
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.GrantKeyword(Keyword.SHROUD, creature)
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(contest, shroud))
        initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Cast Test Contest; with [respond], [respond] runs while it is on the stack, then it resolves. */
    fun GameTestDriver.contest(attacker: EntityId, blocker: EntityId, respond: (GameTestDriver.() -> Unit)? = null) {
        val spell = putCardInHand(player1, "Test Contest")
        giveMana(player1, Color.GREEN, 1)
        castSpell(player1, spell, listOf(attacker, blocker)).error shouldBe null
        respond?.invoke(this)
        bothPass().error shouldBe null
        stackSize shouldBe 0
    }

    fun GameTestDriver.giveShroud(creature: EntityId) {
        val spell = putCardInHand(player1, "Test Shroud")
        giveMana(player1, Color.BLUE, 1)
        castSpell(player1, spell, listOf(creature)).error shouldBe null
        bothPass().error shouldBe null
    }

    fun GameTestDriver.counters(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun GameTestDriver.requirement(blocker: EntityId, attacker: EntityId) = state.floatingEffects.any {
        val mod = it.effect.modification
        mod is SerializableModification.MustBlockSpecificAttacker && mod.attackerId == attacker &&
            blocker in it.effect.affectedEntities
    }

    fun GameTestDriver.attack(attacker: EntityId) {
        removeSummoningSickness(attacker)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(attacker), defendingPlayer = player2).error shouldBe null
        passPriorityUntil(Step.DECLARE_BLOCKERS)
    }

    test("both targets legal: counter and blocking requirement") {
        val d = driver()
        val attacker = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val blocker = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.contest(attacker, blocker)
        d.counters(attacker) shouldBe 1
        d.requirement(blocker, attacker) shouldBe true
    }

    test("an illegal first target gets no counter but the second must still block it") {
        val d = driver()
        val attacker = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val blocker = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.contest(attacker, blocker) { giveShroud(attacker) }
        d.counters(attacker) shouldBe 0
        d.requirement(blocker, attacker) shouldBe true

        d.attack(attacker)
        d.declareBlockers(d.player2, emptyMap()).outcome shouldNotBe Outcome.Done
        d.declareBlockers(d.player2, mapOf(blocker to listOf(attacker))).error shouldBe null
    }

    test("an illegal second target gets no requirement, the first still gets its counter") {
        val d = driver()
        val attacker = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val blocker = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.contest(attacker, blocker) { giveShroud(blocker) }
        d.counters(attacker) shouldBe 1
        d.state.floatingEffects.any { it.effect.modification is SerializableModification.MustBlockSpecificAttacker } shouldBe false
    }

    test("a first target blinked in response is a new object and is not referenced") {
        val d = driver()
        val attacker = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val blocker = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.contest(attacker, blocker) {
            val blink = putCardInHand(player1, "Momentary Blink")
            giveMana(player1, Color.WHITE, 2)
            castSpell(player1, blink, listOf(attacker)).error shouldBe null
            bothPass().error shouldBe null
        }
        d.counters(attacker) shouldBe 0
        d.state.floatingEffects.any { it.effect.modification is SerializableModification.MustBlockSpecificAttacker } shouldBe false
    }
})
