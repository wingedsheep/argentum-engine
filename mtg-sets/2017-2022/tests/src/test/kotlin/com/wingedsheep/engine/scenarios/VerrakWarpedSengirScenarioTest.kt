package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class VerrakWarpedSengirScenarioTest : ScenarioTestBase() {

    init {
        test("pay again to copy Greed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Verrak, Warped Sengir")
                .withCardOnBattlefield(1, "Greed")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Greed")!!
            val ability = cardRegistry.getCard("Greed")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 18
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
            game.getLifeTotal(1) shouldBe 16
        }

        test("declining leaves the original activation on the stack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Verrak, Warped Sengir")
                .withCardOnBattlefield(1, "Greed")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Greed")!!
            val ability = cardRegistry.getCard("Greed")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 18
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 1
            game.getLifeTotal(1) shouldBe 18
        }

        test("an activation without a life payment never offers a copy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Verrak, Warped Sengir")
                .withCardOnBattlefield(1, "Jayemdae Tome")
                .withLandsOnBattlefield(1, "Island", 4)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Jayemdae Tome")!!
            val ability = cardRegistry.getCard("Jayemdae Tome")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            game.state.pendingDecision shouldBe null
            game.handSize(1) shouldBe 1
        }
    }
}
