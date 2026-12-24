package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AdvancingTheSpiritScenarioTest : ScenarioTestBase() {

    init {
        test("an X power-up requires the ordinary payment to choose a nonzero X") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Advancing the Spirit")
                .withCardOnBattlefield(1, "Stature, Size Shifter")
                .withLandsOnBattlefield(1, "Island", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val stature = game.findPermanent("Stature, Size Shifter")!!
            val offers = game.getLegalActions(1).filter { (it.action as? ActivateAbility)?.sourceId == stature }
            val free = offers.single { !(it.action as ActivateAbility).payPrintedCost }
            val paid = offers.single { (it.action as ActivateAbility).payPrintedCost }
            free.hasXCost shouldBe false
            paid.hasXCost shouldBe true
            (game.execute((free.action as ActivateAbility).copy(xValue = 2)).error != null) shouldBe true
            game.execute((paid.action as ActivateAbility).copy(xValue = 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(stature) shouldBe 3
        }

        test("the first power-up ignores colored mana and the second keeps its cost") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Advancing the Spirit")
                .withCardOnBattlefield(1, "Donald Blake, Guise of Thor")
                .withCardOnBattlefield(1, "Molly Hayes, Runaway")
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val blake = game.findPermanent("Donald Blake, Guise of Thor")!!
            val ability = cardRegistry.getCard("Donald Blake, Guise of Thor")!!.script.activatedAbilities.single()
            val offers = game.getLegalActions(1).filter { (it.action as? ActivateAbility)?.sourceId == blake }
            offers.single().manaCostString shouldBe "{0}"
            game.execute(ActivateAbility(game.player1Id, blake, ability.id)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(blake) shouldBe 3

            val molly = game.findPermanent("Molly Hayes, Runaway")!!
            val other = cardRegistry.getCard("Molly Hayes, Runaway")!!.script.activatedAbilities.single()
            (game.execute(ActivateAbility(game.player1Id, molly, other.id)).error != null) shouldBe true
        }

        test("declining the free payment preserves the entry discount and consumes the first power-up") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Advancing the Spirit")
                .withCardOnBattlefield(1, "Donald Blake, Guise of Thor", enteredThisTurn = true)
                .withCardOnBattlefield(1, "Molly Hayes, Runaway")
                .withLandsOnBattlefield(1, "Plains", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val blake = game.findPermanent("Donald Blake, Guise of Thor")!!
            val offers = game.getLegalActions(1).filter { (it.action as? ActivateAbility)?.sourceId == blake }
            offers.map { it.manaCostString }.toSet() shouldBe setOf("{0}", "{3}{W}")
            val paid = offers.map { it.action as ActivateAbility }.single { it.payPrintedCost }
            game.execute(paid).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(blake) shouldBe 3
            game.state.getBattlefield().count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 4

            val molly = game.findPermanent("Molly Hayes, Runaway")!!
            val other = cardRegistry.getCard("Molly Hayes, Runaway")!!.script.activatedAbilities.single()
            (game.execute(ActivateAbility(game.player1Id, molly, other.id)).error != null) shouldBe true
        }
    }
}
