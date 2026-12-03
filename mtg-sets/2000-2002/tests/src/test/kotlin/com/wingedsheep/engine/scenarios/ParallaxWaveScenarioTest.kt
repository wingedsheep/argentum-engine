package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nem.cards.ParallaxWave
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

class ParallaxWaveScenarioTest : FunSpec({

    val exileAbilityId = ParallaxWave.activatedAbilities.first().id

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(ParallaxWave)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        return driver
    }

    fun fadeCounters(driver: GameTestDriver, wave: EntityId): Int =
        driver.state.getEntity(wave)?.get<CountersComponent>()?.getCount(CounterType.FADE) ?: 0

    fun resolveStack(driver: GameTestDriver) {
        var guard = 0
        while (guard++ < 12 && driver.state.stack.isNotEmpty()) {
            driver.bothPass()
        }
    }

    fun castWave(driver: GameTestDriver, me: EntityId): EntityId {
        val waveInHand = driver.putCardInHand(me, "Parallax Wave")
        driver.giveMana(me, Color.WHITE, 4)
        driver.castSpell(me, waveInHand).outcome shouldBe Outcome.Done
        resolveStack(driver)
        return driver.findPermanent(me, "Parallax Wave")!!
    }

    fun exile(driver: GameTestDriver, me: EntityId, wave: EntityId, creature: EntityId) {
        driver.submit(
            ActivateAbility(
                playerId = me,
                sourceId = wave,
                abilityId = exileAbilityId,
                targets = listOf(entityIdToChosenTarget(driver.state, creature)),
            )
        ).outcome shouldBe Outcome.Done
        resolveStack(driver)
    }

    fun advanceToMyNextUpkeep(driver: GameTestDriver, me: EntityId) {
        driver.passPriorityUntil(Step.END)
        driver.passPriorityUntil(Step.UPKEEP)
        driver.passPriorityUntil(Step.END)
        driver.passPriorityUntil(Step.UPKEEP)
        driver.activePlayer shouldBe me
    }

    test("enters with five fade counters and each upkeep removes one") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val wave = castWave(driver, me)
        fadeCounters(driver, wave) shouldBe 5

        advanceToMyNextUpkeep(driver, me)
        resolveStack(driver)

        withClue("the upkeep trigger removes a fade counter and keeps the enchantment") {
            driver.findPermanent(me, "Parallax Wave") shouldBe wave
            fadeCounters(driver, wave) shouldBe 4
        }
    }

    test("spending fade counters exiles creatures, which return to their owners when the Wave fades away") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val wave = castWave(driver, me)
        val myCreatures = List(2) { driver.putCreatureOnBattlefield(me, "Grizzly Bears") }
        val theirCreatures = List(3) { driver.putCreatureOnBattlefield(opponent, "Grizzly Bears") }

        (myCreatures + theirCreatures).forEach { exile(driver, me, wave, it) }

        withClue("every fade counter paid for an exile") {
            fadeCounters(driver, wave) shouldBe 0
            driver.getExileCardNames(me) shouldBe List(2) { "Grizzly Bears" }
            driver.getExileCardNames(opponent) shouldBe List(3) { "Grizzly Bears" }
        }

        advanceToMyNextUpkeep(driver, me)
        resolveStack(driver)

        withClue("with no fade counter to remove, the Wave is sacrificed") {
            driver.findPermanent(me, "Parallax Wave") shouldBe null
            driver.getGraveyardCardNames(me) shouldContainExactlyInAnyOrder listOf("Parallax Wave")
        }
        withClue("each player gets back the cards they own, under their own control") {
            driver.getExileCardNames(me) shouldBe emptyList()
            driver.getExileCardNames(opponent) shouldBe emptyList()
            driver.getCreatures(me).size shouldBe 2
            driver.getCreatures(opponent).size shouldBe 3
        }
    }
})
