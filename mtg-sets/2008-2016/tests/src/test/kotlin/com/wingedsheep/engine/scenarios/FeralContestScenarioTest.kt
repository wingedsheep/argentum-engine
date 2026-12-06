package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.FeralContest
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class FeralContestScenarioTest : FunSpec({
    val shroud = card("Test Shroud") {
        manaCost = "{U}"
        typeLine = "Instant"
        oracleText = "Target creature gains shroud until end of turn."
        spell { effect = Effects.GrantKeyword(Keyword.SHROUD, target(TargetFilter.Creature)) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(FeralContest, shroud))
        initMirrorMatch(Deck.of("Forest" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.contest(mine: EntityId, other: EntityId, respond: (GameTestDriver.() -> Unit)? = null) {
        val spell = putCardInHand(player1, "Feral Contest")
        giveMana(player1, Color.GREEN, 4)
        castSpell(player1, spell, listOf(mine, other)).error shouldBe null
        respond?.invoke(this)
        bothPass().error shouldBe null
        stackSize shouldBe 0
    }

    fun GameTestDriver.counters(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun GameTestDriver.attackWith(attacker: EntityId) {
        removeSummoningSickness(attacker)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(attacker), defendingPlayer = player2).error shouldBe null
        passPriorityUntil(Step.DECLARE_BLOCKERS)
    }

    test("puts a +1/+1 counter on the first creature and the second must block it") {
        val d = driver()
        val mine = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val theirs = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.contest(mine, theirs)
        d.counters(mine) shouldBe 1
        d.attackWith(mine)
        d.declareBlockers(d.player2, emptyMap()).outcome shouldNotBe Outcome.Done
        d.declareBlockers(d.player2, mapOf(theirs to listOf(mine))).error shouldBe null
    }

    test("the first creature becoming an illegal target loses the counter but not the blocking requirement") {
        val d = driver()
        val mine = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val theirs = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.contest(mine, theirs) {
            val spell = putCardInHand(player1, "Test Shroud")
            giveMana(player1, Color.BLUE, 1)
            castSpell(player1, spell, listOf(mine)).error shouldBe null
            bothPass().error shouldBe null
        }
        d.counters(mine) shouldBe 0
        d.attackWith(mine)
        d.declareBlockers(d.player2, emptyMap()).outcome shouldNotBe Outcome.Done
        d.declareBlockers(d.player2, mapOf(theirs to listOf(mine))).error shouldBe null
    }

    test("the second creature becoming an illegal target is not required to block") {
        val d = driver()
        val mine = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val theirs = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.contest(mine, theirs) {
            val spell = putCardInHand(player1, "Test Shroud")
            giveMana(player1, Color.BLUE, 1)
            castSpell(player1, spell, listOf(theirs)).error shouldBe null
            bothPass().error shouldBe null
        }
        d.counters(mine) shouldBe 1
        d.attackWith(mine)
        d.declareBlockers(d.player2, emptyMap()).error shouldBe null
    }

    test("the second target can't be the same creature as the first") {
        val d = driver()
        val mine = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val spell = d.putCardInHand(d.player1, "Feral Contest")
        d.giveMana(d.player1, Color.GREEN, 4)
        d.castSpell(d.player1, spell, listOf(mine, mine)).error shouldNotBe null
    }
})
