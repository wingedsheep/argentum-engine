package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ulg.cards.MemoryJar
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class MemoryJarScenarioTest : FunSpec({
    val jarAbilityId = MemoryJar.activatedAbilities[0].id

    fun newDriver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(MemoryJar))
        initMirrorMatch(Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.settle(maxSteps: Int = 40) {
        repeat(maxSteps) {
            when {
                pendingDecision != null -> autoResolveDecision()
                state.stack.isNotEmpty() -> bothPass()
                else -> return
            }
        }
    }

    test("each player swaps their hand for seven cards, then gets the old hand back at the next end step") {
        val driver = newDriver()
        val me = driver.player1
        val opponent = driver.getOpponent(me)
        driver.putCardInHand(me, "Lightning Bolt")
        driver.putCardInHand(opponent, "Lightning Bolt")
        val jar = driver.putPermanentOnBattlefield(me, "Memory Jar")

        val myOldHand = driver.getHand(me)
        val theirOldHand = driver.getHand(opponent)

        driver.submitSuccess(ActivateAbility(playerId = me, sourceId = jar, abilityId = jarAbilityId))
        driver.settle()

        driver.getGraveyard(me) shouldContain jar
        withClue("both hands were exiled and replaced by seven fresh cards") {
            driver.getHandSize(me) shouldBe 7
            driver.getHandSize(opponent) shouldBe 7
            myOldHand.forEach { driver.getHand(me) shouldNotContain it }
            theirOldHand.forEach { driver.getHand(opponent) shouldNotContain it }
            driver.state.getZone(me, Zone.EXILE) shouldContainAll myOldHand
            driver.state.getZone(opponent, Zone.EXILE) shouldContainAll theirOldHand
        }
        val myJarHand = driver.getHand(me)
        val theirJarHand = driver.getHand(opponent)

        driver.passPriorityUntil(Step.END)
        driver.settle()

        withClue("the seven drawn cards are discarded and the exiled cards come back to their owners") {
            driver.getHand(me) shouldContainExactlyInAnyOrder myOldHand
            driver.getHand(opponent) shouldContainExactlyInAnyOrder theirOldHand
            driver.getGraveyard(me) shouldContainAll myJarHand
            driver.getGraveyard(opponent) shouldContainAll theirJarHand
        }
    }

    test("activated on an opponent's turn, the cards return at that turn's end step") {
        val driver = newDriver()
        val me = driver.player1
        val opponent = driver.getOpponent(me)
        val jar = driver.putPermanentOnBattlefield(me, "Memory Jar")

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)
        driver.passPriority(opponent)
        val myOldHand = driver.getHand(me)

        driver.submitSuccess(ActivateAbility(playerId = me, sourceId = jar, abilityId = jarAbilityId))
        driver.settle()
        driver.state.getZone(me, Zone.EXILE) shouldContainAll myOldHand

        driver.passPriorityUntil(Step.END, opponent)
        driver.settle()

        driver.getHand(me) shouldContainExactlyInAnyOrder myOldHand
    }
})
