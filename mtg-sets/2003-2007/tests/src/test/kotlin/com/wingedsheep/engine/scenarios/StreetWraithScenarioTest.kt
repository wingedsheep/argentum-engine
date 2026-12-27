package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardCycledEvent
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Street Wraith — "Cycling—Pay 2 life" is a cycling ability whose only cost besides the discard is life. */
class StreetWraithScenarioTest : ScenarioTestBase() {

    private fun board(life: Int = 20) = scenario().withPlayers()
        .withCardInHand(1, "Street Wraith")
        .withCardInLibrary(1, "Island")
        .withLifeTotal(1, life)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.offer() = getLegalActions(1).first { it.action is CycleCard }

    init {
        test("it cycles for 2 life and no mana, and counts as cycling") {
            val game = board().build()
            val offer = game.offer()
            offer.isAffordable shouldBe true
            offer.manaCostString shouldBe null
            offer.additionalCostInfo!!.description shouldBe "Pay 2 life"
            offer.autoTapPreview shouldBe null // no mana owed, so nothing to tap

            val result = game.cycleCard(1, "Street Wraith")
            result.error shouldBe null
            result.events.any { it is CardCycledEvent } shouldBe true
            game.getLifeTotal(1) shouldBe 18
            game.isInGraveyard(1, "Street Wraith") shouldBe true
            game.resolveStack()
            game.isInHand(1, "Island") shouldBe true
        }

        test("exactly 2 life pays the cost; 1 life can't") {
            board(life = 2).build().cycleCard(1, "Street Wraith").error shouldBe null

            val poor = board(life = 1).build()
            poor.offer().isAffordable shouldBe false
            poor.cycleCard(1, "Street Wraith").error shouldNotBe null
            poor.getLifeTotal(1) shouldBe 1
            poor.isInHand(1, "Street Wraith") shouldBe true
        }

        test("Stabilizer stops it") {
            val game = board().withCardOnBattlefield(2, "Stabilizer").build()
            game.getLegalActions(1).none { it.action is CycleCard } shouldBe true
            game.cycleCard(1, "Street Wraith").error shouldNotBe null
            game.getLifeTotal(1) shouldBe 20
        }

        test("New Perspectives replaces the whole cycling cost with {0}: no life is paid") {
            val game = board().withCardOnBattlefield(1, "New Perspectives").withCardsInHand(1, "Island", 6).build()
            game.offer().manaCostString shouldBe "{0}"
            game.cycleCard(1, "Street Wraith").error shouldBe null
            game.getLifeTotal(1) shouldBe 20
        }

        test("a tax on activated abilities adds mana on top of the life") {
            fun taxed(lands: Int) = board().withCardOnBattlefield(2, "Tithe Taker")
                .withLandsOnBattlefield(1, "Swamp", lands)
                .withActivePlayer(2).withPriorityPlayer(1).build()

            taxed(0).offer().isAffordable shouldBe false
            val game = taxed(1)
            game.offer().manaCostString shouldBe "{1}"
            game.cycleCard(1, "Street Wraith").error shouldBe null
            game.getLifeTotal(1) shouldBe 18
        }

        test("life spent making the taxed mana can't be paid again") {
            fun confluence(life: Int) = board(life).withCardOnBattlefield(2, "Tithe Taker")
                .withCardOnBattlefield(1, "Mana Confluence")
                .withActivePlayer(2).withPriorityPlayer(1).build()

            val enough = confluence(life = 3)
            enough.cycleCard(1, "Street Wraith").error shouldBe null
            enough.getLifeTotal(1) shouldBe 0

            val short = confluence(life = 2)
            short.cycleCard(1, "Street Wraith").error shouldNotBe null
            short.getLifeTotal(1) shouldBe 2
            short.isInHand(1, "Street Wraith") shouldBe true
        }
    }
}
