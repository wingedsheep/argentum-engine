package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.OgreMenial
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** Ogre Menial — infect; "{R}: This creature gets +1/+0 until end of turn." */
class OgreMenialScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** A Menial pumped twice, so 2/4. */
    fun GameTestDriver.pumpedMenial(): EntityId {
        val menial = putCreatureOnBattlefield(player1, "Ogre Menial").also { removeSummoningSickness(it) }
        state.projectedState.getPower(menial) shouldBe 0
        repeat(2) {
            giveMana(player1, Color.RED, 1)
            submit(
                ActivateAbility(
                    playerId = player1,
                    sourceId = menial,
                    abilityId = OgreMenial.activatedAbilities.single().id
                )
            ).error shouldBe null
            bothPass()
        }
        state.projectedState.getPower(menial) shouldBe 2
        state.projectedState.getToughness(menial) shouldBe 4
        return menial
    }

    fun GameTestDriver.attackWith(menial: EntityId) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(menial), player2).error shouldBe null
        passPriorityUntil(Step.DECLARE_BLOCKERS)
    }

    fun GameTestDriver.counters(id: EntityId, type: CounterType): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(type) ?: 0

    test("pumped and unblocked, it gives that many poison counters, and the pump wears off") {
        val d = driver()
        val menial = d.pumpedMenial()

        d.attackWith(menial)
        d.declareNoBlockers(d.player2).error shouldBe null
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        d.counters(d.player2, CounterType.POISON) shouldBe 2
        d.assertLifeTotal(d.player2, 20)
        d.state.projectedState.getPower(menial) shouldBe 2

        d.passPriorityUntil(Step.UPKEEP)
        d.state.projectedState.getPower(menial) shouldBe 0
    }

    test("pumped and blocked, it puts that many -1/-1 counters on the blocker") {
        val d = driver()
        val menial = d.pumpedMenial()
        val spider = d.putCreatureOnBattlefield(d.player2, "Giant Spider")

        d.attackWith(menial)
        d.declareBlockers(d.player2, mapOf(spider to listOf(menial))).error shouldBe null
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        d.counters(spider, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 2
        d.state.projectedState.getPower(spider) shouldBe 0
        d.state.projectedState.getToughness(spider) shouldBe 2
        d.counters(d.player2, CounterType.POISON) shouldBe 0
    }
})
