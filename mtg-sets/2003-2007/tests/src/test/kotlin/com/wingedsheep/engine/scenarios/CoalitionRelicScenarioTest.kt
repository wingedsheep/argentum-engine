package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.CoalitionRelic
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class CoalitionRelicScenarioTest : FunSpec({
    val chargeAbilityId = CoalitionRelic.activatedAbilities[1].id

    fun newDriver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(CoalitionRelic))
        initMirrorMatch(Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.settle(colors: List<Color> = emptyList(), maxSteps: Int = 40) {
        val answers = colors.iterator()
        repeat(maxSteps) {
            val decision = pendingDecision
            when {
                decision is ChooseColorDecision ->
                    submitDecision(decision.playerId, ColorChosenResponse(decision.id, answers.next()))
                decision != null -> autoResolveDecision()
                state.stack.isNotEmpty() -> bothPass()
                else -> return
            }
        }
    }

    fun GameTestDriver.charge(relic: EntityId): Int =
        state.getEntity(relic)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) ?: 0

    fun GameTestDriver.coloredManaIn(player: EntityId): Int {
        val pool = state.getEntity(player)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
        return pool.white + pool.blue + pool.black + pool.red + pool.green
    }

    test("the first main phase trigger turns every stored charge counter into a mana of any color") {
        val driver = newDriver()
        val me = driver.player1
        val relic = driver.putPermanentOnBattlefield(me, "Coalition Relic")

        driver.submitSuccess(ActivateAbility(playerId = me, sourceId = relic, abilityId = chargeAbilityId))
        driver.settle()
        driver.charge(relic) shouldBe 1

        driver.replaceState(
            driver.state.updateEntity(relic) { c ->
                c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.CHARGE, 1))
            }
        )
        driver.charge(relic) shouldBe 2

        driver.passPriorityUntil(Step.UPKEEP, driver.getOpponent(me))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, me)
        driver.settle(listOf(Color.RED, Color.BLUE))

        withClue("both charge counters are removed") {
            driver.charge(relic) shouldBe 0
        }
        withClue("one colored mana is added for each counter removed") {
            driver.coloredManaIn(me) shouldBe 2
        }
        withClue("each mana can be a different color") {
            val pool = driver.state.getEntity(me)!!.get<ManaPoolComponent>()!!
            pool.red shouldBe 1
            pool.blue shouldBe 1
        }
    }

    test("with no charge counters the trigger adds nothing") {
        val driver = newDriver()
        val me = driver.player1
        val relic = driver.putPermanentOnBattlefield(me, "Coalition Relic")

        driver.passPriorityUntil(Step.UPKEEP, driver.getOpponent(me))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, me)
        driver.settle()

        driver.charge(relic) shouldBe 0
        driver.coloredManaIn(me) shouldBe 0
    }
})
