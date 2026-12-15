package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.Tidewalker
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Tidewalker (PLC #49) — "This creature enters with a time counter on it for each Island you
 * control. Vanishing. Tidewalker's power and toughness are each equal to the number of time
 * counters on it."
 */
class TidewalkerScenarioTest : FunSpec({

    /** Keeps a counterless Tidewalker alive, so vanishing's own sacrifice is what removes it. */
    val toughnessAnthem = card("Tidewalker Test Anthem") {
        manaCost = "{W}"
        typeLine = "Enchantment"
        oracleText = "Creatures you control get +0/+1."
        staticAbility {
            ability = ModifyStats(
                powerBonus = 0,
                toughnessBonus = 1,
                filter = GroupFilter(GameObjectFilter.Creature.youControl())
            )
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(Tidewalker, toughnessAnthem))
        initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.settle() { while (stackSize > 0 && state.pendingDecision == null) bothPass() }

    fun GameTestDriver.castTidewalker(): EntityId {
        giveMana(player1, Color.BLUE, 3)
        val id = putCardInHand(player1, "Tidewalker")
        castSpell(player1, id).error shouldBe null
        bothPass()
        settle()
        return id
    }

    fun GameTestDriver.timeCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun GameTestDriver.nextOwnUpkeep() {
        passPriorityUntil(Step.END)
        passPriorityUntil(Step.UPKEEP, player1)
        settle()
    }

    test("enters with a time counter per Island you control, and its P/T equals them") {
        val d = driver()
        repeat(3) { d.putLandOnBattlefield(d.player1, "Island") }
        d.putLandOnBattlefield(d.player1, "Mountain")
        d.putLandOnBattlefield(d.player2, "Island")

        val tidewalker = d.castTidewalker()

        d.timeCounters(tidewalker) shouldBe 3
        d.state.projectedState.getPower(tidewalker) shouldBe 3
        d.state.projectedState.getToughness(tidewalker) shouldBe 3
    }

    test("each upkeep removes a counter and shrinks it; it leaves when the last is removed") {
        val d = driver()
        repeat(2) { d.putLandOnBattlefield(d.player1, "Island") }
        val tidewalker = d.castTidewalker()
        d.timeCounters(tidewalker) shouldBe 2

        d.nextOwnUpkeep()
        d.timeCounters(tidewalker) shouldBe 1
        d.state.projectedState.getPower(tidewalker) shouldBe 1
        d.state.projectedState.getToughness(tidewalker) shouldBe 1
        d.getGraveyard(d.player1) shouldNotContain tidewalker

        d.nextOwnUpkeep()
        d.getPermanents(d.player1) shouldNotContain tidewalker
        d.getGraveyard(d.player1) shouldContain tidewalker
    }

    test("with its toughness boosted, vanishing sacrifices it when the last counter is removed") {
        val d = driver()
        d.putLandOnBattlefield(d.player1, "Island")
        d.putPermanentOnBattlefield(d.player1, "Tidewalker Test Anthem")
        val tidewalker = d.castTidewalker()
        d.timeCounters(tidewalker) shouldBe 1
        d.state.projectedState.getToughness(tidewalker) shouldBe 2

        d.nextOwnUpkeep()
        d.getPermanents(d.player1) shouldNotContain tidewalker
        d.getGraveyard(d.player1) shouldContain tidewalker
    }

    test("with no Islands it enters with no counters, never counts down, and needs a boost to live") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Tidewalker Test Anthem")
        val tidewalker = d.castTidewalker()
        d.timeCounters(tidewalker) shouldBe 0
        d.state.projectedState.getPower(tidewalker) shouldBe 0
        d.state.projectedState.getToughness(tidewalker) shouldBe 1

        d.nextOwnUpkeep()
        d.getPermanents(d.player1) shouldContain tidewalker
        d.timeCounters(tidewalker) shouldBe 0
    }

    test("with no Islands and no boost it dies as a 0/0") {
        val d = driver()
        val tidewalker = d.castTidewalker()
        d.getGraveyard(d.player1) shouldContain tidewalker
    }
})
