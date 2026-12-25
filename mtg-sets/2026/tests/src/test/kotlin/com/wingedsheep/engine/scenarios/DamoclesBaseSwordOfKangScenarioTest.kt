package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.CrewVehicle
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DamoclesBaseSwordOfKangScenarioTest : ScenarioTestBase() {

    private fun TestGame.hitWithDamocles(): ChooseOptionDecision {
        val vehicle = findPermanent("Damocles Base, Sword of Kang")!!
        val crew = findPermanent("Hill Giant")!!
        execute(CrewVehicle(player1Id, vehicle, listOf(crew))).error shouldBe null
        resolveStack()
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Damocles Base, Sword of Kang" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        resolveStack()
        getLifeTotal(2) shouldBe 15

        val choice = getPendingDecision() as ChooseOptionDecision
        choice.playerId shouldBe player2Id
        choice.options.size shouldBe 2
        return choice
    }

    init {
        test("the damaged player may choose an impossible sacrifice even with a token in play") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Damocles Base, Sword of Kang")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears", isToken = true)
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val choice = game.hitWithDamocles()
            game.submitDecision(OptionChosenResponse(choice.id, 0)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.getLifeTotal(2) shouldBe 15
            game.handSize(1) shouldBe 0
        }

        test("The Valeyard repeats the choice after the first branch resolves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Damocles Base, Sword of Kang")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "The Valeyard")
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val first = game.hitWithDamocles()
            game.submitDecision(OptionChosenResponse(first.id, 1)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 13
            game.handSize(1) shouldBe 2

            val second = game.getPendingDecision() as ChooseOptionDecision
            second.playerId shouldBe game.player2Id
            game.submitDecision(OptionChosenResponse(second.id, 0)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 13
            game.handSize(1) shouldBe 2
            game.hasPendingDecision() shouldBe false
        }
    }
}
