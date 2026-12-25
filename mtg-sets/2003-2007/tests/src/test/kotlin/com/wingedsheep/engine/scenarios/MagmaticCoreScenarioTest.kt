package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.DistributionResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.csp.cards.MagmaticCore
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** Magmatic Core: X, the targets and the division are all fixed as the end step trigger goes on the stack. */
class MagmaticCoreScenarioTest : FunSpec({

    val wall = card("Test Sturdy Wall") {
        manaCost = "{2}"
        typeLine = "Creature — Wall"
        power = 0
        toughness = 9
    }

    class Board(val driver: GameTestDriver, val core: EntityId, val walls: List<EntityId>) {
        fun setAge(count: Int) = driver.addComponent(core, CountersComponent(mapOf(CounterType.AGE to count)))
        fun damage() = walls.map { driver.state.getEntity(it)?.get<DamageComponent>()?.amount ?: 0 }
        fun target(ids: List<EntityId>) = driver.submitTargetSelection(driver.player1, ids)
        fun divide(vararg shares: Pair<EntityId, Int>) = driver.submitDecision(
            driver.player1,
            DistributionResponse((driver.pendingDecision as DistributeDecision).id, mapOf(*shares))
        )
    }

    fun atEndStep(age: Int): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(MagmaticCore, wall))
        driver.initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val board = Board(
            driver,
            driver.putPermanentOnBattlefield(driver.player1, "Magmatic Core"),
            List(3) { driver.putCreatureOnBattlefield(driver.player2, "Test Sturdy Wall") }
        )
        board.setAge(age)
        driver.passPriorityUntil(Step.END)
        return board
    }

    test("zero targets are legal and nothing is dealt") {
        val board = atEndStep(age = 2)
        board.driver.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>().targetRequirements.single().minTargets shouldBe 0
        board.target(emptyList()).error shouldBe null
        board.driver.bothPass()
        board.damage() shouldBe listOf(0, 0, 0)
    }

    test("with no age counters no target can be chosen, even if counters arrive later") {
        val board = atEndStep(age = 0)
        (board.driver.pendingDecision as? ChooseTargetsDecision)?.let {
            it.targetRequirements.single().maxTargets shouldBe 0
            board.target(listOf(board.walls[0])).error shouldNotBe null
            board.target(emptyList()).error shouldBe null
        }
        board.setAge(3)
        board.driver.bothPass()
        board.damage() shouldBe listOf(0, 0, 0)
    }

    test("no more targets than X, and each gets at least 1") {
        val board = atEndStep(age = 2)
        val (a, b, c) = board.walls
        board.driver.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>().targetRequirements.single().maxTargets shouldBe 2
        board.target(listOf(a, b, c)).error shouldNotBe null
        board.target(listOf(a, b)).error shouldBe null
        board.divide(a to 2, b to 0).error shouldNotBe null
        board.divide(a to 1, b to 1).error shouldBe null
        board.driver.bothPass()
        board.damage() shouldBe listOf(1, 1, 0)
    }

    for (later in listOf(0, 1, 6)) {
        test("one target takes the X of the trigger when there are $later counters at resolution") {
            val board = atEndStep(age = 3)
            board.target(listOf(board.walls[0])).error shouldBe null
            board.setAge(later)
            board.driver.bothPass()
            board.damage() shouldBe listOf(3, 0, 0)
        }

        test("two targets keep their shares when there are $later counters at resolution") {
            val board = atEndStep(age = 3)
            val (a, b) = board.walls
            board.target(listOf(a, b)).error shouldBe null
            board.divide(a to 1, b to 2).error shouldBe null
            board.setAge(later)
            board.driver.bothPass()
            board.damage() shouldBe listOf(1, 2, 0)
        }
    }

    test("an illegal target loses its share and the other doesn't gain it") {
        val board = atEndStep(age = 3)
        val (a, b) = board.walls
        board.target(listOf(a, b)).error shouldBe null
        board.divide(a to 1, b to 2).error shouldBe null
        board.driver.moveToGraveyard(b)
        board.driver.bothPass()
        board.damage() shouldBe listOf(1, 0, 0)
    }

    test("the trigger still deals its damage when the enchantment is gone") {
        val board = atEndStep(age = 3)
        board.target(listOf(board.walls[0])).error shouldBe null
        board.driver.moveToGraveyard(board.core)
        board.driver.bothPass()
        board.damage() shouldBe listOf(3, 0, 0)
    }
})
