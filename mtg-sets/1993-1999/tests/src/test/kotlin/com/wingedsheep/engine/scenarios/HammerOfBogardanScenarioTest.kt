package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class HammerOfBogardanScenarioTest : ScenarioTestBase() {
    init {
        val hammer = "Hammer of Bogardan"
        val crypt = "Tormod's Crypt"

        fun activateHammer() = scenario().withPlayers()
            .withCardInGraveyard(1, hammer)
            .apply { repeat(5) { withCardOnBattlefield(1, "Mountain") } }
            .withCardOnBattlefield(2, crypt)
            .inPhase(Phase.BEGINNING, Step.UPKEEP)
            .build().also { game ->
                val id = game.findCardsInGraveyard(1, hammer).single()
                val ability = cardRegistry.getCard(hammer)!!.activatedAbilities.single()
                game.execute(ActivateAbility(game.player1Id, id, ability.id)).error shouldBe null
            }

        test("the upkeep ability returns the Hammer to hand") {
            val game = activateHammer()
            game.resolveStack()
            game.isInHand(1, hammer) shouldBe true
        }

        test("exiling the Hammer in response keeps it out of hand") {
            val game = activateHammer()
            if (game.state.priorityPlayerId == game.player1Id) game.passPriority()
            game.execute(ActivateAbility(
                game.player2Id, game.findPermanent(crypt)!!,
                cardRegistry.getCard(crypt)!!.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Player(game.player1Id)),
            )).error shouldBe null
            game.resolveStack()
            game.isInHand(1, hammer) shouldBe false
            game.isInExile(1, hammer) shouldBe true
        }
    }
}
