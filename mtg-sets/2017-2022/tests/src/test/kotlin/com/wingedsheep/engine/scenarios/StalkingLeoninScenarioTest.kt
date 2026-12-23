package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.NotedOpponentComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class StalkingLeoninScenarioTest : ScenarioTestBase() {
    init {
        test("reveal the secret choice to exile an attacker from the named seat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Stalking Leonin")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardInLibrary(2, "Island")
                .build()
            game.castSpell(1, "Stalking Leonin").error shouldBe null
            game.resolveStack()
            val source = game.findPermanent("Stalking Leonin")!!
            val secret = game.state.getEntity(source)!!.get<NotedOpponentComponent>()!!
            secret.canReveal(game.player1Id) shouldBe true
            secret.canReveal(game.player2Id) shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
            if (game.state.priorityPlayerId == game.player2Id) game.passPriority()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Stalking Leonin")!!,
                cardRegistry.getCard("Stalking Leonin")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()

            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.state.getEntity(source)!!.get<NotedOpponentComponent>()!!.revealed shouldBe true
        }
    }
}
