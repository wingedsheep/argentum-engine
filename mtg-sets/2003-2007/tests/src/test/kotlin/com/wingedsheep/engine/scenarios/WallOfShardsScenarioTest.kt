package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.CantGainLifeComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.csp.cards.WallOfShards
import com.wingedsheep.mtg.sets.definitions.hou.cards.Solemnity
import com.wingedsheep.mtg.sets.definitions.scg.cards.SulfuricVortex
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.dsl.card
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class WallOfShardsScenarioTest : FunSpec({
    val lifeLock = card("Test Life Lock") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        oracleText = "Your opponents can't gain life."
        replacementEffect(PreventLifeGain(appliesTo = EventPattern.LifeGainEvent(player = Player.EachOpponent)))
    }

    /** The last player's turn is under way; the first player's upkeep, with the Wall, comes next. */
    class Table(playerCount: Int, age: Int = 0, extraPermanents: List<String> = emptyList()) {
        val d = GameTestDriver().apply { registerCards(TestCards.all + listOf(WallOfShards, SulfuricVortex, Solemnity, lifeLock)) }
        val players = d.initMultiplayer(List(playerCount) { Deck.of("Plains" to 40) }, startingPlayer = playerCount - 1)
        val me: EntityId = players[0]
        val wall: EntityId
        init {
            d.passPriorityUntil(Step.PRECOMBAT_MAIN)
            wall = d.putCreatureOnBattlefield(me, "Wall of Shards")
            d.addComponent(wall, CountersComponent(mapOf(CounterType.AGE to age)))
            extraPermanents.forEach { d.putPermanentOnBattlefield(me, it) }
        }

        fun resolveUpkeep() {
            d.passPriorityUntil(Step.UPKEEP, me)
            var passes = 0
            while (d.stackSize > 0 && d.pendingDecision == null && passes++ < 20) d.passPriority(d.priorityPlayer!!)
        }

        fun choose(opponent: EntityId): List<EntityId> {
            val offered = d.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>().legalTargets.values.flatten()
            d.submitTargetSelection(me, listOf(opponent)).error shouldBe null
            return offered
        }

        fun life() = players.map(d::getLifeTotal)
        val wallSurvived get() = wall in d.state.getBattlefield()
    }

    test("a different opponent, or the same one, may be chosen for each age counter") {
        val t = Table(playerCount = 3, age = 2)
        t.resolveUpkeep()
        t.d.submitYesNo(t.me, true).error shouldBe null
        t.choose(t.players[1]).shouldContainExactlyInAnyOrder(t.players[1], t.players[2])
        t.choose(t.players[2])
        t.choose(t.players[1])
        t.d.pendingDecision shouldBe null
        t.life() shouldBe listOf(20, 22, 21)
        t.wallSurvived shouldBe true
    }

    test("declining sacrifices the Wall and nobody gains life") {
        val t = Table(playerCount = 2, age = 1)
        t.resolveUpkeep()
        t.d.submitYesNo(t.me, false).error shouldBe null
        t.life() shouldBe listOf(20, 20)
        t.d.getGraveyard(t.me) shouldContain t.wall
    }

    test("an opponent who can't gain life can't be chosen, and the other pays the whole cost") {
        val t = Table(playerCount = 3, age = 1)
        t.d.addComponent(t.players[1], CantGainLifeComponent())
        t.resolveUpkeep()
        t.d.submitYesNo(t.me, true).error shouldBe null
        // Only one opponent is eligible, so the choices make themselves.
        t.d.pendingDecision shouldBe null
        t.life() shouldBe listOf(20, 20, 22)
        t.wallSurvived shouldBe true
    }

    test("with one of three opponents locked, only the other two are offered") {
        val t = Table(playerCount = 4)
        t.d.addComponent(t.players[1], CantGainLifeComponent())
        t.resolveUpkeep()
        t.d.submitYesNo(t.me, true).error shouldBe null
        t.choose(t.players[3]).shouldContainExactlyInAnyOrder(t.players[2], t.players[3])
        t.life() shouldBe listOf(20, 20, 20, 21)
    }

    test("when no opponent can gain life the cost can't be paid and the Wall is sacrificed") {
        val t = Table(playerCount = 3, extraPermanents = listOf("Test Life Lock"))
        t.resolveUpkeep()
        t.d.pendingDecision shouldBe null
        t.life() shouldBe listOf(20, 20, 20)
        t.d.getGraveyard(t.me) shouldContain t.wall
    }

    test("with no age counters there is nothing to pay, even when no opponent can gain life") {
        val t = Table(playerCount = 2, extraPermanents = listOf("Test Life Lock", "Solemnity"))
        t.resolveUpkeep()
        t.d.submitYesNo(t.me, true).error shouldBe null
        t.life() shouldBe listOf(20, 20)
        t.wallSurvived shouldBe true
    }

    test("your own life lock doesn't stop an opponent from gaining the life") {
        val t = Table(playerCount = 2)
        t.d.addComponent(t.me, CantGainLifeComponent())
        t.resolveUpkeep()
        t.d.submitYesNo(t.me, true).error shouldBe null
        t.life() shouldBe listOf(20, 21)
        t.wallSurvived shouldBe true
    }

    test("a replacement that turns the gain into nothing still lets the cost be paid") {
        val t = Table(playerCount = 2)
        // Only the replacement matters here; its own upkeep trigger would deal damage.
        t.d.putPermanentOnBattlefield(t.players[1], "Sulfuric Vortex")
        t.d.passPriorityUntil(Step.UPKEEP, t.me)
        var steps = 0
        while ((t.d.stackSize > 0 || t.d.pendingDecision != null) && steps++ < 20) {
            when (t.d.pendingDecision) {
                null -> t.d.passPriority(t.d.priorityPlayer!!)
                is YesNoDecision -> t.d.submitYesNo(t.me, true).error shouldBe null
                else -> t.d.autoResolveDecision()
            }
        }
        // Vortex deals 2 to the active player; the opponent gained nothing.
        t.life() shouldBe listOf(18, 20)
        t.wallSurvived shouldBe true
    }
})
