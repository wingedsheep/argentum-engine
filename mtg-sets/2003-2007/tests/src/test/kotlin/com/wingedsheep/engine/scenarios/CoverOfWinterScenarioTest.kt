package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.csp.cards.CoverOfWinter
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** The division itself is covered by the rules suite's DamageShieldTest. */
class CoverOfWinterScenarioTest : FunSpec({
    fun vanilla(p: Int, t: Int, vararg keywords: Keyword) = card("Test $p/$t") {
        manaCost = "{1}"
        typeLine = "Creature — Beast"
        power = p
        toughness = t
        keywords(*keywords)
    }
    val creatures = listOf(vanilla(1, 1), vanilla(4, 4), vanilla(6, 6, Keyword.TRAMPLE), vanilla(0, 5))

    /** The opponent's turn, against your Cover of Winter with [age] counters. */
    class Table(age: Int) {
        val d = GameTestDriver().apply { registerCards(TestCards.all + creatures + CoverOfWinter) }
        val me: EntityId
        val opponent: EntityId
        val cover: EntityId
        init {
            d.initMirrorMatch(Deck.of("Snow-Covered Plains" to 40), startingPlayer = 1)
            me = d.player1
            opponent = d.player2
            d.passPriorityUntil(Step.PRECOMBAT_MAIN)
            cover = d.putPermanentOnBattlefield(me, "Cover of Winter")
            d.addComponent(cover, CountersComponent(mapOf(CounterType.AGE to age)))
        }

        fun creature(player: EntityId, name: String) = d.putCreatureOnBattlefield(player, name).also(d::removeSummoningSickness)
        fun attack(attackers: List<EntityId>) {
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(opponent, attackers, me).error shouldBe null
        }
        fun age() = d.state.getEntity(cover)?.get<CountersComponent>()?.getCount(CounterType.AGE)
    }

    test("two age counters against an unblocked 1/1 and an unblocked 4/4 leave 2 damage") {
        val t = Table(age = 2)
        t.attack(listOf(t.creature(t.opponent, "Test 1/1"), t.creature(t.opponent, "Test 4/4")))
        t.d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        t.d.getLifeTotal(t.me) shouldBe 18
    }

    test("a counter added after blocks counts, and you divide the prevention of a trampler's damage") {
        val t = Table(age = 1)
        val snow = t.d.putLandOnBattlefield(t.me, "Snow-Covered Plains")
        val trampler = t.creature(t.opponent, "Test 6/6")
        val wall = t.creature(t.me, "Test 0/5")
        t.attack(listOf(trampler))
        t.d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        t.d.declareBlockers(t.me, mapOf(wall to listOf(trampler))).error shouldBe null
        if (t.d.priorityPlayer == t.opponent) t.d.passPriority(t.opponent)
        t.d.submit(ActivateAbility(t.me, t.cover, CoverOfWinter.activatedAbilities.single().id)).error shouldBe null
        t.d.isTapped(snow) shouldBe true
        t.d.bothPass()
        t.age() shouldBe 2

        t.d.bothPass()
        t.d.confirmCombatDamage() // 5 to the wall, 1 to you
        val ask = t.d.pendingDecision.shouldBeInstanceOf<ChooseNumberDecision>()
        ask.playerId shouldBe t.me
        t.d.submitDecision(t.me, NumberChosenResponse(ask.id, 1)).error shouldBe null
        t.d.pendingDecision shouldBe null
        t.d.state.getEntity(wall)?.get<DamageComponent>()?.amount shouldBe 4
        t.d.getLifeTotal(t.me) shouldBe 20
    }

    test("cumulative upkeep adds a counter, then costs {S} for each") {
        val t = Table(age = 1)
        repeat(2) { t.d.putLandOnBattlefield(t.me, "Snow-Covered Plains") }
        t.d.passPriorityUntil(Step.UPKEEP, t.me)
        t.d.bothPass()
        t.d.submitYesNo(t.me, true).error shouldBe null
        t.age() shouldBe 2
        t.d.state.getBattlefield().count(t.d::isTapped) shouldBe 2
    }
})
