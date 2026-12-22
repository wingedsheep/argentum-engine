package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m11.cards.LeylineOfPunishment
import com.wingedsheep.mtg.sets.definitions.som.cards.PlatinumEmperion
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MagusOfTheMirror
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Magus of the Mirror (TSP #116): "{T}, Sacrifice this creature: Exchange life totals with target
 * opponent. Activate only during your upkeep."
 */
class MagusOfTheMirrorScenarioTest : FunSpec({

    val exchangeId = MagusOfTheMirror.activatedAbilities.single().id

    fun newDriver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(MagusOfTheMirror, LeylineOfPunishment, PlatinumEmperion))
    }

    fun GameTestDriver.readyMagus(me: EntityId): EntityId =
        putCreatureOnBattlefield(me, "Magus of the Mirror").also { removeSummoningSickness(it) }

    /** Player 1's own upkeep, with an untapped Magus that can use its {T} ability. */
    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = newDriver()
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val me = driver.player1
        driver.passPriorityUntil(Step.UPKEEP, me)
        return Triple(driver, me, driver.readyMagus(me))
    }

    fun exchange(me: EntityId, magus: EntityId, opponent: EntityId) =
        ActivateAbility(me, magus, exchangeId, targets = listOf(ChosenTarget.Player(opponent)))

    test("the Magus is sacrificed as a cost and the totals at resolution are exchanged") {
        val (driver, me, magus) = setup()
        val opponent = driver.getOpponent(me)
        driver.setLifeTotal(me, 5)

        driver.submitSuccess(exchange(me, magus, opponent))
        withClue("sacrificed on activation, before anything resolves") {
            driver.getGraveyardCardNames(me) shouldBe listOf("Magus of the Mirror")
            driver.getLifeTotal(me) shouldBe 5
        }

        val bolt = driver.putCardInHand(opponent, "Lightning Bolt")
        driver.giveMana(opponent, Color.RED, 1)
        driver.passPriority(me)
        driver.castSpell(opponent, bolt, listOf(me)).error shouldBe null
        driver.bothPass()
        driver.getLifeTotal(me) shouldBe 2

        driver.bothPass()
        driver.getLifeTotal(me) shouldBe 20
        withClue("the opponent gets the post-Bolt total") {
            driver.getLifeTotal(opponent) shouldBe 2
        }
    }

    test("it can be activated only during its controller's own upkeep") {
        val (driver, me, magus) = setup()
        val opponent = driver.getOpponent(me)
        driver.setLifeTotal(me, 5)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, me)
        driver.submitExpectFailure(exchange(me, magus, opponent))

        driver.passPriorityUntil(Step.UPKEEP, opponent)
        driver.passPriority(opponent)
        withClue("the player holds priority, so only the timing restriction stops this") {
            driver.state.priorityPlayerId shouldBe me
        }
        driver.submitExpectFailure(exchange(me, magus, opponent))

        driver.passPriorityUntil(Step.UPKEEP, me)
        driver.submitSuccess(exchange(me, magus, opponent))
        driver.bothPass()
        driver.getLifeTotal(me) shouldBe 20
        driver.getLifeTotal(opponent) shouldBe 5
    }

    test("nothing is exchanged when the lower player can't gain life") {
        val (driver, me, magus) = setup()
        val opponent = driver.getOpponent(me)
        driver.setLifeTotal(me, 5)
        driver.putPermanentOnBattlefield(opponent, "Leyline of Punishment")

        driver.submitSuccess(exchange(me, magus, opponent))
        driver.bothPass()

        driver.state.stack.size shouldBe 0
        driver.getLifeTotal(me) shouldBe 5
        withClue("the opponent doesn't lose life on their own") {
            driver.getLifeTotal(opponent) shouldBe 20
        }
    }

    test("nothing is exchanged when the higher player can't lose life") {
        val (driver, me, magus) = setup()
        val opponent = driver.getOpponent(me)
        driver.setLifeTotal(me, 5)
        driver.putCreatureOnBattlefield(opponent, "Platinum Emperion")

        driver.submitSuccess(exchange(me, magus, opponent))
        driver.bothPass()

        driver.state.stack.size shouldBe 0
        withClue("the controller doesn't gain life on their own") {
            driver.getLifeTotal(me) shouldBe 5
        }
        driver.getLifeTotal(opponent) shouldBe 20
    }

    test("in multiplayer only the targeted opponent takes part, and you can't target yourself") {
        val driver = newDriver()
        val (me, second, third) = driver.initMultiplayer(List(3) { Deck.of("Swamp" to 40) })
        driver.passPriorityUntil(Step.UPKEEP, me)
        val magus = driver.readyMagus(me)
        driver.setLifeTotal(me, 5)
        driver.setLifeTotal(second, 12)
        driver.setLifeTotal(third, 30)

        driver.submitExpectFailure(exchange(me, magus, me))
        driver.submitSuccess(exchange(me, magus, third))
        repeat(3) { driver.passPriority(driver.state.priorityPlayerId!!) }

        driver.getLifeTotal(me) shouldBe 30
        driver.getLifeTotal(second) shouldBe 12
        driver.getLifeTotal(third) shouldBe 5
    }
})
